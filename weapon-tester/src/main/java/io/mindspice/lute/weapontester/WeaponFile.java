package io.mindspice.lute.weapontester;

import io.mindspice.lute.engine.data.json.AttackDamage;
import io.mindspice.lute.engine.data.json.DataLoader;
import io.mindspice.lute.engine.data.json.Knockback;
import io.mindspice.lute.engine.data.json.WeaponsData;
import io.mindspice.lute.engine.data.json.WeaponsData.WeaponData.AttackData;
import io.mindspice.lute.engine.data.json.WeaponsData.WeaponData.BoundsType;
import io.mindspice.lute.engine.data.json.WeaponsData.WeaponData.CollisionType;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonPointer;
import tools.jackson.core.JsonToken;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.ObjectReader;
import tools.jackson.databind.cfg.CoercionAction;
import tools.jackson.databind.cfg.CoercionInputShape;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.type.LogicalType;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

import static java.nio.file.LinkOption.NOFOLLOW_LINKS;
import static java.nio.file.StandardCopyOption.ATOMIC_MOVE;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;
import static java.nio.file.StandardOpenOption.WRITE;

final class WeaponFile {
    static final List<String> TIMING_FIELDS = List.of("animation/anim_key", "animation/speed",
        "animation/frame_interval", "animation/sound_frame");
    static final String DAMAGE = "stats/damage";
    static final String DAMAGE_MIN = DAMAGE + "/min";
    static final String DAMAGE_MAX = DAMAGE + "/max";
    static final List<String> STATS_FIELDS = List.of("stats/cost", "stats/hit_frame", "stats/cooldown_seconds",
        "stats/knockback/speed_px_s", "stats/knockback/direction");
    static final List<String> BOUNDS_FIELDS = List.of("bounds/type", "bounds/x1", "bounds/y1", "bounds/x2", "bounds/y2",
        "bounds/offset_up/x", "bounds/offset_up/y", "bounds/offset_down/x", "bounds/offset_down/y",
        "bounds/offset_left/x", "bounds/offset_left/y", "bounds/offset_right/x", "bounds/offset_right/y");

    private static final String INTEGER = "-?(?:0|[1-9][0-9]*)";
    private static final Pattern WHOLE = Pattern.compile(INTEGER);
    private static final Pattern NUMBER = Pattern.compile(INTEGER + "(?:\\.[0-9]+)?(?:[eE][+-]?[0-9]+)?");
    private static final JsonMapper JSON = DataLoader.mapper.rebuild()
        .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
        .enable(DeserializationFeature.FAIL_ON_READING_DUP_TREE_KEY, DeserializationFeature.FAIL_ON_TRAILING_TOKENS,
            DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
        .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
        .disable(MapperFeature.ALLOW_COERCION_OF_SCALARS)
        .withCoercionConfig(LogicalType.Textual, cfg -> cfg
            .setCoercion(CoercionInputShape.Integer, CoercionAction.Fail)
            .setCoercion(CoercionInputShape.Float, CoercionAction.Fail)
            .setCoercion(CoercionInputShape.Boolean, CoercionAction.Fail))
        .withCoercionConfig(LogicalType.Enum, cfg -> cfg.setCoercion(CoercionInputShape.Integer, CoercionAction.Fail))
        .build();
    private static final ObjectReader READER = JSON.readerFor(WeaponsData.class);
    private static final Object SAVE_LOCK = new Object();

    enum Slot {
        PRIMARY("primary"), SECONDARY("secondary");

        final String key;
        Slot(String key) { this.key = key; }
    }

    // Only this baseline can create a candidate. Keep both the runtime data and the exact text it came from.
    static final class Candidate {
        private final WeaponFile baseline;
        private final String source;
        private final WeaponsData data;

        private Candidate(WeaponFile baseline, String source, WeaponsData data) {
            this.baseline = baseline;
            this.source = source;
            this.data = data;
        }

        WeaponsData data() { return data; }
        boolean hasChanges() { return !source.equals(baseline.snapshot.source()); }
    }

    private final Path path;
    private final Snapshot snapshot;
    private final WeaponsData data;
    private final List<String> ids;

    static WeaponFile load(Path path) throws IOException {
        Path absolute = path.toAbsolutePath();
        Path target = absolute.getParent().toRealPath().resolve(absolute.getFileName());
        var snapshot = readRegular(target);
        try {
            var definitions = parse(snapshot.source());
            var authored = JSON.readTree(jsonInput(snapshot.source())).path("weapons");
            checkEnumSpelling(authored, definitions);
            return new WeaponFile(target, snapshot, definitions, List.copyOf(authored.propertyNames()));
        } catch (JacksonException | IllegalArgumentException e) {
            throw new IOException("Invalid weapons.json: " + e.getMessage(), e);
        }
    }

    private WeaponFile(Path path, Snapshot snapshot, WeaponsData data, List<String> ids) {
        this.path = path;
        this.snapshot = snapshot;
        this.data = data;
        this.ids = ids;
    }

    Path path() { return path; }
    List<String> ids() { return ids; }
    WeaponsData data() { return data; }

    AttackData attack(String id, Slot slot) {
        var attacks = data.requireWeapon(id).attackStats();
        return switch (slot) {
            case PRIMARY -> attacks.primary();
            case SECONDARY -> attacks.secondary();
        };
    }

    Map<String, String> form(String id, Slot slot) {
        var values = new LinkedHashMap<String, String>();
        tokens(id, slot).fields().forEach((field, token) -> values.put(field, token.value()));
        return values;
    }

    Candidate candidate(String id, Slot slot, Map<String, String> values) {
        var tokens = tokens(id, slot);
        var original = tokens.fields();
        boolean range = original.containsKey(DAMAGE_MIN);
        boolean draftRange = !values.containsKey(DAMAGE);
        var expected = new ArrayList<>(original.keySet());
        if (range != draftRange) {
            expected.removeAll(List.of(DAMAGE, DAMAGE_MIN, DAMAGE_MAX));
            expected.addAll(draftRange ? List.of(DAMAGE_MIN, DAMAGE_MAX) : List.of(DAMAGE));
        }
        if (values.size() != expected.size() || !values.keySet().containsAll(expected)) {
            throw new IllegalArgumentException("Draft fields must match the selected attack and damage format; projectile bounds cannot be edited.");
        }
        var patches = new ArrayList<Patch>();
        if (range != draftRange) {
            String replacement = draftRange
                ? "{\"min\": " + damageNumber(values, DAMAGE_MIN) + ", \"max\": " + damageNumber(values, DAMAGE_MAX) + "}"
                : damageNumber(values, DAMAGE);
            patches.add(new Patch(tokens.damage(), replacement));
        }
        for (var entry : original.entrySet()) {
            String field = entry.getKey();
            if (!values.containsKey(field)) { continue; } // Format switch replaces the entire damage value.
            var token = entry.getValue();
            String value = values.get(field);
            // Unchanged values already passed the production reader. Do not normalize or revalidate their spelling.
            if (token.value().equals(value)) { continue; }
            if (isText(field)) {
                if (value == null || value.isBlank()) {
                    throw new IllegalArgumentException("Expected nonblank text for " + field);
                }
                if (field.equals("bounds/type")) { BoundsType.valueOf(value); }
                if (field.equals("stats/knockback/direction")) { Knockback.Direction.valueOf(value); }
                patches.add(new Patch(token, JSON.writeValueAsString(value)));
            } else if (!sameNumber(numericValue(field, value), token.value())) {
                patches.add(new Patch(token, value));
            }
        }
        if (patches.isEmpty()) { return new Candidate(this, snapshot.source(), data); }
        var patched = new StringBuilder(snapshot.source());
        patches.sort(Comparator.comparingInt((Patch patch) -> patch.token().start()).reversed());
        for (var patch : patches) {
            patched.replace(patch.token().start(), patch.token().end(), patch.replacement());
        }
        String source = patched.toString();
        try {
            // The production records decide collision/animation compatibility and validate the full catalogue.
            return new Candidate(this, source, parse(source));
        } catch (JacksonException e) {
            throw new IllegalArgumentException("Invalid weapon draft: " + e.getMessage(), e);
        }
    }

    WeaponFile save(Candidate candidate) throws IOException {
        if (candidate.baseline != this) {
            throw new IllegalArgumentException("Draft is not from this file snapshot. Reload and apply it again.");
        }
        checkCurrent();
        if (snapshot.source().equals(candidate.source)) { return this; }

        Path temporary = Files.createTempFile(path.getParent(), ".weapons-", ".tmp");
        try {
            try (var channel = FileChannel.open(temporary, WRITE)) {
                var bytes = ByteBuffer.wrap(candidate.source.getBytes(StandardCharsets.UTF_8));
                while (bytes.hasRemaining()) { channel.write(bytes); }
                if (Files.getFileStore(path).supportsFileAttributeView("posix")) {
                    Files.setPosixFilePermissions(temporary, Files.getPosixFilePermissions(path, NOFOLLOW_LINKS));
                }
                channel.force(true);
            }
            var saved = new Snapshot(stamp(temporary), candidate.source);
            synchronized (SAVE_LOCK) {
                // Serialize this editor's publications. An unrelated process can still race the filesystem rename.
                checkCurrent();
                Files.move(temporary, path, ATOMIC_MOVE, REPLACE_EXISTING);
            }
            return new WeaponFile(path, saved, candidate.data(), ids);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private void checkCurrent() throws IOException {
        try {
            if (snapshot.equals(readRegular(path))) { return; }
        } catch (IOException e) {
            throw new IOException(staleMessage(), e);
        }
        throw new IOException(staleMessage());
    }

    private static String staleMessage() {
        return "weapons.json changed on disk or is no longer readable. Reload and reapply your edits.";
    }

    private record Token(int start, int end, String value) { }
    private record Patch(Token token, String replacement) { }
    private record AttackTokens(Map<String, Token> fields, Token damage) { }

    private AttackTokens tokens(String id, Slot slot) {
        var prefix = JsonPointer.compile("/weapons").appendProperty(id)
            .appendProperty("attack_stats").appendProperty(slot.key);
        var allowed = new ArrayList<>(TIMING_FIELDS);
        var attack = attack(id, slot);
        boolean range = attack.stats().damage() instanceof AttackDamage.Range;
        allowed.addAll(range ? List.of(DAMAGE_MIN, DAMAGE_MAX) : List.of(DAMAGE));
        allowed.addAll(STATS_FIELDS);
        if (attack.collisionType() == CollisionType.MELEE) { allowed.addAll(BOUNDS_FIELDS); }
        var damagePath = prefix.append(JsonPointer.compile("/" + DAMAGE));
        var paths = new HashMap<JsonPointer, String>();
        for (String field : allowed) { paths.put(prefix.append(JsonPointer.compile("/" + field)), field); }

        var source = snapshot.source();
        var matches = new HashMap<String, Token>();
        Token damage = null;
        int rangeStart = -1;
        try (var parser = JSON.createParser(jsonInput(source))) {
            for (JsonToken token; (token = parser.nextToken()) != null;) {
                var pointer = parser.streamReadContext().pathAsPointer();
                if (token == JsonToken.START_OBJECT && pointer.equals(damagePath)) {
                    rangeStart = (int) parser.currentTokenLocation().getCharOffset();
                } else if (token == JsonToken.END_OBJECT && rangeStart >= 0) {
                    // A validated damage range contains only the scalar min and max leaves.
                    int end = (int) parser.currentLocation().getCharOffset();
                    damage = new Token(rangeStart, end, source.substring(rangeStart, end));
                    rangeStart = -1;
                }
                if (!token.isScalarValue()) { continue; }
                String field = paths.get(pointer);
                if (field == null) { continue; }
                parser.finishToken();
                int start = (int) parser.currentTokenLocation().getCharOffset();
                int end = (int) parser.currentLocation().getCharOffset();
                String value = isText(field) ? parser.getString() : source.substring(start, end);
                matches.put(field, new Token(start, end, value));
            }
        }
        var ordered = new LinkedHashMap<String, Token>();
        for (String field : allowed) {
            ordered.put(field, Objects.requireNonNull(matches.get(field), field));
        }
        return new AttackTokens(ordered, Objects.requireNonNull(range ? damage : ordered.get(DAMAGE), DAMAGE));
    }

    private static WeaponsData parse(String source) {
        var definitions = READER.<WeaponsData>readValue(jsonInput(source));
        if (definitions == null) { throw new IllegalArgumentException("Expected a weapons catalogue"); }
        return definitions;
    }

    private static void checkEnumSpelling(JsonNode authored, WeaponsData definitions) {
        // Jackson trims ordinary enum strings. Require the exact authored names without replacing production binding.
        definitions.weapons().forEach((id, weapon) -> {
            var slots = authored.path(id).path("attack_stats");
            for (var slot : Slot.values()) {
                var json = slots.path(slot.key);
                var attack = slot == Slot.PRIMARY ? weapon.attackStats().primary() : weapon.attackStats().secondary();
                var location = id + "/attack_stats/" + slot.key;
                requireEnum(json, "/collision_type", attack.collisionType(), location);
                requireEnum(json, "/bounds/type", attack.bounds().type(), location);
                requireEnum(json, "/stats/knockback/direction", attack.stats().knockback().direction(), location);
            }
        });
    }

    private static void requireEnum(JsonNode json, String field, Enum<?> value, String location) {
        if (!value.name().equals(json.at(field).stringValue())) {
            throw new IllegalArgumentException("Expected exact enum spelling at " + location + field);
        }
    }

    private static String jsonInput(String json) {
        // Preserve source offsets when an optional UTF-8 BOM is present.
        return json.startsWith("\ufeff") ? " " + json.substring(1) : json;
    }

    private record Stamp(Object fileKey, FileTime modified, long size) { }
    private record Snapshot(Stamp stamp, String source) { }

    private static Stamp stamp(Path path) throws IOException {
        var attributes = Files.readAttributes(path, BasicFileAttributes.class, NOFOLLOW_LINKS);
        if (!attributes.isRegularFile()) { throw new IOException("Not a regular file: " + path); }
        return new Stamp(attributes.fileKey(), attributes.lastModifiedTime(), attributes.size());
    }

    private static Snapshot readRegular(Path path) throws IOException {
        var before = stamp(path);
        byte[] bytes;
        try (var input = Files.newInputStream(path, NOFOLLOW_LINKS)) {
            bytes = input.readAllBytes();
        }
        if (!before.equals(stamp(path)) || before.size() != bytes.length) {
            throw new IOException("File changed while reading: " + path);
        }
        return new Snapshot(before, StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString());
    }

    private static boolean isText(String field) {
        return field.equals("animation/anim_key") || field.equals("bounds/type") || field.equals("stats/knockback/direction");
    }

    private static boolean sameNumber(BigDecimal draft, String original) {
        try {
            return draft.compareTo(new BigDecimal(original)) == 0;
        } catch (NumberFormatException ignored) {
            // A legal authored float token may have an exponent outside BigDecimal's scale range.
            return false;
        }
    }

    private static String damageNumber(Map<String, String> values, String field) {
        String value = values.get(field);
        numericValue(field, value);
        return value;
    }

    private static BigDecimal numericValue(String field, String value) {
        boolean whole = switch (field) {
            case "animation/sound_frame", "stats/hit_frame", "stats/cost", DAMAGE, DAMAGE_MIN, DAMAGE_MAX -> true;
            default -> false;
        };
        try {
            if (value != null && (whole ? WHOLE : NUMBER).matcher(value).matches()) {
                if (whole) {
                    int index = Integer.parseInt(value);
                    if (index >= 0) { return BigDecimal.valueOf(index); }
                } else {
                    var decimal = new BigDecimal(value);
                    float number = decimal.floatValue();
                    if (Float.isFinite(number) && (number != 0 || decimal.signum() == 0)) { return decimal; }
                }
            }
        } catch (NumberFormatException ignored) { }
        throw new IllegalArgumentException("Expected " + (whole ? "a nonnegative integer" : "a finite float")
            + " for " + field);
    }
}

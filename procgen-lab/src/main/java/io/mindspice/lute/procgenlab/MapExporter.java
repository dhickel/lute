package io.mindspice.lute.procgenlab;

import io.mindspice.lute.engine.procgen.GeneratedMap;
import io.mindspice.lute.engine.procgen.MovementProfile;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Explicit source export; does not generate, pack, or install runtime assets. */
public final class MapExporter {
    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final Set<String> SPRITE_ATLASES = Set.of("character", "enemies", "body", "head", "feet", "hands", "weapons", "objects");
    private MapExporter() {}

    /** Publish snapshot under rawRoot/maps/name and return its absolute source TMX path. Run on an I/O worker. */
    public static Path export(GeneratedMap snapshot, Path rawRoot, String name) throws IOException {
        if (name == null || !name.matches("[a-z][a-z0-9_-]{0,79}") || name.matches("con|prn|aux|nul|com[1-9]|lpt[1-9]")) {
            throw new IOException("Invalid map name: use a portable lowercase identifier starting with a letter");
        }
        Path raw = checked(rawRoot.toAbsolutePath());
        Path maps = checked(raw.resolve("maps"));
        Path target = maps.resolve(name);
        checkName(maps, name, false);
        validateRuntimeInputs(raw, snapshot);
        String revision = snapshot.catalog().revision();
        Path version = raw.resolve("tilesets/lute-procgen").resolve(revision);
        var inputs = readRevision(version, revision);

        Path stage = Files.createTempDirectory(raw, ".procgen-export-");
        try {
            new TiledProjection(snapshot).write(stage, inputs, name);
            Files.writeString(stage.resolve(name + ".manifest.json"), """
                {
                  "map_asset": "%1$s/%1$s.tmx",
                  "atlas_asset": "%1$s.atlas",
                  "start_music": "",
                  "music_assets": {},
                  "sound_assets": {}
                }
                """.formatted(name));
            checkInterrupted();
            checked(maps);
            // ATOMIC_MOVE alone may replace an existing empty directory. Exclusively reserve the name first.
            // The normal packer ignores the empty reservation (no TMX, manifest or objects/). Never fall back to copy.
            Files.createDirectory(target);
            try {
                // A competing export might have reserved a conflicting atlas page name while we were staging.
                checkName(maps, name, true);
                Files.move(stage, target, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException failure) {
                try { Files.delete(target); } catch (IOException cleanup) { failure.addSuppressed(cleanup); }
                throw failure;
            }
        } finally {
            if (Files.exists(stage, LinkOption.NOFOLLOW_LINKS)) {
                try (var files = Files.walk(stage)) {
                    for (var file : files.sorted(Comparator.reverseOrder()).toList()) { Files.delete(file); }
                }
            }
        }
        return target.resolve(name + ".tmx");
    }

    private static void checkName(Path maps, String name, boolean reserved) throws IOException {
        var owners = new HashSet<>(SPRITE_ATLASES);
        try (var entries = Files.list(maps)) {
            entries.map(p -> p.getFileName().toString()).filter(id -> !reserved || !id.equals(name))
                .forEach(id -> owners.add(id.toLowerCase(Locale.ROOT)));
        }
        for (var owner : owners) {
            if (name.equals(owner) || isPageName(owner, name) || isPageName(name, owner)) {
                throw new IOException("Map or atlas name already occupied: " + name + " conflicts with " + owner);
            }
        }
    }

    private static boolean isPageName(String stem, String name) {
        if (!name.startsWith(stem) || stem.isEmpty()) { return false; }
        // TexturePacker pages start at 2. It inserts '-' only after a digit (or its scale suffix digit+x).
        boolean dash = Character.isDigit(stem.charAt(stem.length() - 1))
            || (stem.length() > 3 && stem.endsWith("x") && Character.isDigit(stem.charAt(stem.length() - 2)));
        String suffix = name.substring(stem.length());
        return suffix.matches((dash ? "-" : "") + "(?:[2-9]|[1-9][0-9]+)");
    }

    private static void validateRuntimeInputs(Path raw, GeneratedMap map) throws IOException {
        Path settings = checked(raw.resolve("game.settings.json"));
        var json = jsonObject(settings);
        for (var entry : Map.of("mapsPath", "maps/", "atlasPath", "atlases/", "dataPath", "data/",
                                "soundPath", "audio/", "musicPath", "audio/").entrySet()) {
            if (!entry.getValue().equals(json.path(entry.getKey()).asString())) {
                throw new IOException(settings + ": the standard packer requires " + entry.getKey() + " = " + entry.getValue());
            }
        }
        String project = json.path("projectPath").asString("");
        if (!project.matches("[a-zA-Z0-9_-][a-zA-Z0-9._-]*\\.tiled-project")) {
            throw new IOException(settings + ": invalid projectPath");
        }
        Path projectFile = checked(raw.resolve(project));
        var types = jsonObject(projectFile).path("propertyTypes");
        if (!map.objects().isEmpty() && (!types.isArray() || types.valueStream().noneMatch(MapExporter::isPhysicObject))) {
            throw new IOException(projectFile + ": missing PhysicObject tile class with string atlasKey");
        }
        if (!map.movement().equals(MovementProfile.load(checked(raw.resolve("data/player.json")), settings))) {
            throw new IOException(raw + ": player movement collision or map scales differ from displayed map");
        }
    }

    private static boolean isPhysicObject(JsonNode t) {
        return "class".equals(t.path("type").asString()) && "PhysicObject".equals(t.path("name").asString())
            && t.path("useAs").isArray() && t.path("useAs").valueStream().anyMatch(v -> "tile".equals(v.asString()))
            && t.path("members").isArray() && t.path("members").valueStream().anyMatch(m ->
                "atlasKey".equals(m.path("name").asString()) && "string".equals(m.path("type").asString()));
    }

    private static JsonNode jsonObject(Path file) throws IOException {
        try {
            var node = JSON.readTree(Files.readAllBytes(file));
            if (node == null || !node.isObject()) { throw new IOException(file + ": expected a JSON object"); }
            return node;
        } catch (tools.jackson.core.JacksonException e) { throw new IOException("Invalid JSON: " + file, e); }
    }

    // The model authenticated this inventory at generation. Authenticate the destination's copy, including the
    // bytes we actually project, not just its directory name. No dependency on the viewer's former input paths.
    private static Map<String, byte[]> readRevision(Path dir, String revision) throws IOException {
        byte[] inventory = Files.readAllBytes(checked(dir.resolve("inventory.json")));
        if (!sha(inventory).equals(revision)) { throw new IOException(dir + ": inventory does not match displayed revision"); }
        var inputs = new HashMap<String, byte[]>();
        for (var entry : JSON.readTree(inventory).properties()) {
            checkInterrupted();
            Path file = checked(dir.resolve(entry.getKey()));
            if (!file.startsWith(dir) || !Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) { throw new IOException("Invalid revision dependency: " + file); }
            byte[] bytes = Files.readAllBytes(file);
            if (!sha(bytes).equals(entry.getValue().asString())) { throw new IOException("Revision SHA-256 mismatch: " + file); }
            inputs.put(entry.getKey(), bytes);
        }
        return inputs;
    }

    private static String sha(byte[] bytes) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)); }
        catch (NoSuchAlgorithmException impossible) { throw new AssertionError(impossible); }
    }

    private static Path checked(Path p) throws IOException {
        if (!p.normalize().equals(p) || !p.toRealPath().equals(p)) { throw new IOException("Symlink or nonportable path: " + p); }
        return p;
    }

    static void checkInterrupted() throws InterruptedIOException {
        if (Thread.currentThread().isInterrupted()) { throw new InterruptedIOException("Map export interrupted"); }
    }
}

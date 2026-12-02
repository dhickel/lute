package io.mindspice.lute.engine.procgen;

import static io.mindspice.lute.engine.procgen.ProcgenCatalog.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

final class CatalogLoader {
    static final JsonMapper JSON = JsonMapper.builder()
                                       .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
                                       .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                                       .build();
    static final Set<String> EDGES =
        Set.of("n", "s", "w", "e", "nw", "ne", "sw", "se", "inner-nw", "inner-ne", "inner-sw", "inner-se");
    private static final Set<String> USES = Set.of("canopy", "understory", "rock", "accent", "front", "lamp", "wares",
        "work", "garden", "civic", "ship", "berth", "dock", "quay-wall", "camp", "bedroll", "hearth", "grave");
    private record TileSet(boolean terrain, Set<MapSettings.Preset> biomes, List<Tile> tiles, boolean wall) {}
    private final Path dir;
    private int schema;
    private final Map<String, byte[]> files = new HashMap<>();
    private final Set<String> images = new HashSet<>();
    private final List<Tileset> metadata = new ArrayList<>();
    private final List<Tile> tiles = new ArrayList<>();
    private final SortedMap<String, TileSet> sets = new TreeMap<>();

    static ProcgenCatalog load(Path path) throws IOException {
        var absolute = path.toAbsolutePath();
        require(absolute.normalize().equals(absolute) && absolute.getFileName().toString().equals("catalog.json"),
                "Expected provisioned catalog.json, got " + path);
        return context(path.toString(), () -> new CatalogLoader(absolute.getParent()).parse());
    }
    private CatalogLoader(Path dir) { this.dir = dir; }
    private ProcgenCatalog parse() throws IOException {
        for (Path p = dir; p != null; p = p.getParent()) { require(!Files.isSymbolicLink(p), "Symlink " + p); }
        byte[] receipt = regularFile("inventory.json");
        require(sha(receipt).equals(dir.getFileName().toString()), "Revision does not match inventory.json");
        for (var entry : entries(JSON.readTree(receipt)).entrySet()) {
            String key = entry.getKey();
            require(
                key.matches(
                    "(?:catalog|imports)\\.json|[a-z][a-z0-9-]*\\.tsx|\\.art/[a-z][a-z0-9-]*/[a-z][a-z0-9-]*\\.png"),
                "Unsafe or unknown inventory path: " + key);
            byte[] data = regularFile(key);
            require(sha(data).equals(text(entry.getValue())), "SHA-256 mismatch: " + key);
            files.put(key, data);
        }
        var catalog = JSON.readTree(file("catalog.json"));
        fields(catalog, "schema", "cellSize", "sets", "recipes");
        schema = number(catalog, "schema", 1);
        require(schema <= 2, "Unsupported schema");
        int cell = number(catalog, "cellSize", 1);
        require(cell <= Integer.MAX_VALUE / 512, "cellSize too large for finite maps");
        // The provisioner already verified pack identities. Never follow a pack path at runtime.
        var imports = JSON.readTree(file("imports.json"));
        fields(imports, "schema", "artEdition", "packs");
        require(number(imports, "schema", 1) <= 2, "Unsupported imports schema");
        String prefix = ".art/" + slug(text(imports.required("artEdition"))) + "/";
        for (var entry : entries(catalog.required("sets")).entrySet()) {
            String id = slug(entry.getKey());
            sets.put(id, context(id + ".tsx", () -> readSet(id, entry.getValue(), cell)));
        }
        var recipes = new TreeMap<String, Recipe>();
        var primary = new EnumMap<MapSettings.Preset, String>(MapSettings.Preset.class);
        var used = new HashSet<String>();
        for (var entry : entries(catalog.required("recipes")).entrySet()) {
            var id = slug(entry.getKey());
            var spec = entry.getValue();
            var family = preset(schema == 1 ? id : text(spec.required("family")));
            if (schema == 2) { require(spec.required("primary").isBoolean(), id + ": invalid primary flag"); }
            if (schema == 1 || spec.required("primary").asBoolean()) {
                require(primary.put(family, id) == null, "Duplicate primary biome: " + family);
            }
            recipes.put(id, context(id, () -> recipe(id, family, spec, used)));
        }
        require(recipes.values().stream().allMatch(r -> primary.containsKey(r.family())), "Family without primary biome");
        require(used.equals(sets.keySet()), "Unused sets");
        require(files.size() == 2 + sets.size() + images.size(), "Unreferenced inventory entries");
        require(images.stream().allMatch(key -> key.startsWith(prefix)), "Image path outside declared art edition");
        return new ProcgenCatalog(dir, cell, tiles, metadata, recipes, primary);
    }
    private byte[] regularFile(String key) throws IOException {
        Path path = dir.resolve(key);
        for (Path p = path; !p.equals(dir); p = p.getParent()) { require(!Files.isSymbolicLink(p), "Symlink " + p); }
        require(Files.isRegularFile(path), "Missing regular file " + path);
        return Files.readAllBytes(path);
    }
    private byte[] file(String key) {
        var data = files.get(key);
        require(data != null, "Reference missing from inventory: " + key);
        return data;
    }
    private static String sha(byte[] data) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));
        } catch (NoSuchAlgorithmException impossible) { throw new AssertionError(impossible); }
    }
    private TileSet readSet(String id, JsonNode spec, int cell) throws IOException {
        fields(spec, "kind", "biomes", "members");
        String kind = text(spec.required("kind"));
        boolean terrain = kind.equals("terrain");
        require(terrain || kind.equals("collection"), "Unknown kind " + kind);
        var biomes = EnumSet.noneOf(MapSettings.Preset.class);
        var list = spec.required("biomes");
        require(list.isArray() && !list.isEmpty(), "Expected biomes");
        for (var biome : list) { require(biomes.add(preset(text(biome))), "Duplicate biome"); }
        var members = entries(spec.required("members"));
        var tsx = new NativeTileset(id, file(id + ".tsx"), terrain, members.size(), cell, this::file, images);
        var byId = new HashSet<Integer>();
        var membersOut = new ArrayList<Tile>();
        for (var m : members.entrySet()) {
            var tile = context(id + ":" + m.getKey(), () -> {
                var n = m.getValue();
                String name = slug(m.getKey());
                Role role = Role.valueOf(slug(text(n.required("role"))).replace('-', '_').toUpperCase(Locale.ROOT));
                boolean transition = role == Role.TRANSITION;
                String use = null;
                if (!terrain && schema == 2) {
                    fields(n, "role", "localId", "weight", "use");
                    use = slug(text(n.required("use")));
                    require(USES.contains(use) && (role == Role.BUILDING) == use.equals("front")
                                && (!use.equals("berth") || role == Role.SOLID_PROP),
                            "Invalid piece use: " + use);
                } else if (transition) {
                    fields(n, "role", "localId", "weight", "edge");
                } else {
                    fields(n, "role", "localId", "weight");
                }
                String edge = transition ? text(n.required("edge")) : null;
                require(!transition || EDGES.contains(edge), "Unknown transition edge " + edge);
                boolean prop = role == Role.SOLID_PROP || role == Role.BUILDING || role == Role.DECOR;
                require(terrain != prop && (role != Role.BUILDING || biomes.equals(Set.of(MapSettings.Preset.CITY))),
                        "Incompatible role " + role);
                int local = number(n, "localId", 0);
                require(local < (1 << 28) - 1 && byId.add(local), "Duplicate/out-of-range localId " + local);
                return tsx.member(tiles.size() + 1, name, local, role, edge, number(n, "weight", 1), use);
            });
            tiles.add(tile);
            membersOut.add(tile);
        }
        tsx.finish();
        int span = terrain ? tsx.gidSpan() : Collections.max(byId) + 1;
        require(span < 1 << 28, "Tileset exceeds untransformed GID range");
        metadata.add(new Tileset(id, terrain, span));
        boolean wall = membersOut.stream().anyMatch(t -> t.role() == Role.SOLID_TERRAIN)
            && membersOut.stream().noneMatch(t -> t.role() == Role.ROUTE || t.role() == Role.GROUND);
        return new TileSet(terrain, biomes, membersOut, wall);
    }
    private Recipe recipe(String id, MapSettings.Preset preset, JsonNode spec, Set<String> used) {
        String form = "legacy";
        if (schema == 1) {
            fields(spec, "terrain", "collections", "landmarkTerrain");
        } else {
            fields(spec, "terrain", "collections", "landmarkTerrain", "family", "primary", "form");
            form = text(spec.required("form"));
            boolean valid = switch (preset) {
                case FOREST -> Set.of("wild", "fen", "wash", "ridge", "heath", "camp").contains(form);
                case CITY -> Set.of("settlement", "citadel", "quay", "mill", "bazaar").contains(form);
                case CAVE -> form.equals("cavern");
                case DUNGEON -> form.equals("vault");
            };
            require(valid, "Incompatible layout form " + form);
        }
        Map<String, List<Weighted<Tile>>> groups = new HashMap<>();
        Map<String, List<Integer>> weights = new HashMap<>();
        Map<String, Tile> candidates = new TreeMap<>();
        List<Tile> buildings = new ArrayList<>(), palette = new ArrayList<>();
        for (String kind : List.of("terrain", "collections")) {
            for (var entry : entries(spec.required(kind)).entrySet()) {
                String name = entry.getKey();
                var set = sets.get(name);
                require(set != null && set.terrain == kind.equals("terrain") && set.biomes.contains(preset),
                        "Unknown/incompatible set: " + name);
                used.add(name);
                palette.addAll(set.tiles);
                var local = new TreeMap<String, List<Tile>>();
                for (var tile : set.tiles) {
                    String group = switch (tile.role()) {
                        case TRANSITION -> (set.wall ? name : "floor") + "/" + tile.edge();
                        case SOLID_PROP, DECOR -> "dressing";
                        default -> tile.role().name();
                    };
                    local.computeIfAbsent(group, k -> new ArrayList<>()).add(tile);
                    if (tile.use() != null) { local.computeIfAbsent(tile.use(), k -> new ArrayList<>()).add(tile); }
                    if (tile.role() == Role.BUILDING) { buildings.add(tile); }
                    if (tile.role() == Role.GROUND || tile.role() == Role.ROUTE || tile.role() == Role.COURT) {
                        candidates.put(tile.qualifiedId(), tile);
                    }
                }
                for (var selection : local.entrySet()) {
                    var pool = selection.getValue();
                    groups.computeIfAbsent(selection.getKey(), k -> new ArrayList<>())
                        .add(new Weighted<>(pool, pool.stream().map(Tile::weight).toList()));
                    weights.computeIfAbsent(selection.getKey(), k -> new ArrayList<>())
                        .add(integer(entry.getValue(), 1));
                }
            }
        }
        require(groups.containsKey("GROUND") && groups.containsKey("ROUTE")
                    && (schema == 2 || groups.keySet().stream().anyMatch(k -> k.startsWith("floor/"))),
                "Missing ground, route or floor transitions");
        require(preset != MapSettings.Preset.CITY || groups.containsKey("BUILDING"), "Missing buildings");
        require(!form.equals("quay") || groups.containsKey("DECK"), "Missing walkable pier terrain");
        require((preset != MapSettings.Preset.CAVE && preset != MapSettings.Preset.DUNGEON && !Set.of("quay", "fen").contains(form))
                    || groups.containsKey("SOLID_TERRAIN"),
                "Missing solid terrain");
        var compiled = new HashMap<String, Weighted<Weighted<Tile>>>();
        groups.forEach((k, v) -> compiled.put(k, new Weighted<>(v, weights.get(k))));
        var landmarkTiles = new ArrayList<Tile>();
        var landmarkWeights = new ArrayList<Integer>();
        for (var entry : entries(spec.required("landmarkTerrain")).entrySet()) {
            var tile = candidates.get(entry.getKey());
            require(tile != null, "Invalid landmark terrain: " + entry.getKey());
            landmarkTiles.add(tile);
            landmarkWeights.add(integer(entry.getValue(), 1));
        }
        return new Recipe(id, preset, form, Map.copyOf(compiled), new Weighted<>(landmarkTiles, landmarkWeights), List.copyOf(buildings), List.copyOf(palette));
    }
    private static MapSettings.Preset preset(String id) {
        return MapSettings.Preset.valueOf(slug(id).toUpperCase(Locale.ROOT));
    }
    private static String slug(String id) {
        require(id.matches("[a-z][a-z0-9-]*"), "Unsafe identifier " + id);
        return id;
    }
    private static Map<String, JsonNode> entries(JsonNode n) {
        require(n.isObject() && !n.isEmpty(), "Expected nonempty object");
        Map<String, JsonNode> map = new TreeMap<>();
        n.properties().forEach(e -> map.put(e.getKey(), e.getValue()));
        return map;
    }
    private static String text(JsonNode n) {
        require(n.isString(), "Expected string: " + n);
        return n.stringValue();
    }
    private static int number(JsonNode n, String key, int min) { return integer(n.required(key), min); }
    private static int integer(JsonNode n, int min) {
        require(n.isIntegralNumber() && n.canConvertToInt() && n.intValue() >= min,
                "Expected integer >= " + min + ": " + n);
        return n.intValue();
    }
    private static void fields(JsonNode n, String... names) {
        require(entries(n).keySet().equals(Set.of(names)), "Expected fields " + Arrays.toString(names));
    }
    static void require(boolean ok, String message) {
        if (!ok) { throw new IllegalArgumentException(message); }
    }
    interface Checked<T> {
        T get() throws IOException;
    }
    static <T> T context(String label, Checked<T> read) throws IOException {
        try {
            return read.get();
        } catch (RuntimeException | IOException e) { throw new IOException(label + ": " + e.getMessage(), e); }
    }
}

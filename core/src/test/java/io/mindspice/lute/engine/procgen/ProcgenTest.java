package io.mindspice.lute.engine.procgen;

import static io.mindspice.lute.engine.procgen.GeneratedMap.*;
import static io.mindspice.lute.engine.procgen.MapSettings.Preset.*;
import static io.mindspice.lute.engine.procgen.ProcgenCatalog.*;

import io.mindspice.lute.engine.data.json.CharacterBounds;
import io.mindspice.lute.engine.data.json.CollisionData;
import java.nio.file.*;
import java.util.*;

public final class ProcgenTest {
    static void check(boolean ok, String message) {
        if (!ok) { throw new AssertionError(message); }
    }
    interface Checked {
        void run() throws Exception;
    }
    static void reject(Checked call, String message) throws Exception {
        try {
            call.run();
        } catch (IllegalArgumentException | java.io.IOException e) {
            check(e.getMessage().contains(message), "Wrong diagnostic: " + e);
            return;
        }
        throw new AssertionError("Expected rejection: " + message);
    }
    public static void main(String[] args) throws Exception {
        var temp = Files.createTempDirectory("lute-procgen-test-");
        try {
            var f = new CatalogFixtures(temp);
            var path = f.revision(null);
            var catalog = ProcgenCatalog.load(path);
            var fixture = Path.of("core/src/test/resources/data-loader");
            var player =
                MovementProfile.load(fixture.resolve("data/player.json"), fixture.resolve("game.settings.json"));
            polygonSkinClearance(catalog);
            nativeFootprints(f, catalog, player);
            ellipseSweeps();
            var probe =
                catalog.tiles().stream().filter(t -> t.qualifiedId().equals("stone:base-a")).findFirst().orElseThrow();
            check(probe.fixtures().equals(List.of(new Rect(2, 3, 13, 11))), "fixture was not read from native TSX");
            var rep = new MapSettings(FOREST, 892, 106, 98, 69, 44);
            check(signature(generate(catalog, player, rep))
                      == signature(generate(ProcgenCatalog.load(path), player, rep)),
                  "independent replay");
            var edit = f.revision("stone.tsx", "x=\"2\"", "x=\"1\"");
            var edited = ProcgenCatalog.load(edit);
            var dungeon = new MapSettings(DUNGEON, 9, 72, 68, 0, 41);
            var first = generate(catalog, player, dungeon);
            var changed = generate(edited, player, dungeon);
            int instances = 0;
            for (int y = 1; y < 68; y++) {
                for (int x = 1; x < 72; x++) {
                    if (first.tile(Layer.WALL_CORE, x, y) == null) { continue; }
                    var original = first.terrainFixture(x, y, 0);
                    var altered = changed.terrainFixture(x, y, 0);
                    check(original.x() - altered.x() == player.terrainScaleX(), "collision edit not reflected");
                    instances++;
                }
            }
            check(instances > 1 && !edited.revision().equals(catalog.revision()), "shared collision edit revision");
            matrix(catalog, player, false);
            matrix(catalog, new MovementProfile(player.collision(), .04, 1.25, .75), false);
            sweepFailures();
            masks();
            controls();
            stableWeights(f, player);
            namedKits(f, player);
            f.rejectsBadRevisions();
            if (args.length != 0) {
                var real = ProcgenCatalog.load(Path.of(args[0]));
                var movement = MovementProfile.load(Path.of("raw_assets/data/player.json"),
                                                    Path.of("raw_assets/game.settings.json"));
                matrix(real, movement, true);
                exerciseKits(real, movement);
                System.out.println("Verified provisioned kits " + real.revision());
            }
        } finally { CatalogFixtures.erase(temp); }
        System.out.println("ProcgenTest PASS");
    }
    private static void stableWeights(CatalogFixtures f, MovementProfile player) throws Exception {
        var equal = ProcgenCatalog.load(f.revision(null));
        // Reordering two members must not change generation. Raising the first member's weight must change the mix.
        var file = equal.directory().resolve("catalog.json");
        var root = CatalogLoader.JSON.readTree(Files.readAllBytes(file));
        var members = (tools.jackson.databind.node.ObjectNode) root.get("sets").get("bed").get("members");
        var first = members.remove("base-a");
        members.set("base-a", first);
        var reordered = ProcgenCatalog.load(f.revision("catalog.json", Files.readString(file), root.toString()));
        var s = new MapSettings(FOREST, 32, 96, 89, 70, 45);
        check(signature(generate(equal, player, s)) == signature(generate(reordered, player, s)),
              "unordered recipe/member iteration");
        ((tools.jackson.databind.node.ObjectNode) first).put("weight", 10000);
        var weighted = ProcgenCatalog.load(f.revision("catalog.json", Files.readString(file), root.toString()));
        var baseline = generate(equal, player, s);
        var revised = generate(weighted, player, s);
        check(countNamed(revised, "base-a") > countNamed(baseline, "base-a") * 2, "member weights ignored");
        ((tools.jackson.databind.node.ObjectNode) root.at("/recipes/forest/collections")).put("litter", 100000);
        var litter = ProcgenCatalog.load(f.revision("catalog.json", Files.readString(file), root.toString()));
        var mixed = generate(litter, player, s);
        check(mixed.objects().size() < revised.objects().size() / 2 && decors(mixed) > decors(revised),
              "collection weights ignored");
    }
    private static void namedKits(CatalogFixtures f, MovementProfile player) throws Exception {
        var file = f.revision(null);
        var source = Files.readString(file);
        var root = (tools.jackson.databind.node.ObjectNode) CatalogLoader.JSON.readTree(source);
        root.put("schema", 2);
        for (var set : root.required("sets")) {
            if (!set.get("kind").asString().equals("collection")) { continue; }
            for (var member : set.required("members")) {
                String use = switch (member.get("role").asString()) {
                    case "building" -> "front"; case "solid-prop" -> "canopy"; default -> "understory";
                };
                ((tools.jackson.databind.node.ObjectNode)member).put("use", use);
            }
        }
        var recipes = (tools.jackson.databind.node.ObjectNode)root.required("recipes");
        var forms = Map.of("forest", "wild", "city", "mill", "dungeon", "vault", "cave", "cavern");
        forms.forEach((family, form) -> {
            var recipe = (tools.jackson.databind.node.ObjectNode)recipes.remove(family);
            recipe.put("family", family).put("form", form).put("primary", true);
            recipes.set("primary-" + family, recipe);
        });
        var sparse = ((tools.jackson.databind.node.ObjectNode)recipes.get("primary-forest")).deepCopy();
        sparse.put("primary", false);
        ((tools.jackson.databind.node.ObjectNode)sparse.required("collections")).remove("things");
        recipes.set("low-heath", sparse);
        var kits = ProcgenCatalog.load(f.revision("catalog.json", source, root.toString()));
        var request = new MapSettings(FOREST, 99, 83, 74, 80, 37);
        var primary = generate(kits, player, request);
        var heath = generate(kits, player, request.withBiome("low-heath"));
        check(primary.settings().biome().equals("primary-forest") && !primary.objects().isEmpty(), "named primary not routed");
        check(heath.settings().biome().equals("low-heath") && heath.objects().isEmpty() && decors(heath) > 0,
              "kit selection mixed in a different palette");
        reject(() -> MapGenerator.generate(kits, player, request.withBiome("primary-city")), "no FOREST recipe");
        sparse.put("primary", true);
        reject(() -> ProcgenCatalog.load(f.revision("catalog.json", source, root.toString())), "Duplicate primary");
    }
    private static void exerciseKits(ProcgenCatalog catalog, MovementProfile player) {
        for (var family : MapSettings.Preset.values()) {
            for (var kit : catalog.biomes(family)) {
                var seen = new BitSet();
                for (int[] v : new int[][]{{64,64,100,0}, {64,512,65,100}, {512,64,0,50}, {512,512,100,55}}) {
                    var settings = new MapSettings(family, -7103, v[0], v[1], v[2], v[3], kit);
                    long start = System.nanoTime();
                    var map = generate(catalog, player, settings);
                    long gen = System.nanoTime() - start;
                    new RouteOracle(map).verify();
                    for (var p : map.objects()) { seen.set(p.tile().code()); }
                    for (var layer : Layer.values()) {
                        for (int y = 0; y < v[1]; y++) {
                            for (int x = 0; x < v[0]; x++) {
                                var tile = map.tile(layer, x, y);
                                if (tile != null) { seen.set(tile.code()); }
                            }
                        }
                    }
                    if (v[0] == v[1] && v[0] == 512) {
                        System.out.printf("%s %dx%d: %.0f ms; %d objects, %d ground details, %d destinations%n",
                            kit, v[0], v[1], gen / 1e6, map.objects().size(), decors(map), map.landmarks().size());
                    }
                }
                var replay = new MapSettings(family, 3301, 96, 88, 68, 55, kit);
                check(signature(generate(catalog, player, replay)) == signature(generate(catalog, player, replay)), "replay: " + kit);
                var allowed = new BitSet();
                var missed = new ArrayList<String>();
                for (var tile : catalog.palette(replay)) {
                    allowed.set(tile.code());
                    if (!seen.get(tile.code())) { missed.add(tile.qualifiedId()); }
                }
                var foreign = (BitSet)seen.clone();
                foreign.andNot(allowed);
                check(foreign.isEmpty(), "Placed pieces from outside the selected art kit: " + kit);
                System.out.printf("%s placed %d/%d eligible IDs across four sizes; not drawn: %s%n",
                                  kit, seen.cardinality(), allowed.cardinality(), missed);
            }
        }
    }
    private static long countNamed(GeneratedMap m, String name) {
        long count = 0;
        for (int y = 0; y < m.settings().height(); y++) {
            for (int x = 0; x < m.settings().width(); x++) {
                if (m.tile(Layer.FLOOR, x, y).name().equals(name)) { count++; }
            }
        }
        return count;
    }
    private static void controls() throws Exception {
        for (int v : new int[] {63, 513}) {
            reject(() -> new MapSettings(CITY, 1, v, 96, 0, 0), "width");
            reject(() -> new MapSettings(CITY, 1, 96, v, 0, 0), "height");
        }
        for (int v : new int[] {-1, 101}) {
            reject(() -> new MapSettings(CAVE, 1, 64, 64, v, 0), "decoration");
            reject(() -> new MapSettings(CAVE, 1, 64, 64, 0, v), "layout");
        }
    }
    private static void masks() {
        int i = 12;
        String[] labels = {"nw", "n", "ne", "w", "e", "sw", "s", "se"};
        int[] delta = {-6, -5, -4, -1, 1, 4, 5, 6};
        for (int j = 0; j < labels.length; j++) {
            var set = new BitSet();
            set.set(0, 25);
            set.clear(i + delta[j]);
            String label = labels[j];
            String actual = MapGenerator.facing(set, 5, 5, i);
            check(actual.equals(label.length() == 1 ? label : "inner-" + label), "ground-facing edge: " + label);
            if (label.length() == 2) {
                set.clear(i + (label.startsWith("n") ? -5 : 5));
                set.clear(i + (label.endsWith("w") ? -1 : 1));
                check(MapGenerator.facing(set, 5, 5, i).equals(label), "outer corner");
            }
        }
    }
    private static void polygonSkinClearance(ProcgenCatalog catalog) {
        var feet = new MovementProfile(
            new CollisionData(CollisionData.Shape.RECT, new CharacterBounds(0, 0, 6, 2), 30f), .04, 1, 1);
        var settings = new MapSettings(FOREST, 0, 64, 64, 0, 0);
        var layers = new int[Layer.values().length][64 * 64];
        var floor = catalog.tiles().stream().filter(t -> t.role() == Role.GROUND).findFirst().orElseThrow();
        Arrays.fill(layers[Layer.FLOOR.ordinal()], floor.code());
        var post =
            catalog.tiles().stream().filter(t -> t.qualifiedId().equals("things:post")).findFirst().orElseThrow();
        var foot = post.fixtures().getFirst();
        var landmarks = List.of(new Landmark("a", new Cell(1, 2)), new Landmark("b", new Cell(2, 2)));
        var edge = new SweptRoutes.Certificate(new BitSet(), new BitSet());
        edge.east().set(1 + 2 * 64); // (24,40) to (40,40)
        var routes = new SweptRoutes(64, 64, catalog.cellSize(), feet);

        // Rotated half-height is 3 sin(30°) + cos(30°) ≈ 2.366 px. Two 0.01 m skins add 0.5 px.
        for (double offset : new double[] {2.86, 2.88}) {
            boolean shouldHit = offset == 2.86;
            var prop =
                new Placement(post, 32 - foot.width() / 2 - foot.x(), 40 + offset - foot.y() + post.height(), null);
            check(routes.cuts(prop.fixture(0), edge) == shouldHit, "raster skin clearance at " + offset);
            var map =
                new GeneratedMap(catalog, feet, settings, layers, landmarks, List.of(prop), edge.east(), edge.south());
            try {
                new RouteOracle(map).verify();
            } catch (AssertionError e) {
                if (!shouldHit || !"swept east edge hits fixture".equals(e.getMessage())) { throw e; }
                continue;
            }
            check(!shouldHit, "oracle missed skin contact at " + offset);
        }
    }
    private static void nativeFootprints(CatalogFixtures f, ProcgenCatalog catalog, MovementProfile player) throws Exception {
        var post = catalog.tiles().stream().filter(t -> t.qualifiedId().equals("things:post")).findFirst().orElseThrow();
        var placement = new Placement(post, 10.5, 32.25, null);
        check(placement.fixture(0).equals(new Ellipse(14.5, 24.25, 7, 5)), "round base lost at native object anchor");

        // A native circle on terrain becomes an oval under anisotropic game scaling about the bottom-left.
        var circles = ProcgenCatalog.load(f.revision("stone.tsx", "width=\"13\" height=\"11\"/>",
                                                    "width=\"8\" height=\"8\"><ellipse/></object>"));
        var tile = circles.tiles().stream().filter(t -> t.role() == Role.SOLID_TERRAIN).findFirst().orElseThrow();
        var scales = new MovementProfile(player.collision(), player.unitScale(), 1.5, .75);
        check(GeneratedMap.terrainFixture(tile, 3, 4, 0, circles.cellSize(), scales).equals(new Ellipse(51, 70.25, 12, 6)),
              "scaled terrain circle lost its shape or anchor");
        new RouteOracle(generate(circles, scales, new MapSettings(CAVE, 257, 73, 81, 60, 55))).verify();

        var angular = ProcgenCatalog.load(f.revision("stone.tsx", "<tile id=\"0\">",
            "<tile id=\"0\"><properties><property name=\"footprintKind\" value=\"rectangle\"/></properties>"));
        check(angular.tiles().stream().anyMatch(t -> t.role() == Role.SOLID_TERRAIN && t.fixtures().getFirst() instanceof Rect),
              "classified angular terrain not loaded");
        reject(() -> ProcgenCatalog.load(f.revision("stone.tsx", "x=\"2\"", "type=\"foundation\" x=\"2\"")),
               "Unsupported object attribute type");
        reject(() -> ProcgenCatalog.load(f.revision("litter.tsx", "<properties>",
                    "<properties><property name=\"footprintKind\" value=\"ellipse\"/>")), "Unsupported properties");
        reject(() -> ProcgenCatalog.load(f.revision("litter.tsx", "</tile>", "<objectgroup/></tile>")),
               "Incompatible collision group");
        placeableContacts(f);
    }
    private static void placeableContacts(CatalogFixtures f) throws Exception {
        String ellipse = "value=\"ellipse\"", rectangle = "value=\"rectangle\"", mixed = "value=\"mixed\"";
        String pillar = "type=\"pillar\"", end = "</objectgroup>";
        for (String contact : List.of("tree", "pillar", "round")) {
            // Removing the native ellipse remains invalid even after correcting the group declaration to rectangle.
            reject(() -> ProcgenCatalog.load(f.revision("things.tsx", pillar, "type=\"" + contact + "\"",
                                                         "<ellipse/>", "", ellipse, rectangle)), contact + " requires ellipse");
        }
        reject(() -> ProcgenCatalog.load(f.revision("things.tsx", pillar, "type=\"foundation\"")), "foundation requires rectangle");
        for (var mutation : List.of(new String[]{"<property name=\"footprintKind\" value=\"ellipse\"/>", ""},
                                    new String[]{ellipse, rectangle}, new String[]{ellipse, mixed},
                                    new String[]{ellipse, "value=\"unknown\""}, new String[]{ellipse, "type=\"bool\" value=\"true\""})) {
            reject(() -> ProcgenCatalog.load(f.revision("things.tsx", mutation)), "footprintKind");
        }
        String box = "<object id=\"2\" type=\"foundation\" x=\"0\" y=\"0\" width=\"2\" height=\"1\"/>";
        String circle = "<object id=\"2\" type=\"tree\" x=\"1\" y=\"1\" width=\"2\" height=\"2\"><ellipse/></object>";
        for (String type : List.of("", "type=\"unknown\"")) {
            reject(() -> ProcgenCatalog.load(f.revision("things.tsx", end, circle.replace("type=\"tree\"", type) + end)), "contact type");
        }
        for (String wrong : List.of(ellipse, rectangle)) {
            reject(() -> ProcgenCatalog.load(f.revision("things.tsx", ellipse, wrong, end, box + end)), "conflicts with mixed");
        }
        var assembly = ProcgenCatalog.load(f.revision("things.tsx", ellipse, mixed, end, box + end));
        var compound = ProcgenCatalog.load(f.revision("things.tsx", end, circle + end));
        var oval = new Ellipse(4, 7, 7, 5);
        check(assembly.tiles().stream().anyMatch(t -> t.fixtures().equals(List.of(oval, new Rect(0, 0, 2, 1)))),
              "mixed contact assembly lost a native fixture");
        check(compound.tiles().stream().anyMatch(t -> t.fixtures().equals(List.of(oval, new Ellipse(1, 1, 2, 2)))),
              "compound oval group lost a native fixture");
    }
    private static void ellipseSweeps() throws Exception {
        var player = new MovementProfile(
            new CollisionData(CollisionData.Shape.RECT, new CharacterBounds(0, 0, 8, 8), 0f), 1, 1, 1);
        for (boolean horizontal : new boolean[]{true, false}) {
            // Both sweeps end at (40,40); even padded feet reach only (44.02,44.02) into the corner.
            // This is inside the rectangle, outside both ovals. Moving the circle 2px closer DOES hit.
            checkSweep(new Rect(43, 43, 16, 16), player, horizontal, true);
            checkSweep(new Ellipse(43, 43, 16, 16), player, horizontal, false);
            checkSweep(new Ellipse(43, 43, 24, 12), player, horizontal, false);
            checkSweep(new Ellipse(41, 41, 16, 16), player, horizontal, true);
            // Only the middle of the moving fixture hits these small obstacles; both endpoint poses miss.
            int cx = horizontal ? 32 : 40, cy = horizontal ? 40 : 32;
            checkSweep(new Ellipse(cx - 1, cy - 1, 2, 2), player, horizontal, true);
            checkSweep(new Ellipse(cx - 1, cy - 2, 2, 4), player, horizontal, true);
            // The center line misses too: only the player's outer edge grazes this ellipse.
            checkSweep(horizontal ? new Ellipse(31, 43, 2, 4) : new Ellipse(43, 31, 4, 2), player, horizontal, true);
        }
    }
    private static void checkSweep(Fixture fixture, MovementProfile player, boolean horizontal, boolean hit) throws Exception {
        var from = horizontal ? new Cell(1, 2) : new Cell(2, 1);
        var to = new Cell(2, 2);
        var targets = List.of(new Landmark("a", from), new Landmark("b", to));
        var walk = new BitSet();
        walk.set(from.y() * 5 + from.x());
        walk.set(to.y() * 5 + to.x());
        var grid = new SweptRoutes(5, 5, 16, player);
        var route = grid.connect(walk, targets);
        check(grid.cuts(fixture, route) == hit, "wrong placement clearance for " + fixture + " from " + from);
        grid.add(fixture);
        if (hit) { reject(() -> grid.connect(walk, targets), "No swept player-clear route"); }
        else { check(grid.connect(walk, targets).equals(route), "AABB corner blocked a clear route"); }
    }
    private static void sweepFailures() throws Exception {
        var feet = new MovementProfile(
            new CollisionData(CollisionData.Shape.RECT, new CharacterBounds(7, 9, 15, 15), 0f), 1, 1, 1);
        var clear = new SweptRoutes(5, 5, 16, feet);
        var row = new BitSet();
        row.set(11, 14);
        var landmarks = List.of(new Landmark("a", new Cell(1, 2)), new Landmark("b", new Cell(3, 2)));
        check(clear.connect(row, landmarks).east().cardinality() == 2, "control corridor");
        // Segment centers at (24,40) and (40,40) are both clear: a subpixel lip between them hits only the swept box.
        var lip = new Rect(31.9, 42.5, .2, 4);
        clear.add(lip);
        reject(() -> clear.connect(row, landmarks), "swept");
        var gap = new SweptRoutes(5, 5, 16, feet);
        gap.add(new Rect(32, 0, 1, 38));
        gap.add(new Rect(32, 42, 1, 38)); // point fits; actual feet don't
        reject(() -> gap.connect(row, landmarks), "swept");
        var corner = new SweptRoutes(5, 5, 16, feet);
        corner.add(new Rect(32, 16, 16, 16));
        corner.add(new Rect(16, 32, 16, 16));
        var square = new BitSet();
        square.set(6, 8);
        square.set(11, 13);
        reject(()
                   -> corner.connect(square,
                                     List.of(new Landmark("a", new Cell(1, 1)), new Landmark("b", new Cell(2, 2)))),
               "swept");
        var wide = new MovementProfile(
            new CollisionData(CollisionData.Shape.RECT, new CharacterBounds(0, 0, 17, 6), 0f), 1, 1, 1);
        var bound = new SweptRoutes(5, 5, 16, wide);
        row.set(10);
        reject(() -> bound.connect(row, List.of(landmarks.getFirst(), new Landmark("edge", new Cell(0, 2)))), "swept");
    }
    private static GeneratedMap generate(ProcgenCatalog c, MovementProfile p, MapSettings s) {
        try {
            return MapGenerator.generate(c, p, s);
        } catch (Exception e) { throw new AssertionError(s + ": " + e, e); }
    }
    private static void matrix(ProcgenCatalog catalog, MovementProfile player, boolean actual) {
        Set<String> exteriors = new HashSet<>();
        for (var preset : MapSettings.Preset.values()) {
            for (int[] size : new int[][] {
                     {64, 64, 0, 0}, {64, 512, 100, 0}, {512, 64, 0, 100}, {512, 512, 100, 100}, {83, 117, 53, 61}}) {
                long seed = size[0] * 7L - size[1];
                long then = System.nanoTime();
                var map = generate(catalog, player, new MapSettings(preset, seed, size[0], size[1], size[2], size[3]));
                if (actual && size[0] == 512 && size[1] == 512) {
                    System.out.printf("%s 512x512 generation %.1f ms%n", preset, (System.nanoTime() - then) / 1e6);
                }
                new RouteOracle(map).verify();
                map.objects()
                    .stream()
                    .filter(t -> t.door() != null)
                    .forEach(t -> exteriors.add(t.tile().qualifiedId()));
            }
            var replay = new MapSettings(preset, -62, 76, 91, 75, 23);
            check(signature(generate(catalog, player, replay)) == signature(generate(catalog, player, replay)),
                  "seeded replay: " + preset);
            for (int knob : new int[] {0, 100}) {
                for (int density : new int[] {0, 100}) {
                    new RouteOracle(generate(catalog, player, new MapSettings(preset, 0, 64, 64, density, knob)))
                        .verify();
                }
            }
            var seeds = new HashSet<List<Landmark>>();
            for (long seed : new long[] {0, -707, Long.MIN_VALUE, Long.MAX_VALUE}) {
                var map = generate(catalog, player, new MapSettings(preset, seed, 96, 83, 67, 33));
                new RouteOracle(map).verify();
                seeds.add(map.landmarks());
            }
            check(seeds.size() >= 3, "seed does not vary topology: " + preset);
            var low = generate(catalog, player, new MapSettings(preset, 19, 128, 125, 0, 0));
            var high = generate(catalog, player, new MapSettings(preset, 19, 128, 125, 0, 100));
            var dressed = generate(catalog, player, new MapSettings(preset, 19, 128, 125, 100, 100));
            check(dressed.landmarks().equals(high.landmarks()) && dressed.objects().size() > high.objects().size()
                      && decors(dressed) > decors(high),
                  "decoration knob: " + preset);
            check(switch (preset) {
                case CITY -> low.landmarks().size() > high.landmarks().size();
                case FOREST, DUNGEON -> low.landmarks().size() < high.landmarks().size();
                case CAVE -> wallArea(low) > wallArea(high);
            }, "layout knob: " + preset);
        }
        check(exteriors.size() >= 3, "city kit not expressed in generated blocks");
        var cave = generate(catalog, player, new MapSettings(CAVE, 4, 156, 137, 20, 45));
        var dungeon = generate(catalog, player, new MapSettings(DUNGEON, 4, 156, 137, 20, 45));
        check(stairSteps(cave) > stairSteps(dungeon) * 2, "cave and dungeon contours not distinct");
    }
    private static int stairSteps(GeneratedMap map) {
        int count = 0;
        for (int y = 2; y < map.settings().height() - 2; y++) {
            for (int x = 2; x < map.settings().width() - 2; x++) {
                if (wall(map, x, y) && wall(map, x + 1, y + 1) && wall(map, x - 1, y - 1) && !wall(map, x + 1, y)
                    && !wall(map, x, y - 1)) {
                    count++;
                }
            }
        }
        return count;
    }
    private static boolean wall(GeneratedMap map, int x, int y) { return map.tile(Layer.WALL_CORE, x, y) != null; }
    private static int decors(GeneratedMap map) { return count(map, Layer.DECOR); }
    private static int wallArea(GeneratedMap map) { return count(map, Layer.WALL_CORE); }
    private static int count(GeneratedMap map, Layer layer) {
        int n = 0;
        for (int y = 0; y < map.settings().height(); y++) {
            for (int x = 0; x < map.settings().width(); x++) {
                if (map.tile(layer, x, y) != null) { n++; }
            }
        }
        return n;
    }
    private static long signature(GeneratedMap map) {
        long hash = map.landmarks().hashCode() * 31L + map.objects().hashCode();
        for (int y = 0; y < map.settings().height(); y++) {
            for (int x = 0; x < map.settings().width(); x++) {
                for (var layer : Layer.values()) {
                    var tile = map.tile(layer, x, y);
                    hash = hash * 31 + (tile == null ? 0 : tile.qualifiedId().hashCode());
                }
                hash = hash * 31 + (map.routeEast(x, y) ? 1 : 0) + (map.routeSouth(x, y) ? 2 : 0);
            }
        }
        return hash;
    }
}

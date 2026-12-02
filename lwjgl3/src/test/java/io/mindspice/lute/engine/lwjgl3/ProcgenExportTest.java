package io.mindspice.lute.engine.lwjgl3;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.maps.MapObjects;
import com.badlogic.gdx.maps.objects.EllipseMapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.XmlReader;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.mindspice.lute.engine.GameCore;
import io.mindspice.lute.engine.components.Graphic;
import io.mindspice.lute.engine.components.Physic;
import io.mindspice.lute.engine.components.Transform;
import io.mindspice.lute.engine.data.json.CollisionData;
import io.mindspice.lute.engine.data.json.DataLoader;
import io.mindspice.lute.engine.procgen.*;
import io.mindspice.lute.engine.singletons.GameConsts;
import io.mindspice.lute.engine.systems.*;
import io.mindspice.lute.engine.tiled.ManifestLoader;
import io.mindspice.lute.procgenlab.MapExporter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import static io.mindspice.lute.engine.procgen.MapSettings.Preset.*;

/** Explicit provisioned test. Compare independent seed replay to the actual standard pack/loader/runtime. */
public final class ProcgenExportTest {
    private static final Path SCRATCH = Path.of("").toAbsolutePath().getParent();
    private static final Path RAW = SCRATCH.resolve("raw_assets");
    private static final List<MapSettings> SAMPLES = List.of(
        new MapSettings(FOREST, 5301, 512, 512, 12, 52), new MapSettings(CITY, 8103, 112, 96, 43, 62),
        new MapSettings(CAVE, -257, 96, 80, 67, 56), new MapSettings(DUNGEON, 9029, 64, 64, 58, 61));

    public static void main(String[] args) throws Exception {
        if (!args[1].matches("[0-9a-f]{64}")) { throw new IllegalArgumentException("Expected provisioned revision hash"); }
        var catalog = ProcgenCatalog.load(RAW.resolve("tilesets/lute-procgen").resolve(args[1]).resolve("catalog.json"));
        var movement = MovementProfile.load(RAW.resolve("data/player.json"), RAW.resolve("game.settings.json"));
        var samples = new ArrayList<>(SAMPLES);
        for (var family : MapSettings.Preset.values()) {
            var kits = catalog.biomes(family);
            for (int i = 1; i < kits.size(); i++) {
                samples.add(new MapSettings(family, 3301, 88, 80, 75, 53, kits.get(i)));
            }
        }
        boolean shapeProof = Boolean.getBoolean("procgenShapeProof");
        if (shapeProof) { samples.removeIf(s -> s.preset() != CITY && s.preset() != CAVE); }
        if (args[0].equals("export")) {
            for (var settings : samples) {
                var map = MapGenerator.generate(catalog, movement, settings);
                int edges = RouteOracle.verifyEdges(map);
                System.out.printf("ROUTE %s edges=%d destinations=%d %s%n", map.settings().biome(), edges,
                    map.landmarks().size(), map.settings());
                System.out.println(MapExporter.export(map, RAW, name(map)));
            }
            return;
        }
        String cottageName = args.length == 3 ? args[2] : null;
        if (cottageName != null) { check(cottageName.matches("cottage_(old|new)"), "unknown cottage verification export"); }
        var config = new Lwjgl3ApplicationConfiguration();
        config.setInitialVisible(false);
        config.disableAudio(true);
        config.setPreferencesConfig(Files.createTempDirectory(SCRATCH, "prefs-").toString(), com.badlogic.gdx.Files.FileType.Absolute);
        new Lwjgl3Application(new ApplicationAdapter() {
            @Override public void create() {
                var game = GameCore.INSTANCE;
                game.create(); // Normal menu startup, no direct-map switch or modified settings.
                try {
                    var player = DataLoader.loadGameData().playerData();
                    var seen = EnumSet.noneOf(ShapeCase.class);
                    var licensed = !shapeProof && cottageName == null ? new LicensedCoverage(player.collision()) : null;
                    for (var settings : samples) {
                        if (cottageName == null || settings.preset() == CITY && settings.biome() == null) {
                            prepare(game, MapGenerator.generate(catalog, movement, settings), cottageName, seen, licensed);
                        }
                    }
                    if (licensed != null) { licensed.verify(); }
                    System.out.println("Verified native Box2D geometry: " + seen);
                    if (shapeProof) { check(seen.equals(EnumSet.allOf(ShapeCase.class)), "incomplete synthetic shape proof: " + seen); }
                } finally { game.dispose(); Gdx.app.exit(); }
            }
        }, config);
    }

    private static String name(GeneratedMap map) {
        var s = map.settings();
        return "lab_check_" + (s.biome().equals(map.catalog().biomes(s.preset()).getFirst())
                ? s.preset().name().toLowerCase(Locale.ROOT) : s.biome());
    }

    private static void prepare(GameCore game, GeneratedMap expected, String cottageName, Set<ShapeCase> seen, LicensedCoverage licensed) {
        var engine = game.getEngine();
        var service = game.getAssetService();
        var world = new World(Vector2.Zero, true);
        var camera = new OrthographicCamera();
        var viewport = new FitViewport(12, 9, camera);
        viewport.update(320, 240, true);
        var render = new RenderSystem(game.getBatch(), viewport, camera, service, GameConsts.DEBUG_LAYERS);
        var tiled = new TiledSystem(service, world, game.getInputManager(), true);
        engine.addSystem(new EventSystem());
        engine.addSystem(new EntityFactory(world, service));
        engine.addSystem(new MapSensorSystem(world));
        engine.addSystem(new PhysicSystem(world, GameConsts.PHYSIC_INTERVAL));
        engine.addSystem(render);
        engine.addSystem(tiled);
        String name = cottageName == null ? name(expected) : cottageName;
        try {
            check(GameConsts.UNIT_SCALE == expected.movement().unitScale(), "model/runtime unit scale mismatch");
            tiled.showMap(ManifestLoader.parseMapManifest(name));
            var triggers = tiled.getMapTriggers();
            check(triggers.points().isEmpty() && triggers.areas().isEmpty() && triggers.sensors().isEmpty(), "unexpected trigger");
            var map = tiled.getCurrentMap();
            var atlas = service.get(TextureAtlas.class, name);
            var first = new HashMap<String, Integer>();
            var source = RAW.resolve("maps").resolve(name).resolve(name + ".tmx");
            for (var ref : new XmlReader().parse(new FileHandle(source.toFile())).getChildrenByName("tileset")) {
                String file = Path.of(ref.getAttribute("source")).getFileName().toString();
                first.put(file.substring(0, file.length() - 4), ref.getIntAttribute("firstgid"));
            }
            var used = new HashSet<ProcgenCatalog.Tile>();
            var layerNames = List.of("Floor", "Wall Core", "Wall Edge", "Decor", "Objects");
            check(map.getLayers().getCount() == layerNames.size(), "layer count");
            for (int i = 0; i < layerNames.size(); i++) {
                var layer = map.getLayers().get(i);
                check(layerNames.get(i).equals(layer.getName()) && layer.isVisible(), "render order/visibility");
            }
            int solids = checkLayers(expected, map, first, atlas, used);
            var bodySet = Collections.newSetFromMap(new IdentityHashMap<Body, Boolean>());
            checkObjects(game, expected, map, first, atlas, used, bodySet, seen, licensed);
            check(atlas.getRegions().size == used.size(), "unused definitions packed");
            checkTerrain(expected, world, bodySet, solids, seen);
            if (licensed != null) { ProcgenPlayerWalk.verify(world, expected, licensed.feet); }
            if (cottageName != null) { checkCottagePixels(game, expected, cottageName); }
            render.update(0);
            System.out.printf(Locale.ROOT, "%s %dx%d: %d regions, %d terrain bodies, %d static objects, %d Box2D fixtures%n",
                name, expected.settings().width(), expected.settings().height(), used.size(), solids, bodySet.size(), world.getFixtureCount());
            tiled.hideMap();
            check(world.getBodyCount() == 0 && engine.getEntities().size() == 0, "scenery survived unload");
        } finally {
            engine.removeSystem(tiled);
            engine.removeAllSystems();
            render.dispose();
            world.dispose();
        }
    }

    private static int checkLayers(GeneratedMap expected, TiledMap map, Map<String, Integer> first, TextureAtlas atlas,
                                   Set<ProcgenCatalog.Tile> used) {
        int solids = 0;
        int w = expected.settings().width(), h = expected.settings().height();
        var regions = new HashMap<Integer, TextureAtlas.AtlasRegion>();
        for (var key : GeneratedMap.Layer.values()) {
            var layer = (TiledMapTileLayer) map.getLayers().get(key.ordinal());
            check(layer.getWidth() == w && layer.getHeight() == h, "packed dimensions");
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    var t = expected.tile(key, x, y);
                    var cell = layer.getCell(x, h - 1 - y);
                    if (t == null) { check(cell == null, "extra cell"); continue; }
                    if (!t.fixtures().isEmpty()) { solids++; }
                    int start = first.get(t.set());
                    int gid = start + t.localId();
                    check(cell != null, "missing packed cell");
                    if (used.add(t)) {
                        checkPackedFixtures(t, cell.getTile().getObjects());
                        String file = Path.of(t.image()).getFileName().toString();
                        regions.put(gid, key == GeneratedMap.Layer.DECOR ? atlas.findRegion(file.substring(0, file.length() - 4))
                            : atlas.findRegion("__lute_tile/" + start, t.localId()));
                    }
                    check(cell.getTile().getId() == gid && regions.get(gid) == cell.getTile().getTextureRegion()
                        && !cell.getFlipHorizontally() && !cell.getFlipVertically() && cell.getRotation() == 0, "packed cell/region");
                }
            }
        }
        return solids;
    }

    private static void checkObjects(GameCore game, GeneratedMap expected, TiledMap map, Map<String, Integer> first,
                                     TextureAtlas atlas, Set<ProcgenCatalog.Tile> used, Set<Body> bodies, Set<ShapeCase> seen, LicensedCoverage licensed) {
        var entities = game.getEngine().getEntities();
        var objects = map.getLayers().get("Objects").getObjects();
        check(entities.size() == expected.objects().size() && objects.getCount() == entities.size(), "unexpected actor or missing scenery");
        int mapH = expected.settings().height() * expected.catalog().cellSize();
        float unit = GameConsts.UNIT_SCALE;
        for (int i = 0; i < entities.size(); i++) {
            var p = expected.objects().get(i);
            var t = p.tile();
            var region = atlas.findRegion(t.atlasKey());
            var obj = (TiledMapTileMapObject) objects.get(i);
            if (used.add(t)) { checkPackedFixtures(t, obj.getTile().getObjects()); }
            var entity = entities.get(i);
            var body = Physic.MAPPER.get(entity).getBody();
            var tx = Transform.MAPPER.get(entity);
            check(obj.getTile().getId() == first.get(t.set()) + t.localId() && region != null && !region.rotate
                && region == obj.getTile().getTextureRegion() && region == Graphic.MAPPER.get(entity).getRegion(), "object GID/region");
            check(tx.getScaling().epsilonEquals(1, 1, .00001f) && tx.getSize().epsilonEquals(t.width() * unit, t.height() * unit, .00001f)
                && tx.getPosition().epsilonEquals((float)p.x() * unit, (float)(mapH - p.bottom()) * unit, .0001f)
                && tx.getPosition().epsilonEquals(body.getPosition(), .0001f), "native bottom-left transform");
            check(body.getFixtureList().size == t.fixtures().size(), "object fixture count");
            for (int j = 0; j < t.fixtures().size(); j++) {
                var shape = checkFixture(body.getFixtureList().get(j), t.fixtures().get(j), p.fixture(j), mapH, true);
                seen.add(shape);
                if (licensed != null) { licensed.contact(expected.settings().preset(), t, obj, j, shape); }
            }
            check(bodies.add(body), "reused object body");
        }
    }

    /** Same corner oracle as ordinary runtime parity, but expected bounds come from GL on/off pixel differences. */
    private static void checkCottagePixels(GameCore game, GeneratedMap map, String name) {
        var rows = new FileHandle(SCRATCH.resolve(name).resolve("preview.xywh").toFile()).readString().lines().toList();
        check(rows.size() >= 2, "expected repeated preview foundations");
        int n = 0;
        for (int i = 0; i < map.objects().size(); i++) {
            var p = map.objects().get(i);
            if (!"village-cottage".equals(p.tile().atlasKey())) { continue; }
            var row = Arrays.stream(rows.get(n++).split(" ")).mapToInt(Integer::parseInt).toArray();
            check(row.length == 6 && p.x() == row[0] && p.bottom() == row[1], "wrong preview placement");
            var rect = new ProcgenCatalog.Rect(row[2], row[3], row[4], row[5]);
            var body = Physic.MAPPER.get(game.getEngine().getEntities().get(i)).getBody();
            check(body.getFixtureList().size == 1, "expected one shared cottage foundation");
            checkFixture(body.getFixtureList().first(), rect, rect, map.settings().height() * map.catalog().cellSize(), true);
            System.out.printf("%s anchor=(%d,%d): Box2D matches GL XYWH=(%d,%d,%d,%d)%n", name, row[0], row[1], row[2], row[3], row[4], row[5]);
        }
        check(n == rows.size(), "unmatched preview foundations");
    }

    private static void checkTerrain(GeneratedMap map, World world, Set<Body> objects, int solids, Set<ShapeCase> shapes) {
        int cell = map.catalog().cellSize(), h = map.settings().height(), w = map.settings().width();
        var seen = new BitSet(w * h);
        var bodies = new Array<Body>();
        world.getBodies(bodies);
        int boundary = 0;
        for (var b : bodies) {
            check(b.getType() == BodyDef.BodyType.StaticBody, "non-static body");
            if (objects.contains(b)) { continue; }
            if ("environment".equals(b.getUserData()) && b.getPosition().isZero() && b.getFixtureList().size == 4) { boundary++; continue; }
            float tile = cell * GameConsts.UNIT_SCALE;
            int x = Math.round(b.getPosition().x / tile), y = h - 1 - Math.round(b.getPosition().y / tile);
            var t = map.tile(GeneratedMap.Layer.WALL_CORE, x, y);
            check(t != null && b.getFixtureList().size == t.fixtures().size() && !seen.get(y * w + x), "extra terrain/decor body");
            seen.set(y * w + x);
            boolean uniform = map.movement().terrainScaleX() == map.movement().terrainScaleY();
            for (int j = 0; j < t.fixtures().size(); j++) {
                shapes.add(checkFixture(b.getFixtureList().get(j), t.fixtures().get(j), map.terrainFixture(x, y, j), h * cell, uniform));
            }
        }
        check(seen.cardinality() == solids && boundary == 1, "missing terrain or map boundary");
    }

    private static void checkPackedFixtures(ProcgenCatalog.Tile tile, MapObjects objects) {
        check(objects.getCount() == tile.fixtures().size(), "packed fixture count: " + tile.qualifiedId());
        for (int i = 0; i < objects.getCount(); i++) {
            var f = tile.fixtures().get(i);
            var obj = objects.get(i);
            float x, y, w, h;
            if (f instanceof ProcgenCatalog.Ellipse && obj instanceof EllipseMapObject e) {
                var ellipse = e.getEllipse();
                x = ellipse.x; y = ellipse.y; w = ellipse.width; h = ellipse.height;
            } else if (f instanceof ProcgenCatalog.Rect && obj instanceof RectangleMapObject r) {
                var rect = r.getRectangle();
                x = rect.x; y = rect.y; w = rect.width; h = rect.height;
            } else { throw new AssertionError(tile.qualifiedId() + ": " + obj.getClass() + " for native " + f); }
            check(x == f.x() && Math.abs(y - (tile.height() - f.bottom())) < PIXEL_EPSILON
                && w == f.width() && h == f.height(), "packed tile-local bounds: " + f);
        }
    }

    // Count only placed objects whose packed tile and live native fixture both passed the geometry checks.
    private static final class LicensedCoverage {
        final CollisionData feet;
        LicensedCoverage(CollisionData feet) { this.feet = feet; }
        final Map<ShapeCase,Integer> counts = new EnumMap<>(ShapeCase.class);
        final Set<String> trees = new TreeSet<>(), cavePillars = new TreeSet<>(), mixed = new TreeSet<>();
        void contact(MapSettings.Preset family, ProcgenCatalog.Tile t, TiledMapTileMapObject placement, int index, ShapeCase shape) {
            counts.merge(shape, 1, Integer::sum);
            var tile = placement.getTile();
            String type = tile.getObjects().get(index).getProperties().get("type", String.class);
            check(type != null && (shape == ShapeCase.RECTANGLE ? type.equals("foundation")
                : Set.of("tree", "pillar", "round").contains(type)), "packed contact type: " + t.qualifiedId() + " / " + type);
            if (tile.getObjects().getCount() == 1) { return; }
            if (type.equals("tree") && family == FOREST) { trees.add(t.qualifiedId()); }
            if (type.equals("pillar") && family == CAVE) { cavePillars.add(t.qualifiedId()); }
            if ("mixed".equals(tile.getProperties().get("footprintKind"))) { mixed.add(t.qualifiedId()); }
        }
        void verify() {
            System.out.printf("Licensed object fixtures %s; compound tree IDs %s; compound cave pillar IDs %s; mixed IDs %s%n",
                counts, trees, cavePillars, mixed);
            check(trees.size() > 1 && cavePillars.size() > 1 && !mixed.isEmpty(), "missing real compound coverage");
            check(counts.keySet().containsAll(Set.of(ShapeCase.CIRCLE, ShapeCase.OVAL, ShapeCase.RECTANGLE)),
                "missing native geometry in real object placements");
        }
    }

    private enum ShapeCase { RECTANGLE, CIRCLE, OVAL, STRETCHED_CIRCLE, OVAL_SCALED_TO_SQUARE }
    private static final float PIXEL_EPSILON = .003f;
    private static final double D = Math.sqrt(.5);
    private static final double[][] RECT = {{-1,-1}, {1,-1}, {1,1}, {-1,1}};
    private static final double[][] OCTAGON = {{1,0}, {D,D}, {0,1}, {-D,D}, {-1,0}, {-D,-D}, {0,-1}, {D,-D}};

    /** Inspect the live fixture; Box2D can reorder polygon vertices when computing the hull. */
    private static ShapeCase checkFixture(Fixture fixture, ProcgenCatalog.Fixture source, ProcgenCatalog.Fixture placed,
                                          int mapH, boolean uniformScale) {
        check(!fixture.isSensor(), "sensor in scenery");
        check(source.getClass() == placed.getClass(), "placement changed fixture kind: " + placed);
        boolean rect = source instanceof ProcgenCatalog.Rect;
        boolean nativeCircle = !rect && source.width() == source.height();
        float unit = GameConsts.UNIT_SCALE;
        double rx = placed.width() / 2, ry = placed.height() / 2;
        double cx = placed.x() + rx, cy = mapH - placed.y() - ry;
        check(fixture.testPoint((float)(cx * unit), (float)(cy * unit)), "Box2D excludes center: " + placed);
        check(fixture.testPoint((float)((cx + .8 * rx) * unit), (float)((cy + .8 * ry) * unit)) == rect,
            "Box2D near-corner containment: " + placed);
        if (nativeCircle && uniformScale) {
            check(fixture.getShape() instanceof CircleShape, "expected Box2D circle: " + placed);
            var circle = (CircleShape) fixture.getShape();
            var center = fixture.getBody().getWorldPoint(circle.getPosition());
            float radius = circle.getRadius() / unit;
            check(Math.abs(center.x / unit - cx) < PIXEL_EPSILON && Math.abs(center.y / unit - cy) < PIXEL_EPSILON
                && Math.abs(radius - rx) < PIXEL_EPSILON && Math.abs(radius - ry) < PIXEL_EPSILON,
                "Box2D circle center/radius: " + placed);
            return ShapeCase.CIRCLE;
        }
        check(fixture.getShape() instanceof PolygonShape, "expected Box2D polygon: " + placed);
        var polygon = (PolygonShape) fixture.getShape();
        var points = rect ? RECT : OCTAGON;
        check(polygon.getVertexCount() == points.length, "Box2D vertex count: " + placed);
        int matched = 0;
        var local = new Vector2();
        for (int i = 0; i < points.length; i++) {
            polygon.getVertex(i, local);
            var world = fixture.getBody().getWorldPoint(local);
            for (int j = 0; j < points.length; j++) {
                if ((matched & (1 << j)) == 0 && Math.abs(world.x / unit - (cx + points[j][0] * rx)) < PIXEL_EPSILON
                    && Math.abs(world.y / unit - (cy + points[j][1] * ry)) < PIXEL_EPSILON) {
                    matched |= 1 << j;
                    break;
                }
            }
        }
        check(matched == (1 << points.length) - 1, "Box2D world vertices differ from generated fixture: " + placed);
        if (rect) { return ShapeCase.RECTANGLE; }
        if (nativeCircle) { return ShapeCase.STRETCHED_CIRCLE; }
        return rx == ry ? ShapeCase.OVAL_SCALED_TO_SQUARE : ShapeCase.OVAL;
    }
    private static void check(boolean ok, String message) { if (!ok) { throw new AssertionError(message); } }
}

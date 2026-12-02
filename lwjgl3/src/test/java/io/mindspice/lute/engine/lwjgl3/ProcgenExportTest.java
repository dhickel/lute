package io.mindspice.lute.engine.lwjgl3;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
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
        if (args[0].equals("export")) {
            for (var settings : SAMPLES) {
                var map = MapGenerator.generate(catalog, movement, settings);
                System.out.println(MapExporter.export(map, RAW, name(settings)));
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
                    DataLoader.loadGameData();
                    for (var settings : SAMPLES) {
                        if (cottageName == null || settings.preset() == CITY) {
                            prepare(game, MapGenerator.generate(catalog, movement, settings), cottageName);
                        }
                    }
                } finally { game.dispose(); Gdx.app.exit(); }
            }
        }, config);
    }

    private static String name(MapSettings s) { return "lab_check_" + s.preset().name().toLowerCase(Locale.ROOT); }

    private static void prepare(GameCore game, GeneratedMap expected, String cottageName) {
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
        String name = cottageName == null ? name(expected.settings()) : cottageName;
        try {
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
            var layerNames = List.of("Floor", "Wall Core", "Wall Edge", "Objects", "Decor");
            check(map.getLayers().getCount() == layerNames.size(), "layer count");
            for (int i = 0; i < layerNames.size(); i++) {
                var layer = map.getLayers().get(i);
                check(layerNames.get(i).equals(layer.getName()) && layer.isVisible(), "render order/visibility");
            }
            int solids = checkLayers(expected, map, first, atlas, used);
            var bodySet = Collections.newSetFromMap(new IdentityHashMap<Body, Boolean>());
            checkObjects(game, expected, map, first, atlas, used, bodySet);
            check(atlas.getRegions().size == used.size(), "unused definitions packed");
            checkTerrain(expected, world, bodySet, solids);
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
            var layer = (TiledMapTileLayer) map.getLayers().get(key == GeneratedMap.Layer.DECOR ? 4 : key.ordinal());
            check(layer.getWidth() == w && layer.getHeight() == h, "packed dimensions");
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    var t = expected.tile(key, x, y);
                    var cell = layer.getCell(x, h - 1 - y);
                    if (t == null) { check(cell == null, "extra cell"); continue; }
                    if (!t.fixtures().isEmpty()) { solids++; }
                    int start = first.get(t.set());
                    int gid = start + t.localId();
                    if (used.add(t)) {
                        String file = Path.of(t.image()).getFileName().toString();
                        regions.put(gid, key == GeneratedMap.Layer.DECOR ? atlas.findRegion(file.substring(0, file.length() - 4))
                            : atlas.findRegion("__lute_tile/" + start, t.localId()));
                    }
                    check(cell != null && cell.getTile().getId() == gid && regions.get(gid) == cell.getTile().getTextureRegion()
                        && !cell.getFlipHorizontally() && !cell.getFlipVertically() && cell.getRotation() == 0, "packed cell/region");
                }
            }
        }
        return solids;
    }

    private static void checkObjects(GameCore game, GeneratedMap expected, TiledMap map, Map<String, Integer> first,
                                     TextureAtlas atlas, Set<ProcgenCatalog.Tile> used, Set<Body> bodies) {
        var entities = game.getEngine().getEntities();
        var objects = map.getLayers().get("Objects").getObjects();
        check(entities.size() == expected.objects().size() && objects.getCount() == entities.size(), "unexpected actor or missing scenery");
        int mapH = expected.settings().height() * expected.catalog().cellSize();
        float unit = GameConsts.UNIT_SCALE;
        for (int i = 0; i < entities.size(); i++) {
            var p = expected.objects().get(i);
            var t = p.tile();
            used.add(t);
            var region = atlas.findRegion(t.atlasKey());
            var obj = (TiledMapTileMapObject) objects.get(i);
            var entity = entities.get(i);
            var body = Physic.MAPPER.get(entity).getBody();
            var tx = Transform.MAPPER.get(entity);
            check(obj.getTile().getId() == first.get(t.set()) + t.localId() && region != null && !region.rotate
                && region == obj.getTile().getTextureRegion() && region == Graphic.MAPPER.get(entity).getRegion(), "object GID/region");
            check(tx.getScaling().epsilonEquals(1, 1, .00001f) && tx.getSize().epsilonEquals(t.width() * unit, t.height() * unit, .00001f)
                && tx.getPosition().epsilonEquals((float)p.x() * unit, (float)(mapH - p.bottom()) * unit, .0001f)
                && tx.getPosition().epsilonEquals(body.getPosition(), .0001f), "native bottom-left transform");
            check(body.getFixtureList().size == t.fixtures().size(), "object fixture count");
            for (int j = 0; j < t.fixtures().size(); j++) { checkBox(body.getFixtureList().get(j), p.fixture(j), mapH); }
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
            checkBox(body.getFixtureList().first(), rect, map.settings().height() * map.catalog().cellSize());
            System.out.printf("%s anchor=(%d,%d): Box2D matches GL XYWH=(%d,%d,%d,%d)%n", name, row[0], row[1], row[2], row[3], row[4], row[5]);
        }
        check(n == rows.size(), "unmatched preview foundations");
    }

    private static void checkTerrain(GeneratedMap map, World world, Set<Body> objects, int solids) {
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
            for (int j = 0; j < t.fixtures().size(); j++) { checkBox(b.getFixtureList().get(j), map.terrainFixture(x, y, j), h * cell); }
        }
        check(seen.cardinality() == solids && boundary == 1, "missing terrain or map boundary");
    }

    private static void checkBox(Fixture fixture, ProcgenCatalog.Rect rect, int mapH) {
        check(!fixture.isSensor(), "sensor in scenery");
        var polygon = (PolygonShape) fixture.getShape();
        check(polygon.getVertexCount() == 4, "non-rectangular fixture");
        var v = new Vector2();
        int corners = 0;
        for (int i = 0; i < 4; i++) {
            polygon.getVertex(i, v);
            v.set(fixture.getBody().getWorldPoint(v)).scl(1f / GameConsts.UNIT_SCALE);
            for (int j = 0; j < 4; j++) {
                if (v.epsilonEquals((float)(j % 2 == 0 ? rect.x() : rect.right()), (float)(mapH - (j < 2 ? rect.y() : rect.bottom())), .003f)) { corners |= 1 << j; }
            }
        }
        check(corners == 15, "Box2D vertices differ from generated model: " + rect);
    }
    private static void check(boolean ok, String message) { if (!ok) { throw new AssertionError(message); } }
}

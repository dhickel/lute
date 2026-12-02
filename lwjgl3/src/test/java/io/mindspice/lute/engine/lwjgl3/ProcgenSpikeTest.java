package io.mindspice.lute.engine.lwjgl3;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.XmlReader;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.mindspice.lute.engine.GameCore;
import io.mindspice.lute.engine.components.Graphic;
import io.mindspice.lute.engine.components.Physic;
import io.mindspice.lute.engine.components.Transform;
import io.mindspice.lute.engine.data.json.DataLoader;
import io.mindspice.lute.engine.singletons.GameConsts;
import io.mindspice.lute.engine.systems.EntityFactory;
import io.mindspice.lute.engine.systems.EventSystem;
import io.mindspice.lute.engine.systems.MapSensorSystem;
import io.mindspice.lute.engine.systems.PhysicSystem;
import io.mindspice.lute.engine.systems.RenderSystem;
import io.mindspice.lute.engine.systems.TiledSystem;
import io.mindspice.lute.engine.tiled.ManifestLoader;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/** Explicit provisioned test. CWD is a fresh, standard packer's assets/, never the checkout. */
public final class ProcgenSpikeTest {
    private static final String NAME = "procgen_spike";
    private static final GameCore GAME = GameCore.INSTANCE;
    private static final Path SCRATCH = Path.of("").toAbsolutePath().getParent();

    public static void main(String[] args) throws IOException {
        var preview = ImageIO.read(SCRATCH.resolve("preview.png").toFile());
        var config = new Lwjgl3ApplicationConfiguration();
        config.setInitialVisible(false);
        config.disableAudio(true);
        config.setPreferencesConfig(Files.createTempDirectory(SCRATCH, "prefs-").toString(), com.badlogic.gdx.Files.FileType.Absolute);
        config.setWindowedMode(preview.getWidth(), preview.getHeight());
        new Lwjgl3Application(new ApplicationAdapter() {
            @Override public void create() {
                GAME.create(); // Normal menu; no direct-map switch or changes to startupMap.
                try {
                    DataLoader.loadGameData(); // Verify the copied global data; no substitutes for missing game inputs.
                    exercise(preview);
                } finally { GAME.dispose(); Gdx.app.exit(); }
            }
        }, config);
    }

    private static void exercise(BufferedImage preview) {
        var engine = GAME.getEngine();
        var service = GAME.getAssetService();
        var world = new World(Vector2.Zero, true);
        var camera = new OrthographicCamera();
        var viewport = new FitViewport(preview.getWidth() * GameConsts.UNIT_SCALE,
            preview.getHeight() * GameConsts.UNIT_SCALE, camera);
        viewport.update(preview.getWidth(), preview.getHeight(), true);
        var render = new RenderSystem(GAME.getBatch(), viewport, camera, service, GameConsts.DEBUG_LAYERS);
        var tiled = new TiledSystem(service, world, GAME.getInputManager(), true);
        engine.addSystem(new EventSystem());
        engine.addSystem(new EntityFactory(world, service));
        engine.addSystem(new MapSensorSystem(world));
        engine.addSystem(new PhysicSystem(world, GameConsts.PHYSIC_INTERVAL));
        engine.addSystem(render);
        engine.addSystem(tiled);
        var baseline = GameConsts.PHYSIC_SCALING.cpy();
        try {
            var manifest = ManifestLoader.parseMapManifest(NAME);
            for (var scale : List.of(baseline, new Vector2(.75f, 1.25f))) {
                // Discriminate terrain scaling from native object scaling even for unit-scale game settings.
                GameConsts.PHYSIC_SCALING.set(scale);
                tiled.showMap(manifest);
                var triggers = tiled.getMapTriggers();
                check(triggers.points().isEmpty() && triggers.areas().isEmpty() && triggers.sensors().isEmpty(), "unexpected trigger");
                var map = tiled.getCurrentMap();
                var atlas = service.get(TextureAtlas.class, NAME);
                checkCells(map, atlas);
                checkScenery(map, atlas, world, scale);
                compareFrame(render, preview);
                tiled.hideMap();
                check(world.getBodyCount() == 0 && engine.getEntities().size() == 0, "scenery survived teardown");
            }
        } finally {
            GameConsts.PHYSIC_SCALING.set(baseline);
            engine.removeSystem(tiled);
            engine.removeAllSystems();
            render.dispose();
            world.dispose();
        }
        System.out.println("ProcgenSpikeTest: packed GL frame and Box2D vertices match Tiled sources at configured and nonuniform terrain scale");
    }

    private static XmlReader.Element source(String filename) {
        return new XmlReader().parse(new FileHandle(SCRATCH.resolve("preview").resolve(filename).toFile()));
    }

    private static void checkCells(TiledMap map, TextureAtlas atlas) {
        var scene = source("preview.tmx");
        check(map.getLayers().getCount() == 3 && map.getLayers().get(1).getName().equals("Objects")
            && map.getLayers().get(1).isVisible(), "visible Objects render boundary");
        for (var spec : scene.getChildrenByName("layer")) {
            var layer = (TiledMapTileLayer)map.getLayers().get(spec.getAttribute("name"));
            int width = spec.getIntAttribute("width"), height = spec.getIntAttribute("height");
            check(layer.getWidth() == width && layer.getHeight() == height, "layer dimensions");
            var cells = spec.getChildByName("data").getText().trim().split(",");
            for (int i = 0; i < cells.length; i++) {
                int gid = Integer.parseInt(cells[i].trim());
                var cell = layer.getCell(i % width, height - 1 - i / width);
                if (gid == 0) { check(cell == null, "unexpected cell at " + i); continue; }
                var region = gid == 19 ? atlas.findRegion("flower") : gid >= 10
                    ? atlas.findRegion("__lute_tile/10", gid - 10) : atlas.findRegion("__lute_tile/1", gid - 1);
                check(region != null && cell.getTile().getId() == gid && region == cell.getTile().getTextureRegion(),
                    "wrong texture or GID at " + layer.getName() + " cell " + i);
            }
        }
        check(atlas.getRegions().size == 12 && atlas.findRegion("unused-flower") == null
            && atlas.findRegion("__lute_tile/10", 1) == null, "unused preview art shipped in map atlas");
    }

    private static void checkScenery(TiledMap map, TextureAtlas atlas, World world, Vector2 scale) {
        var entities = GAME.getEngine().getEntities();
        check(entities.size() == 1, "expected just the cottage, no other scenery or actors");
        var entity = entities.first();
        var body = Physic.MAPPER.get(entity).getBody();
        var transform = Transform.MAPPER.get(entity);
        var obj = (TiledMapTileMapObject)map.getLayers().get("Objects").getObjects().get("Cottage");
        var region = atlas.findRegion("cottage");
        check(obj.getTile().getId() == 15 && "PhysicObject".equals(obj.getTile().getProperties().get("type"))
            && "cottage".equals(obj.getTile().getProperties().get("atlasKey")), "lost sparse tile ID, class or atlasKey");
        check(region != null && !region.rotate && region == Graphic.MAPPER.get(entity).getRegion()
            && region == obj.getTile().getTextureRegion(), "object did not borrow its unrotated map region");
        var scene = source("preview.tmx");
        int tile = scene.getIntAttribute("tileheight"), mapH = scene.getIntAttribute("height") * tile;
        var placed = scene.getChildByName("objectgroup").getChildByName("object");
        float x = placed.getFloatAttribute("x"), y = mapH - placed.getFloatAttribute("y");
        float width = placed.getFloatAttribute("width"), height = placed.getFloatAttribute("height");
        float unit = GameConsts.UNIT_SCALE;
        check(region.originalWidth == width && region.originalHeight == height && region.packedWidth == width
            && region.packedHeight == height && transform.getScaling().epsilonEquals(1, 1, .00001f)
            && transform.getSize().epsilonEquals(width * unit, height * unit, .00001f), "cropped/scaled object");
        check(transform.getPosition().epsilonEquals(x * unit, y * unit, .00001f)
            && body.getPosition().epsilonEquals(transform.getPosition(), .00001f), "bottom-left placement anchor");
        var foundation = rectInTile("props.tsx", 3, height);
        foundation.setPosition(x + foundation.x, y + foundation.y);
        check(body.getFixtureList().size == 1, "object must use just its authored foundation");
        checkBox(body.getFixtureList().first(), foundation, "foundation");

        checkTerrain(world, body, scene, scale);
    }

    private static void checkTerrain(World world, Body cottage, XmlReader.Element scene, Vector2 scale) {
        // Oracle in authoring pixels: scale the local tile rectangle, not its cell origin or any object fixture.
        int tile = scene.getIntAttribute("tileheight"), mapH = scene.getIntAttribute("height") * tile;
        float unit = GameConsts.UNIT_SCALE;
        var bank = rectInTile("path.tsx", 5, tile);
        var expected = new ArrayList<Rectangle>();
        var ground = scene.getChildByName("layer");
        var cells = ground.getChildByName("data").getText().trim().split(",");
        int cols = ground.getIntAttribute("width");
        for (int i = 0; i < cells.length; i++) {
            if (Integer.parseInt(cells[i].trim()) == 6) {
                expected.add(new Rectangle(i % cols * tile + bank.x * scale.x,
                    mapH - (i / cols + 1) * tile + bank.y * scale.y, bank.width * scale.x, bank.height * scale.y));
            }
        }
        var bodies = new Array<Body>();
        world.getBodies(bodies);
        int boundaries = 0;
        for (var b : bodies) {
            check(b.getType() == BodyDef.BodyType.StaticBody, "expected only static bodies");
            if (b == cottage) { continue; }
            if (b.getFixtureList().size == 4) {
                checkBoundary(b, cols * tile * unit, mapH * unit);
                boundaries++;
                continue;
            }
            check(b.getFixtureList().size == 1, "unexpected terrain/decor body");
            var f = b.getFixtureList().first();
            var bounds = expected.stream().filter(r -> f.testPoint((r.x + r.width/2) * unit, (r.y + r.height/2) * unit))
                .findFirst().orElseThrow(() -> new AssertionError("unexpected fixture at " + b.getPosition()));
            checkBox(f, bounds, "bank");
            expected.remove(bounds);
        }
        check(expected.isEmpty() && boundaries == 1, "missing terrain or map boundary");
    }

    private static void checkBoundary(Body body, float width, float height) {
        float step = Math.min(GameConsts.UNIT_SCALE, .01f);
        int sides = 0;
        for (var f : body.getFixtureList()) {
            check(!f.isSensor(), "boundary sensor");
            if (f.testPoint(-step, height/2) && !f.testPoint(step, height/2)) { sides |= 1; }
            if (f.testPoint(width+step, height/2) && !f.testPoint(width-step, height/2)) { sides |= 2; }
            if (f.testPoint(width/2, -step) && !f.testPoint(width/2, step)) { sides |= 4; }
            if (f.testPoint(width/2, height+step) && !f.testPoint(width/2, height-step)) { sides |= 8; }
        }
        check(sides == 15, "solid boundary must surround all four map edges");
    }

    private static Rectangle rectInTile(String file, int id, float height) {
        for (var tile : source(file).getChildrenByName("tile")) {
            if (tile.getIntAttribute("id") != id) { continue; }
            var rect = tile.getChildByName("objectgroup").getChildByName("object");
            float h = rect.getFloatAttribute("height");
            return new Rectangle(rect.getFloatAttribute("x"), height - rect.getFloatAttribute("y") - h,
                rect.getFloatAttribute("width"), h);
        }
        throw new AssertionError("Missing authored rectangle: " + file + "#" + id);
    }

    private static void checkBox(Fixture f, Rectangle pixels, String name) {
        check(!f.isSensor() && name.equals(f.getUserData()), "expected solid " + name);
        var polygon = (PolygonShape)f.getShape();
        check(polygon.getVertexCount() == 4, "expected a rectangle for " + name);
        int mask = 0;
        var v = new Vector2();
        for (int i = 0; i < 4; i++) {
            polygon.getVertex(i, v);
            v.set(f.getBody().getWorldPoint(v)).scl(1f / GameConsts.UNIT_SCALE);
            for (int corner = 0; corner < 4; corner++) {
                if (v.epsilonEquals(pixels.x + (corner % 2) * pixels.width,
                        pixels.y + (corner / 2) * pixels.height, .001f)) { mask |= 1 << corner; }
            }
        }
        check(mask == 15, name + ": Box2D vertices do not match " + pixels);
    }

    private static void compareFrame(RenderSystem render, BufferedImage preview) {
        int width = preview.getWidth(), height = preview.getHeight();
        var target = new FrameBuffer(Pixmap.Format.RGBA8888, width, height, false);
        target.begin();
        try {
            Gdx.gl.glClearColor(0, 0, 0, 0);
            Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
            render.update(0);
            var frame = Pixmap.createFromFrameBuffer(0, 0, width, height);
            try {
                for (int y = 0; y < height; y++) {
                    for (int x = 0; x < width; x++) {
                        int actual = frame.getPixel(x, height - 1 - y);
                        int expected = Integer.rotateLeft(preview.getRGB(x, y), 8);
                        // Qt and GL can round fractional source alpha differently when compositing a shadow.
                        for (int shift = 0; shift < 32; shift += 8) {
                            if (Math.abs((actual >>> shift & 255) - (expected >>> shift & 255)) > 1) {
                                throw new AssertionError("packed/Tiled pixel mismatch at " + x + "," + y
                                    + ": " + Integer.toHexString(actual) + " vs " + Integer.toHexString(expected));
                            }
                        }
                    }
                }
            } finally { frame.dispose(); }
        } finally { target.end(); target.dispose(); }
    }

    private static void check(boolean ok, String message) { if (!ok) throw new AssertionError(message); }
}

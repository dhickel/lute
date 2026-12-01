package io.mindspice.lute.engine.systems;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.SortedIteratingSystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import io.mindspice.lute.engine.assets.CharacterAssets;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import io.mindspice.lute.engine.assets.AssetService;
import io.mindspice.lute.engine.components.BowAim;
import io.mindspice.lute.engine.components.Controller;
import io.mindspice.lute.engine.components.Emissive;
import io.mindspice.lute.engine.components.CompositeCharacter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.maps.tiled.tiles.AnimatedTiledMapTile;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.mindspice.lute.engine.components.Graphic;
import io.mindspice.lute.engine.components.Transform;
import io.mindspice.lute.engine.data.json.ProjectilesData.Projectile;
import io.mindspice.lute.engine.singletons.GameConsts;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RenderSystem extends SortedIteratingSystem implements Disposable {
    private static final Family AIMERS = Family.all(BowAim.class, Controller.class).get();
    private static final Family LIGHTS = Family.all(Emissive.class, Transform.class).get();
    private final Batch batch;
    private final CharacterCompositor compositor;
    private final CompatibilityVertexArrays desktop = RenderState.desktopBindings();
    private final ShaderProgram worldShader;
    private Texture crosshair;
    private final AssetService assets;
    private TextureAtlas arrowAtlas;
    private TextureAtlas.AtlasRegion arrowRegion;
    private Projectile arrowType;
    private final Viewport viewport;
    private final OrthographicCamera camera;
    private final List<MapLayer> fgLayers;
    private final List<MapLayer> bgLayers;

    private final OrthogonalTiledMapRenderer mapRenderer;
    private boolean disposed;
    private World world;
    private GameConsts.NightAmbient ambient;
    private boolean night;
    private double sessionSeconds;
    private NightLighting lighting;
    private final GameConsts.DebugLayers debugLayers;
    private LightingOutlines outlines;
    private GameplayHud hud;
    private Entity framedPlayer;

    public RenderSystem(Batch batch, Viewport viewport, OrthographicCamera camera, AssetService assets,
                        GameConsts.DebugLayers debugLayers) {
        super(
            Family.all(Transform.class, Graphic.class).get(),
            Comparator.comparing(Transform.MAPPER::get)
        );
        this.debugLayers = debugLayers;
        this.batch = batch;
        this.assets = assets;
        this.compositor = new CharacterCompositor(assets);
        var state = new RenderState(desktop);
        try { this.worldShader = SpriteBatch.createDefaultShader(); }
        finally { state.restore(); }
        this.viewport = viewport;
        this.camera = camera;

        this.fgLayers = new ArrayList<>(4);
        this.bgLayers = new ArrayList<>(4);

        this.mapRenderer = new OrthogonalTiledMapRenderer(null, GameConsts.UNIT_SCALE, this.batch);
    }

    /** Opt gameplay into viewport clearing and pass the session snapshot. Standalone draws keep their target background. */
    public void gameplayFrame(World world, GameConsts.NightAmbient ambient, boolean night, double sessionSeconds) {
        this.world = world;
        this.ambient = ambient;
        this.night = night;
        this.sessionSeconds = sessionSeconds;
    }

    public void drawRehearsal(OrthographicCamera preview, PhysicDebugRenderSystem debug) {
        if (viewport.getScreenWidth() <= 0 || viewport.getScreenHeight() <= 0) { return; }
        Entity player = getEngine().getSystem(TiledSystem.class).activePlayer();
        var transform = Transform.MAPPER.get(player);
        // Frame three player heights; stay at the take's origin even through a lunge.
        preview.viewportHeight = transform.getSize().y * 3f;
        preview.viewportWidth = preview.viewportHeight * viewport.getScreenWidth() / viewport.getScreenHeight();
        if (player != framedPlayer) {
            preview.position.set(transform.centerX(), transform.centerY(), 0f);
            framedPlayer = player;
        }
        preview.update();
        drawFrame(0f, preview, player, debug);
    }

    @Override
    public void update(float deltaTime) {
        drawFrame(deltaTime, camera, null, null);
    }

    private void drawFrame(float deltaTime, OrthographicCamera view, Entity focus, PhysicDebugRenderSystem debug) {
        if (disposed) { throw new IllegalStateException("Render system is disposed"); }
        if (batch.isDrawing()) { throw new IllegalStateException("Render system requires an idle batch"); }
        if (world != null && (viewport.getScreenWidth() <= 0 || viewport.getScreenHeight() <= 0)) { return; }
        if (focus == null) { AnimatedTiledMapTile.updateAnimationBaseTime(); }
        var state = new RenderState(desktop);
        float packedColor = batch.getPackedColor();
        var color = batch.getColor().cpy();
        var projection = new Matrix4(batch.getProjectionMatrix());
        var transform = new Matrix4(batch.getTransformMatrix());
        var shader = batch.getShader();
        int src = batch.getBlendSrcFunc(), dst = batch.getBlendDstFunc();
        int srcA = batch.getBlendSrcFuncAlpha(), dstA = batch.getBlendDstFuncAlpha();
        boolean blending = batch.isBlendingEnabled();
        try {
            this.viewport.apply();
            state.prepare();
            // Query the *applied* GL viewport: FitViewport's logical bounds have already been HiDPI-scaled.
            int[] pixels = world != null || focus != null ? state.currentViewport() : null;
            if (pixels != null) {
                if (pixels[2] == 0 || pixels[3] == 0) { return; }
                state.isolateOutputZero();
                Gdx.gl.glEnable(GL20.GL_SCISSOR_TEST);
                Gdx.gl.glScissor(pixels[0], pixels[1], pixels[2], pixels[3]);
                if (focus == null) { Gdx.gl.glClearColor(0, 0, 0, 0); }
                else { Gdx.gl.glClearColor(0.10f, 0.11f, 0.13f, 1f); }
                Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
                Gdx.gl.glDisable(GL20.GL_SCISSOR_TEST);
            }
            compositor.compose(focus == null ? getEntities() : List.of(focus), view);
            batch.setTransformMatrix(new Matrix4());
            batch.setShader(worldShader);
            batch.enableBlending();
            straightBlend();
            batch.setProjectionMatrix(view.combined);
            batch.begin();
            batch.setColor(Color.WHITE);
            if (focus == null) {
                mapRenderer.setView(camera);
                bgLayers.forEach(mapRenderer::renderMapLayer);
            }
            batch.setColor(Color.WHITE);
            var combat = getEngine().getSystem(CombatSystem.class);
            if (combat != null) { for (var arrow : combat.arrows()) { drawArrow(arrow); } }
            if (focus != null) {
                processEntity(focus, deltaTime);
                batch.end();
                if (debug != null) { debug.drawPlayer(focus, view); }
                return;
            }
            forceSort();
            super.update(deltaTime);
            straightBlend();
            fgLayers.forEach(mapRenderer::renderMapLayer);
            var tiled = getEngine().getSystem(TiledSystem.class);
            var arena = tiled == null ? null : tiled.arena();
            boolean arenaActive = arena != null && arena.isActive();
            if (!arenaActive && night) {
                batch.end();
                if (lighting == null) { lighting = new NightLighting(pixels[2], pixels[3], state); }
                lighting.render(world, getEngine().getEntitiesFor(LIGHTS), ambient, sessionSeconds, camera, pixels, state,
                    debugLayers.rawLightMap());
                batch.begin();
            }
            if (world != null && debugLayers.lightingOutlines()) {
                if (outlines == null) {
                    outlines = new LightingOutlines(batch, overlayWhite(state));
                }
                outlines.draw(world, getEngine().getEntitiesFor(LIGHTS), sessionSeconds, camera, pixels[3]);
            }
            batch.setColor(Color.WHITE);
            for (Entity entity : getEngine().getEntitiesFor(AIMERS)) {
                var aim = BowAim.MAPPER.get(entity);
                if (aim.isAiming()) { drawCrosshair(aim.getTargetX(), aim.getTargetY(), state); }
            }
            if (world != null && tiled != null) {
                if (hud == null) {
                    batch.flush();
                    state.prepareTextureUpload();
                    hud = new GameplayHud(overlayWhite(state));
                }
                var clock = getEngine().getSystem(WorldTimeSystem.class);
                hud.draw(batch, getEngine(), viewport, tiled.playerHealth(), (int) clock.getMinuteOfDay(),
                    arenaActive ? arena.statusText() : null, arenaActive ? arena.stamina() : 0d);
            }
            batch.end();
        } finally {
            try {
                if (batch.isDrawing()) { batch.end(); }
                batch.setPackedColor(packedColor);
                batch.getColor().set(color);
                batch.setProjectionMatrix(projection);
                batch.setTransformMatrix(transform);
                batch.setShader(shader);
                batch.setBlendFunctionSeparate(src, dst, srcA, dstA);
                if (blending) { batch.enableBlending(); }
                else { batch.disableBlending(); }
            } finally { state.restore(); }
        }
    }


    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        Transform transform = Transform.MAPPER.get(entity);
        Graphic graphic = Graphic.MAPPER.get(entity);
        boolean composite = CompositeCharacter.MAPPER.has(entity);
        var region = composite ? compositor.region(entity) : graphic.getRegion();
        if (region == null) { return; }

        var scale = transform.getScaling();
        var size = transform.getSize();

        var color = graphic.getColor();
        if (composite) {
            batch.setBlendFunctionSeparate(GL20.GL_ONE, GL20.GL_ONE_MINUS_SRC_ALPHA,
                GL20.GL_ONE, GL20.GL_ONE_MINUS_SRC_ALPHA);
            batch.setColor(color.r * color.a, color.g * color.a, color.b * color.a, color.a);
        } else {
            straightBlend();
            batch.setColor(color);
        }
        float width = composite ? region.getRegionWidth() * GameConsts.UNIT_SCALE : size.x;
        float height = composite ? region.getRegionHeight() * GameConsts.UNIT_SCALE : size.y;
        this.batch.draw(
            region,
            transform.centerX() - width * 0.5f,
            transform.centerY() - height * 0.5f,
            width * 0.5f, height * 0.5f,
            width, height,
            scale.x, scale.y,
            transform.getRotationDeg()
        );
    }


    private void drawArrow(ArrowFlight arrow) {
        var atlas = assets.get(TextureAtlas.class, CharacterAssets.WEAPONS.id());
        if (atlas != arrowAtlas || arrow.type != arrowType) {
            var region = atlas.findRegion(arrow.type.atlasKey());
            if (region == null) {
                throw new IllegalStateException("Missing projectile region: " + arrow.type.atlasKey());
            }
            if (region.rotate || region.packedWidth != region.originalWidth || region.packedHeight != region.originalHeight
                || arrow.type.tipX() > region.getRegionWidth() || arrow.type.tipY() > region.getRegionHeight()) {
                throw new IllegalStateException("Projectile geometry requires a matching untrimmed sprite: " + region.name);
            }
            arrowAtlas = atlas;
            arrowType = arrow.type;
            arrowRegion = region;
        }
        var region = arrowRegion;
        float scale = GameConsts.UNIT_SCALE;
        float ox = arrow.type.tipX() * scale, oy = arrow.type.tipY() * scale;
        batch.draw(region, arrow.tip.x - ox, arrow.tip.y - oy, ox, oy,
            region.getRegionWidth() * scale, region.getRegionHeight() * scale, 1, 1,
            arrow.direction.angleDeg() - arrow.type.artDegrees());
    }

    private Texture crosshair(RenderState state) {
        if (crosshair == null) {
            // A dark outline keeps the open center legible on both light and dark tiles.
            var pixels = new Pixmap(15, 15, Pixmap.Format.RGBA8888);
            try {
                pixels.setColor(Color.BLACK);
                pixels.fillRectangle(0, 6, 6, 3);
                pixels.fillRectangle(9, 6, 6, 3);
                pixels.fillRectangle(6, 0, 3, 6);
                pixels.fillRectangle(6, 9, 3, 6);
                pixels.setColor(Color.WHITE);
                pixels.drawLine(1, 7, 4, 7);
                pixels.drawLine(10, 7, 13, 7);
                pixels.drawLine(7, 1, 7, 4);
                pixels.drawLine(7, 10, 7, 13);
                state.prepareTextureUpload();
                crosshair = new Texture(pixels);
            } finally { pixels.dispose(); }
        }
        return crosshair;
    }

    // Both overlays borrow an opaque white texel from the crosshair; this renderer owns the texture.
    private TextureRegion overlayWhite(RenderState state) {
        return new TextureRegion(crosshair(state), 2, 7, 1, 1);
    }

    private void drawCrosshair(float x, float y, RenderState state) {
        var texture = crosshair(state);
        float size = texture.getWidth() * GameConsts.UNIT_SCALE;
        batch.draw(texture, x - size / 2, y - size / 2, size, size);
    }

    private void straightBlend() {
        batch.setBlendFunctionSeparate(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA,
            GL20.GL_ONE, GL20.GL_ONE_MINUS_SRC_ALPHA);
    }

    public void setMap(TiledMap map) {
        mapRenderer.setMap(map);
        cleanMapLayers();
        if (map != null) { loadMapLayers(map); }
    }

    public void cleanMapLayers() {
        fgLayers.clear();
        bgLayers.clear();
    }

    public void loadMapLayers(TiledMap map) {
        boolean isBgLayer = true;
        for (var layer : map.getLayers()) {
            if (layer.isVisible()) {
                if ("Objects".equals(layer.getName())) {
                    Gdx.app.debug("RenderSystem.loadMapLayers", "Detected Object Layer");
                    isBgLayer = false;
                    continue;
                }

                if (layer.getClass().equals(MapLayer.class)) {
                    Gdx.app.debug("RenderSystem.loadMapLayers", "Detected Map Layer: " + layer.getName());
                    continue;
                }

                if (isBgLayer) {
                    Gdx.app.debug("RenderSystem.loadMapLayers", "Loaded background Layer: " + layer.getName());
                    bgLayers.add(layer);
                } else {
                    Gdx.app.debug("RenderSystem.loadMapLayers", "Loaded foreground Layer: " + layer.getName());
                    fgLayers.add(layer);
                }
            }
        }
    }


    @Override
    public void dispose() {
        if (disposed) { return; }
        disposed = true;
        var state = new RenderState(desktop);
        try {
            if (lighting != null) { lighting.dispose(state); lighting = null; }
            world = null;
            if (hud != null) { hud.dispose(state); }
            if (crosshair != null) {
                state.releasedTexture(crosshair.getTextureObjectHandle());
                crosshair.dispose();
            }
            if (desktop != null) { desktop.dispose(); }
            compositor.dispose();
            mapRenderer.dispose();
            state.releasedShader(worldShader.getHandle());
            worldShader.dispose();
        } finally { state.restore(); }
    }


}

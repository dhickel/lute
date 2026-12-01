package io.mindspice.lute.engine.screen;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.HdpiUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.BufferUtils;
import com.badlogic.gdx.utils.Disposable;
import io.mindspice.lute.engine.GameCore;
import io.mindspice.lute.engine.assets.MapAssets;
import io.mindspice.lute.engine.input.InputAction;
import io.mindspice.lute.engine.input.InputManager;
import io.mindspice.lute.engine.input.KeyListener;
import io.mindspice.lute.engine.singletons.GameConsts;
import io.mindspice.lute.engine.systems.*;

import io.mindspice.lute.gameplay.HoardRun;

import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class GameScreen extends ScreenAdapter {
    private final InputManager inputManager;
    private final GameCore game;
    private final World physicWorld;
    private final Engine engine;
    private final MapAssets mapAssets;
    private final TiledSystem tiled;
    private final RenderSystem renderer;
    private final ArenaSystem arena;
    private final boolean rehearsalMode;
    private final OrthographicCamera rehearsalCamera;
    private PhysicDebugRenderSystem physicsDebug;
    private AttackRehearsal rehearsal;
    private final IntBuffer callerViewport = BufferUtils.newIntBuffer(4);
    private final GameConsts.NightAmbient ambient = GameConsts.NIGHT_AMBIENT;
    private final Consumer<HoardRun> onDeath;
    private final KeyListener lightingInput = new KeyListener(32, List.of(InputAction.TOGGLE_NIGHT,
        InputAction.CLOSE_WINDOW, InputAction.RESIZE_WINDOW));
    private boolean night;
    private double sessionSeconds;
    private final List<EntitySystem> ownedSystems = new ArrayList<>();
    private boolean visible;
    private boolean paused;
    private boolean disposed;


    public GameScreen(MapAssets mapAssets) { this(mapAssets, GameConsts.DEBUG_LAYERS, null); }

    public GameScreen(MapAssets mapAssets, GameConsts.DebugLayers debugLayers,
                      Consumer<HoardRun> onDeath) {
        this(mapAssets, debugLayers, onDeath, new HoardSystem(GameCore.INSTANCE.getInputManager()));
    }

    public GameScreen(MapAssets mapAssets, GameConsts.DebugLayers debugLayers,
                      Consumer<HoardRun> onDeath, ArenaSystem arena) {
        this.onDeath = onDeath;
        this.arena = arena;
        this.rehearsalMode = arena instanceof TestAreaSystem testArea && testArea.isRehearsal();
        this.rehearsalCamera = rehearsalMode ? new OrthographicCamera() : null;
        this.game = GameCore.INSTANCE;
        this.inputManager = this.game.getInputManager();
        this.engine = this.game.getEngine();
        this.mapAssets = mapAssets;

        this.physicWorld = new World(Vector2.Zero, true);
        this.physicWorld.setAutoClearForces(false);

        try {
            addSystem(new WorldTimeSystem(GameConsts.DAY_LENGTH_MINUTES, arena::isActive));
            var events = new EventSystem();
            // Flush this tick's sounds before it can be paused or replaced by another take.
            if (rehearsalMode) { events.priority = 1; }
            addSystem(events);
            addSystem(arena);
            addSystem(new AttackCooldownSystem());
            addSystem(new ControllerSystem(game.bowCrosshairSensitivity()));
            // Read the last completed physics/teleport snapshot before resolving movement and animation.
            addSystem(arena.createAwareness(physicWorld));
            addSystem(new FacingSystem());
            addSystem(new AnimationPlayerSystem());
            addSystem(new AnimationSystem(this.game.getAssetService()));
            addSystem(new CombatSystem(physicWorld, game.getGameData().projectilesData().ironArrow()));
            addSystem(new DeathSystem(physicWorld));
            addSystem(new LoadoutSystem());
            addSystem(new MapSensorSystem(physicWorld));
            addSystem(new PhysicSystem(physicWorld, GameConsts.PHYSIC_INTERVAL, arena));
            addSystem(new AudioSystem(game.getAssetService()));
            addSystem(new CameraSystem(game.getCamera()));
            renderer = new RenderSystem(game.getBatch(), game.getViewport(), game.getCamera(), game.getAssetService(), debugLayers);
            addSystem(renderer);
            addSystem(new EntityFactory(physicWorld, game.getAssetService()));
            tiled = new TiledSystem(game.getAssetService(), physicWorld, inputManager, debugLayers.assetValidation(), arena);
            addSystem(tiled);
            if (debugLayers.physics() || rehearsalMode) {
                physicsDebug = new PhysicDebugRenderSystem(physicWorld, game.getCamera());
                addSystem(physicsDebug);
            }
            if (rehearsalMode) {
                renderer.setProcessing(false);
                physicsDebug.setProcessing(false);
            }
            if (!rehearsalMode && debugLayers.triggers()) { addSystem(new TriggerDebugRenderSystem(physicWorld, game.getCamera())); }
        } catch (RuntimeException | Error failure) {
            try { dispose(); }
            catch (RuntimeException | Error cleanupFailure) { failure.addSuppressed(cleanupFailure); }
            throw failure;
        }
    }

    private void addSystem(EntitySystem system) {
        ownedSystems.add(system);
        engine.addSystem(system);
    }

    @Override
    public void show() {
        if (disposed) { throw new IllegalStateException("Game screen is disposed"); }
        if (visible) { return; }
        inputManager.releaseHeldInputs();
        tiled.showMap(mapAssets);
        game.setInputProcessors(inputManager);
        inputManager.regKeyListener(lightingInput);
        visible = true;
        if (rehearsalMode) { rehearsal = new AttackRehearsal(engine, tiled, game.getGameData().weaponsData()); }
    }

    public AttackRehearsal attackRehearsal() {
        if (rehearsal == null) { throw new IllegalStateException("Rehearsal is not mounted"); }
        return rehearsal;
    }

    @Override
    public void hide() {
        if (!visible) { return; }
        inputManager.unRegKeyListener(lightingInput);
        visible = false;
        paused = false;
        if (rehearsal != null) {
            rehearsal.close();
            rehearsal = null;
        }
        tiled.hideMap();
    }

    @Override
    public void pause() {
        if (!visible || paused) { return; }
        inputManager.unRegKeyListener(lightingInput);
        paused = true;
        arena.clearSprintMomentum();
        inputManager.releaseHeldInputs();
        engine.getSystem(ControllerSystem.class).update(0f);
    }

    @Override
    public void resume() {
        if (!visible || !paused) { return; }
        inputManager.releaseHeldInputs();
        engine.getSystem(ControllerSystem.class).update(0f);
        paused = false;
        inputManager.regKeyListener(lightingInput);
    }

    @Override
    public void render(float delta) {
        if (!visible || paused) { return; }
        inputManager.updateGamepad();
        // Detach and map replacement mark old transitions; only presses from this context count.
        lightingInput.getQueue().consumePreviousContext((action, state) -> { });
        lightingInput.consume((action, state) -> {
            if (state == 1) { game.windowAction(action); }
            if (action == InputAction.TOGGLE_NIGHT && state == 1 && !arena.isActive()) { night = !night; }
        });
        if (rehearsal != null) {
            rehearsal.update(delta);
            updateGameplayFrame(0f);
            return;
        }
        float step = delta > 0f ? Math.min(delta, 1 / 30f) : 0f;
        sessionSeconds += step;
        renderer.gameplayFrame(physicWorld, ambient, night, sessionSeconds);
        updateGameplayFrame(step);
        if (onDeath != null && arena instanceof HoardSystem hoard && hoard.isActive() && hoard.run().isGameOver()) {
            onDeath.accept(hoard.run()); // Outside engine.update: it is now safe to tear down the world.
            return;
        }
        tiled.applyPendingRespawn();
        tiled.applyPendingTravel();
    }

    private void updateGameplayFrame(float step) {
        var viewport = game.getViewport();
        Gdx.gl.glGetIntegerv(GL20.GL_VIEWPORT, callerViewport);
        try {
            // RenderSystem restores its input viewport before the debug systems draw. Give
            // all three passes the gameplay bounds without updating the camera here.
            HdpiUtils.glViewport(viewport.getScreenX(), viewport.getScreenY(),
                viewport.getScreenWidth(), viewport.getScreenHeight());
            if (rehearsal == null) {
                engine.update(step);
            } else {
                renderer.drawRehearsal(rehearsalCamera, rehearsal.isPhysicsDebug() ? physicsDebug : null);
            }
        } finally {
            // The saved GL viewport is already in framebuffer pixels.
            Gdx.gl.glViewport(callerViewport.get(0), callerViewport.get(1), callerViewport.get(2), callerViewport.get(3));
        }
    }

    @Override
    public void dispose() {
        if (disposed) { return; }
        disposed = true;

        Throwable cleanupFailure = null;
        try {
            hide();
        } catch (RuntimeException | Error failure) {
            cleanupFailure = failure;
        }

        // Dependents detach first; event helpers and native cleanup still need the bus and world.
        for (int i = ownedSystems.size() - 1; i >= 0; i--) {
            var system = ownedSystems.get(i);
            try {
                if (system.getEngine() == engine) { engine.removeSystem(system); }
                if (system instanceof Disposable disposable) { disposable.dispose(); }
            } catch (RuntimeException | Error failure) {
                if (cleanupFailure == null) { cleanupFailure = failure; }
                else { cleanupFailure.addSuppressed(failure); }
            }
        }
        ownedSystems.clear();

        try {
            physicWorld.dispose();
        } catch (RuntimeException | Error failure) {
            if (cleanupFailure == null) { cleanupFailure = failure; }
            else { cleanupFailure.addSuppressed(failure); }
        }

        if (cleanupFailure instanceof RuntimeException failure) { throw failure; }
        if (cleanupFailure instanceof Error failure) { throw failure; }
    }
}


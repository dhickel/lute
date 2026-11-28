package io.mindspice.lute.engine;

import com.badlogic.ashley.core.Engine;
import com.badlogic.gdx.*;
import com.badlogic.gdx.assets.loaders.resolvers.InternalFileHandleResolver;
import com.badlogic.gdx.graphics.FPSLogger;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.profiling.GLProfiler;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.mindspice.lute.engine.assets.AssetService;
import io.mindspice.lute.engine.assets.MapAssets;
import io.mindspice.lute.engine.assets.WeaponAssets;
import io.mindspice.lute.engine.assets.CharacterAssets;
import io.mindspice.lute.engine.assets.ObjectAssets;
import io.mindspice.lute.engine.data.json.DataLoader;
import io.mindspice.lute.engine.data.json.GameData;
import io.mindspice.lute.engine.tiled.ManifestLoader;
import io.mindspice.lute.engine.input.InputManager;
import io.mindspice.lute.engine.input.InputSettings;
import io.mindspice.lute.engine.screen.GameScreen;
import io.mindspice.lute.engine.screen.LoadingScreen;
import io.mindspice.lute.engine.screen.ScreenManager;
import io.mindspice.lute.engine.singletons.GameConsts;
import io.mindspice.lute.engine.input.InputAction;
import io.mindspice.lute.engine.screen.MenuScreen;
import io.mindspice.lute.engine.systems.TestAreaSystem;
import io.mindspice.lute.gameplay.HoardRun;

import java.util.function.Function;

import java.util.Arrays;
import java.util.ArrayList;

/**
 * {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms.
 */
public class GameCore extends Game {
    public static final GameCore INSTANCE = new GameCore();
    private Batch batch;
    private OrthographicCamera camera;
    private Viewport viewport;
    AssetService assetService;
    FPSLogger fpsLogger;
    GLProfiler glProfiler;
    InputMultiplexer inputMultiplexer;
    private InputManager inputManager;
    private ScreenManager screenManager;
    private MenuScreen menu;
    private int windowWidth, windowHeight;
    private Engine engine;
    private GameData gameData;


    @Override
    public void create() {
        gameData = null;
        GameConsts.loadSettings();
        Gdx.app.setLogLevel(Application.LOG_DEBUG);

        var inputMap = InputSettings.load(Gdx.files.internal("input.setting.json"));
        this.inputManager = new InputManager(inputMap);
        this.inputMultiplexer = new InputMultiplexer(inputManager);
        Gdx.input.setInputProcessor(inputMultiplexer);

        this.engine = new Engine();

        this.batch = new SpriteBatch();
        this.camera = new OrthographicCamera();
        this.viewport = new FitViewport(GameConsts.VIEW_WIDTH, GameConsts.VIEW_HEIGHT, camera);
        this.assetService = new AssetService(new InternalFileHandleResolver());

        this.fpsLogger = new FPSLogger();
        this.glProfiler = new GLProfiler(Gdx.graphics);
        glProfiler.enable();


        this.screenManager = new ScreenManager();
        if (Boolean.getBoolean("luteDirectMap")) {
            menu = null;
            startMap(GameConsts.STARTUP_MAP);
        } else {
            menu = new MenuScreen(this, inputMap,
                () -> startMap("hoard_mode", assets -> new GameScreen(assets, menu.layers(), this::finishRun)),
                () -> startMap("hoard_mode", assets -> new GameScreen(assets, menu.layers(), null,
                    new TestAreaSystem(inputManager))));
            screenManager.loadScreen("Menu", menu);
            screenManager.switchScreens("Menu");
        }
    }

    public float bowCrosshairSensitivity() {
        return menu == null ? GameConsts.BOW_CROSSHAIR_SENSITIVITY : menu.bowCrosshairSensitivity();
    }

    private void startMap(String mapId) { startMap(mapId, GameScreen::new); }

    private void startMap(String mapId, Function<MapAssets, GameScreen> createScreen) {
        if (gameData == null) { gameData = DataLoader.loadGameData(); }

        Runnable switchToGameScreen = () -> {
            screenManager.getSwitchScreenThunk("GameScreen").run();
            screenManager.unloadScreen("InitialLoading");
        };

        MapAssets assets = ManifestLoader.parseMapManifest(mapId);
        var initialAssets = new ArrayList<>(CharacterAssets.all(gameData.weaponsData().atlas()));
        initialAssets.add(ObjectAssets.OBJECTS);
        for (String id : gameData.weaponsData().weapons().keySet()) {
            initialAssets.addAll(WeaponAssets.of(id, gameData.weaponsData()).all());
        }
        screenManager.loadScreen("GameScreen", createScreen.apply(assets));
        screenManager.loadScreen("InitialLoading", new LoadingScreen(assetService, switchToGameScreen, initialAssets));

        screenManager.switchScreens("InitialLoading");
    }


    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);
        screenManager.resize(width, height);
    }

    @Override
    public void pause() {
        screenManager.pause();
    }

    @Override
    public void resume() {
        screenManager.resume();
    }

    @Override
    public void render() {
        glProfiler.reset();
        draw();

        Gdx.graphics.setTitle("Lute - Draw Calls: " + glProfiler.getDrawCalls());
        fpsLogger.log();
    }

    private void draw() {
        screenManager.render(Gdx.graphics.getDeltaTime());
    }


    @Override
    public void dispose() {
        screenManager.dispose();
        batch.dispose();
        inputManager.dispose();
        this.assetService.debugDiagnostics();
        this.assetService.dispose();
        glProfiler.disable();
    }


    private void finishRun(HoardRun run) {
        menu.finish(run);
        screenManager.unloadScreen("GameScreen");
        screenManager.switchScreens("Menu");
    }

    public boolean windowAction(InputAction action) {
        if (action == InputAction.CLOSE_WINDOW) { Gdx.app.exit(); return true; }
        if (action != InputAction.RESIZE_WINDOW) { return false; }
        if (Gdx.graphics.isFullscreen()) {
            Gdx.graphics.setWindowedMode(windowWidth > 0 ? windowWidth : 960, windowHeight > 0 ? windowHeight : 540);
        } else {
            windowWidth = Gdx.graphics.getWidth();
            windowHeight = Gdx.graphics.getHeight();
            Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
        }
        return true;
    }

    public Batch getBatch() {
        return batch;
    }

    public AssetService getAssetService() {
        return assetService;
    }

    public InputManager getInputManager() {
        return inputManager;
    }

    public Viewport getViewport() {
        return viewport;
    }

    public OrthographicCamera getCamera() {
        return camera;
    }

    public void setInputProcessors(InputProcessor... inputProcessors) {
        inputMultiplexer.clear();
        if (inputProcessors == null) { return; }

        Arrays.stream(inputProcessors).forEach(inputMultiplexer::addProcessor);
    }


    public GameData getGameData() {
        return gameData;
    }

    public Engine getEngine() {
        return engine;
    }
}



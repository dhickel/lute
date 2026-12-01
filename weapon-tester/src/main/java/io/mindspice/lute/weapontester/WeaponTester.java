package io.mindspice.lute.weapontester;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.ScreenUtils;
import io.mindspice.lute.engine.GameCore;

import java.nio.file.Path;

/** Dedicated desktop host. The renderer uses the same ServiceLoader adapter as the game launcher. */
public final class WeaponTester extends ApplicationAdapter {
    static final String TITLE = "Lute | Weapon Attack Lab";
    private final GameCore game = GameCore.INSTANCE;
    private final Path source;
    private AttackEditor editor;

    public static void main(String[] args) {
        Path raw = Path.of(System.getProperty("tester.rawInput", "../raw_assets")).toAbsolutePath().normalize();
        var config = new Lwjgl3ApplicationConfiguration();
        config.setTitle(TITLE);
        config.setWindowedMode(1280, 800);
        config.setWindowSizeLimits(900, 480, -1, -1);
        config.useVsync(true);
        config.setForegroundFPS(Lwjgl3ApplicationConfiguration.getDisplayMode().refreshRate + 1);
        new Lwjgl3Application(new WeaponTester(raw.resolve("data/weapons.json")), config);
    }

    WeaponTester(Path source) {
        this.source = source;
    }

    @Override public void create() {
        game.create();
        editor = new AttackEditor(source);
        game.startAttackRehearsal(lab -> {
            editor.mount(lab);
            // GameScreen.show installs gameplay input; this dedicated window only accepts editor input.
            game.setInputProcessors(editor.stage());
        });
        game.setInputProcessors(editor.stage());
    }

    @Override public void resize(int width, int height) {
        game.resize(width, height);
        editor.resize(width, height);
    }

    @Override public void render() {
        ScreenUtils.clear(Color.valueOf("10151c"));
        game.render();
        editor.render(Gdx.graphics.getDeltaTime());
        Gdx.graphics.setTitle(TITLE);
    }

    @Override public void pause() { game.pause(); }
    @Override public void resume() { game.resume(); }

    @Override public void dispose() {
        try {
            game.dispose();
        } finally {
            if (editor != null) { editor.dispose(); }
        }
    }
}

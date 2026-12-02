package io.mindspice.lute.procgenlab;

import com.badlogic.gdx.*;
import com.badlogic.gdx.backends.lwjgl3.*;
import com.badlogic.gdx.graphics.GL20;
import io.mindspice.lute.engine.procgen.GeneratedMap;
import java.nio.file.Path;

/** Standalone desktop entry point. No GameCore, runtime asset build, or game startup dependencies. */
public final class ProcgenLab extends ApplicationAdapter {
    private final LabSession session;
    private MapView view;
    private ControlPanel panel;
    private GeneratedMap displayed;
    private boolean exporting;

    public ProcgenLab(Path rawRoot, Path catalogFile) { session = new LabSession(rawRoot, catalogFile); }

    public static void main(String[] args) {
        Path raw = Path.of("raw_assets"), catalog = null;
        for (int i = 0; i < args.length; i += 2) {
            if (i + 1 >= args.length) { throw new IllegalArgumentException("Expected --raw <directory> or --catalog <catalog.json>"); }
            switch (args[i]) {
                case "--raw" -> raw = Path.of(args[i + 1]);
                case "--catalog" -> catalog = Path.of(args[i + 1]);
                default -> throw new IllegalArgumentException("Unknown option: " + args[i]);
            }
        }
        new Lwjgl3Application(new ProcgenLab(raw, catalog), window());
    }
    static Lwjgl3ApplicationConfiguration window() {
        var config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Lute | Tiled Map Lab");
        config.setWindowedMode(1200, 760);
        config.setWindowSizeLimits(720, 480, -1, -1);
        config.setHdpiMode(com.badlogic.gdx.graphics.glutils.HdpiMode.Pixels);
        config.disableAudio(true);
        config.useVsync(true);
        config.setForegroundFPS(60);
        return config;
    }
    @Override public void create() {
        view = new MapView();
        panel = new ControlPanel(view, this::generate, this::export);
        var mapInput = new InputAdapter() {
            private int lastX = -1, lastY;
            @Override public boolean mouseMoved(int x, int y) { lastX = x; lastY = y; return false; }
            private boolean dragging;
            @Override public boolean touchDown(int x, int y, int pointer, int button) {
                if (x < ControlPanel.WIDTH || pointer != 0 || button != Input.Buttons.LEFT) { return false; }
                panel.stage.setKeyboardFocus(null);
                dragging = true; lastX = x; lastY = y; return true;
            }
            @Override public boolean touchDragged(int x, int y, int pointer) {
                if (!dragging || pointer != 0) { return false; }
                view.pan(x - lastX, y - lastY); lastX = x; lastY = y; return true;
            }
            @Override public boolean touchUp(int x, int y, int pointer, int button) {
                if (!dragging || pointer != 0 || button != Input.Buttons.LEFT) { return false; }
                dragging = false; return true;
            }
            @Override public boolean scrolled(float x, float y) {
                int px = lastX >= 0 ? lastX : Gdx.input.getX(), py = lastX >= 0 ? lastY : Gdx.input.getY();
                if (px < ControlPanel.WIDTH) { return false; }
                view.zoom(px, py, y); return true;
            }
        };
        Gdx.input.setInputProcessor(new InputMultiplexer(mapInput, panel.stage));
        generate();
    }
    private void generate() {
        try { session.regenerate(panel.draft()); panel.status("Generating submitted draft..."); }
        catch (IllegalArgumentException e) { panel.status("Draft: " + e.getMessage()); }
    }
    private void export() {
        String name = panel.mapName();
        if (session.export(displayed, name)) {
            exporting = true; panel.exportEnabled(false); panel.exportStatus("Exporting " + name + "...");
        }
    }
    @Override public void render() {
        var ready = session.pollReady();
        if (ready != null) {
            if (ready.error() != null) { panel.status("Generation: " + ready.error()); }
            else {
                try {
                    view.install(ready.preview());
                    displayed = ready.preview().map;
                    panel.kits(displayed.catalog());
                    panel.displayed(displayed.settings(), ready.generationMs(), ready.prepareMs());
                    panel.exportEnabled(!exporting);
                } catch (RuntimeException e) { panel.status("Preview: " + LabSession.message(e)); }
            }
        }
        var result = session.pollExport();
        if (result != null) {
            exporting = false; panel.exportEnabled(displayed != null);
            panel.exportStatus(result.error() == null ? "Saved: maps/" + result.path().getParent().getFileName() + "/" + result.path().getFileName() : "Export: " + result.error());
        }
        Gdx.gl.glClearColor(.04f, .065f, .085f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        view.draw(); panel.draw();
    }
    @Override public void resize(int width, int height) {
        panel.resize(width, height); view.resize(ControlPanel.WIDTH, width - ControlPanel.WIDTH, height);
    }
    @Override public void dispose() {
        Gdx.input.setInputProcessor(null);
        session.close();
        panel.dispose(); view.dispose(); displayed = null;
    }
}

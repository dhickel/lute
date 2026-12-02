package io.mindspice.lute.procgenlab;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.mindspice.lute.engine.procgen.MapSettings;
import io.mindspice.lute.engine.procgen.MapSettings.Preset;
import java.util.concurrent.ThreadLocalRandom;

final class ControlPanel implements Disposable {
    static final int WIDTH = 318;
    final Stage stage = new Stage(new ScreenViewport());
    private final Skin skin = skin();
    private final Table rows = new Table();
    private final ScrollPane scroll;
    private final Label layoutLabel, effective, status, exportStatus;
    private final TextField seed, width, height, density, layout, name;
    private final TextButton overlay, export;
    private Preset preset = Preset.FOREST;
    private final SelectBox<String> biomes;
    private io.mindspice.lute.engine.procgen.ProcgenCatalog catalog;

    ControlPanel(MapView view, Runnable generate, Runnable publish) {
        rows.top().left().pad(12);
        rows.defaults().pad(2).left();
        heading("TILED   /   MAP LAB");
        heading("01   DRAFT SETTINGS");
        var presets = new Table();
        for (var p : Preset.values()) {
            var button = button(p.name(), p.name(), () -> select(p));
            presets.add(button).expandX().fillX().padRight(2).height(28);
        }
        full(presets);
        rows.add(new Label("Art kit", skin));
        biomes = new SelectBox<>(skin);
        biomes.setName("biome");
        biomes.setMaxListCount(8);
        rows.add(biomes).minWidth(0).growX().height(27).row();
        seed = field("Seed", "seed", "1");
        width = field("Width   64-512", "width", "96");
        height = field("Height   64-512", "height", "96");
        density = field("Decoration %", "density", "50");
        layoutLabel = label("", "knob");
        rows.add(layoutLabel);
        layout = input("layout", "50");
        rows.add(layout).growX().height(27).row();
        var gen = new Table();
        gen.add(button("Generate", "generate", generate)).growX().height(32).padRight(3);
        gen.add(button("Reroll + generate", "reroll", () -> {
            long next = ThreadLocalRandom.current().nextLong();
            seed.setText(Long.toString(next)); generate.run();
        })).growX().height(32);
        full(gen);
        heading("02   DISPLAYED MAP");
        effective = wrapped("Waiting for a valid map", "effective");
        status = wrapped("", "status");
        var camera = new Table();
        camera.add(button("Fit", "fit", view::fit)).growX().height(28).padRight(3);
        camera.add(button("1:1", "native", view::nativeZoom)).growX().height(28).padRight(3);
        overlay = button("Collision: off", "overlay", () -> toggle(view));
        camera.add(overlay).growX().height(28);
        full(camera);
        wrapped("Drag map to pan. Scroll to zoom at cursor.", "hint");
        heading("03   RAW SOURCE EXPORT");
        name = field("New map name", "name", "lab-map");
        export = button("Export displayed map", "export", publish);
        export.setDisabled(true);
        full(export).height(32);
        exportStatus = wrapped("Writes a new raw map; does not pack it.", "exportStatus");
        select(preset);
        scroll = new ScrollPane(rows, skin);
        scroll.setScrollingDisabled(true, false);
        scroll.setFadeScrollBars(false);
        scroll.getStyle().background = skin.newDrawable("pixel", Color.valueOf("15222aff"));
        stage.addActor(scroll);
        stage.setScrollFocus(scroll);
    }
    private void select(Preset p) {
        preset = p;
        populateBiomes();
        for (var item : Preset.values()) {
            TextButton button = rows.findActor(item.name());
            button.setText(item == p ? "[" + item.name() + "]" : item.name());
            button.setColor(item == p ? Color.valueOf("77e5c6ff") : Color.WHITE);
        }
        layoutLabel.setText(switch (p) {
            case FOREST -> "Clearing density %"; case CITY -> "Ward size %";
            case CAVE -> "Openness %"; case DUNGEON -> "Room density %";
        });
    }
    void kits(io.mindspice.lute.engine.procgen.ProcgenCatalog available) {
        if (catalog != available) { catalog = available; populateBiomes(); }
    }
    private void populateBiomes() {
        if (catalog != null) { biomes.setItems(catalog.biomes(preset).toArray(String[]::new)); }
    }
    void toggle(MapView view) { view.collision = !view.collision; overlay.setText("Collision: " + (view.collision ? "on" : "off")); }
    LabSession.Draft draft() { return new LabSession.Draft(preset, seed.getText(), width.getText(), height.getText(), density.getText(), layout.getText(), biomes.getSelected()); }
    String mapName() { return name.getText(); }
    void status(String text) { status.setText(text); }
    void displayed(MapSettings s, long generationMs, long prepareMs) {
        effective.setText(s.preset() + " / " + s.biome() + "    " + s.width() + " x " + s.height() + "\nSeed: " + s.seed() + "\nDecoration: " + s.decoration() + "%    Layout: " + s.layout() + "%");
        status("Validated in " + generationMs + " ms; preview " + prepareMs + " ms");
    }
    void exportStatus(String text) { exportStatus.setText(text); }
    void exportEnabled(boolean enabled) { export.setDisabled(!enabled); }
    void resize(int w, int h) {
        stage.getViewport().update(w, h, true);
        scroll.setBounds(0, 0, WIDTH, h);
    }
    private Label label(String text, String id) { var l = new Label(text, skin); l.setName(id); return l; }
    private Label wrapped(String text, String id) { var l = label(text, id); l.setWrap(true); full(l); return l; }
    private void heading(String text) {
        var l = new Label(text, skin); l.setColor(Color.valueOf("78e6c1ff")); full(l).padTop(10).padBottom(5);
    }
    private <T extends Actor> Cell<T> full(T actor) {
        var cell = rows.add(actor).colspan(2).growX(); rows.row(); return cell;
    }
    private TextField input(String id, String initial) { var f = new TextField(initial, skin); f.setName(id); return f; }
    private TextField field(String prompt, String id, String value) {
        rows.add(new Label(prompt, skin));
        var f = input(id, value); rows.add(f).minWidth(0).growX().height(27).row(); return f;
    }
    private TextButton button(String text, String id, Runnable action) {
        var b = new TextButton(text, skin); b.setName(id);
        b.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) { stage.setKeyboardFocus(null); action.run(); }
        });
        return b;
    }
    private static Skin skin() {
        var skin = new Skin();
        var pixel = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        try { pixel.setColor(Color.WHITE); pixel.fill(); skin.add("pixel", new Texture(pixel)); }
        finally { pixel.dispose(); }
        var font = new BitmapFont(); skin.add("font", font);
        skin.add("default", new Label.LabelStyle(font, Color.WHITE));
        var b = new TextButton.TextButtonStyle();
        b.font = font; b.fontColor = Color.WHITE;
        b.up = skin.newDrawable("pixel", Color.valueOf("334853ff"));
        b.over = skin.newDrawable("pixel", Color.valueOf("4b6472ff"));
        b.down = skin.newDrawable("pixel", Color.valueOf("576c77ff"));
        b.disabledFontColor = Color.GRAY;
        skin.add("default", b);
        var f = new TextField.TextFieldStyle(); f.font = font; f.fontColor = Color.WHITE;
        f.background = skin.newDrawable("pixel", Color.valueOf("24353fff"));
        f.focusedBackground = skin.newDrawable("pixel", Color.valueOf("37515cff"));
        f.background.setLeftWidth(5); f.focusedBackground.setLeftWidth(5);
        f.cursor = skin.newDrawable("pixel", Color.WHITE); f.selection = b.over;
        skin.add("default", f);
        var scroll = new ScrollPane.ScrollPaneStyle();
        scroll.background = f.background;
        skin.add("default", scroll);
        var list = new List.ListStyle(font, Color.WHITE, Color.WHITE, b.over);
        list.background = f.background;
        skin.add("default", new SelectBox.SelectBoxStyle(font, Color.WHITE, f.background, scroll, list));
        return skin;
    }
    void draw() { stage.getViewport().apply(); stage.act(Gdx.graphics.getDeltaTime()); stage.draw(); }
    @Override public void dispose() { stage.dispose(); skin.dispose(); }
}

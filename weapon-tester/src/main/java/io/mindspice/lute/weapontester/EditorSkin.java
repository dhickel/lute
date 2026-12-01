package io.mindspice.lute.weapontester;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.List.ListStyle;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane.ScrollPaneStyle;
import com.badlogic.gdx.scenes.scene2d.ui.SelectBox.SelectBoxStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Window.WindowStyle;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.ui.TextField.TextFieldStyle;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;

/** Small self-contained Scene2D skin; no raw or game assets needed for the editor chrome. */
final class EditorSkin {
    private EditorSkin() { }

    static Skin create() {
        var skin = new Skin();
        try (var pixel = new Pixel()) {
            var texture = new Texture(pixel.pixmap);
            skin.add("pixelTexture", texture);
            skin.add("pixel", new TextureRegion(texture));
        }
        var generator = new FreeTypeFontGenerator(Gdx.files.classpath("fonts/Cantarell-Regular.otf"));
        var params = new FreeTypeFontGenerator.FreeTypeFontParameter();
        params.size = 20;
        var font = generator.generateFont(params);
        generator.dispose();
        skin.add("font", font);
        var text = Color.valueOf("f5f8fc");
        var muted = Color.valueOf("c8d8e6");
        var disabled = Color.valueOf("a0b0bc");
        var panel = box(skin, "222c38", 0, 0);
        var normal = box(skin, "33465a", 10, 5);
        var hover = box(skin, "435b72", 10, 5);
        var active = box(skin, "2d6a81", 10, 5);
        var dark = box(skin, "141d28", 8, 5);
        skin.add("panel", panel, Drawable.class);
        skin.add("default", new Label.LabelStyle(font, text));
        skin.add("muted", new Label.LabelStyle(font, muted));
        skin.add("error", new Label.LabelStyle(font, Color.valueOf("ffae91")));
        var dialogPanel = box(skin, "33465a", 0, 0);
        dialogPanel.setTopHeight(30);
        var window = new WindowStyle(font, text, dialogPanel);
        window.stageBackground = skin.newDrawable("pixel", new Color(0, 0, 0, 0.65f));
        skin.add("default", window);

        var button = new TextButtonStyle(normal, active, null, font);
        button.over = hover;
        button.disabled = panel;
        button.fontColor = text;
        button.disabledFontColor = disabled;
        skin.add("default", button);

        var field = new TextFieldStyle(font, text, box(skin, "e5edf5", 1, 0), active, dark);
        field.focusedBackground = normal;
        field.disabledBackground = panel;
        field.disabledFontColor = disabled;
        skin.add("default", field);

        var bar = box(skin, "141d28", 5, 0);
        var knob = box(skin, "526e88", 5, 8);
        var scroll = new ScrollPaneStyle(null, null, null, bar, knob);
        skin.add("default", scroll);
        var menuScroll = new ScrollPaneStyle(scroll);
        menuScroll.background = dark;
        var list = new ListStyle(font, text, text, active);
        list.over = hover;
        var select = new SelectBoxStyle(font, text, normal, menuScroll, list);
        select.backgroundOver = hover;
        select.backgroundOpen = active;
        skin.add("default", select);
        return skin;
    }

    private static Drawable box(Skin skin, String hex, int x, int y) {
        var drawable = skin.newDrawable("pixel", Color.valueOf(hex));
        drawable.setLeftWidth(x);
        drawable.setRightWidth(x);
        drawable.setTopHeight(y);
        drawable.setBottomHeight(y);
        drawable.setMinWidth(Math.max(2 * x, 1));
        drawable.setMinHeight(2 * y);
        return drawable;
    }

    private static final class Pixel implements AutoCloseable {
        private final Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);

        Pixel() {
            pixmap.setColor(Color.WHITE);
            pixmap.fill();
        }

        @Override public void close() { pixmap.dispose(); }
    }
}

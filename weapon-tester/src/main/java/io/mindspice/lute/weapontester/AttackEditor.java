package io.mindspice.lute.weapontester;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.SelectBox;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.mindspice.lute.engine.GameCore;
import io.mindspice.lute.engine.components.Combat;
import io.mindspice.lute.engine.components.Facing;
import io.mindspice.lute.engine.data.json.AttackAnimKey;
import io.mindspice.lute.engine.data.json.WeaponsData.WeaponData.BoundsType;
import io.mindspice.lute.engine.data.json.WeaponsData.WeaponData.CollisionType;
import io.mindspice.lute.engine.systems.AttackRehearsal;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/** Scene2D authoring controls; the mounted rehearsal owns all gameplay and fixed-tick state. */
final class AttackEditor implements Disposable {
    private static final int HEADER = 79;
    private static final int FOOTER = 132;

    private final Path source;
    private final Stage stage = new Stage(new ScreenViewport());
    private final Skin skin = EditorSkin.create();
    private final Table root = new Table();
    private final Table inspector = new Table();
    private final Table form = new Table();
    private final Table selectors = new Table();
    private final ScrollPane scroll = new ScrollPane(inspector, skin);
    private final Map<String, Supplier<String>> fields = new LinkedHashMap<>();
    private final SelectBox<String> weapon = select("weapon");
    private final SelectBox<WeaponFile.Slot> slot = select("slot", WeaponFile.Slot.values());
    private final SelectBox<Facing.Direction> facing = select("facing", Facing.Direction.values());
    private final TextButton replay = button("replay", "Replay", this::replay);
    private final TextButton play = button("play", "Play", this::togglePlayback);
    private final TextButton step = button("step", "Step", this::step);
    private final TextButton loop = button("loop", "Loop: Off", this::toggleLoop);
    private final TextButton debug = button("debug", "Hitboxes: On", this::toggleDebug);
    private final TextButton save = button("save", "Save raw", this::save);
    private final Label validity = label("validation", "Loading runtime arena...", "muted");
    private final ScrollPane statusScroll = new ScrollPane(validity, skin);
    private final Label frame = label("frame", "", "default");
    private final Label take = label("take", "No take yet", "default");
    private final Label count = label("count", "", "muted");
    private final Label behavior = label("behavior", "", "muted");
    private final Label sourceNote = label("source", "", "muted");
    private final Table preview = new Table();
    private final Table sidebar = new Table();

    private WeaponFile file;
    private AttackRehearsal lab;
    private TextField drawTicks;
    private AttackRehearsal.Replay activeTake;
    private WeaponFile.Candidate checkedCandidate;
    private AttackRehearsal.Replay checkedReplay;
    private String sourceMessage;
    private boolean validating;
    private boolean rebuilding;
    private boolean draftMatchesTake;

    AttackEditor(Path source) {
        this.source = source;
        var transport = new Table();
        transport.defaults().height(33).padRight(6);
        transport.add(replay);
        transport.add(play);
        transport.add(step);
        transport.add(loop);
        transport.add(debug);
        var header = new Table();
        header.pad(9, 12, 8, 6).left();
        header.add(new Label("WEAPON ATTACK LAB", skin)).left().row();
        header.add(transport).left().padTop(6);
        var footer = new Table();
        footer.setBackground(skin.getDrawable("panel"));
        footer.pad(8, 12, 8, 12).top();
        footer.defaults().growX().left().padBottom(3);
        footer.add(take).row();
        footer.add(frame).row();
        // Keep long errors inside the status strip without covering the preview or pushing the take offscreen.
        footer.add(statusScroll).grow().minSize(0).padBottom(0);
        configureScroll(statusScroll);
        preview.add(header).growX().height(HEADER).row();
        preview.add().grow().row();
        preview.add(footer).growX().height(FOOTER);

        var commands = new Table();
        commands.pad(8, 12, 8, 12);
        commands.add(new Label("Draft", skin)).expandX().left();
        commands.add(button("reload", "Reload raw", this::reload)).height(33).padRight(6);
        commands.add(save).height(33);
        sidebar.setBackground(skin.getDrawable("panel"));
        sidebar.add(commands).growX().row();
        sidebar.add(scroll).grow();
        configureScroll(scroll);
        stage.setScrollFocus(scroll);
        inspector.pad(6, 12, 14, 16).top();
        inspector.defaults().growX().left().padBottom(8);
        inspector.add(sourceNote).row();
        inspector.add(selectors).row();
        inspector.add(form);

        root.setFillParent(true);
        root.add(preview).grow();
        root.add(sidebar).growY().width(410);
        stage.addActor(root);
        onChange(weapon, this::rebuildForm);
        onChange(slot, this::rebuildForm);
        onChange(facing, this::invalidateDraft);
        reload();
        updateTransport();
    }

    Stage stage() { return stage; }

    void mount(AttackRehearsal lab) {
        this.lab = lab;
        invalidateDraft();
    }

    void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
        // Fit the production camera into the unobscured pane between the toolbar and status strip.
        int sidebarWidth = Math.clamp(width / 3, 370, 440);
        root.getCell(sidebar).width(sidebarWidth);
        root.invalidateHierarchy();
        var viewport = GameCore.INSTANCE.getViewport();
        viewport.update(Math.max(0, width - sidebarWidth), Math.max(0, height - HEADER - FOOTER));
        viewport.setScreenY(viewport.getScreenY() + FOOTER);
    }

    void render(float delta) {
        if (validating) { validateDraft(); }
        updateTransport();
        stage.act(delta);
        stage.getViewport().apply();
        stage.draw();
    }

    @Override public void dispose() {
        stage.dispose();
        skin.dispose();
    }

    private void reload() {
        String previous = weapon.getSelected();
        file = null;
        sourceMessage = null;
        try {
            file = WeaponFile.load(source);
            sourceNote.setText("Switching weapon or slot discards unsaved edits.");
        } catch (IOException e) {
            sourceNote.setText(source.toString());
            String help = e instanceof NoSuchFileException
                ? "Provision the raw source and click Reload raw."
                : "Correct the raw source and click Reload raw.";
            sourceMessage = "Cannot open raw weapons.json. " + help + "\n" + message(e);
        }
        selectors.clearChildren();
        rebuilding = true;
        weapon.setItems(file == null ? new Array<>() : new Array<>(file.ids().toArray(String[]::new)));
        if (file != null && !file.ids().isEmpty()) {
            if (previous != null && file.ids().contains(previous)) { weapon.setSelected(previous); }
            row(selectors, "Weapon", weapon);
            row(selectors, "Attack slot", slot);
            row(selectors, "Start facing", facing);
        }
        rebuilding = false;
        rebuildForm();
        scroll.setScrollY(0);
    }

    private void rebuildForm() {
        if (rebuilding) { return; }
        stage.unfocus(form);
        form.clearChildren();
        fields.clear();
        drawTicks = null;
        if (file != null && weapon.getSelected() != null) {
            var authored = file.attack(weapon.getSelected(), slot.getSelected());
            boolean melee = authored.collisionType() == CollisionType.MELEE;
            section(melee ? "MELEE TIMING" : "PROJECTILE TIMING");
            file.form(weapon.getSelected(), slot.getSelected()).forEach((key, value) -> {
                if (key.equals("bounds/type")) { section("MELEE BOUNDS  /  PIXELS"); }
                switch (key) {
                    case "animation/anim_key" -> choice(key, value,
                        Arrays.stream(AttackAnimKey.values()).filter(a -> (a != AttackAnimKey.SHOT) == melee)
                            .map(AttackAnimKey::dataKey).toArray(String[]::new));
                    case "bounds/type" -> choice(key, value,
                        Arrays.stream(BoundsType.values()).map(Enum::name).toArray(String[]::new));
                    default -> {
                        var input = text(key, value);
                        fields.put(key, input::getText);
                        row(form, caption(key), input);
                    }
                }
                if (key.equals("stats/hit_frame")) {
                    if (!melee) {
                        drawTicks = text("draw-ticks", "24");
                        row(form, "Hold to draw (ticks)", drawTicks);
                    }
                    form.add(count).colspan(2).growX().padTop(6).row();
                    form.add(behavior).colspan(2).growX().padBottom(8).row();
                }
            });
        }
        invalidateDraft();
    }

    private void choice(String key, String value, String[] options) {
        var box = select(key, options);
        box.setSelected(value);
        fields.put(key, box::getSelected);
        onChange(box, this::invalidateDraft);
        row(form, caption(key), box);
    }

    private void invalidateDraft() {
        if (lab != null) {
            lab.setPaused(true);
            lab.setLooping(false);
        }
        loop.setDisabled(true);
        checkedCandidate = null;
        checkedReplay = null;
        draftMatchesTake = false;
        replay.setDisabled(true);
        save.setDisabled(true);
        validating = true;
    }

    private void validateDraft() {
        validating = false;
        count.setText("");
        if (sourceMessage != null) {
            status(sourceMessage, true);
            return;
        }
        if (lab == null) {
            status("Loading runtime arena...", false);
            return;
        }
        if (fields.isEmpty()) {
            status("No weapons found in raw weapons.json.", true);
            return;
        }
        try {
            String id = weapon.getSelected();
            var selectedSlot = slot.getSelected();
            var attackSlot = Combat.AttackSlot.valueOf(selectedSlot.name());
            var direction = facing.getSelected();
            var values = new LinkedHashMap<String, String>();
            fields.forEach((key, read) -> values.put(key, read.get()));
            behavior.setText(switch (values.get("animation/anim_key")) {
                case "twirl" -> "Twirl spins clockwise through all four facings. The sensor is live from frame 0; hit_frame does not delay it.";
                case "lunge" -> "Lunge moves in the start facing with a live sensor after its faster windup.";
                case "shot" -> "Shot holds primary input, then releases an arrow. It has no melee bounds; the authored hit frame does not trigger release.";
                default -> "Frame cues are zero-based. Bounds are logical-local pixels, Y up.";
            });
            var candidate = file.candidate(id, selectedSlot, values);
            var prepared = lab.prepare(candidate.data());
            count.setText("Loaded clip: " + prepared.frameCount(id, attackSlot, direction) + " frames (" + direction + ")");
            var spawn = lab.spawnPose();
            var request = new AttackRehearsal.Replay(candidate.data(), id, attackSlot,
                new AttackRehearsal.Pose(spawn.centerX(), spawn.centerY(), direction), drawDuration());
            checkedCandidate = candidate;
            checkedReplay = request;
            draftMatchesTake = request.equals(activeTake);
            replay.setDisabled(false);
            loop.setDisabled(false);
            save.setDisabled(false);
            status("Ready. Replay resets; Loop repeats.", false);
        } catch (IllegalArgumentException e) {
            status(message(e), true);
        }
    }

    private int drawDuration() {
        if (drawTicks == null) { return 0; }
        try {
            int ticks = Integer.parseInt(drawTicks.getText());
            if (ticks > 0) { return ticks; }
        } catch (NumberFormatException ignored) { }
        throw new IllegalArgumentException("Hold to draw must be a positive whole number of ticks.");
    }

    private boolean replay() {
        if (checkedReplay == null) { return false; }
        try {
            lab.replay(checkedReplay);
            lab.setPaused(true);
            activeTake = checkedReplay;
            draftMatchesTake = true;
            status("Take reset from the validated draft.", false);
            updateTransport();
            return true;
        } catch (IllegalArgumentException e) {
            status("Replay failed: " + message(e), true);
            return false;
        }
    }

    private void save() {
        if (checkedCandidate == null) { return; }
        try {
            file = file.save(checkedCandidate);
            invalidateDraft();
            validateDraft();
            status("Saved raw weapons.json. Generated assets were not changed.", false);
        } catch (IOException e) {
            invalidateDraft();
            // A stale or inaccessible baseline needs a successful reload before another save or preview.
            sourceMessage = "Save failed: " + message(e);
            status(sourceMessage, true);
        }
    }

    private void toggleLoop() {
        if (lab.isLooping()) {
            lab.setLooping(false);
            status("Loop off. This take will not restart.", false);
        } else if (replay()) {
            lab.setLooping(true);
            lab.setPaused(false);
            status("Loop on. Each attack restarts from the selected pose.", false);
        }
        updateTransport();
    }

    private void togglePlayback() {
        lab.setPaused(!lab.isPaused());
        updateTransport();
    }

    private void step() { lab.step(); }

    private void toggleDebug() {
        lab.setPhysicsDebug(!lab.isPhysicsDebug());
        updateTransport();
    }

    private void updateTransport() {
        play.setDisabled(activeTake == null);
        step.setDisabled(activeTake == null || !lab.isPaused());
        debug.setDisabled(lab == null);
        if (lab == null) { return; }
        play.setText(lab.isPaused() ? "Play" : "Pause");
        debug.setText(lab.isPhysicsDebug() ? "Hitboxes: On" : "Hitboxes: Off");
        loop.setText(lab.isLooping() ? "Loop: On" : "Loop: Off");
        var current = lab.frame();
        take.setText(activeTake == null ? "No take yet" : activeTake.weaponId() + " / " + activeTake.slot()
            + "  |  " + (!draftMatchesTake ? "previous draft" : lab.isPaused() ? "Paused" : "Playing"));
        frame.setText("Tick " + current.tick() + "   " + current.animationAction() + " frame " + current.animationFrame()
            + "   " + current.pose().facing() + "\n" + (current.drawing() ? "Drawing" : current.attacking() ? "Attacking" : "Idle")
            + "   |   Sensor: " + (current.sensorLive() ? "live" : "off") + "   |   Arrows: " + current.arrowsInFlight());
    }

    private void status(String text, boolean error) {
        validity.setStyle(skin.get(error ? "error" : "muted", Label.LabelStyle.class));
        validity.setText(text);
        statusScroll.setScrollY(0);
        statusScroll.updateVisualScroll();
    }

    private void configureScroll(ScrollPane pane) {
        pane.setScrollingDisabled(true, false);
        pane.setFadeScrollBars(false);
        pane.addListener(new InputListener() {
            @Override public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                if (pointer != -1) { return; }
                if (stage.getScrollFocus() instanceof SelectBox.SelectBoxScrollPane<?> menu
                    && menu.getList().isTouchable()) { return; }
                stage.setScrollFocus(pane);
            }
        });
    }

    private static String message(Exception e) {
        String text = e.getMessage();
        return text == null ? e.getClass().getSimpleName() : text.lines().findFirst().orElse("");
    }

    private void section(String title) {
        form.add(new Label(title, skin)).colspan(2).left().padTop(8).padBottom(6).row();
    }

    private void row(Table table, String title, Actor control) {
        var label = new Label(title, skin);
        label.setWrap(true);
        table.add(label).width(156).left().padRight(8);
        table.add(control).growX().minWidth(0).height(34).padBottom(4).row();
    }

    private static String caption(String field) {
        return switch (field) {
            case "animation/anim_key" -> "Animation";
            case "animation/speed" -> "Speed multiplier";
            case "animation/frame_interval" -> "Seconds / frame";
            case "animation/sound_frame" -> "Sound frame";
            case "stats/hit_frame" -> "Hit frame";
            case "bounds/type" -> "Shape";
            default -> field.substring("bounds/".length()).replace("offset_", "Offset ").replace('/', ' ');
        };
    }

    private Label label(String name, String text, String style) {
        var label = new Label(text, skin, style);
        label.setWrap(true);
        label.setName(name);
        return label;
    }

    private TextField text(String name, String value) {
        var field = new TextField(value, skin);
        field.setName(name);
        field.setProgrammaticChangeEvents(true);
        onChange(field, this::invalidateDraft);
        return field;
    }

    @SafeVarargs private final <T> SelectBox<T> select(String name, T... values) {
        var box = new SelectBox<T>(skin) {
            @Override protected void onHide(Actor popup) {
                // A fading ScrollPane still intercepts clicks on the controls beneath it.
                popup.remove();
            }
        };
        box.setName(name);
        box.setItems(values);
        return box;
    }

    private TextButton button(String name, String title, Runnable action) {
        var button = new TextButton(title, skin);
        button.setName(name);
        onChange(button, () -> { if (!button.isDisabled()) { action.run(); } });
        return button;
    }

    private static void onChange(Actor actor, Runnable action) {
        actor.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor target) { action.run(); }
        });
    }
}

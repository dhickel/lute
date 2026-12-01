package io.mindspice.lute.weapontester;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Dialog;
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
import io.mindspice.lute.engine.data.json.Knockback;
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

import static io.mindspice.lute.weapontester.WeaponFile.DAMAGE;
import static io.mindspice.lute.weapontester.WeaponFile.DAMAGE_MAX;
import static io.mindspice.lute.weapontester.WeaponFile.DAMAGE_MIN;

/** Scene2D authoring controls; the mounted rehearsal owns all gameplay and fixed-tick state. */
final class AttackEditor implements Disposable {
    private static final int HEADER = 79;
    private static final int FOOTER = 132;

    private enum DamageFormat { Scalar, Range }
    private enum DraftDecision { SAVE, DISCARD, CANCEL }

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
    private SelectBox<DamageFormat> damageFormat;
    private String formWeapon;
    private WeaponFile.Slot formSlot;
    private boolean navigationPending;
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
        commands.add(button("reload", "Reload raw", () -> requestNavigation(this::reload))).height(33).padRight(6);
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
        guardSelection(weapon, () -> formWeapon);
        guardSelection(slot, () -> formSlot);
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
            sourceNote.setText("Save writes raw data only. Unsaved edits stay in this draft.");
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
        damageFormat = null;
        formWeapon = weapon.getSelected();
        formSlot = slot.getSelected();
        if (file != null && formWeapon != null) {
            var authored = file.attack(formWeapon, formSlot);
            boolean melee = authored.collisionType() == CollisionType.MELEE;
            section(melee ? "MELEE TIMING" : "PROJECTILE TIMING");
            var values = file.form(formWeapon, formSlot);
            values.forEach((key, value) -> {
                if (key.equals("bounds/type")) { section("MELEE BOUNDS  /  PIXELS"); }
                switch (key) {
                    case "animation/anim_key" -> choice(key, value,
                        Arrays.stream(AttackAnimKey.values()).filter(a -> (a != AttackAnimKey.SHOT) == melee)
                            .map(AttackAnimKey::dataKey).toArray(String[]::new));
                    case "bounds/type" -> choice(key, value,
                        Arrays.stream(BoundsType.values()).map(Enum::name).toArray(String[]::new));
                    case "stats/knockback/direction" -> choice(key, value,
                        Arrays.stream(Knockback.Direction.values()).map(Enum::name).toArray(String[]::new));
                    case DAMAGE, DAMAGE_MIN -> {
                        section("ATTACK STATS");
                        addDamageControls(values);
                    }
                    case DAMAGE_MAX -> { } // Both endpoints are shown by the damage controls.
                    default -> {
                        var input = text(key, value);
                        fields.put(key, input::getText);
                        row(form, caption(key), input);
                    }
                }
                if (key.equals("animation/sound_frame")) {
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

    private void addDamageControls(Map<String, String> values) {
        boolean authoredRange = values.containsKey(DAMAGE_MIN);
        String base = values.get(authoredRange ? DAMAGE_MIN : DAMAGE);
        damageFormat = select("damage-format", DamageFormat.values());
        damageFormat.setSelected(authoredRange ? DamageFormat.Range : DamageFormat.Scalar);
        row(form, "Damage format", damageFormat);
        var scalar = new Table();
        var range = new Table();
        addDamageField(scalar, DAMAGE, base);
        addDamageField(range, DAMAGE_MIN, base);
        addDamageField(range, DAMAGE_MAX, values.getOrDefault(DAMAGE_MAX, base));
        var damageRows = form.add(authoredRange ? range : scalar).colspan(2).growX();
        form.row();
        onChange(damageFormat, () -> {
            stage.unfocus(damageRows.getActor());
            damageRows.setActor(damageFormat.getSelected() == DamageFormat.Range ? range : scalar);
            form.invalidateHierarchy();
            invalidateDraft();
        });
    }

    private void addDamageField(Table table, String key, String value) {
        var input = text(key, value);
        fields.put(key, input::getText);
        row(table, caption(key), input);
    }

    private Map<String, String> draftValues() {
        var values = new LinkedHashMap<String, String>();
        boolean range = damageFormat.getSelected() == DamageFormat.Range;
        fields.forEach((key, read) -> {
            if (!(range ? key.equals(DAMAGE) : key.equals(DAMAGE_MIN) || key.equals(DAMAGE_MAX))) {
                values.put(key, read.get());
            }
        });
        return values;
    }

    private boolean hasUnsavedDraft() {
        if (fields.isEmpty()) { return false; }
        try {
            return file.candidate(formWeapon, formSlot, draftValues()).hasChanges();
        } catch (IllegalArgumentException e) {
            // Invalid authored input is still a draft, even though it cannot be saved.
            return true;
        }
    }

    private <T> void guardSelection(SelectBox<T> box, Supplier<T> committed) {
        box.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor target) {
                T requested = box.getSelected();
                if (rebuilding || requested == null || requested.equals(committed.get())) { return; }
                if (!navigationPending && !hasUnsavedDraft()) {
                    rebuildForm();
                    return;
                }
                event.cancel();
                if (navigationPending) { return; }
                navigationPending = true;
                // The popup clears the selection before firing on mouse clicks, so cancel alone can
                // restore an empty selection. Repair it after libGDX finishes rollback and closes the popup.
                stage.addAction(Actions.run(() -> {
                    rebuilding = true;
                    weapon.setSelected(formWeapon);
                    slot.setSelected(formSlot);
                    rebuilding = false;
                    confirmNavigation(() -> {
                        rebuilding = true;
                        box.setSelected(requested);
                        rebuilding = false;
                        rebuildForm();
                    });
                }));
            }
        });
    }

    private void requestNavigation(Runnable navigate) {
        if (navigationPending) { return; }
        if (hasUnsavedDraft()) {
            navigationPending = true;
            confirmNavigation(navigate);
        } else {
            navigate.run();
        }
    }

    private void confirmNavigation(Runnable navigate) {
        if (validating) { validateDraft(); }
        var detail = label("draft-dialog-error", "", "error");
        var saveDraft = new TextButton("Save", skin);
        saveDraft.setName("draft-save");
        saveDraft.setDisabled(checkedCandidate == null);
        if (saveDraft.isDisabled()) { detail.setText(validity.getText()); }
        var dialog = new Dialog("Unsaved draft", skin) {
            @Override protected void result(Object result) {
                if (result == DraftDecision.SAVE && !save()) {
                    detail.setText(validity.getText());
                    pack();
                    centerDialog(this);
                    cancel();
                    return;
                }
                navigationPending = false;
                if (result != DraftDecision.CANCEL) { navigate.run(); }
            }

            @Override public void hide() { hide(null); }
        };
        dialog.setName("draft-dialog");
        dialog.getTitleTable().padLeft(12);
        dialog.getContentTable().pad(14).defaults().width(420).left();
        dialog.getContentTable().add(label("draft-dialog-message",
            "Save authored changes before leaving this draft?", "default")).row();
        dialog.getContentTable().add(detail).padTop(6);
        dialog.getButtonTable().pad(0, 12, 12, 12).defaults().width(100).height(34).pad(4);
        dialog.button(saveDraft, DraftDecision.SAVE);
        var discardDraft = new TextButton("Discard", skin);
        discardDraft.setName("draft-discard");
        dialog.button(discardDraft, DraftDecision.DISCARD);
        var cancelDraft = new TextButton("Cancel", skin);
        cancelDraft.setName("draft-cancel");
        dialog.button(cancelDraft, DraftDecision.CANCEL);
        dialog.key(Input.Keys.ESCAPE, DraftDecision.CANCEL);
        dialog.show(stage, null);
        centerDialog(dialog);
    }

    private void centerDialog(Dialog dialog) {
        dialog.setPosition(Math.round((stage.getWidth() - dialog.getWidth()) / 2),
            Math.round((stage.getHeight() - dialog.getHeight()) / 2));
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
            String id = formWeapon;
            var selectedSlot = formSlot;
            var attackSlot = Combat.AttackSlot.valueOf(selectedSlot.name());
            var direction = facing.getSelected();
            var values = draftValues();
            behavior.setText(switch (values.get("animation/anim_key")) {
                case "twirl" -> "Twirl spins clockwise through all four facings. The sensor is live from frame 0; hit_frame does not delay it.";
                case "lunge" -> "Lunge moves in the start facing with a live sensor after its faster windup.";
                case "shot" -> "Shot holds primary input, then releases an arrow. It has no melee bounds; the authored hit frame does not trigger release.";
                default -> "Frame cues are zero-based. Bounds are logical-local pixels, Y up.";
            });
            var candidate = file.candidate(id, selectedSlot, values);
            var prepared = lab.prepare(candidate.data());
            count.setText("Loaded clip: " + prepared.frameCount(id, attackSlot, direction) + " frames (" + direction + ")");
            // Draw duration is a preview input, not part of the authored save.
            checkedCandidate = candidate;
            save.setDisabled(false);
            var spawn = lab.spawnPose();
            var request = new AttackRehearsal.Replay(candidate.data(), id, attackSlot,
                new AttackRehearsal.Pose(spawn.centerX(), spawn.centerY(), direction), drawDuration());
            checkedReplay = request;
            draftMatchesTake = request.equals(activeTake);
            replay.setDisabled(false);
            loop.setDisabled(false);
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

    private boolean save() {
        if (validating) { validateDraft(); }
        if (checkedCandidate == null) { return false; }
        try {
            file = file.save(checkedCandidate);
            invalidateDraft();
            validateDraft();
            if (checkedReplay != null) {
                status("Saved raw weapons.json. Generated assets were not changed.", false);
            } else {
                status("Saved raw weapons.json. Preview unavailable: " + validity.getText(), true);
            }
            return true;
        } catch (IOException e) {
            status("Save failed: " + message(e), true);
            return false;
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
            case DAMAGE -> "Damage";
            case DAMAGE_MIN -> "Minimum damage";
            case DAMAGE_MAX -> "Maximum damage";
            case "stats/hit_frame" -> "Hit frame";
            case "stats/cost" -> "Stamina cost (not used in combat)";
            case "stats/cooldown_seconds" -> "Cooldown (s)";
            case "stats/knockback/speed_px_s" -> "Knockback (px/s)";
            case "stats/knockback/direction" -> "Knockback direction";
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

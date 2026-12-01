package io.mindspice.lute.weapontester;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.glutils.HdpiUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.SelectBox;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.utils.ScreenUtils;
import io.mindspice.lute.engine.GameCore;
import io.mindspice.lute.engine.components.Animation2D;
import io.mindspice.lute.engine.components.Combat;
import io.mindspice.lute.engine.components.Facing;
import io.mindspice.lute.engine.components.Loadout;
import io.mindspice.lute.engine.components.Physic;
import io.mindspice.lute.engine.components.Player;
import io.mindspice.lute.engine.components.Transform;
import io.mindspice.lute.engine.data.json.AttackAnimKey;
import io.mindspice.lute.engine.data.json.AttackDamage;
import io.mindspice.lute.engine.data.json.Knockback;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Tag("gl")
final class WeaponEditorGlTest {
    private static final Family PLAYER = Family.all(Player.class).get();
    private static final Path GENERATED = Path.of("data/weapons.json").toAbsolutePath();
    @TempDir Path temp;

    @Test void desktopEditorUsesProductionRenderingCombatAndRawSave() throws Exception {
        Path raw = temp.resolve("long-authoring-workspace-".repeat(7)).resolve("data/weapons.json");
        Files.createDirectories(raw.getParent());
        byte[] generated = Files.readAllBytes(GENERATED);
        // LWJGL's desktop application owns process-global GLFW callbacks. Run the scenarios in one context.
        exercise(raw, ui -> {
            rawSaveAndValidation(ui, raw, generated);
            Files.write(raw, generated);
            ui.click("reload");
            ui.checkPreviewSize();
            draftNavigation(ui, raw, generated);
            meleePlayback(ui);
            projectilePlayback(ui);
            loopPlayback(ui, false);
            loopPlayback(ui, true);
        });
    }

    private void meleePlayback(EditorDriver ui) {
        ui.selectAttack(AttackAnimKey.LUNGE, WeaponFile.Slot.SECONDARY, Facing.Direction.RIGHT);
        for (var direction : Facing.Direction.values()) {
            ui.choose(ui.<SelectBox<Facing.Direction>>actor("facing"), direction);
            var anim = Animation2D.MAPPER.get(ui.player());
            var atlas = GameCore.INSTANCE.getAssetService().get(TextureAtlas.class, anim.getAtlasId());
            int frames = atlas.findRegions(anim.regionKey(AttackAnimKey.LUNGE.atlasKey(), direction)).size;
            assertTrue(frames > 0);
            assertEquals("Loaded clip: " + frames + " frames (" + direction + ")", ui.text("count"));
            ui.click("replay");
            assertEquals(direction, Facing.MAPPER.get(ui.player()).getDirection());
        }
        ui.choose(ui.<SelectBox<Facing.Direction>>actor("facing"), Facing.Direction.RIGHT);
        ui.click("replay");
        assertEquals(0, ui.tick());
        var start = ui.position();
        var before = ui.pixels();
        ui.click("debug");
        ui.draw();
        assertFalse(Arrays.equals(before, ui.pixels()), "Debug toggle changes actual viewport pixels");
        assertEquals(0, ui.tick(), "Paused render and debug toggle must not advance the take");

        var still = ui.playerPixels();
        var first = ui.traceMelee();
        assertFalse(Arrays.equals(still, ui.playerPixels()), "A stepped attack changes the visible player crop with debug off");
        assertTrue(first.stream().anyMatch(f -> f.sensor && f.x > start.x && f.facing == Facing.Direction.RIGHT),
            "The native lunge body moves forward while its sensor is live");
        int held = ui.tick();
        var playerPosition = ui.position();
        for (int i = 0; i < 4; i++) { ui.draw(); }
        assertEquals(held, ui.tick());
        assertEquals(playerPosition, ui.position());
        ui.click("replay");
        assertEquals(start, ui.position());
        assertEquals(first, ui.traceMelee(), "Reset repeats the stepped take from the spawn pose");

        ui.selectAttack(AttackAnimKey.TWIRL, WeaponFile.Slot.SECONDARY, Facing.Direction.UP);
        assertTrue(ui.text("behavior").contains("live from frame 0"));
        ui.click("replay");
        var spinStart = ui.position();
        var spin = ui.traceMelee();
        assertTrue(spin.getFirst().sensor, "Twirl starts with a live native sensor on the first tick");
        var liveFacings = spin.stream().filter(Sample::sensor).map(Sample::facing).distinct().toList();
        assertEquals(List.of(Facing.Direction.UP, Facing.Direction.RIGHT, Facing.Direction.DOWN, Facing.Direction.LEFT),
            liveFacings, "The live sensor follows the clockwise turn from the selected facing");
        assertEquals(spinStart, ui.position(), "Twirl rotates without a lunge drive");

        ui.click("replay");
        ui.click("play");
        assertTrue(ui.button("step").isDisabled());
        assertEquals("Pause", ui.button("play").getText().toString());
        for (int i = 0; i < 120 && ui.tick() == 0; i++) { ui.draw(); }
        assertTrue(ui.tick() > 0, "Play advances the production clock without Step");
        ui.click("play");
        int paused = ui.tick();
        ui.draw();
        assertEquals(paused, ui.tick());
    }

    private void projectilePlayback(EditorDriver ui) {
        ui.selectAttack(AttackAnimKey.SHOT, WeaponFile.Slot.PRIMARY, Facing.Direction.LEFT);
        for (String key : WeaponFile.BOUNDS_FIELDS) { assertNull(ui.find(key), key); }
        var draw = ui.<TextField>actor("draw-ticks");
        ui.type(draw, "0");
        ui.draw();
        assertTrue(ui.button("replay").isDisabled());
        assertTrue(ui.button("loop").isDisabled());
        assertFalse(ui.button("save").isDisabled(), "Preview-only errors do not block authored saves");
        ui.type(draw, "8");
        ui.draw();
        ui.click("replay");
        assertEquals(Facing.Direction.LEFT, Facing.MAPPER.get(ui.player()).getDirection());
        for (int i = 0; i < 8; i++) {
            ui.step();
            assertTrue(ui.text("frame").contains("Drawing"));
            assertTrue(ui.text("frame").contains("Arrows: 0"));
            assertNull(Combat.MAPPER.get(ui.player()).getSensor());
        }
        ui.draw();
        assertEquals(8, ui.tick(), "Paused rendering does not release the held shot");
        ui.step();
        assertFalse(ui.text("frame").contains("Drawing"));
        assertTrue(ui.text("frame").contains("Arrows: 1"));
        assertNull(Combat.MAPPER.get(ui.player()).getSensor());
        ui.click("replay");
        ui.draw();
        assertEquals(0, ui.tick());
        assertTrue(ui.text("frame").contains("Arrows: 0"));
    }

    private void loopPlayback(EditorDriver ui, boolean bow) {
        ui.selectAttack(bow ? AttackAnimKey.SHOT : AttackAnimKey.LUNGE,
            bow ? WeaponFile.Slot.PRIMARY : WeaponFile.Slot.SECONDARY, Facing.Direction.RIGHT);
        if (bow) { ui.type(ui.actor("draw-ticks"), "8"); }
        ui.draw();
        ui.click("replay");
        var clean = ui.loopFrame();
        var opening = new ArrayList<LoopFrame>();
        opening.add(clean);
        for (int i = 0; i < 4; i++) {
            ui.step();
            opening.add(ui.loopFrame());
        }
        String off = ui.button("loop").getText().toString();
        ui.click("loop");
        String on = ui.button("loop").getText().toString();
        assertEquals("Loop: Off", off);
        assertEquals("Loop: On", on);
        assertEquals(clean, ui.loopFrame(), "Loop On must discard the partially stepped take");
        assertTrue(ui.button("step").isDisabled());

        int wraps = 0;
        boolean performed = false;
        int previous = 0;
        for (int i = 0; i < 1600 && wraps < 2; i++) {
            ui.draw();
            var frame = ui.loopFrame();
            if (frame.tick() < previous) {
                assertTrue(performed, "Each cycle must perform the attack before repeating");
                assertTrue(frame.tick() < opening.size(), "Repeat returns to the opening ticks");
                assertEquals(opening.get(frame.tick()), frame, "Repeat restores the clean pose and combat state");
                assertTrue(ui.button("step").isDisabled());
                wraps++;
                performed = false;
            }
            performed |= bow ? frame.status().contains("Arrows: 1") : frame.sensor() && frame.pos().x > clean.pos().x;
            previous = frame.tick();
        }
        assertEquals(2, wraps, "Playing Loop must repeat automatically");
        ui.click("replay");
        ui.draw();
        assertEquals(clean, ui.loopFrame());
        assertFalse(ui.button("step").isDisabled());
        assertEquals(on, ui.button("loop").getText().toString(), "Replay preserves Loop");
        var field = ui.<TextField>actor(bow ? "draw-ticks" : "stats/hit_frame");
        ui.type(field, bow ? "9" : field.getText().equals("0") ? "1" : "0");
        ui.draw();
        assertEquals(off, ui.button("loop").getText().toString(), "Editing turns Loop off");
        ui.click("reload");
        if (!bow) {
            ui.resolveDraft("discard");
        } else {
            assertNull(ui.find("draft-dialog"), "Reload does not guard preview-only draw edits");
        }
    }

    private void rawSaveAndValidation(EditorDriver ui, Path raw, byte[] generated) throws Exception {
        assertTrue(ui.text("validation").contains("Cannot open raw weapons.json"));
        var status = ui.<Label>actor("validation");
        assertTrue(ui.bounds(status).y >= 0 || status.getParent() instanceof ScrollPane,
            "A long source error must be inside the window or clipped in a scrollable pane");
        ui.assertDraftBlocked();
        assertFalse(Files.exists(raw), "Opening the editor must not provision a raw file");

        Files.write(raw, generated);
        ui.click("reload");
        ui.selectAttack(AttackAnimKey.LUNGE, WeaponFile.Slot.SECONDARY, Facing.Direction.DOWN);
        for (String key : WeaponFile.BOUNDS_FIELDS) { assertNotNull(ui.find(key), key); }
        ui.checkBoundsScroll();
        String id = ui.<SelectBox<String>>actor("weapon").getSelected();
        var speed = ui.<TextField>actor("animation/speed");
        var cue = ui.<TextField>actor("stats/hit_frame");
        String initialCue = cue.getText();
        String initialSpeed = speed.getText();
        ui.click("replay");
        ui.step();
        int activeTick = ui.tick();

        ui.type(speed, "not a number");
        ui.assertDraftBlocked();
        assertTrue(ui.text("validation").contains("finite float"));
        speed.setText(initialSpeed);
        cue.setText(Integer.toString(Integer.MAX_VALUE));
        ui.assertDraftBlocked();
        assertTrue(ui.text("validation").contains("too few frames"), ui.text("validation"));
        assertEquals(activeTick, ui.tick());
        assertEquals(Integer.parseInt(initialCue), Loadout.MAPPER.get(ui.player()).getWeapon().secondary().hitFrame());
        assertArrayEquals(generated, Files.readAllBytes(raw));

        // A distinct, valid authored value, independent of the shipped tuning.
        String editedCue = initialCue.equals("0") ? "1" : "0";
        cue.setText(editedCue);
        ui.draw();
        ui.click("replay");
        assertEquals(Integer.parseInt(editedCue), Loadout.MAPPER.get(ui.player()).getWeapon().secondary().hitFrame());
        assertArrayEquals(generated, Files.readAllBytes(raw), "Replay must not save the prepared draft");
        ui.step();
        var active = Loadout.MAPPER.get(ui.player()).getWeapon();
        var stepped = ui.position();
        ui.type(cue, initialCue);
        ui.draw();
        assertTrue(ui.text("take").contains("previous draft"), ui.text("take"));
        ui.click("save");
        assertArrayEquals(generated, Files.readAllBytes(raw), "Saving a no-op draft must not save the active take");
        assertSame(active, Loadout.MAPPER.get(ui.player()).getWeapon());
        assertEquals(stepped, ui.position());
        assertEquals(1, ui.tick());
        ui.type(cue, editedCue);
        ui.draw();
        assertFalse(ui.text("take").contains("previous draft"));
        ui.click("save");
        var persisted = WeaponFile.load(raw);
        assertEquals(editedCue, persisted.form(id, WeaponFile.Slot.SECONDARY).get("stats/hit_frame"));
        var original = GameCore.INSTANCE.getGameData().weaponsData();
        assertEquals(original.requireWeapon(id).attackStats().primary(), persisted.attack(id, WeaponFile.Slot.PRIMARY));
        var authored = persisted.attack(id, WeaponFile.Slot.SECONDARY);
        assertEquals(active.secondary().hitFrame(), authored.stats().hitFrame());
        assertEquals(active.secondary().animation().speed(), authored.animation().speed());
        assertEquals(active.secondary().animation().frameInterval(), authored.animation().frameInterval());
        assertEquals(active.secondary().animation().soundFrame(), authored.animation().soundFrame());
        assertEquals(active.secondary().bounds().offsetDown(), authored.bounds().offsetDown());
        assertArrayEquals(generated, Files.readAllBytes(GENERATED));
        byte[] saved = Files.readAllBytes(raw);
        ui.click("save");
        assertArrayEquals(saved, Files.readAllBytes(raw), "A second explicit save uses the new baseline");
        assertEquals(1, ui.tick(), "Saving does not alter the active take");
        ui.type(cue, initialCue);
        ui.click("reload");
        ui.resolveDraft("discard");
        assertEquals(editedCue, ui.<TextField>actor("stats/hit_frame").getText(), "Reload discards form edits");
        assertSame(active, Loadout.MAPPER.get(ui.player()).getWeapon(), "Reload preserves the mounted take");
        assertEquals(1, ui.tick());
        assertArrayEquals(saved, Files.readAllBytes(raw), "Reload must not save");

        Files.delete(raw);
        ui.click("save");
        assertTrue(ui.text("validation").contains("Save failed"));
        assertFalse(Files.exists(raw));
    }

    private void draftNavigation(EditorDriver ui, Path raw, byte[] generated) throws Exception {
        ui.selectAttack(AttackAnimKey.SHOT, WeaponFile.Slot.PRIMARY, Facing.Direction.LEFT);
        var weapon = ui.<SelectBox<String>>actor("weapon");
        var slot = ui.<SelectBox<WeaponFile.Slot>>actor("slot");
        String bow = weapon.getSelected();
        String other = weapon.getItems().get((weapon.getSelectedIndex() + 1) % weapon.getItems().size);
        var cooldown = ui.<TextField>actor("stats/cooldown_seconds");
        String decimal = new java.math.BigDecimal(cooldown.getText()).toPlainString();
        ui.type(cooldown, decimal + (decimal.contains(".") ? "0" : ".0"));
        ui.type(ui.actor("draw-ticks"), "0");
        ui.choose(ui.<SelectBox<Facing.Direction>>actor("facing"), Facing.Direction.RIGHT);
        ui.choose(slot, WeaponFile.Slot.SECONDARY);
        assertNull(ui.find("draft-dialog"), "Equivalent authored numbers and preview-only edits are clean");
        ui.choose(slot, WeaponFile.Slot.PRIMARY);
        ui.type(ui.actor("draw-ticks"), "17");

        ui.chooseNamed("damage-format", "Range");
        ui.type(ui.actor(WeaponFile.DAMAGE_MIN), "25");
        ui.type(ui.actor(WeaponFile.DAMAGE_MAX), "29");
        ui.type(ui.actor("stats/cost"), "37");
        ui.type(ui.actor("stats/hit_frame"), "0");
        ui.type(ui.actor("stats/cooldown_seconds"), "2.750");
        ui.type(ui.actor("stats/knockback/speed_px_s"), "147.5");
        ui.choose(ui.<SelectBox<String>>actor("stats/knockback/direction"), "FORWARD");
        ui.click("replay");
        var preview = Loadout.MAPPER.get(ui.player()).getWeapon().primary();
        assertEquals(new AttackDamage.Range(25, 29), preview.damage());
        assertEquals(0, preview.hitFrame());
        assertEquals(2.75f, preview.cooldownSeconds());
        assertEquals(new Knockback(147.5f, Knockback.Direction.FORWARD), preview.knockback());
        assertArrayEquals(generated, Files.readAllBytes(raw));

        var max = ui.<TextField>actor(WeaponFile.DAMAGE_MAX);
        ui.pick(weapon, other);
        assertEquals(bow, weapon.getSelected(), "Tentative mouse selection is rolled back before asking");
        assertEquals(WeaponFile.Slot.PRIMARY, slot.getSelected());
        ui.resolveDraft("cancel");
        assertEquals(bow, weapon.getSelected());
        assertSame(max, ui.find(WeaponFile.DAMAGE_MAX), "Cancel keeps the actual draft controls");
        assertEquals("29", max.getText());
        assertEquals("2.750", ui.<TextField>actor("stats/cooldown_seconds").getText());
        assertEquals("17", ui.<TextField>actor("draw-ticks").getText());
        ui.choose(weapon, bow);
        assertNull(ui.find("draft-dialog"), "Choosing the current weapon is a no-op even with a dirty draft");
        ui.pick(slot, WeaponFile.Slot.SECONDARY);
        assertEquals(WeaponFile.Slot.PRIMARY, slot.getSelected());
        ui.resolveDraft("save");
        assertEquals(WeaponFile.Slot.SECONDARY, slot.getSelected());
        var persisted = WeaponFile.load(raw).attack(bow, WeaponFile.Slot.PRIMARY).stats();
        assertEquals(37, persisted.cost());
        assertEquals(preview.damage(), persisted.damage());
        assertEquals(preview.hitFrame(), persisted.hitFrame());
        assertEquals(preview.cooldownSeconds(), persisted.cooldownSeconds());
        assertEquals(preview.knockback(), persisted.knockback());

        ui.chooseNamed("damage-format", "Scalar");
        ui.type(ui.actor(WeaponFile.DAMAGE), "0");
        ui.pick(weapon, other);
        assertTrue(ui.button("draft-save").isDisabled());
        assertTrue(ui.text("draft-dialog-error").contains("damage"));
        ui.click("draft-save");
        assertNotNull(ui.find("draft-dialog"));
        assertEquals(bow, weapon.getSelected());
        ui.resolveDraft("discard");
        assertEquals(other, weapon.getSelected());
        assertEquals(persisted, WeaponFile.load(raw).attack(bow, WeaponFile.Slot.PRIMARY).stats());

        ui.chooseNamed("damage-format", "Scalar");
        var scalar = ui.<TextField>actor(WeaponFile.DAMAGE);
        ui.type(scalar, "43");
        byte[] saved = Files.readAllBytes(raw);
        Files.write(raw, generated); // Simulate an external replacement while editing the temporary raw fixture.
        ui.click("reload");
        assertNotNull(ui.find("draft-dialog"));
        assertFalse(ui.button("draft-save").isDisabled());
        ui.click("draft-save");
        ui.draw();
        assertTrue(ui.text("draft-dialog-error").contains("Save failed"));
        assertEquals(other, weapon.getSelected());
        assertSame(scalar, ui.find(WeaponFile.DAMAGE));
        assertEquals("43", scalar.getText());
        assertArrayEquals(generated, Files.readAllBytes(raw));
        ui.resolveDraft("cancel");
        assertSame(scalar, ui.find(WeaponFile.DAMAGE));
        ui.click("reload");
        ui.resolveDraft("discard");
        assertNotSame(scalar, ui.find(WeaponFile.DAMAGE));
        assertEquals(other, weapon.getSelected());
        assertArrayEquals(generated, Files.readAllBytes(raw));
        assertArrayEquals(generated, Files.readAllBytes(GENERATED));
        assertFalse(Arrays.equals(saved, generated));
    }

    private void exercise(Path source, Scenario scenario) throws Exception {
        var config = new Lwjgl3ApplicationConfiguration();
        config.setWindowedMode(1280, 800);
        config.setInitialVisible(false);
        config.setForegroundFPS(60);
        config.disableAudio(true);
        config.setPreferencesConfig(temp.resolve("prefs").toString(), com.badlogic.gdx.Files.FileType.Absolute);
        var tester = new WeaponTester(source);
        var harness = new ApplicationAdapter() {
            private final long deadline = System.nanoTime() + Duration.ofSeconds(20).toNanos();
            private Throwable failure;
            private boolean exercised;

            @Override public void create() { tester.create(); }
            @Override public void resize(int width, int height) { tester.resize(width, height); }
            @Override public void render() {
                try {
                    tester.render();
                    if (GameCore.INSTANCE.getEngine().getEntitiesFor(PLAYER).size() == 1) {
                        System.out.println("Editor GL: " + Gdx.gl.glGetString(GL20.GL_VERSION)
                            + " / " + Gdx.gl.glGetString(GL20.GL_RENDERER));
                        if (exercised || failure != null) { return; }
                        exercised = true;
                        scenario.run(new EditorDriver(tester));
                        Gdx.app.exit();
                    } else if (System.nanoTime() > deadline) {
                        fail("Editor did not mount a rehearsal");
                    }
                } catch (Throwable e) {
                    failure = e;
                    Gdx.app.exit();
                }
            }
            @Override public void dispose() { tester.dispose(); }
        };
        new Lwjgl3Application(harness, config);
        if (harness.failure != null) { throw new AssertionError("Desktop editor integration", harness.failure); }
        assertTrue(harness.exercised);
    }

    @FunctionalInterface private interface Scenario { void run(EditorDriver editor) throws Exception; }
    private record LoopFrame(int tick, String status, Vector2 pos, boolean sensor) { }
    private record Sample(float x, float y, Facing.Direction facing, int animationFrame, boolean sensor) { }

    private static final class EditorDriver {
        private final WeaponTester tester;
        private final Stage stage = (Stage) ((InputMultiplexer) Gdx.input.getInputProcessor()).getProcessors().first();

        EditorDriver(WeaponTester tester) { this.tester = tester; }

        void selectAttack(AttackAnimKey key, WeaponFile.Slot slot, Facing.Direction facing) {
            var catalog = GameCore.INSTANCE.getGameData().weaponsData();
            String id = catalog.weapons().entrySet().stream().filter(e -> {
                var stats = e.getValue().attackStats();
                return (slot == WeaponFile.Slot.PRIMARY ? stats.primary() : stats.secondary()).animation().animKey() == key;
            }).map(java.util.Map.Entry::getKey).sorted().findFirst().orElseThrow();
            choose(this.<SelectBox<String>>actor("weapon"), id);
            choose(this.<SelectBox<WeaponFile.Slot>>actor("slot"), slot);
            choose(this.<SelectBox<Facing.Direction>>actor("facing"), facing);
            assertFalse(button("replay").isDisabled(), text("validation"));
            assertEquals(key.dataKey(), this.<SelectBox<String>>actor("animation/anim_key").getSelected());
        }

        void assertDraftBlocked() {
            draw();
            for (String control : List.of("replay", "save", "loop")) {
                assertTrue(button(control).isDisabled(), text("validation"));
                click(control);
            }
        }

        List<Sample> traceMelee() {
            var trace = new ArrayList<Sample>();
            for (int i = 0; i < 300; i++) {
                step();
                var player = player();
                var combat = Combat.MAPPER.get(player);
                var fixture = combat.getSensor();
                if (fixture != null) {
                    assertTrue(fixture.isSensor());
                    assertSame(Physic.MAPPER.get(player).getBody(), fixture.getBody());
                }
                var pos = position();
                trace.add(new Sample(pos.x, pos.y, Facing.MAPPER.get(player).getDirection(),
                    Animation2D.MAPPER.get(player).getFrameIndex(), fixture != null));
                if (!combat.isAttacking()) { return trace; }
            }
            return fail("Melee attack did not finish");
        }

        LoopFrame loopFrame() {
            return new LoopFrame(tick(), text("frame"), position(), Combat.MAPPER.get(player()).getSensor() != null);
        }

        void step() {
            int before = tick();
            click("step");
            draw();
            assertEquals(before + 1, tick());
        }

        void checkBoundsScroll() {
            var last = actor("bounds/offset_right/y");
            Actor ancestor = last.getParent();
            while (!(ancestor instanceof ScrollPane)) { ancestor = ancestor.getParent(); }
            var scroll = (ScrollPane) ancestor;
            assertTrue(scroll.getMaxY() > 0, "Melee inspector scrolls in the minimum size window");
            scroll.setScrollPercentY(1);
            scroll.updateVisualScroll();
            draw();
            assertSame(last, hitAtCenter(last), "Last directional offset is reachable after scrolling");
            scroll.setScrollPercentY(0);
            scroll.updateVisualScroll();
            draw();
        }

        void chooseNamed(String name, String item) {
            var box = this.<SelectBox<Object>>actor(name);
            for (Object value : box.getItems()) {
                if (value.toString().equals(item)) {
                    choose(box, value);
                    return;
                }
            }
            fail("No option " + item + " in " + name);
        }

        void resolveDraft(String choice) {
            draw();
            assertNotNull(find("draft-dialog"));
            click("draft-" + choice);
            draw();
            assertNull(find("draft-dialog"));
        }

        <T> void choose(SelectBox<T> box, T value) {
            pick(box, value);
            assertEquals(value, box.getSelected());
        }

        <T> void pick(SelectBox<T> box, T value) {
            reveal(box);
            clickActor(box);
            var menu = box.getScrollPane();
            var list = menu.getList();
            assertSame(stage, menu.getStage());
            int index = list.getItems().indexOf(value, false);
            assertTrue(index >= 0, "Dropdown offers " + value);
            float rowY = list.getHeight() - (index + 0.5f) * list.getItemHeight();
            // Position the popup scroll so the target row is visible; select it through Scene2D input.
            menu.scrollTo(0, rowY, 0, 0, true, true);
            menu.updateVisualScroll();
            draw();
            var row = list.localToStageCoordinates(new Vector2(list.getWidth() / 2, rowY));
            assertSame(list, stage.hit(row.x, row.y, true), "Menu row is reachable: " + value);
            clickPoint(row);
            draw();
        }

        private void reveal(Actor actor) {
            draw();
            Actor hit = hitAtCenter(actor);
            if (hit != null && hit.isDescendantOf(actor)) { return; }
            for (Actor parent = actor.getParent(); parent != null; parent = parent.getParent()) {
                if (parent instanceof ScrollPane pane) {
                    var point = actor.localToAscendantCoordinates(pane.getActor(), new Vector2());
                    pane.setScrollY(pane.getMaxY() + (pane.getScrollHeight() - actor.getHeight()) / 2 - point.y);
                    pane.updateVisualScroll();
                    draw();
                    return;
                }
            }
        }

        void type(TextField field, String text) {
            reveal(field);
            clickActor(field);
            assertSame(field, stage.getKeyboardFocus());
            field.selectAll();
            text.chars().forEach(c -> Gdx.input.getInputProcessor().keyTyped((char) c));
            assertEquals(text, field.getText());
        }

        void click(String name) { clickActor(button(name)); }

        void clickActor(Actor actor) {
            Actor hit = hitAtCenter(actor);
            assertTrue(hit == actor || (hit != null && hit.isDescendantOf(actor)),
                () -> actor.getName() + " is reachable at " + center(actor) + " (hit " + (hit == null ? "nothing" : hit.getClass().getSimpleName() + ":" + hit.getName()) + ")");
            clickPoint(center(actor));
        }

        void clickPoint(Vector2 point) {
            stage.stageToScreenCoordinates(point);
            Gdx.input.getInputProcessor().touchDown((int) point.x, (int) point.y, 0, Input.Buttons.LEFT);
            Gdx.input.getInputProcessor().touchUp((int) point.x, (int) point.y, 0, Input.Buttons.LEFT);
        }

        private Actor hitAtCenter(Actor actor) {
            var point = center(actor);
            return stage.hit(point.x, point.y, true);
        }

        private static Vector2 center(Actor actor) {
            return actor.localToStageCoordinates(new Vector2(actor.getWidth() / 2, actor.getHeight() / 2));
        }

        void checkPreviewSize() {
            click("debug"); // Inspect artwork, not physics outlines.
            for (int[] size : new int[][]{{1280, 800}, {900, 480}}) {
                // Exercise both logical layouts inside a full-size native framebuffer. A hidden GLFW
                // resize inside its render callback need not have a resized backing surface yet.
                tester.resize(size[0], size[1]);
                draw();
                assertEquals(size[0], stage.getWidth());
                assertEquals(size[1], stage.getHeight());
                var viewport = GameCore.INSTANCE.getViewport();
                assertTrue(viewport.getScreenWidth() > 0 && viewport.getScreenHeight() > 0);
                assertTrue(viewport.getScreenY() >= bounds(actor("take")).y + bounds(actor("take")).height,
                    "Preview is above the status strip");
                assertTrue(viewport.getScreenY() + viewport.getScreenHeight() <= bounds(button("replay")).y,
                    "Preview is below the transport");
                var sidebar = bounds(actor("source"));
                assertTrue(viewport.getScreenX() + viewport.getScreenWidth() <= sidebar.x);
                assertTrue(pixelColors(playerPixels()) > 4, "The player crop contains rendered art after resize");
                if (System.getenv("WEAPON_EDITOR_SCREENSHOT") != null) {
                    var image = Pixmap.createFromFrameBuffer(0, 0, HdpiUtils.toBackBufferX(size[0]), HdpiUtils.toBackBufferY(size[1]));
                    try {
                        PixmapIO.writePNG(Gdx.files.absolute("/tmp/weapon-editor-" + size[0] + "x" + size[1] + ".png"), image, -1, true);
                    } finally { image.dispose(); }
                }
                checkBlankStageAndPlayer();
            }
            tester.resize(1280, 800);
            draw();
            click("debug");
            draw();
        }

        private void checkBlankStageAndPlayer() {
            var viewport = GameCore.INSTANCE.getViewport();
            int w = HdpiUtils.toBackBufferX(viewport.getScreenWidth());
            int h = HdpiUtils.toBackBufferY(viewport.getScreenHeight());
            var pixels = pixels();
            int background = 4 * ((h / 10) * w + w / 10);
            int ink = 0, outside = 0, minY = h, maxY = -1;
            for (int y = 1; y < h - 1; y++) {
                for (int x = 1; x < w - 1; x++) {
                    int p = 4 * (y * w + x);
                    if (Arrays.equals(pixels, p, p + 3, pixels, background, background + 3)) { continue; }
                    if (x < w / 4 || x >= 3 * w / 4 || y < h / 8 || y >= 7 * h / 8) {
                        outside++;
                    } else {
                        ink++;
                        minY = Math.min(minY, y);
                        maxY = Math.max(maxY, y);
                    }
                }
            }
            assertTrue(outside < w * h / 1000, "Blank backdrop must surround the player; stray pixels: " + outside);
            assertTrue(maxY - minY >= h / 6 && ink >= h * h / 150,
                "Player art must occupy a substantial visible area, not a tiny sprite: height=" + (maxY - minY) + ", pixels=" + ink);
        }

        Rectangle bounds(Actor actor) {
            var p = actor.localToStageCoordinates(new Vector2());
            return new Rectangle(p.x, p.y, actor.getWidth(), actor.getHeight());
        }

        byte[] playerPixels() {
            var t = Transform.MAPPER.get(player());
            var v = GameCore.INSTANCE.getViewport();
            var center = v.project(new Vector3(t.centerX(), t.centerY(), 0));
            int radius = Math.max(3, (int) (t.getSize().x / v.getWorldWidth() * v.getScreenWidth() / 2));
            int x = (int) center.x - radius;
            int y = (int) center.y - radius;
            assertTrue(x >= v.getScreenX() && y >= v.getScreenY());
            assertTrue(x + 2 * radius <= v.getScreenX() + v.getScreenWidth());
            assertTrue(y + 2 * radius <= v.getScreenY() + v.getScreenHeight());
            return ScreenUtils.getFrameBufferPixels(HdpiUtils.toBackBufferX(x), HdpiUtils.toBackBufferY(y),
                HdpiUtils.toBackBufferX(2 * radius), HdpiUtils.toBackBufferY(2 * radius), false);
        }

        private int pixelColors(byte[] pixels) {
            var colors = new java.util.HashSet<Integer>();
            for (int i = 0; i < pixels.length; i += 4) {
                colors.add((pixels[i] & 255) << 16 | (pixels[i + 1] & 255) << 8 | pixels[i + 2] & 255);
            }
            return colors.size();
        }

        byte[] pixels() {
            var v = GameCore.INSTANCE.getViewport();
            return ScreenUtils.getFrameBufferPixels(HdpiUtils.toBackBufferX(v.getScreenX()), HdpiUtils.toBackBufferY(v.getScreenY()),
                HdpiUtils.toBackBufferX(v.getScreenWidth()), HdpiUtils.toBackBufferY(v.getScreenHeight()), false);
        }

        void draw() { tester.render(); }
        Entity player() { return GameCore.INSTANCE.getEngine().getEntitiesFor(PLAYER).first(); }
        Vector2 position() { return Physic.MAPPER.get(player()).getBody().getPosition().cpy(); }
        int tick() { return Integer.parseInt(text("frame").split(" ")[1]); }
        TextButton button(String name) { return actor(name); }
        String text(String name) { return this.<Label>actor(name).getText().toString(); }
        Actor find(String name) { return stage.getRoot().findActor(name); }
        <T extends Actor> T actor(String name) {
            T actor = stage.getRoot().findActor(name);
            assertNotNull(actor, name);
            return actor;
        }
    }
}

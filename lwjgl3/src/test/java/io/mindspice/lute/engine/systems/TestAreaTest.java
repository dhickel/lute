package io.mindspice.lute.engine.systems;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.controllers.ControllerMapping;
import com.badlogic.gdx.graphics.g2d.TextureAtlas.AtlasRegion;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.controllers.Controllers;
import com.badlogic.gdx.controllers.ControllerManagerStub;
import io.mindspice.lute.engine.GameCore;
import io.mindspice.lute.engine.screen.ScreenManager;
import io.mindspice.lute.gameplay.HoardRun;
import io.mindspice.lute.engine.components.*;
import io.mindspice.lute.engine.singletons.GameConsts;
import io.mindspice.lute.engine.tiled.ManifestLoader;

import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

/** Exercises Test Area through the real menu, map, AI, combat, and remount paths. */
public final class TestAreaTest extends ApplicationAdapter {
    private static final GameCore GAME = GameCore.INSTANCE;
    private static Throwable failure;

    public static void main(String[] args) throws Exception {
        Controllers.preferredManager = ControllerManagerStub.class.getName();
        var config = new Lwjgl3ApplicationConfiguration();
        config.setWindowedMode(640, 400);
        config.setInitialVisible(false);
        config.disableAudio(true);
        var preferences = Files.createTempDirectory("lute-test-area-");
        try {
            config.setPreferencesConfig(preferences.toString(), com.badlogic.gdx.Files.FileType.Absolute);
            new Lwjgl3Application(new TestAreaTest(), config);
            if (failure != null) { throw new AssertionError("Test Area integration", failure); }
        } finally {
            try (var files = Files.newDirectoryStream(preferences)) {
                for (var file : files) { Files.delete(file); }
            }
            Files.delete(preferences);
        }
        System.out.println("TestAreaTest: menu, timed waves, combat, pause, remount, cleanup and scored Hoard isolation passed");
    }

    @Override public void create() {
        try { exercise(); }
        catch (Throwable error) { failure = error; }
        finally { GAME.dispose(); Gdx.app.exit(); }
    }

    private void exercise() throws ReflectiveOperationException {
        GAME.create();
        var scores = Gdx.app.getPreferences("lute-hoard-scores-v1");
        var initialScores = Map.copyOf(scores.get());
        var screenField = GameCore.class.getDeclaredField("screenManager");
        screenField.setAccessible(true);
        var screens = (ScreenManager) screenField.get(GAME);
        GAME.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        for (int i = 0; i < 3; i++) { tap(Input.Keys.DOWN); }
        tap(Input.Keys.ENTER); // Test Area is after Key Bindings, with no gate or name entry.
        var area = waitForArena(TestAreaSystem.class);
        var engine = GAME.getEngine();
        require(engine.getSystem(HoardSystem.class) == null, "scored Hoard rules are not installed");
        var tiled = engine.getSystem(TiledSystem.class);
        var player = engine.getEntitiesFor(Family.all(Player.class).get()).first();
        var cycle = GAME.getGameData().weaponsData().weapons().keySet().stream().sorted().toList();
        require(Controller.MAPPER.get(player).getWeaponCycle().equals(cycle), "player cycles every weapon in stable ID order");
        require("basic_axe".equals(Loadout.MAPPER.get(player).getWeaponId()), "Test Area starts with the axe equipped");
        require(Health.MAPPER.get(player).getCurrent() == HoardRun.PLAYER_HEALTH, "starts with standard arena HP");
        var world = Physic.MAPPER.get(player).getBody().getWorld();
        var mountBodies = world.getBodyCount();

        var actors = engine.getEntitiesFor(Family.all(ActorAi.class).get());
        require(actors.size() == 0, "Test Area starts without a boss or early wave");
        require(area.stamina() == 1d, "Test Area starts with full stamina");
        var clock = engine.getSystem(WorldTimeSystem.class);
        double before = clock.getTotalInGameSeconds();
        clock.update(1f);
        require(clock.getTotalInGameSeconds() == before, "Test Area keeps arena daylight and freezes session time");
        int waveTicks = ticksFor(30);
        stepPhysics(waveTicks - 1);
        require(actors.size() == 0 && area.statusText().equals("Test Area   Next wave in 1s"),
            "no enemies just before the 30-second wave");
        long steps = engine.getSystem(PhysicSystem.class).completedSteps();
        GAME.pause();
        for (int i = 0; i < 60; i++) { screens.render(1f / 30f); }
        require(engine.getSystem(PhysicSystem.class).completedSteps() == steps && actors.size() == 0,
            "pause freezes both physics and the wave countdown");
        GAME.resume();
        stepPhysics(1);
        requireWave(actors, tiled);
        // Clear the first wave's fixtures from the zones without requiring AI updates.
        for (var enemy : actors) { Physic.MAPPER.get(enemy).getBody().setActive(false); }
        stepPhysics(waveTicks - 1);
        require(actors.size() == 40, "no second wave before its 30-second deadline");
        stepPhysics(1);
        require(actors.size() == 80, "the second wave adds forty enemies without removing the first");
        requireWave(actors, tiled);

        tiled.hideMap();
        require(!area.isActive() && actors.size() == 0 && world.getBodyCount() == 0 && engine.getEntities().size() == 0,
            "unmount releases the entire map, bodies and mode state");
        require(!GAME.getAssetService().isRegistered(ManifestLoader.parseMapManifest("hoard_mode").mapAsset()),
            "unmount releases the map asset");
        tiled.showMap(ManifestLoader.parseMapManifest("hoard_mode"));
        var remountedPlayer = engine.getEntitiesFor(Family.all(Player.class).get()).first();
        require(remountedPlayer != player
            && "basic_axe".equals(Loadout.MAPPER.get(remountedPlayer).getWeaponId()),
            "remount rebuilds the axe-equipped player");
        require(area.isActive() && actors.size() == 0 && area.stamina() == 1d && world.getBodyCount() == mountBodies
            && area.statusText().equals("Test Area   Next wave in 30s"),
            "remount resets the wave countdown and stamina without leaking bodies");
        verifyAxeSpin(remountedPlayer, "basic_axe", List.of(Facing.Direction.RIGHT, Facing.Direction.DOWN,
            Facing.Direction.LEFT, Facing.Direction.UP, Facing.Direction.RIGHT));
        verifyAxeSpin(remountedPlayer, "black_axe", List.of(Facing.Direction.UP, Facing.Direction.RIGHT,
            Facing.Direction.DOWN, Facing.Direction.LEFT, Facing.Direction.UP));
        verifyAxePush(remountedPlayer);
        verifySprint(remountedPlayer, area);

        var practiceAttacker = engine.getSystem(EntityFactory.class).getMapActor(
            AwarenessSystem.feet(remountedPlayer).cpy().scl(1f / GameConsts.UNIT_SCALE),
            Actor.Role.ENEMY, "brainless_undead", Facing.Direction.RIGHT);
        engine.addEntity(practiceAttacker);
        lethalSwordContact(screens, practiceAttacker, remountedPlayer);
        require(area.statusText().equals("Test Area   Game Over") && scores.get().equals(initialScores),
            "Test Area death stays unscored and does not switch to Hoard results");
        var pose = Animation2D.MAPPER.get(remountedPlayer);
        require(pose.getType() == Animation2D.AnimationType.DEATH && pose.getFrameIndex() == 0
            && !Controller.MAPPER.has(remountedPlayer) && Physic.MAPPER.get(remountedPlayer).getBody().isActive(),
            "Lethal contact publishes the first death frame while the body stays active and control detaches");
        var lethalPixels = ScreenUtils.getFrameBufferPixels(false);
        // Render the same timestamp without the player sprite to verify it contributed actual pixels.
        var color = Graphic.MAPPER.get(remountedPlayer).getColor();
        float alpha = color.a;
        color.a = 0f;
        screens.render(0f);
        require(!Arrays.equals(lethalPixels, ScreenUtils.getFrameBufferPixels(false)), "Test Area draws the lethal player pose");
        color.a = alpha;
        for (int i = 0; i < 10; i++) { screens.render(1f / 30f); }
        require(pose.getFrameIndex() > 0 && tiled.activePlayer() == remountedPlayer, "Test Area continues to show player death playback");
        int terminalActors = actors.size();
        stepPhysics(ticksFor(31));
        require(actors.size() == terminalActors, "no additional enemies appear after death");
        engine.removeEntity(practiceAttacker);

        screens.unloadScreen("GameScreen");
        screens.switchScreens("Menu");
        require(engine.getSystems().size() == 0 && engine.getEntities().size() == 0,
            "disposal detaches Test Area systems and entities");
        for (int i = 0; i < 3; i++) { tap(Input.Keys.UP); } // Test Area -> Hoard.
        tap(Input.Keys.ENTER);
        var menuInput = Gdx.input.getInputProcessor();
        menuInput.keyDown(Input.Keys.T);
        menuInput.keyTyped('T');
        menuInput.keyUp(Input.Keys.T);
        tap(Input.Keys.ENTER);
        var hoard = waitForArena(HoardSystem.class);
        var hoardPlayer = engine.getSystem(TiledSystem.class).activePlayer();
        String normalWeapon = GAME.getGameData().playerData().loadout().weapon();
        var normalCycle = java.util.stream.Stream.of(normalWeapon, "basic_sword", "basic_bow").distinct().toList();
        require(engine.getSystem(TestAreaSystem.class) == null && hoard.run().round() == 1 && hoard.run().score() == 0
            && actors.size() == 10 && normalWeapon.equals(Loadout.MAPPER.get(hoardPlayer).getWeaponId())
            && Controller.MAPPER.get(hoardPlayer).getWeaponCycle().equals(normalCycle),
            "normal Hoard starts its own scored wave with the normal inventory");
        require(scores.get().equals(initialScores), "Test Area did not leave a score behind");
        var hoardVictim = actors.get(0);
        var hoardAttacker = actors.get(1);
        var ai = ActorAi.MAPPER.get(hoardVictim);
        hoardVictim.add(new ActorAi(ai.behaviorGraphKey(), ai.detectionRadius(), 100));
        Physic.MAPPER.get(hoardVictim).getBody().setTransform(-100, -100, 0f);
        Physic.MAPPER.get(hoardAttacker).getBody().setTransform(-99, -100, 0f);
        engine.getSystem(AwarenessSystem.class).retaliateAfterDamage(hoardVictim, hoardAttacker);
        require(ActorAi.MAPPER.get(hoardVictim).retaliationTarget() == hoardAttacker,
            "normal Hoard still honors guaranteed enemy retaliation");
        var run = hoard.run();
        run.enemyKilled(10);
        long score = run.score();
        lethalSwordContact(screens, hoardAttacker, hoardPlayer);
        require(run.isGameOver() && run.score() == score && run.kills() == 1
            && Animation2D.MAPPER.get(hoardPlayer).getType() == Animation2D.AnimationType.DEATH,
            "Scored Hoard freezes the run and publishes death on lethal contact");
        require(engine.getSystems().size() == 0 && scores.getString("topFive.v1").equals("T\t" + score + "\t1\t1\t0"),
            "Scored Hoard still transitions to Results immediately and persists one result");
        screens.render(0f);
        require(scores.getString("topFive.v1").equals("T\t" + score + "\t1\t1\t0"), "Results do not save twice");
    }

    private static void lethalSwordContact(ScreenManager screens, Entity attacker, Entity player) {
        var engine = GAME.getEngine();
        var physics = engine.getSystem(PhysicSystem.class);
        var awareness = engine.getSystem(AwarenessSystem.class);
        var body = Physic.MAPPER.get(player).getBody();
        var attackerBody = Physic.MAPPER.get(attacker).getBody();
        var health = Health.MAPPER.get(player);
        var attack = Combat.MAPPER.get(attacker);
        var controller = Controller.MAPPER.get(player);
        controller.dash.cancel();
        body.setLinearVelocity(0f, 0f);
        attackerBody.setLinearVelocity(0f, 0f);
        attackerBody.setTransform(body.getPosition().cpy().add(-.85f, 0f), 0f);
        Loadout.MAPPER.get(attacker).setWeapon("basic_sword");
        Facing.MAPPER.get(attacker).setDirection(Facing.Direction.RIGHT);
        health.damage(health.getCurrent() - 1);
        awareness.setProcessing(false);
        physics.setProcessing(false);
        attack.requestAttack(Combat.AttackSlot.PRIMARY);
        for (int i = 0; i < 60 && attack.getSensor() == null; i++) { engine.update(1f / 60f); }
        require(attack.getSensor() != null && health.getCurrent() == 1, "An armed sword is waiting for real contact with the live player");
        // Earlier movement tests teleport actors without following them with the camera.
        var tiled = engine.getSystem(TiledSystem.class);
        engine.getSystem(CameraSystem.class).setMap(tiled.getCurrentMap(), player);
        physics.resetClock();
        physics.setProcessing(true);
        screens.render(GameConsts.PHYSIC_INTERVAL);
        require(!health.isAlive(), "An actual Box2D melee hit kills the player");
        awareness.setProcessing(true);
    }

    private static <T extends ArenaSystem> T waitForArena(Class<T> type) {
        for (int i = 0; i < 300; i++) {
            GAME.render();
            var arena = GAME.getEngine().getSystem(type);
            if (arena != null && arena.isActive()) { return arena; }
        }
        throw new AssertionError("Menu did not launch " + type.getSimpleName());
    }

    private static int ticksFor(int seconds) {
        return (int) Math.ceil(seconds / (double) GameConsts.PHYSIC_INTERVAL);
    }

    private static void stepPhysics(int ticks) {
        var physics = GAME.getEngine().getSystem(PhysicSystem.class);
        float dt = GameConsts.PHYSIC_INTERVAL;
        for (int i = 0; i < ticks; i++) { physics.update(dt); }
    }

    private static void verifySprint(com.badlogic.ashley.core.Entity player, TestAreaSystem area) {
        var engine = GAME.getEngine();
        var pads = Controllers.getControllers();
        int unused = ControllerMapping.UNDEFINED;
        var mapping = new ControllerMapping(0, unused, unused, unused, unused, 7, unused, unused, unused, unused,
            unused, unused, unused, unused, unused, unused, unused, unused, unused, unused) { };
        boolean[] held = {false};
        var padType = com.badlogic.gdx.controllers.Controller.class;
        var pad = (com.badlogic.gdx.controllers.Controller) Proxy.newProxyInstance(padType.getClassLoader(),
            new Class<?>[]{padType}, (proxy, method, args) -> switch (method.getName()) {
                case "getMapping" -> mapping;
                case "isConnected" -> true;
                case "getAxis" -> 0f;
                case "getButton" -> (int) args[0] == 7 && held[0];
                default -> throw new AssertionError("Unexpected controller call: " + method.getName());
            });
        pads.add(pad);
        try {
            GAME.getInputManager().updateGamepad();
            held[0] = true;
            GAME.getInputManager().updateGamepad();
            float dt = GameConsts.PHYSIC_INTERVAL;
            var controller = Controller.MAPPER.get(player);
            Facing.MAPPER.get(player).setDirection(Facing.Direction.RIGHT);
            Gdx.input.getInputProcessor().keyDown(Input.Keys.Q);
            engine.getSystem(ControllerSystem.class).update(dt);
            Gdx.input.getInputProcessor().keyUp(Input.Keys.Q);
            require(controller.dash.active(), "Keyboard dash is accepted while controller sprint is held");
            Move.MAPPER.get(player).getDirection().set(1, 1);
            var body = Physic.MAPPER.get(player).getBody();
            float x = body.getPosition().x;
            stepPhysics(1);
            require(body.getPosition().x < x && area.stamina() == 1d,
                "Backpedal overrides sprint without spending stamina");
            float previousSpeed = controller.dash.speedScale();
            Gdx.input.getInputProcessor().keyDown(Input.Keys.Q);
            engine.getSystem(ControllerSystem.class).update(dt);
            Gdx.input.getInputProcessor().keyUp(Input.Keys.Q);
            require(controller.dash.active() && controller.dash.speedScale() > previousSpeed && area.stamina() == 1d,
                "A fresh press can restart an active dash for free");
            Move.MAPPER.get(player).getDirection().set(1, 1);
            for (int tick = 0; tick < ticksFor(1) && controller.dash.active(); tick++) { stepPhysics(1); }
            require(!controller.dash.active(), "The last burst ends normally");
            stepPhysics(1);
            double afterSprint = area.stamina();
            require(afterSprint < 1d, "Controller sprint still spends stamina");
            Gdx.input.getInputProcessor().keyDown(Input.Keys.Q);
            engine.getSystem(ControllerSystem.class).update(dt);
            Gdx.input.getInputProcessor().keyUp(Input.Keys.Q);
            require(controller.dash.active() && area.stamina() == afterSprint,
                "Dash is free when the stamina bar is not full");
        } finally {
            pads.removeValue(pad, true);
            GAME.getInputManager().updateGamepad();
        }
    }

    private static void verifyAxeSpin(com.badlogic.ashley.core.Entity player, String weapon, List<Facing.Direction> expected) {
        var engine = GAME.getEngine();
        var facing = Facing.MAPPER.get(player);
        var animation = Animation2D.MAPPER.get(player);
        var combat = Combat.MAPPER.get(player);
        var loadouts = engine.getSystem(LoadoutSystem.class);
        require(loadouts.equipWeapon(player, weapon), "equip axe for spin");
        var axe = Loadout.MAPPER.get(player).getWeapon();
        var secondary = axe.secondary();
        var anchor = Transform.MAPPER.get(player).getSize().cpy().scl(.5f);
        facing.setDirection(expected.getFirst());
        combat.requestAttack(Combat.AttackSlot.SECONDARY);
        var visited = new ArrayList<Facing.Direction>();
        int previousFrame = -1;
        boolean coveredFrameZero = false;
        for (int i = 0; i < 120; i++) {
            engine.update(GameConsts.PHYSIC_INTERVAL);
            if (!combat.isAttacking()) { break; }
            var direction = facing.getDirection();
            if (visited.isEmpty() || visited.getLast() != direction) { visited.add(direction); }
            int frame = animation.getFrameIndex();
            require(frame >= previousFrame && animation.getAction().equals(secondary.animation().action()),
                "turning preserves the secondary frame sequence");
            var region = (AtlasRegion) Graphic.MAPPER.get(player).getRegion();
            require(region.name.equals(animation.regionKey(secondary.animation().action(), direction)),
                "rendered frame is drawn from the matching direction");
            require(region == animation.getAnimation().getKeyFrames()[frame], "renderer uses the current frame index");
            require(combat.getSensor() != null && combat.getSensor().isSensor(),
                "axe hitbox is active on every spin tick, including during turns");
            var shape = (PolygonShape) combat.getSensor().getShape();
            var vertices = secondary.vertices(anchor, direction);
            require(shape.getVertexCount() == vertices.length, "spin uses its own hitbox shape");
            var vertex = new Vector2();
            for (int j = 0; j < shape.getVertexCount(); j++) {
                shape.getVertex(j, vertex);
                boolean matches = false;
                for (var expectedVertex : vertices) { matches |= vertex.epsilonEquals(expectedVertex, .0001f); }
                require(matches, "spin uses its own authored hitbox bounds and facing offset");
            }
            coveredFrameZero |= frame == 0;
            previousFrame = frame;
        }
        require(visited.equals(expected), "one clockwise turn, back to the starting direction: " + visited);
        require(coveredFrameZero && !combat.isAttacking() && combat.getSensor() == null,
            "spin is live from frame zero and clears the sensor when it ends");
        require(loadouts.equipWeapon(player, "basic_axe"), "restore Test Area starting axe");
    }

    private static void verifyAxePush(com.badlogic.ashley.core.Entity player) {
        var engine = GAME.getEngine();
        var body = Physic.MAPPER.get(player).getBody();
        var original = body.getPosition().cpy();
        float scale = GameConsts.UNIT_SCALE;
        body.setTransform(-100, -100, 0);
        var enemy = engine.getSystem(EntityFactory.class).getMapActor(
            body.getPosition().cpy().scl(1f / scale).add(42, 0), Actor.Role.ENEMY, "brainless_undead", Facing.Direction.LEFT);
        enemy.remove(ActorAi.class);
        engine.addEntity(enemy);
        try {
            var victimBody = Physic.MAPPER.get(enemy).getBody();
            float start = victimBody.getPosition().x;
            var combat = Combat.MAPPER.get(player);
            combat.tickCooldown(2f);
            Facing.MAPPER.get(player).setDirection(Facing.Direction.RIGHT);
            combat.requestAttack(Combat.AttackSlot.SECONDARY);
            engine.update(GameConsts.PHYSIC_INTERVAL);
            for (int i = 0; i < 120 && combat.isAttacking(); i++) { engine.update(GameConsts.PHYSIC_INTERVAL); }
            float pushed = (victimBody.getPosition().x - start) / scale;
            require(pushed > 1f && pushed < 30f && victimBody.getLinearVelocity().isZero(.0001f),
                "spin pushes the enemy outward without residual knockback: " + pushed);
            var feedback = HealthFeedback.MAPPER.get(enemy);
            require(feedback != null && feedback.numbers.size() == 1, "turning hitbox hits the enemy only once");
        } finally {
            engine.removeEntity(enemy);
            body.setTransform(original, 0);
        }
    }

    private static void requireWave(ImmutableArray<Entity> actors, TiledSystem tiled) {
        int active = 0;
        var zones = HoardSystem.waveAreas(tiled.getMapTriggers());
        int[] counts = new int[zones.size()];
        for (var enemy : actors) {
            var body = Physic.MAPPER.get(enemy).getBody();
            if (!body.isActive()) { continue; }
            active++;
            require(tiled.owns(enemy) && Actor.MAPPER.get(enemy).role() == Actor.Role.ENEMY
                && "brainless_undead".equals(Animation2D.MAPPER.get(enemy).getAtlasKey()), "each spawn is a basic enemy");
            var transform = Transform.MAPPER.get(enemy);
            for (int i = 0; i < zones.size(); i++) {
                if (zones.get(i).polygon().contains(transform.centerX(), transform.centerY())) { counts[i]++; }
            }
        }
        require(active == 40, "forty enemies are active in the new wave");
        for (int count : counts) { require(count == 10, "every zone receives ten enemies"); }
    }

    private static void tap(int key) {
        var input = Gdx.input.getInputProcessor();
        input.keyDown(key);
        input.keyUp(key);
    }

    private static void require(boolean condition, String message) {
        if (!condition) { throw new AssertionError(message); }
    }
}

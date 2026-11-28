package io.mindspice.lute.engine.lwjgl3;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.ashley.core.Family;
import com.badlogic.gdx.Application;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationLogger;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.HdpiUtils;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectMap;
import io.mindspice.lute.engine.GameCore;
import io.mindspice.lute.engine.assets.CharacterAssets;
import io.mindspice.lute.engine.assets.ObjectAssets;
import io.mindspice.lute.engine.components.*;
import io.mindspice.lute.engine.data.json.ActorsData;
import io.mindspice.lute.engine.data.json.DataLoader;
import io.mindspice.lute.engine.data.json.GameData;
import io.mindspice.lute.engine.data.json.MapActorData.Enemy;
import io.mindspice.lute.engine.data.json.MapActorData.EnemyDetectionBounds;
import io.mindspice.lute.engine.data.json.MapActorData.EnemyDetectionBounds.Shape;
import io.mindspice.lute.engine.data.json.ObjectData;
import io.mindspice.lute.engine.input.InputAction;
import io.mindspice.lute.engine.screen.GameScreen;
import io.mindspice.lute.engine.screen.ScreenManager;
import io.mindspice.lute.engine.singletons.GameConsts;
import io.mindspice.lute.engine.systems.AwarenessSystem;
import io.mindspice.lute.engine.components.ActorAi;
import io.mindspice.lute.engine.systems.CombatSystem;
import io.mindspice.lute.engine.systems.DamageFeedbackProbe;
import io.mindspice.lute.engine.systems.DeathSystem;
import io.mindspice.lute.engine.systems.EventSystem;
import io.mindspice.lute.engine.systems.EntityFactory;
import io.mindspice.lute.engine.systems.HoardSystem;
import io.mindspice.lute.engine.systems.PhysicDebugRenderSystem;
import io.mindspice.lute.engine.systems.TriggerDebugRenderSystem;
import io.mindspice.lute.engine.systems.TiledSystem;
import io.mindspice.lute.engine.systems.WorldTimeSystem;
import io.mindspice.lute.engine.events.Event;
import io.mindspice.lute.engine.tiled.ManifestLoader;
import io.mindspice.lute.engine.tiled.MapTriggers;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static io.mindspice.lute.engine.lwjgl3.GameScreenLifecycleTest.hudGlyphs;
import static io.mindspice.lute.engine.lwjgl3.GameScreenLifecycleTest.night;
import static io.mindspice.lute.engine.lwjgl3.GameScreenLifecycleTest.seconds;

public final class MapTravelTest extends ApplicationAdapter {
    private static final GameCore GAME = GameCore.INSTANCE;
    private static final String A = "travel_test_a", B = "travel_test_b";
    private static Throwable failure;
    private static int checks;
    private boolean initialized;
    private GameScreen screen;
    private TiledSystem tiled;
    private World world;

    public static void main(String[] args) {
        var config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Map travel regression");
        // Resolve the 12-pixel authored light radius with enough framebuffer samples to test its pulse.
        config.setWindowedMode(640, 480);
        config.setInitialVisible(false);
        config.disableAudio(true);
        new Lwjgl3Application(new MapTravelTest(), config);
        if (failure != null) { throw new AssertionError("Map travel regression failed", failure); }
        System.out.println("MapTravelTest: " + checks + " real GL and Box2D checks passed");
    }

    @Override public void create() {
        try { runTests(); }
        catch (Throwable error) { failure = error; }
        finally { Gdx.app.exit(); }
    }

    private static void checkSensor(Entity entity, Actor.Role role, float pixels) {
        var actor = Actor.MAPPER.get(entity);
        var body = body(entity);
        require(actor.role() == role && body.getType() == BodyDef.BodyType.DynamicBody,
            "Map actor has its authored role and a dynamic body");
        for (var fixture : body.getFixtureList()) {
            if (fixture.isSensor() && fixture.getShape() instanceof CircleShape circle) {
                require(fixture.getFilterData().maskBits == 0 && circle.getRadius() == pixels * GameConsts.UNIT_SCALE
                    && circle.getPosition().equals(new Vector2(actor.feetX(), actor.feetY())),
                    "Attached circle uses the authored pixel radius and physical feet center without contacts");
                return;
            }
        }
        throw new AssertionError("Missing attached awareness circle for " + role);
    }

    private void runTests() throws ReflectiveOperationException {
        GAME.create();
        initialized = true;
        GAME.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        Gdx.app.setLogLevel(Application.LOG_ERROR);
        var screens = (ScreenManager) field(GameCore.class, "screenManager").get(GAME);
        var loaded = (Map<?, ?>) field(ScreenManager.class, "loadedScreens").get(screens);
        bind((GameScreen) loaded.get("GameScreen"));
        for (int i = 0; i < 200 && tiled.getCurrentMap() == null; i++) { GAME.render(); }
        require(tiled.getCurrentMap() != null, "Boot finishes loading the actual map");
        var time = GAME.getEngine().getSystem(WorldTimeSystem.class);
        checkCampfire();
        var player = player();
        atPoint(player, "PlayerSpawn");
        var actualActors = GAME.getEngine().getEntitiesFor(Family.all(CompositeCharacter.class).exclude(Player.class).get());
        require(actualActors.size() == 2, "Actual startup map owns both actors");
        var oldNpc = actualActors.first();
        var oldEnemy = actualActors.get(1);
        require(Facing.MAPPER.get(player).getDirection() == Facing.Direction.DOWN
            && Facing.MAPPER.get(oldNpc).getDirection() == Facing.Direction.LEFT
            && Animation2D.MAPPER.get(oldNpc).getFdirection() == Facing.Direction.LEFT,
            "Player inherits the Tiled facing and the NPC override initializes both facing and animation");
        var awareness = GAME.getEngine().getSystem(AwarenessSystem.class);
        var gameData = GAME.getGameData();
        var npc = gameData.actorsData().npc().get("basic_npc");
        var enemy = gameData.actorsData().enemies().get("brainless_undead");
        checkSensor(oldNpc, Actor.Role.NPC, npc.detectionBounds().radius());
        checkSensor(oldEnemy, Actor.Role.ENEMY, enemy.detectionBounds().radius());
        require(Health.MAPPER.get(oldNpc).getMaximum() == npc.maxHealth()
            && Health.MAPPER.get(oldEnemy).getMaximum() == enemy.maxHealth(), "Map actors use authored maximum health");
        require(Actor.MAPPER.get(player).role() == Actor.Role.PLAYER && body(player).getFixtureList().size == 2,
            "Player is detectable without owning a third fixture");
        require(ActorAi.MAPPER.get(oldNpc).behaviorGraphKey().equals(npc.behaviorGraph())
            && ActorAi.MAPPER.get(oldEnemy).behaviorGraphKey().equals(enemy.behaviorGraph()), "Spawned actors use their authored graph keys");
        verifyDredgeVision(player, awareness);
        verifyAuthoredVisionShapes(player, awareness);
        verifyActorAi(oldNpc, oldEnemy, player, awareness);
        var oldNpcBody = body(oldNpc);
        var oldEnemyBody = body(oldEnemy);
        var oldNpcHealth = Health.MAPPER.get(oldNpc);
        var oldEnemyHealth = Health.MAPPER.get(oldEnemy);
        oldNpcHealth.damage(1);
        oldEnemyHealth.damage(1);
        var initialMap = tiled.getCurrentMap();
        var initialBody = body(player);
        var initialTriggers = tiled.getMapTriggers();
        var oldObjects = new ArrayList<Entity>();
        var entities = GAME.getEngine().getEntities();
        entities.forEach(entity -> { if (entity != player) { oldObjects.add(entity); } });
        int initialBodies = world.getBodyCount();
        var actual = tiled.getMapTriggers().sensors().stream().filter(sensor -> sensor.name().equals("Teleport")).findFirst().orElseThrow();
        enter("Teleport");
        if (actual.targetMap().equals("test_tiled")) {
            require(player() != player && body(player()) != initialBody && tiled.getCurrentMap() == initialMap,
                "Actual sample explicit ID rebuilds player and physics, reusing loaded asset data");
            require(tiled.getMapTriggers() != initialTriggers && !oldObjects.isEmpty()
                && oldObjects.stream().noneMatch(entity -> entities.contains(entity, true))
                && entities.size() == oldObjects.size() + 1 && world.getBodyCount() == initialBodies,
                "Actual map rebuilds triggers, environmental entities and bodies");
            require(actualActors.size() == 2 && !actualActors.contains(oldNpc, true) && !actualActors.contains(oldEnemy, true),
                "Actual map replacement removes both old actors and recreates both");
            require(actualActors.first() != actualActors.get(1)
                && Loadout.MAPPER.get(actualActors.first()) != Loadout.MAPPER.get(oldNpc)
                && Loadout.MAPPER.get(actualActors.get(1)) != Loadout.MAPPER.get(oldEnemy),
                "Actor loadouts are fresh rather than session-owned");
            var newNpc = actualActors.first();
            var newEnemy = actualActors.get(1);
            require(Loadout.MAPPER.get(newNpc).getWeapon() == Loadout.MAPPER.get(oldNpc).getWeapon()
                && Loadout.MAPPER.get(newEnemy).getWeapon() == Loadout.MAPPER.get(oldEnemy).getWeapon(),
                "Rebuilt actors retain their validated immutable weapons, not their old loadouts");
            require(body(newNpc) != oldNpcBody && body(newNpc).getFixtureList().size == 3
                && Health.MAPPER.get(newNpc) != oldNpcHealth && Health.MAPPER.get(newNpc).getCurrent() == npc.maxHealth(),
                "Map replacement recreates the NPC body, fixtures and health");
            require(body(newEnemy) != oldEnemyBody && body(newEnemy).getFixtureList().size == 3
                && Health.MAPPER.get(newEnemy) != oldEnemyHealth && Health.MAPPER.get(newEnemy).getCurrent() == enemy.maxHealth(),
                "Map replacement recreates the enemy body, fixtures and health");
            require(awareness.inRange(oldEnemy, Actor.Role.PLAYER).isEmpty(), "Retired enemy cannot query after travel");
            checkSensor(newNpc, Actor.Role.NPC, npc.detectionBounds().radius());
            checkSensor(newEnemy, Actor.Role.ENEMY, enemy.detectionBounds().radius());
            atPoint(player(), actual.targetSpawn());
            System.out.println("MapTravelTest: actual test_tiled/" + actual.targetSpawn() + " rebuilt");
        } else {
            require("THIS".equalsIgnoreCase(actual.targetMap()) && player() == player && body(player()) == initialBody,
                "Legacy sample THIS remains in-place");
            atPoint(player(), actual.targetSpawn());
        }
        var npcCorpse = actualActors.first();
        var survivor = actualActors.get(1);
        var mapBeforeDeath = tiled.getCurrentMap();
        int beforeNpcDeath = world.getBodyCount();
        kill(npcCorpse);
        verifyDeathPose(npcCorpse);
        require(actualActors.size() == 1 && actualActors.first() == survivor
            && world.getBodyCount() == beforeNpcDeath - 1, "Expired NPC is removed with its native body, not respawned");
        var survivorHealth = Health.MAPPER.get(survivor);
        survivorHealth.damage(1);
        exitFromActors(player());
        verifyPlayerRespawn("PlayerSpawn", false);
        require(tiled.getCurrentMap() == mapBeforeDeath && actualActors.first() == survivor
            && actualActors.size() == 1 && Health.MAPPER.get(survivor) == survivorHealth
            && survivorHealth.getCurrent() == survivorHealth.getMaximum() - 1,
            "PLAYER-point respawn preserves the survivor, its damage and the expired NPC's absence");
        kill(survivor);
        screen.hide();
        require(world.getBodyCount() == 0, "Hiding with an active corpse releases all native bodies");
        screen.show();
        var rebuiltNpc = actor(Actor.Role.NPC);
        var remountedEnemy = actor(Actor.Role.ENEMY);
        require(rebuiltNpc != npcCorpse && Health.MAPPER.get(rebuiltNpc).isAlive(), "Expired NPC rebuilds on a fresh runtime");
        require(remountedEnemy != survivor && !Health.MAPPER.get(remountedEnemy).isAlive()
            && body(remountedEnemy).isActive(), "Only the in-progress enemy corpse resumes on remount");
        verifyDeathPose(remountedEnemy);
        require(actualActors.size() == 1 && actualActors.first() == rebuiltNpc, "Remounted enemy corpse expires in place");
        screens.unloadScreen("GameScreen");
        require(actualActors.size() == 0, "Disposing the actual map removes both actors");
        require(!GAME.getAssetService().isLoaded(TiledMap.class, "test_tiled"), "Disposal releases the starting map");
        require(GAME.getAssetService().isLoaded(TextureAtlas.class, ObjectAssets.OBJECTS.id()),
            "Removing the map does not unload the shared objects atlas");

        installLightFixtures();
        var entry = ManifestLoader.parseMapManifest(A);
        var startupAmbient = GameConsts.NIGHT_AMBIENT;
        var startupLayers = GameConsts.DEBUG_LAYERS;
        try {
            GameConsts.NIGHT_AMBIENT = new GameConsts.NightAmbient("#0000FF", .25f);
            // Inspect world pixels without diagnostic overlays on the synthetic travel maps.
            GameConsts.DEBUG_LAYERS = new GameConsts.DebugLayers(false, false, false, false, true);
            bind(new GameScreen(entry));
        } finally {
            GameConsts.NIGHT_AMBIENT = startupAmbient;
            GameConsts.DEBUG_LAYERS = startupLayers;
        }
        require(GAME.getEngine().getSystem(PhysicDebugRenderSystem.class) == null
            && GAME.getEngine().getSystem(TriggerDebugRenderSystem.class) == null, "Disabled debug systems are not installed");
        screens.loadScreen("travel", screen);
        screens.switchScreens("travel");
        time = GAME.getEngine().getSystem(WorldTimeSystem.class);
        var changes = new ArrayList<String>();
        GAME.getEngine().getSystem(EventSystem.class).subscribe(Event.Map.Changed.class, event -> changes.add(event.mapId()));
        atPoint(player(), "PlayerSpawn");
        frame(); // Boot inside the self portal; the rebuilt entity must not trigger it again.
        var start = player();
        atPoint(start, "PlayerSpawn");
        for (int i = 0; i < 5; i++) { frame(); }
        require(player() == start && changes.equals(List.of(A, A)), "Only boot and one explicit reload at arrival");

        checkLightMount(false);
        var sourceLights = lights();
        var sourceFixtures = fixtures();
        var redCenter = center("red");
        int daylight = pixel(redCenter);
        require((daylight >>> 8) == 0xffffff, "White static art is unmodified in the initial daylight frame");
        Gdx.input.getInputProcessor().keyDown(Input.Keys.N);
        Gdx.input.getInputProcessor().keyUp(Input.Keys.N);
        screen.render(0);
        checkRedLight(redCenter);
        int lit = pixel(redCenter);

        var health = Health.MAPPER.get(start);
        var facing = Facing.MAPPER.get(start);
        facing.setDirection(Facing.Direction.LEFT);
        var loadout = Loadout.MAPPER.get(start);
        loadout.setWeapon("basic_bow");
        var head = GAME.getAssetService().get(TextureAtlas.class, CharacterAssets.HEAD.id());
        for (var region : toList(head)) {
            if (region.name.startsWith("basic/")) {
                head.addRegion(region.name.replaceFirst("basic/", "travel-test/"), region).index = region.index;
            }
        }
        var equipment = new Loadout.Equipment("travel-test", "basic", "basic", "basic");
        loadout.setEquipment(equipment);

        var sourceMap = tiled.getCurrentMap();
        int sourceBodies = world.getBodyCount();
        exitPortals();
        var input = Gdx.input.getInputProcessor();
        input.keyDown(Input.Keys.SPACE); screen.render(0f);
        input.keyUp(Input.Keys.SPACE); screen.render(0f);
        input.keyDown(Input.Keys.SPACE); input.keyDown(Input.Keys.W); screen.render(0f);
        require(!BowAim.MAPPER.get(start).isAiming() && arrowCount() == 1
            && Combat.MAPPER.get(start).isCoolingDown("basic_bow", Combat.AttackSlot.PRIMARY),
            "Depart with held inputs, a live arrow and an active cooldown; immediate redraw is blocked");
        var oldBody = body(start);
        // Land a hit immediately before the transition, too recent to expire normally.
        time.update((float) ((30 - time.getTotalInGameSeconds() % 60 + 60) % 60 * time.getDayLengthMinutes() / 1440));
        screen.render(0);
        var fullHud = hudGlyphs();
        DamageFeedbackProbe.hit(start, health.getMaximum() / 3, Facing.Direction.RIGHT);
        int damagedHealth = health.getCurrent();
        screen.render(0);
        var damagedHud = hudGlyphs();
        require(!fullHud.isEmpty() && !damagedHud.isEmpty() && !damagedHud.equals(fullHud)
            && DamageFeedbackProbe.count(start) == 1, "Active damage updates the source HUD and produces a transient number");
        var beforeSelfTravel = time.getTotalInGameSeconds();
        enterNamed("self");
        var rebuilt = player();
        require(java.util.Collections.disjoint(sourceLights, lights()) && java.util.Collections.disjoint(sourceFixtures, fixtures()),
            "No previous emitters or fixtures in the first frame of a named same-ID rebuild");
        checkRedLight(redCenter);
        sourceLights = lights();
        sourceFixtures = fixtures();
        require(GAME.getEngine().getSystem(WorldTimeSystem.class) == time
            && time.getTotalInGameSeconds() > beforeSelfTravel,
            "Named travel retains the session world-time system and accumulated time");
        require(rebuilt != start && body(rebuilt) != oldBody && tiled.getCurrentMap() == sourceMap,
            "Reentry reloads the same logical map and creates fresh runtime entities and bodies");
        require(world.getBodyCount() == sourceBodies, "Self reload leaves no extra bodies");
        atPoint(rebuilt, "PlayerSpawn");
        require(Health.MAPPER.get(rebuilt) == health && health.getCurrent() == damagedHealth && hudGlyphs().equals(damagedHud),
            "First destination HUD retains the same live current and maximum health and clock minute");
        require(DamageFeedbackProbe.count(start) == 0 && DamageFeedbackProbe.count(rebuilt) == 0,
            "Retiring a runtime drops the active number instead of carrying it to the new player");
        require(Facing.MAPPER.get(rebuilt) == facing && facing.getDirection() == Facing.Direction.LEFT, "Facing survives");
        require(Loadout.MAPPER.get(rebuilt) == loadout && loadout.getEquipment().equals(equipment)
            && loadout.getWeaponId().equals("basic_bow"), "Live loadout preserves equipped gear and weapon");
        require(arrowCount() == 0 && !BowAim.MAPPER.get(rebuilt).isAiming(), "Travel discards arrows and aiming");
        require(!Combat.MAPPER.get(rebuilt).isAttacking() && !Combat.MAPPER.get(rebuilt).hasAttackRequest()
            && !Combat.MAPPER.get(rebuilt).isCoolingDown("basic_bow", Combat.AttackSlot.PRIMARY),
            "Fresh combat state includes a cleared cooldown");
        input.keyDown(Input.Keys.W); input.keyDown(Input.Keys.SPACE); frame();
        input.keyUp(Input.Keys.W); input.keyUp(Input.Keys.SPACE); frame();
        atPoint(rebuilt, "PlayerSpawn");
        require(body(rebuilt).getLinearVelocity().isZero() && Controller.MAPPER.get(rebuilt).getHeldDirection().isZero()
            && !BowAim.MAPPER.get(rebuilt).isAiming() && arrowCount() == 0, "Held input and release do not cross arrival");

        for (String invalid : List.of("unknown", "bad-area", "bad-npc", "bad-item", "bad-missing")) {
            enter(invalid);
            frame(); frame();
            require(player() == rebuilt && tiled.getCurrentMap() == sourceMap && world.getBodyCount() == sourceBodies,
                "Invalid destination preserves the live map and player: " + invalid);
            require(!GAME.getAssetService().isLoaded(TiledMap.class, B)
                && !GAME.getAssetService().isLoaded(TextureAtlas.class, B) && !GAME.getAssetService().isLoaded(Sound.class, "TRAVEL_B"),
                "Invalid destination releases the candidate assets: " + invalid);
        }
        verifyStagedFailure(sourceMap, rebuilt, sourceBodies, redCenter);
        verifyPlayerSetupTravelFailure(rebuilt);
        input.keyDown(Input.Keys.D); frame();
        require(body(rebuilt).getLinearVelocity().x > 0, "Player is still controllable after failed travel");
        input.keyUp(Input.Keys.D); frame();

        exitPortals();
        input.keyDown(Input.Keys.SHIFT_LEFT); frame();
        input.keyUp(Input.Keys.SHIFT_LEFT);
        var oldAttack = Combat.MAPPER.get(rebuilt);
        for (int i = 0; i < 120 && oldAttack.getSensor() == null; i++) { frame(); }
        require(oldAttack.isAttacking() && oldAttack.getSensor() != null, "Depart with an active melee fixture");
        enterNamed("other");
        var visitor = player();
        require(java.util.Collections.disjoint(sourceLights, lights()) && java.util.Collections.disjoint(sourceFixtures, fixtures()),
            "No source emitter or fixture remains on the first destination frame");
        checkLightMount(true);
        int panel = pixel(redCenter);
        require((panel >>> 16) == 0 && Math.abs((panel >>> 8 & 255) - 64) <= 2,
            "White panel where the retired red light and solid stood shows only the captured ambient: " + Integer.toHexString(panel));
        checkRedLight(center("red"));
        System.out.printf("MapTravelTest: same world point RGBA: A/day=%08x, A/night=%08x, B/first night frame=%08x%n",
            daylight, lit, panel);
        require(visitor != rebuilt && tiled.getCurrentMap() != sourceMap, "Independent manifest ID changes runtime map and player");
        require(!oldAttack.isAttacking() && oldAttack.getSensor() == null && !Combat.MAPPER.get(visitor).isAttacking()
            && body(visitor).getFixtureList().size == 2, "Travel destroys the outgoing active melee fixture");
        require(!GAME.getAssetService().isLoaded(TiledMap.class, A) && !GAME.getAssetService().isLoaded(TextureAtlas.class, A)
            && !GAME.getAssetService().isLoaded(Music.class, "TRAVEL_A"), "Old map, atlas and music are released");
        require(GAME.getAssetService().isLoaded(TiledMap.class, B) && GAME.getAssetService().isLoaded(Sound.class, "TRAVEL_B"),
            "Independent map assets are loaded");
        atPoint(visitor, "arrival");
        for (int i = 0; i < 5; i++) { frame(); }
        require(player() == visitor, "Overlapping return portal waits for an exit and reentry");
        var visitorBody = body(visitor);
        var visitorLights = lights();
        var beforeLocal = seconds(screen);
        enter("local");
        require(night(screen) && seconds(screen) == beforeLocal + 2d * GameConsts.PHYSIC_INTERVAL
                && lights().equals(visitorLights), "THIS teleport keeps pulse time, mode and mounted light identities");
        require(player() == visitor && body(visitor) == visitorBody, "THIS retains player and body identity");
        atPoint(visitor, "local-landing");
        checkRedLight(center("red"));

        var beforeHideShow = time.getTotalInGameSeconds();
        var beforeRemount = seconds(screen);
        screens.switchScreens("travel");
        require(night(screen) && seconds(screen) == beforeRemount && java.util.Collections.disjoint(visitorLights, lights()),
            "Hide/show rebuilds the lights without resetting phase or mode");
        screen.render(0f);
        checkRedLight(center("red"));
        require(GAME.getEngine().getSystem(WorldTimeSystem.class) == time
            && time.getTotalInGameSeconds() == beforeHideShow,
            "Hide/show retains world time without advancing while hidden");
        require(player() != visitor && Health.MAPPER.get(player()) == health && Loadout.MAPPER.get(player()) == loadout,
            "Hide/show remounts the current map and retains live player state");
        atPoint(player(), "arrival");
        enter("local"); // Exit the arrival portal again before returning.
        var otherMap = tiled.getCurrentMap();
        verifyPlayerRespawn("arrival", true);
        require(tiled.getCurrentMap() == otherMap, "Respawn uses the named arrival when the current map has no PLAYER point");
        verifyPlayerSetupRespawnFailure();
        frame();
        require(tiled.getCurrentMap() == otherMap, "Respawn inside a return portal suppresses it until leave and reentry");
        enter("local");
        var outgoingNpc = actor(Actor.Role.NPC);
        kill(outgoingNpc);
        var outgoingBody = body(outgoingNpc);
        var beforeImpulse = outgoingBody.getPosition().cpy();
        outgoingBody.applyLinearImpulse(new Vector2(.5f * outgoingBody.getMass(), 0), outgoingBody.getWorldCenter(), true);
        for (int i = 0; i < 8; i++) { screen.render(1f / 32f); }
        require(!outgoingBody.getPosition().equals(beforeImpulse), "A dying NPC responds to an external impulse");
        int outgoingFrame = Animation2D.MAPPER.get(outgoingNpc).getFrameIndex();
        enterNamed("back");
        // The corpse can still move in the final source tick; travel snapshots its interpolated pose.
        var corpseLocation = Transform.MAPPER.get(outgoingNpc).getPosition().cpy();
        atPoint(player(), "PlayerSpawn");
        require(!GAME.getEngine().getEntities().contains(outgoingNpc, true), "Travel retires an in-progress corpse");
        require(GAME.getAssetService().isLoaded(TiledMap.class, A) && !GAME.getAssetService().isLoaded(Sound.class, "TRAVEL_B"),
            "Travel back loads the original manifest and releases B-owned sound");
        require(Health.MAPPER.get(player()) == health && world.getBodyCount() == sourceBodies, "Returning preserves state and balances body ownership");
        enterNamed("other");
        var returnedCorpse = actor(Actor.Role.NPC);
        var returnedAnimation = Animation2D.MAPPER.get(returnedCorpse);
        require(returnedCorpse != outgoingNpc && !Health.MAPPER.get(returnedCorpse).isAlive()
            && body(returnedCorpse).isActive() && body(returnedCorpse).getPosition().equals(corpseLocation)
            && returnedAnimation.getFrameIndex() >= outgoingFrame && returnedAnimation.getDeathSeconds() > .25,
            "Quick return restores the corpse at its departure pose without replaying from frame zero");
        enter("local");
        enterNamed("back");
        int offMapTicks = (int) Math.ceil(32d * (returnedAnimation.getPlaybackDuration() + 5d));
        for (int i = 0; i < offMapTicks; i++) { screen.render(1f / 32f); }
        enterNamed("other");
        require(Health.MAPPER.get(actor(Actor.Role.NPC)).isAlive(), "Expired off-map corpse permits a fresh actor on return");
        var interrupted = player();
        kill(interrupted);
        var interruptedPosition = body(interrupted).getPosition().cpy();
        screen.hide();
        require(world.getBodyCount() == 0, "Hide while the player is dying releases its body and sensor registrations");
        screen.render(1f);
        screen.show();
        var remountedCorpse = player();
        require(remountedCorpse != interrupted && !health.isAlive() && !Controller.MAPPER.has(remountedCorpse)
            && body(remountedCorpse).isActive() && body(remountedCorpse).getPosition().equals(interruptedPosition)
            && Animation2D.MAPPER.get(remountedCorpse).getDeathSeconds() == 0d,
            "Remount resumes the player corpse without aging it while hidden or reattaching input");
        verifyDeathPose(remountedCorpse);
        atPoint(player(), "arrival");
        require(health.getCurrent() == health.getMaximum(), "Remounted player respawns only after the corpse expires");

        screens.unloadScreen("travel");
        require(lights().isEmpty(), "Screen teardown retires every mounted emitter");
        bind(new GameScreen(entry));
        screens.loadScreen("fresh", screen);
        screens.switchScreens("fresh");
        var fresh = player();
        require(Health.MAPPER.get(fresh) != health && Health.MAPPER.get(fresh).getCurrent() == GAME.getGameData().playerData().maxHealth()
            && Loadout.MAPPER.get(fresh).getWeaponId().equals(GAME.getGameData().playerData().loadout().weapon())
            && Facing.MAPPER.get(fresh).getDirection() == Facing.Direction.UP, "A fresh session uses JSON defaults and the starting marker's facing");
        require(!night(screen) && seconds(screen) == 0d && lights().size() == 4,
            "New screen has a fresh day session and only its own map lights");
        var freshTime = GAME.getEngine().getSystem(WorldTimeSystem.class);
        require(freshTime != time && freshTime.getTotalInGameSeconds() == 21_600,
            "A fresh GameScreen starts a fresh world-time session");

        screens.unloadScreen("fresh");
        bind(new GameScreen(ManifestLoader.parseMapManifest(B)));
        screens.loadScreen("playerless", screen);
        var valid = GAME.getGameData();
        try {
            var invalid = new HashMap<>(valid.objectsData());
            invalid.remove("wisp");
            setObjects(invalid);
            try {
                screens.switchScreens("playerless");
                throw new AssertionError("Invalid object should fail the initial mount");
            } catch (IllegalArgumentException expected) {
                require(expected.getMessage().contains("wisp"), "Show fails during object preparation");
            }
            input.keyDown(Input.Keys.N);
            screen.render(.02f);
            require(!night(screen) && seconds(screen) == 0d && world.getBodyCount() == 0 && lights().isEmpty(),
                "Failed show starts neither the session nor its mounted lights and bodies");
        } finally { field(GameCore.class, "gameData").set(GAME, valid); }
        screens.switchScreens("playerless");
        input.keyDown(Input.Keys.N); screen.render(0f);
        require(!night(screen), "A key held from the failed show cannot toggle on retry");
        input.keyUp(Input.Keys.N);
        require(GAME.getEngine().getEntitiesFor(Family.all(Player.class).get()).size() == 0,
            "Direct entry without a PLAYER marker mounts the map without a player");
        input.keyDown(Input.Keys.N); input.keyUp(Input.Keys.N); frame();
        require(night(screen) && seconds(screen) == GameConsts.PHYSIC_INTERVAL, "Night input works without a player");
    }

    private void installLightFixtures() throws ReflectiveOperationException {
        var objects = new HashMap<>(GAME.getGameData().objectsData());
        try (var file = Gdx.files.classpath("fixtures/travel-lights.json").read()) {
            objects.putAll(DataLoader.parseObjectDefinitions(file));
        } catch (java.io.IOException e) { throw new AssertionError(e); }
        setObjects(objects);
        var atlas = GAME.getAssetService().get(TextureAtlas.class, ObjectAssets.OBJECTS.id());
        var white = new Pixmap(32, 32, Pixmap.Format.RGBA8888);
        try {
            white.setColor(1, 1, 1, 1);
            white.fill();
            var texture = new Texture(white);
            // addRegion transfers this texture to the shared objects atlas, which owns disposal.
            for (String key : List.of("red-lamp", "blue-lamp", "panel")) { atlas.addRegion(key, texture, 0, 0, 32, 32); }
        } finally { white.dispose(); }
    }

    private void verifyDredgeVision(Entity player, AwarenessSystem awareness) {
        var engine = GAME.getEngine();
        require(!engine.getSystem(HoardSystem.class).isActive(), "Dredge vision is tested outside Hoard");
        float unit = GameConsts.UNIT_SCALE;
        // Use the real authored enemy on test_tiled, positioned away from map geometry.
        var dredge = engine.getSystem(EntityFactory.class).getMapActor(new Vector2(-200 / unit, -200 / unit),
            Actor.Role.ENEMY, "dredge", Facing.Direction.LEFT);
        engine.addEntity(dredge);
        var playerBody = body(player);
        var original = playerBody.getPosition().cpy();
        var velocity = playerBody.getLinearVelocity().cpy();
        try {
            playerBody.setLinearVelocity(0, 0);
            require(dredge.getComponent(ArenaGuard.class) == null, "Ordinary Dredge has no arena home");
            var actor = Actor.MAPPER.get(dredge);
            var playerActor = Actor.MAPPER.get(player);
            var feet = body(dredge).getWorldPoint(new Vector2(actor.feetX(), actor.feetY())).cpy();
            var rear = feet.cpy().add(72 * unit - playerActor.feetX(), -playerActor.feetY());
            playerBody.setTransform(rear, 0);
            require(awareness.inRange(dredge, Actor.Role.PLAYER).equals(List.of(player)),
                "The rear player is in Dredge's authored detection range");
            var ai = ActorAi.MAPPER.get(dredge);
            awareness.update(0f);
            require(ai.mode() == ActorAi.Mode.ENGAGE && Facing.MAPPER.get(dredge).getDirection() == Facing.Direction.RIGHT,
                "Actual Dredge outside Hoard detects and faces a visible player behind it");
            var combat = Combat.MAPPER.get(dredge);
            awareness.update(.25f);
            require(combat.requestedTarget() == player && combat.consumeAttackRequest() == Combat.AttackSlot.SECONDARY,
                "Ordinary Dredge uses its authored graph to request the lunge at extended range");
            playerBody.setTransform(rear.cpy().sub(44 * unit, 0), 0);
            awareness.update(0f);
            awareness.update(.25f);
            require(combat.requestedTarget() == player && combat.consumeAttackRequest() == Combat.AttackSlot.PRIMARY,
                "Stationary targets in melee range receive the primary instead");
            playerBody.setTransform(rear, 0);

            var wall = world.createBody(new BodyDef());
            var shape = new PolygonShape();
            try {
                wall.setTransform(feet.x + 36 * unit, feet.y, 0);
                shape.setAsBox(4 * unit, 24 * unit);
                wall.createFixture(shape, 0);
                awareness.update(0f);
                require(ai.mode() == ActorAi.Mode.INVESTIGATE, "Solid cover breaks sight and ordinary Dredge investigates");
            } finally {
                shape.dispose();
                world.destroyBody(wall);
            }
            Facing.MAPPER.get(dredge).setDirection(Facing.Direction.LEFT);
            awareness.update(0f);
            require(ai.mode() == ActorAi.Mode.ENGAGE, "Ordinary Dredge reacquires behind itself when cover clears");
            playerBody.setTransform(rear.cpy().add(ai.detectionRadius(), 0), 0);
            awareness.update(0f);
            require(ai.mode() == ActorAi.Mode.INVESTIGATE, "Full-circle vision still respects Dredge's detection radius");
        } finally {
            playerBody.setTransform(original, 0);
            playerBody.setLinearVelocity(velocity);
            engine.removeEntity(dredge);
        }
    }

    private void verifyAuthoredVisionShapes(Entity player, AwarenessSystem awareness) throws ReflectiveOperationException {
        var original = GAME.getGameData();
        var enemies = new HashMap<>(original.actorsData().enemies());
        // Keep the spawn keys and all other fields; change only the authored shape.
        enemies.compute("brainless_undead", (_, enemy) -> withVisionShape(enemy, Shape.FULL_CIRCLE));
        enemies.compute("dredge", (_, enemy) -> withVisionShape(enemy, Shape.FORWARD_SEMICIRCLE));
        var gameDataField = field(GameCore.class, "gameData");
        gameDataField.set(GAME, new GameData(original.playerData(), original.weaponsData(), original.projectilesData(),
            new ActorsData(original.actorsData().npc(), enemies), original.objectsData()));
        var playerBody = body(player);
        var start = playerBody.getPosition().cpy();
        try {
            var engine = GAME.getEngine();
            var factory = engine.getSystem(EntityFactory.class);
            var playerActor = Actor.MAPPER.get(player);
            float unit = GameConsts.UNIT_SCALE;
            for (String key : List.of("brainless_undead", "dredge")) {
                boolean fullCircle = enemies.get(key).detectionBounds().shape() == Shape.FULL_CIRCLE;
                var enemy = factory.getMapActor(new Vector2(-200 / unit, -200 / unit), Actor.Role.ENEMY, key, Facing.Direction.LEFT);
                engine.addEntity(enemy);
                try {
                    var actor = Actor.MAPPER.get(enemy);
                    var feet = body(enemy).getWorldPoint(new Vector2(actor.feetX(), actor.feetY())).cpy();
                    var aligned = feet.cpy().sub(playerActor.feetX(), playerActor.feetY());
                    playerBody.setTransform(aligned.cpy().add(72 * unit, 0), 0);
                    require(awareness.inRange(enemy, Actor.Role.PLAYER).equals(List.of(player)), key + " still queries the full circle");
                    var ai = ActorAi.MAPPER.get(enemy);
                    checkVisionOutline(feet, ai.detectionRadius(), fullCircle); // Still facing left, before AI can turn.
                    awareness.update(0f);
                    require(ai.mode() == (fullCircle ? ActorAi.Mode.ENGAGE : ActorAi.Mode.WANDER),
                        key + " rear acquisition follows the edited shape, not the spawn key");
                    if (!fullCircle) {
                        playerBody.setTransform(aligned.sub(72 * unit, 0), 0);
                        awareness.update(0f);
                        require(ai.mode() == ActorAi.Mode.ENGAGE, key + " still acquires in front");
                    }
                } finally { engine.removeEntity(enemy); }
            }
        } finally {
            playerBody.setTransform(start, 0);
            gameDataField.set(GAME, original);
        }
    }

    private static Enemy withVisionShape(Enemy enemy, Shape shape) {
        return new Enemy(enemy.name(), enemy.moveSpeed(), enemy.maxHealth(), enemy.weapon(), enemy.animation(),
            enemy.sounds(), enemy.logicalSize(), enemy.collision(), enemy.hitboxBounds(),
            new EnemyDetectionBounds(enemy.detectionRadius(), shape), enemy.behaviorGraph(), enemy.infightChance());
    }

    private void checkVisionOutline(Vector2 feet, float radius, boolean fullCircle) {
        int size = 128;
        var camera = new OrthographicCamera(3 * radius, 3 * radius);
        camera.position.set(feet.x, feet.y, 0);
        camera.update();
        var target = new FrameBuffer(Pixmap.Format.RGBA8888, size, size, false);
        var overlay = new PhysicDebugRenderSystem(world, camera);
        target.begin();
        try {
            Gdx.gl.glClearColor(0, 0, 0, 1);
            Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
            overlay.update(0f);
            var image = Pixmap.createFromFrameBuffer(0, 0, size, size);
            try {
                require(hasOutline(image, size / 6, size / 2), "Debug draws the front arc for either shape");
                require(hasOutline(image, 5 * size / 6, size / 2) == fullCircle,
                    "Debug draws the rear arc only for full-circle vision");
            } finally { image.dispose(); }
        } finally {
            target.end();
            overlay.dispose();
            target.dispose();
        }
    }

    private static boolean hasOutline(Pixmap image, int x, int y) {
        for (int dy = -2; dy <= 2; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                if ((image.getPixel(x + dx, y + dy) >>> 8) != 0) { return true; }
            }
        }
        return false;
    }

    private void verifyActorAi(Entity npc, Entity enemy, Entity player, AwarenessSystem awareness) {
        var npcPosition = body(npc).getPosition().cpy();
        var enemyPosition = body(enemy).getPosition().cpy();
        var playerPosition = body(player).getPosition().cpy();
        var combat = Combat.MAPPER.get(enemy);
        // Keep live Box2D combat in open space and the wandering NPC out of both the pursuit and retreat paths.
        var npcStart = new Vector2(-110, -160);
        body(npc).setTransform(npcStart, 0);
        body(enemy).setTransform(-100, -100, 0);
        body(player).setTransform(-90, -100, 0);
        boolean npcMoved = false, enemyMoved = false;
        for (int i = 0; i < 190 && !(npcMoved && enemyMoved); i++) {
            screen.render(1f / 60f);
            npcMoved |= !body(npc).getPosition().epsilonEquals(npcStart, .01f);
            enemyMoved |= !body(enemy).getPosition().epsilonEquals(-100, -100, .01f);
        }
        require(npcMoved && enemyMoved && combat.getAttackId() == 0,
            "Both actors physically wander after their initial wait without attacking out of range");
        body(enemy).setTransform(-100, -100, 0);
        Facing.MAPPER.get(enemy).setDirection(Facing.Direction.RIGHT);
        body(player).setTransform(-100 + 80f * GameConsts.UNIT_SCALE, -100, 0);
        var originalHealth = Health.MAPPER.get(player);
        var testHealth = new Health(100); // The pursuit check needs a survivor independently of authored player HP.
        player.add(testHealth);
        try {
            screen.render(1f / 60f);
            require(awareness.inRange(enemy, Actor.Role.PLAYER).equals(List.of(player))
                && Facing.MAPPER.get(enemy).getDirection() == Facing.Direction.RIGHT && !combat.isAttacking()
                && body(enemy).getLinearVelocity().x > 0, "Enemy faces and pursues a detected player outside melee range");
            for (int i = 0; i < 120 && !combat.isAttacking(); i++) { screen.render(1f / 60f); }
            require(combat.isAttacking(), "Enemy closes the gap and starts the attack without repositioning the player");
            for (int i = 0; i < 15; i++) { screen.render(1f / 60f); }
            require(testHealth.getCurrent() == testHealth.getMaximum() && combat.getSensor() == null,
                "Visible planted swing gives at least 250 ms before hit");
            for (int i = 0; i < 12; i++) { screen.render(1f / 60f); }
            require(testHealth.getCurrent() >= testHealth.getMaximum() - 20
                && testHealth.getCurrent() <= testHealth.getMaximum() - 15
                && body(enemy).getLinearVelocity().isZero() && DamageFeedbackProbe.count(player) == 1,
                "Enemy deals one weapon hit and creates one player feedback number while standing still");
            var retreat = body(enemy).getPosition().cpy().add(.5f, 2.5f);
            body(player).setTransform(retreat, 0);
            for (int i = 0; i < 90 && combat.isAttacking(); i++) { screen.render(1f / 60f); }
            for (int i = 0; i < 8; i++) { screen.render(1f / 60f); }
            require(!combat.isAttacking() && combat.getSensor() == null && body(enemy).getLinearVelocity().isZero(),
                "After the sensor disappears, there is time to approach safely");
            for (int i = 0; i < 8; i++) { screen.render(1f / 60f); }
            require(!combat.isAttacking() && body(enemy).getLinearVelocity().y > 0f
                && body(enemy).getLinearVelocity().x > 0f && Facing.MAPPER.get(enemy).getDirection() == Facing.Direction.UP,
                "Enemy resumes pursuit and faces the retreating player after recovery");
            verifyWalkingCounter(enemy, player);
        } finally {
            player.add(originalHealth);
            body(npc).setTransform(npcPosition, 0);
            body(enemy).setTransform(enemyPosition, 0);
            body(player).setTransform(playerPosition, 0);
        }
    }

    private void verifyWalkingCounter(Entity enemy, Entity player) {
        var combat = Combat.MAPPER.get(enemy);
        var hp = Health.MAPPER.get(player).getCurrent();
        var loadout = Loadout.MAPPER.get(player);
        var previous = loadout.getWeaponId();
        var input = Controller.MAPPER.get(player).getInputListener();
        var enemyHealth = Health.MAPPER.get(enemy);
        float dt = 1f / 60f;
        long firstSwing = combat.getAttackId();
        var enemyActor = Actor.MAPPER.get(enemy);
        var playerActor = Actor.MAPPER.get(player);
        float unit = GameConsts.UNIT_SCALE;
        // Start inside planted range without overlapping the feet fixtures. Pursuit was tested above.
        var bait = body(enemy).getPosition().cpy().add(
            enemyActor.feetX() - playerActor.feetX() + 22 * unit,
            enemyActor.feetY() - playerActor.feetY() + 8 * unit);
        body(player).setTransform(bait, 0);
        loadout.setWeapon("basic_sword");
        try {
            for (int i = 0; i < 60 && !combat.isAttacking(); i++) { screen.render(dt); }
            require(combat.isAttacking() && combat.getAttackId() > firstSwing, "Bait a second swing");
            require(combat.getAttackFacing() == Facing.Direction.RIGHT, "Second swing commits toward the bait");
            input.offer(InputAction.MOVE_RIGHT, 1);
            for (int i = 0; i < 20; i++) { screen.render(dt); }
            input.offer(InputAction.MOVE_RIGHT, 0);
            require(combat.getSensor() != null && combat.getAttackFacing() == Facing.Direction.RIGHT,
                "Walking out during the cue does not cancel or turn the swing");
            for (int i = 0; i < 90 && combat.isAttacking(); i++) { screen.render(dt); }
            require(ActorAi.MAPPER.get(enemy).recovering() && Health.MAPPER.get(player).getCurrent() == hp,
                "The committed swing whiffs");
            long swing = combat.getAttackId();
            // Keep the enemy looking away from the player's approach during the counter.
            Facing.MAPPER.get(enemy).setDirection(Facing.Direction.LEFT);
            input.offer(InputAction.MOVE_LEFT, 1);
            screen.render(dt);
            input.offer(InputAction.ATTACK_PRIMARY, 1);
            int before = enemyHealth.getCurrent();
            for (int i = 0; i < 25 && enemyHealth.getCurrent() == before; i++) { screen.render(dt); }
            require(enemyHealth.getCurrent() < before && combat.getAttackId() == swing
                && Health.MAPPER.get(player).getCurrent() == hp, "Walk back in and land a normal sword counter before the reset");
            require(ActorAi.MAPPER.get(enemy).retaliationTarget() == player,
                "A confirmed sword hit from behind immediately makes the player the enemy's retaliation target");
        } finally {
            input.offer(InputAction.ATTACK_PRIMARY, 0);
            input.offer(InputAction.MOVE_LEFT, 0);
            input.offer(InputAction.MOVE_RIGHT, 0);
            body(player).setTransform(-90, -100, 0);
            for (int i = 0; i < 60; i++) { screen.render(dt); }
            loadout.setWeapon(previous);
            enemyHealth.restore();
        }
    }

    private static Entity actor(Actor.Role role) {
        for (var actor : GAME.getEngine().getEntitiesFor(Family.all(ActorAi.class, Actor.class).get())) {
            if (Actor.MAPPER.get(actor).role() == role) { return actor; }
        }
        throw new AssertionError("Missing map actor: " + role);
    }

    private void exitFromActors(Entity player) {
        body(player).setTransform(-110, -100, 0);
        screen.render(GameConsts.PHYSIC_INTERVAL);
    }

    private void kill(Entity entity) {
        DamageFeedbackProbe.hit(entity, 2 * Health.MAPPER.get(entity).getMaximum(), Facing.Direction.DOWN);
        screen.render(0f);
        var animation = Animation2D.MAPPER.get(entity);
        require(body(entity).isActive() && !Combat.MAPPER.get(entity).isAttacking()
            && animation.getType() == Animation2D.AnimationType.DEATH && animation.getFrameIndex() == 0,
            "Death keeps the body active, cancels combat and publishes authored frame zero without a physics tick");
    }

    private void verifyDeathPose(Entity corpse) {
        var animation = Animation2D.MAPPER.get(corpse);
        var frames = animation.getAnimation().getKeyFrames();
        var first = (TextureAtlas.AtlasRegion) frames[0];
        require(first.name.equals(animation.regionKey("death", animation.getFdirection())) && frames.length > 1,
            "Death playback uses the authored facing-specific animation");
        float dt = 1f / 32f;
        double animationSeconds = (double) animation.getAnimation().getAnimationDuration() / animation.getSpeed();
        int expiryStep = (int) Math.ceil((animationSeconds + 5d) / dt);
        var region = Graphic.MAPPER.get(corpse);
        int previous = 0;
        boolean sawIntermediate = false;
        var entities = GAME.getEngine().getEntities();
        for (int tick = 1; tick < expiryStep; tick++) {
            screen.render(dt);
            int frameIndex = animation.getFrameIndex();
            sawIntermediate |= frameIndex > 0 && frameIndex < frames.length - 1;
            require(entities.contains(corpse, true) && frameIndex >= previous && region.getRegion() == frames[frameIndex],
                "Death frames advance once, with the corpse still registered before expiry");
            if (tick * dt >= animationSeconds) {
                require(animation.isFinished() && frameIndex == frames.length - 1, "Hold uses the completed animation's final pose");
            }
            previous = frameIndex;
        }
        require(sawIntermediate, "Death animation is not frozen or skipped");
        screen.render(0f);
        screen.pause();
        screen.render(dt);
        require(entities.contains(corpse, true), "Zero and paused simulation time cannot expire a corpse");
        screen.resume();
        screen.render(dt);
        require(!entities.contains(corpse, true), "Corpse retires on the first tick at or after five seconds from animation completion");
    }

    private void verifyPlayerRespawn(String point, boolean checkHud) throws ReflectiveOperationException {
        var corpse = player();
        var loadout = Loadout.MAPPER.get(corpse);
        var health = Health.MAPPER.get(corpse);
        var map = tiled.getCurrentMap();
        var triggers = tiled.getMapTriggers();
        int bodies = world.getBodyCount();
        var time = GAME.getEngine().getSystem(WorldTimeSystem.class);
        double before = time.getTotalInGameSeconds();
        double sessionBefore = seconds(screen);
        var input = Gdx.input.getInputProcessor();
        loadout.setWeapon("basic_bow");
        input.keyDown(Input.Keys.SHIFT_LEFT);
        input.keyUp(Input.Keys.SHIFT_LEFT);
        screen.render(0f);
        require(Combat.MAPPER.get(corpse).isCoolingDown("basic_bow", Combat.AttackSlot.SECONDARY),
            "Player has an independent secondary cooldown before death");
        input.keyDown(Input.Keys.SPACE);
        screen.render(0f); // Stationary draw can replace the jab; movement during recovery would defer it.
        input.keyDown(Input.Keys.W);
        screen.render(0f);
        require(BowAim.MAPPER.get(corpse).isAiming(), "Player has a bow draw and held movement before death");
        var liveHud = checkHud ? hudGlyphs() : null;
        kill(corpse);
        var deadHud = checkHud ? hudGlyphs() : null;
        require(!Controller.MAPPER.has(corpse) && !BowAim.MAPPER.get(corpse).isAiming(),
            "Corpse has no controller and no queued bow release");
        if (checkHud) { require(!deadHud.isEmpty() && !deadHud.equals(liveHud), "The HUD shows the killing hit's zero health"); }
        verifyDeathPose(corpse);
        var replacement = player();
        atPoint(replacement, point);
        require(replacement != corpse && body(replacement).isActive() && world.getBodyCount() == bodies
            && tiled.getMapTriggers() == triggers && tiled.getCurrentMap() == map, "Respawn replaces only the player and balances body ownership");
        require(Health.MAPPER.get(replacement) == health && health.getCurrent() == health.getMaximum()
            && Loadout.MAPPER.get(replacement) == loadout && "basic_bow".equals(loadout.getWeaponId()), "Respawn restores full HP and retains live loadout");
        require(Controller.MAPPER.has(replacement) && replacement.getComponent(CameraFollow.class) != null
            && Move.MAPPER.get(replacement).getDirection().isZero() && !Combat.MAPPER.get(replacement).isAttacking()
            && !BowAim.MAPPER.get(replacement).isAiming() && arrowCount() == 0
            && !Combat.MAPPER.get(replacement).isCoolingDown("basic_bow", Combat.AttackSlot.SECONDARY),
            "Respawn registers fresh input, camera and combat state");
        var camera = GAME.getCamera();
        var props = map.getProperties();
        var spawn = center(point);
        float width = props.get("width", Integer.class) * props.get("tilewidth", Integer.class) * GameConsts.UNIT_SCALE;
        float height = props.get("height", Integer.class) * props.get("tileheight", Integer.class) * GameConsts.UNIT_SCALE;
        require(MathUtils.isEqual(camera.position.x, cameraTarget(spawn.x, camera.viewportWidth, width))
            && MathUtils.isEqual(camera.position.y, cameraTarget(spawn.y, camera.viewportHeight, height)),
            "Camera snaps to the logical spawn center on respawn");
        input.keyUp(Input.Keys.SPACE);
        input.keyUp(Input.Keys.W);
        screen.render(0f);
        if (checkHud) { require(!hudGlyphs().equals(deadHud), "The HUD recovers after respawn"); }
        double elapsed = seconds(screen) - sessionBefore;
        double clockElapsed = time.getTotalInGameSeconds() - before;
        require(GAME.getEngine().getSystem(WorldTimeSystem.class) == time && elapsed >= 5d
            && Math.abs(clockElapsed - elapsed * 1440d / time.getDayLengthMinutes()) < 1e-7,
            "Respawn preserves both the session timeline and the exact advancement of the game clock");
    }

    private static float cameraTarget(float center, float viewport, float mapSize) {
        float half = viewport * .5f;
        return mapSize <= viewport ? mapSize * .5f : MathUtils.clamp(center, half, mapSize - half);
    }

    private static void setObjects(Map<String, ObjectData> definitions) throws ReflectiveOperationException {
        var data = GAME.getGameData();
        field(GameCore.class, "gameData").set(GAME, new GameData(data.playerData(), data.weaponsData(),
            data.projectilesData(), data.actorsData(), definitions));
    }

    private Vector2 center(String marker) {
        var point = tiled.getMapTriggers().points().stream().filter(p -> p.name().equals(marker)).findFirst().orElseThrow();
        return point.position().cpy().scl(GameConsts.UNIT_SCALE);
    }

    private static Set<Entity> lights() {
        var result = new HashSet<Entity>();
        GAME.getEngine().getEntitiesFor(Family.all(Emissive.class).get()).forEach(result::add);
        return result;
    }

    private Set<Fixture> fixtures() {
        var nativeFixtures = new Array<Fixture>();
        world.getFixtures(nativeFixtures);
        var result = new HashSet<Fixture>();
        nativeFixtures.forEach(result::add);
        return result;
    }

    private void checkLightMount(boolean otherMap) {
        // The same four definitions swap ITEM/OBJECT routes on B. No hand-added components or bodies.
        var entities = GAME.getEngine().getEntitiesFor(Family.all(Transform.class, Graphic.class).get());
        require(lights().size() == 4, "Exactly four emitters from this mount");
        for (var point : tiled.getMapTriggers().points()) {
            if (point.type() != MapTriggers.SpawnType.ITEM && point.type() != MapTriggers.SpawnType.OBJECT) { continue; }
            var definition = GAME.getGameData().objectsData().get(point.spawnKey());
            Entity spawned = null;
            var center = center(point.name());
            for (var entity : entities) {
                var t = Transform.MAPPER.get(entity);
                if (t.getPosition().cpy().mulAdd(t.getSize(), .5f).epsilonEquals(center, .0001f)) {
                    require(spawned == null, "Only one sprite at " + point.name());
                    spawned = entity;
                }
            }
            require(spawned != null, "Art centered on the authored " + point.type() + " point: " + point.name());
            require(Physic.MAPPER.has(spawned) == definition.collision().isPresent()
                && Animation2D.MAPPER.has(spawned) == definition.animation().isPresent(), "Independent collision/animation: " + point.name());
            float angle = switch (point.facing()) { case UP -> 180f; case LEFT -> -90f; case DOWN -> 0f; case RIGHT -> 90f; };
            require(Transform.MAPPER.get(spawned).getRotationDeg() == angle, "Facing rotates the centered art: " + point.name());
            if (Physic.MAPPER.has(spawned)) {
                require(body(spawned).getPosition().epsilonEquals(center) && !body(spawned).getFixtureList().first().isSensor(),
                    "Light's own solid rotates about spawn center: " + point.name());
            }
            var light = Emissive.MAPPER.get(spawned);
            require((light != null) == definition.emissive().isPresent(), "Null emissive leaves ordinary art: " + point.name());
            if (light != null) {
                var data = definition.emissive().orElseThrow();
                require(light.radius(0d) == data.radiusPixels() * GameConsts.UNIT_SCALE
                    && light.intensity(0d) == data.intensity(), "Factory converts pixel radius once: " + point.name());
            }
        }
        require(tiled.getMapTriggers().points().stream().anyMatch(p -> p.name().equals("panel")) == otherMap,
            "Ambient-only panel belongs only to B");
    }

    private static int pixel(Vector2 position) {
        var window = GAME.getViewport().project(position.cpy());
        var sample = Pixmap.createFromFrameBuffer(HdpiUtils.toBackBufferX((int) window.x), HdpiUtils.toBackBufferY((int) window.y), 1, 1);
        try { return sample.getPixel(0, 0); }
        finally { sample.dispose(); }
    }

    private void checkRedLight(Vector2 center) throws ReflectiveOperationException {
        int peak = pixel(center);
        int left = pixel(center.cpy().sub(.31f, 0)) >>> 24;
        int right = pixel(center.cpy().add(.31f, 0)) >>> 24;
        // The center pixel can be half a raster pixel off-axis. Compare to the independently authored pulse.
        double expectedRed = 255 * .6 * (1 + .5 * Math.sin(seconds(screen) * 4 * Math.PI));
        require(Math.abs((peak >>> 24) - expectedRed) < 16 && (peak >>> 16 & 255) < 3 && Math.abs((peak >>> 8 & 255) - 64) <= 2,
            "Frame follows the session phase on blue ambient; expected red " + expectedRed + ", got " + Integer.toHexString(peak));
        require((peak >>> 24) > left + 35 && (peak >>> 24) > right + 35,
            "Peak stays centered, not at the facing-rotated offset fixture: " + left + "/" + (peak >>> 24) + "/" + right);
    }

    private void verifyStagedFailure(TiledMap sourceMap, Entity player, int bodies, Vector2 redCenter)
            throws ReflectiveOperationException {
        var original = GAME.getGameData();
        var corrupt = new HashMap<>(original.objectsData());
        // The last B marker has valid static art and collision, but its authored pixel radius underflows in world units.
        corrupt.put("panel", corrupt.get("underflow-panel"));
        var sourceLights = lights();
        var sourceFixtures = fixtures();
        var previousLogger = Gdx.app.getApplicationLogger();
        var errors = new ArrayList<Throwable>();
        setObjects(corrupt);
        try {
            Gdx.app.setApplicationLogger(new Lwjgl3ApplicationLogger() {
                @Override public void error(String tag, String message, Throwable error) {
                    if (tag.equals("TiledSystem") && message.contains(B + "/arrival")) { errors.add(error); }
                    super.error(tag, message, error);
                }
            });
            enter("other");
        } finally {
            Gdx.app.setApplicationLogger(previousLogger);
            field(GameCore.class, "gameData").set(GAME, original);
        }
        require(errors.size() == 1 && errors.getFirst() instanceof IllegalArgumentException
                && errors.getFirst().getMessage().contains("world radius"),
            "Destination reaches the conversion failure after staging earlier solid emitters: " + errors);
        screen.render(0f);
        require(tiled.getCurrentMap() == sourceMap && player() == player && lights().equals(sourceLights) && night(screen),
            "Failed prepare preserves the previous map and all mounted lights");
        require(world.getBodyCount() == bodies && fixtures().equals(sourceFixtures),
            "Neither failed conversion nor earlier staged entities leave native bodies or fixtures");
        require(!GAME.getAssetService().isLoaded(TiledMap.class, B), "Candidate map released on staged failure");
        System.out.printf("MapTravelTest: failed prepare retained %d emitters, %d bodies and %d fixtures%n",
            sourceLights.size(), bodies, sourceFixtures.size());
        checkRedLight(redCenter);
    }

    private void verifyPlayerSetupTravelFailure(Entity source) throws ReflectiveOperationException {
        exitPortals();
        var sourceMap = tiled.getCurrentMap();
        var active = field(TiledSystem.class, "active");
        var sourceRuntime = active.get(tiled);
        var controller = Controller.MAPPER.get(source);
        var sourceBody = body(source);
        var sourceFixtures = fixtures();
        int bodies = world.getBodyCount();
        var logger = Gdx.app.getApplicationLogger();
        var failures = new ArrayList<Throwable>();
        var input = Gdx.input.getInputProcessor();
        input.keyDown(Input.Keys.D);
        try {
            Gdx.app.setApplicationLogger(new Lwjgl3ApplicationLogger() {
                @Override public void error(String tag, String message, Throwable error) {
                    if (tag.equals("TiledSystem") && message.contains(B + "/arrival")) { failures.add(error); }
                    super.error(tag, message, error);
                }
            });
            failPlayerSetup(B, () -> enter("other"));
            require(failures.size() == 1 && failures.getFirst() instanceof NullPointerException
                && failures.getFirst().getStackTrace()[0].getMethodName().equals("createPlayer"),
                "Travel reaches BowAim setup after allocating the destination player");
            require(world.getBodyCount() == bodies && fixtures().equals(sourceFixtures),
                "Post-allocation player setup failure leaves no staged body or fixtures");
            require(active.get(tiled) == sourceRuntime && tiled.getCurrentMap() == sourceMap && player() == source
                && body(source) == sourceBody && body(source).getUserData() == source,
                "Failed travel preserves the source runtime, player and native ownership");
            require(Controller.MAPPER.get(source) == controller && controller.getHeldDirection().x > 0,
                "Failed travel preserves the source controller and held input");
        } finally {
            Gdx.app.setApplicationLogger(logger);
            input.keyUp(Input.Keys.D);
        }
        var assets = GAME.getAssetService();
        require(ManifestLoader.parseMapManifest(A).all().stream().allMatch(assets::isRegistered)
            && assets.get(TiledMap.class, A) == sourceMap, "Failed travel retains the source map assets");
        require(ManifestLoader.parseMapManifest(B).all().stream().noneMatch(assets::isRegistered),
            "Failed travel unregisters every destination asset before the real portal retry");
        exitPortals();
    }

    private void verifyPlayerSetupRespawnFailure() throws ReflectiveOperationException {
        var corpse = player();
        var corpseBody = body(corpse);
        var health = Health.MAPPER.get(corpse);
        var map = tiled.getCurrentMap();
        int bodies = world.getBodyCount();
        kill(corpse);
        var animation = Animation2D.MAPPER.get(corpse);
        animation.setDeathSeconds(animation.getPlaybackDuration() + 5d);
        var death = GAME.getEngine().getSystem(DeathSystem.class);
        death.update(0f); // Schedule respawn through the normal corpse retirement path.
        failPlayerSetup(B, () -> {
            try {
                tiled.applyPendingRespawn();
                throw new AssertionError("Missing tile width should fail respawn setup");
            } catch (NullPointerException expected) {
                require(expected.getStackTrace()[0].getMethodName().equals("createPlayer"),
                    "Respawn propagates the post-allocation setup failure");
            }
        });
        require(world.getBodyCount() == bodies && player() == corpse && body(corpse) == corpseBody
            && corpseBody.isActive() && !Controller.MAPPER.has(corpse) && !health.isAlive(),
            "Failed respawn destroys only the staged body and leaves the corpse registered");
        death.update(0f);
        tiled.applyPendingRespawn();
        var replacement = player();
        require(replacement != corpse && tiled.getCurrentMap() == map && world.getBodyCount() == bodies
            && Health.MAPPER.get(replacement) == health && health.getCurrent() == health.getMaximum()
            && Controller.MAPPER.has(replacement), "Respawn retry replaces the corpse without leaking bodies");
        atPoint(replacement, "arrival");
    }

    @SuppressWarnings("unchecked")
    private void failPlayerSetup(String mapId, Runnable attempt) throws ReflectiveOperationException {
        var engine = GAME.getEngine();
        var assets = GAME.getAssetService();
        var original = engine.getSystem(EntityFactory.class);
        // Ashley looks up systems by exact class. Override only the test's factory lookup.
        var manager = field(Engine.class, "systemManager").get(engine);
        var lookup = (ObjectMap<Class<?>, EntitySystem>) field(manager.getClass(), "systemsByClass").get(manager);
        var fault = new EntityFactory(world, assets) {
            private TiledMap map;
            private Integer tileWidth;

            @Override public Entity getPlayerEntity(Vector2 position, PlayerState state, Facing.Direction facing) {
                int bodies = world.getBodyCount();
                var entity = original.getPlayerEntity(position, state, facing);
                require(world.getBodyCount() == bodies + 1, "Fault is armed only after the factory creates a native body");
                map = assets.get(TiledMap.class, mapId);
                tileWidth = map.getProperties().get("tilewidth", Integer.class);
                map.getProperties().remove("tilewidth"); // Fail BowAim setup, not map boundary validation.
                return entity;
            }
        };
        lookup.put(EntityFactory.class, fault);
        try {
            attempt.run();
            require(fault.tileWidth != null, "Player setup fault was reached");
        } finally {
            lookup.put(EntityFactory.class, original);
            if (fault.tileWidth != null && assets.isLoaded(TiledMap.class, mapId)) {
                fault.map.getProperties().put("tilewidth", fault.tileWidth);
            }
        }
    }

    private void bind(GameScreen next) throws ReflectiveOperationException {
        screen = next;
        tiled = GAME.getEngine().getSystem(TiledSystem.class);
        world = (World) field(GameScreen.class, "physicWorld").get(screen);
    }

    private void moveToPortal(String name) {
        var object = (RectangleMapObject) tiled.getCurrentMap().getLayers().get("Triggers").getObjects().get(name);
        var center = object.getRectangle().getCenter(new Vector2()).scl(GameConsts.UNIT_SCALE);
        move(center);
    }

    private void enterNamed(String name) throws ReflectiveOperationException {
        var outgoing = player();
        double before = seconds(screen);
        moveToPortal(name);
        int ticks = 0;
        while (ticks < 2 && player() == outgoing) { frame(); ticks++; }
        require(player() != outgoing, "Contact installs a new runtime: " + name);
        screen.render(0f); // First destination frame; no further simulation tick.
        require(night(screen) && seconds(screen) == before + ticks * (double) GameConsts.PHYSIC_INTERVAL,
            "First frame retains mode and continuous session time: " + name);
    }

    private void enter(String name) {
        moveToPortal(name);
        frame();
        frame(); // A newly overlapping Box2D pair can first report contact on the next tick.
    }

    private void exitPortals() { move(new Vector2(3, 15)); frame(); frame(); }

    private void move(Vector2 center) {
        var player = player();
        body(player).setTransform(center.mulAdd(Transform.MAPPER.get(player).getSize(), -.5f), 0);
        body(player).setLinearVelocity(0, 0);
        body(player).setAwake(true);
    }

    private void checkCampfire() {
        var point = tiled.getMapTriggers().points().stream().filter(p -> p.name().equals("FireSpawn")).findFirst().orElseThrow();
        var center = point.position().cpy().scl(GameConsts.UNIT_SCALE);
        var engine = GAME.getEngine();
        var campfire = engine.getEntitiesFor(Family.all(Graphic.class, Animation2D.class, Physic.class).get());
        Entity fire = null;
        for (var entity : campfire) {
            if (ObjectAssets.OBJECTS.id().equals(Animation2D.MAPPER.get(entity).getAtlasId())) { fire = entity; }
        }
        require(fire != null && body(fire).getPosition().epsilonEquals(center), "Campfire body is centered on FireSpawn");
        var light = Emissive.MAPPER.get(fire);
        var authored = GAME.getGameData().objectsData().get(point.spawnKey()).emissive().orElseThrow();
        require(light != null && light.radius(0d) == authored.radiusPixels() * GameConsts.UNIT_SCALE
                && light.intensity(0d) == authored.intensity(), "Real FireSpawn carries the configured world-unit emitter");
        var transform = Transform.MAPPER.get(fire);
        require(transform.getRotationDeg() == 0f && transform.getSize().equals(new Vector2(1, 1)),
            "DOWN preserves original 32x32 art orientation and size");
        var fixture = body(fire).getFixtureList().first();
        require(body(fire).getType() == BodyDef.BodyType.StaticBody && !fixture.isSensor()
            && fixture.testPoint(center.x, center.y - .25f) && !fixture.testPoint(center), "Campfire has a solid base ellipse");
        screen.render(0f);
        var first = Graphic.MAPPER.get(fire).getRegion();
        for (int i = 0; i < 12; i++) { frame(); }
        require(Graphic.MAPPER.get(fire).getRegion() != first && Animation2D.MAPPER.get(fire).getAnimation().getKeyFrames().length == 6,
            "Campfire advances through its six frames");
        require(transform.getPosition().epsilonEquals(center.cpy().sub(.5f, .5f)), "Physics steps preserve the centered sprite");
        var factory = engine.getSystem(EntityFactory.class);
        var rotated = factory.getSpawnedObject(point.position(), point.spawnKey(), Facing.Direction.RIGHT);
        engine.addEntity(rotated);
        try {
            var rotatedFixture = body(rotated).getFixtureList().first();
            require(Transform.MAPPER.get(rotated).getRotationDeg() == 90f
                && rotatedFixture.testPoint(center.x + .25f, center.y)
                && !rotatedFixture.testPoint(center.x, center.y - .25f), "RIGHT rotates the sprite and base ellipse around the point");
        } finally { engine.removeEntity(rotated); }
    }

    private void frame() { screen.render(GameConsts.PHYSIC_INTERVAL); }

    private void atPoint(Entity player, String name) {
        var point = tiled.getMapTriggers().points().stream().filter(p -> p.name().equals(name)).findFirst().orElseThrow();
        var transform = Transform.MAPPER.get(player);
        var expected = point.position().cpy().scl(GameConsts.UNIT_SCALE).mulAdd(transform.getSize(), -.5f);
        require(expected.epsilonEquals(body(player).getPosition(), .001f) && expected.epsilonEquals(transform.getPosition(), .001f)
            && expected.epsilonEquals(Physic.MAPPER.get(player).getPrevPos(), .001f), "Body and interpolation centered at " + name);
    }

    private int arrowCount() throws ReflectiveOperationException {
        return ((List<?>) field(CombatSystem.class, "arrows").get(GAME.getEngine().getSystem(CombatSystem.class))).size();
    }

    private static List<TextureAtlas.AtlasRegion> toList(TextureAtlas atlas) {
        var frames = new ArrayList<TextureAtlas.AtlasRegion>();
        atlas.getRegions().forEach(frames::add);
        return frames;
    }

    private static Entity player() {
        var players = GAME.getEngine().getEntitiesFor(Family.all(Player.class).get());
        require(players.size() == 1, "Exactly one player");
        return players.first();
    }

    private static Body body(Entity player) { return Physic.MAPPER.get(player).getBody(); }

    private static Field field(Class<?> type, String name) throws ReflectiveOperationException {
        var field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private static void require(boolean condition, String message) {
        checks++;
        if (!condition) { throw new AssertionError(message); }
    }

    @Override public void dispose() {
        if (initialized) {
            try { GAME.dispose(); }
            catch (Throwable error) {
                if (failure == null) { failure = error; }
                else { failure.addSuppressed(error); }
            }
        }
    }
}

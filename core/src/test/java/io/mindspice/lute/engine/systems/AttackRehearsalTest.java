package io.mindspice.lute.engine.systems;

import com.badlogic.ashley.core.Engine;
import com.badlogic.gdx.Application;
import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.objects.PointMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Box2D;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.GdxNativesLoader;
import io.mindspice.lute.engine.GameCore;
import io.mindspice.lute.engine.assets.*;
import io.mindspice.lute.engine.components.Animation2D;
import io.mindspice.lute.engine.components.Combat;
import io.mindspice.lute.engine.components.Facing;
import io.mindspice.lute.engine.components.Loadout;
import io.mindspice.lute.engine.data.json.AttackAnimKey;
import io.mindspice.lute.engine.data.json.DataLoader;
import io.mindspice.lute.engine.data.json.WeaponsData;
import io.mindspice.lute.engine.data.json.WeaponsData.WeaponData;
import io.mindspice.lute.engine.input.InputManager;
import io.mindspice.lute.engine.input.InputMap;
import io.mindspice.lute.engine.singletons.GameConsts;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.function.UnaryOperator;

/** Real catalog, input, animation, combat and Box2D without textures or GL. */
public final class AttackRehearsalTest {
    public static void main(String[] args) throws Exception {
        GdxNativesLoader.load();
        Box2D.init();
        Gdx.app = (Application) Proxy.newProxyInstance(Application.class.getClassLoader(),
            new Class<?>[]{Application.class}, (proxy, method, values) -> null);
        Gdx.files = (Files) Proxy.newProxyInstance(Files.class.getClassLoader(), new Class<?>[]{Files.class},
            (proxy, method, values) -> new FileHandle("assets/" + values[0]));
        var data = DataLoader.loadGameData();
        var engine = new Engine();
        bind("gameData", data);
        bind("engine", engine);
        var world = new World(Vector2.Zero, true);
        var atlases = new HashMap<String, TextureAtlas>();
        for (var asset : CharacterAssets.all(data.weaponsData().atlas())) {
            var file = Gdx.files.internal(asset.path());
            var atlas = new TextureAtlas();
            for (var region : new TextureAtlas.TextureAtlasData(file, file.parent(), false).getRegions()) {
                var texture = new Texture() {
                    @Override public int getWidth() { return (int) region.page.width; }
                    @Override public int getHeight() { return (int) region.page.height; }
                    @Override public void dispose() { }
                };
                atlas.addRegion(region.name, texture, region.left, region.top, region.width, region.height).index = region.index;
            }
            atlases.put(asset.id(), atlas);
        }
        var assets = new AssetService(FileHandle::new) {
            @Override public <T> T get(Class<T> type, String id) { return type.cast(atlases.get(id)); }
        };
        var input = new InputManager(InputMap.of());
        var combat = new CombatSystem(world, data.projectilesData().ironArrow());
        var arena = TestAreaSystem.forRehearsal(input);
        var physics = new PhysicSystem(world, GameConsts.PHYSIC_INTERVAL, arena);
        var tiled = new TiledSystem(assets, world, input, true, arena);
        var map = map();
        try {
            engine.addSystem(new EventSystem());
            engine.addSystem(arena);
            engine.addSystem(new AttackCooldownSystem());
            engine.addSystem(new ControllerSystem());
            engine.addSystem(new FacingSystem());
            engine.addSystem(new AnimationPlayerSystem());
            engine.addSystem(new AnimationSystem(assets));
            engine.addSystem(combat);
            engine.addSystem(new DeathSystem(world));
            engine.addSystem(new MapSensorSystem(world));
            engine.addSystem(physics);
            engine.addSystem(new EntityFactory(world, assets));
            engine.addSystem(tiled);
            tiled.setMap(map, new MapAssets(Asset.Map.of("hoard_mode", "unused.tmx"), "",
                Asset.Atlas.of("unused", "unused.atlas"), Map.of(), Map.of()));
            var lab = new AttackRehearsal(engine, tiled, data.weaponsData());
            var stock = lab.runtimeWeapons();
            var spawn = lab.spawnPose();
            var pose = new AttackRehearsal.Pose(spawn.centerX() + 24, spawn.centerY() + 16, Facing.Direction.RIGHT);
            int bodies = world.getBodyCount();
            int entities = engine.getEntities().size();
            lab.update(10);
            check(lab.frame().tick() == 0 && physics.completedSteps() == 0, "Paused updates do not simulate");
            check(lab.step() && !lab.step(), "Only one step can be queued");
            lab.update(10);
            check(lab.frame().tick() == 1 && physics.completedSteps() == 1, "Step runs one real physics tick");

            var slash = find(stock, AttackAnimKey.SLASH, Combat.AttackSlot.PRIMARY);
            int originalCue = stock.requireWeapon(slash).attackStats().primary().stats().hitFrame();
            var draft = editPrimary(stock, slash, attack -> withHitFrame(attack, 0));
            var prepared = lab.prepare(draft);
            var base = atlases.get(CharacterAssets.CHARACTER.id());
            var animation = Animation2D.MAPPER.get(tiled.activePlayer());
            for (var entry : draft.weapons().entrySet()) {
                var attacks = entry.getValue().attackStats();
                for (var slot : Combat.AttackSlot.values()) {
                    var dataForSlot = slot == Combat.AttackSlot.PRIMARY ? attacks.primary() : attacks.secondary();
                    for (var facing : Facing.Direction.values()) {
                        var key = animation.regionKey(dataForSlot.animation().animKey().atlasKey(), facing);
                        check(prepared.frameCount(entry.getKey(), slot, facing) == base.findRegions(key).size,
                            "Prepared counts use loaded regions for each slot and facing");
                    }
                }
            }
            checkCountWithRounding(lab, draft, slash, base, atlases.get(CharacterAssets.WEAPONS.id()), animation);
            var melee = new AttackRehearsal.Replay(draft, slash, Combat.AttackSlot.PRIMARY, pose, 0);
            lab.replay(melee);
            check(Loadout.MAPPER.get(tiled.activePlayer()).getWeapon().primary().hitFrame() == 0
                && stock.requireWeapon(slash).attackStats().primary().stats().hitFrame() == originalCue,
                "Draft cue converts into real equipped attack without mutating stock definitions");
            var first = sample(lab, 45);
            check(first.stream().anyMatch(AttackRehearsal.Frame::sensorLive), "Normal melee creates a native sensor");
            lab.replay(melee);
            check(lab.frame().pose().equals(pose) && sample(lab, 45).equals(first), "Replay restores pose and repeats the entire melee trace");

            lab.replay(melee);
            int liveTick = first.indexOf(first.stream().filter(AttackRehearsal.Frame::sensorLive).findFirst().orElseThrow()) + 1;
            sample(lab, liveTick);
            var player = tiled.activePlayer();
            var liveSensor = Combat.MAPPER.get(player).getSensor();
            var prior = lab.frame();
            long priorSteps = physics.completedSteps();
            check(lab.step(), "Queue a step before editing the candidate");
            lab.prepare(stock);
            var badCue = editPrimary(stock, slash, a -> withHitFrame(a, Integer.MAX_VALUE));
            rejects(() -> lab.prepare(badCue), "Overflowing hit cue");
            rejects(() -> lab.prepare(editPrimary(stock, slash, a -> withAnimation(a, a.animation().speed(),
                a.animation().frameInterval(), Integer.MAX_VALUE))), "Overflowing sound cue");
            rejects(() -> lab.prepare(editPrimary(stock, slash, a -> new WeaponData.AttackData(
                a.animation(), a.bounds(), a.stats(), new WeaponData.Sounds("changed.wav", a.sounds().hit()), a.collisionType()))),
                "Unsupported generated sound drift");
            rejects(() -> lab.prepare(new WeaponsData("other.atlas", stock.weapons())), "Unsupported generated atlas drift");
            var missingWeapon = new HashMap<>(stock.weapons());
            missingWeapon.remove(slash);
            rejects(() -> lab.prepare(new WeaponsData(stock.atlas(), missingWeapon)), "Unsupported generated ID drift");
            rejects(() -> lab.prepare(editPrimary(stock, slash, a -> {
                var b = a.bounds();
                var tiny = new WeaponData.Bounds(WeaponData.BoundsType.RECT, 0, 0, Float.MIN_VALUE, Float.MIN_VALUE,
                    b.offsetUp(), b.offsetDown(), b.offsetLeft(), b.offsetRight());
                return new WeaponData.AttackData(a.animation(), tiny, a.stats(), a.sounds(), a.collisionType());
            })), "Unsafe Box2D geometry");
            rejects(() -> lab.prepare(editPrimary(stock, slash, a -> withAnimation(a, Float.MAX_VALUE,
                Float.MIN_VALUE, a.animation().soundFrame()))), "Timing underflow");
            rejects(() -> lab.prepare(editPrimary(stock, slash, a -> withAnimation(a, Float.MAX_VALUE,
                Float.MAX_VALUE / 2f, a.animation().soundFrame()))), "Clip-clock overflow despite a finite wall time");
            rejects(() -> lab.replay(new AttackRehearsal.Replay(badCue, slash, Combat.AttackSlot.PRIMARY, pose, 0)),
                "Replay uses the same catalog gate");
            rejects(() -> lab.replay(new AttackRehearsal.Replay(stock, slash, Combat.AttackSlot.PRIMARY,
                new AttackRehearsal.Pose(-100, -100, pose.facing()), 0)), "Out-of-arena replay");
            check(lab.frame().equals(prior) && world.getBodyCount() == bodies && engine.getEntities().size() == entities
                && tiled.activePlayer() == player && Combat.MAPPER.get(player).getSensor() == liveSensor
                && Loadout.MAPPER.get(player).getWeapon().primary().hitFrame() == 0 && physics.completedSteps() == priorSteps,
                "Prepare success and rejection preserve the active take, player, draft and native fixture");
            check(!lab.step(), "Validation preserves a previously queued step");
            lab.update(10f);
            check(lab.frame().equals(first.get(liveTick)), "Existing take continues on the queued step");

            var shot = find(stock, AttackAnimKey.SHOT, Combat.AttackSlot.PRIMARY);
            var bow = new AttackRehearsal.Replay(stock, shot, Combat.AttackSlot.PRIMARY, pose, 8);
            lab.replay(bow);
            check(Loadout.MAPPER.get(tiled.activePlayer()).getWeaponId().equals(shot)
                && stock.requireWeapon(slash).attackStats().primary().stats().hitFrame() == originalCue,
                "Switching to a stock replay leaves generated data untouched");
            check(sample(lab, bow.drawTicks()).stream().allMatch(AttackRehearsal.Frame::drawing), "Shot holds real draw input");
            lab.prepare(draft); // Must not reset a held bow or suppress its scheduled release.
            var release = sample(lab, 1).getFirst();
            check(!release.drawing() && release.arrowsInFlight() == 1, "Release creates a production projectile");
            var arrow = combat.arrows().getFirst();
            var tip = arrow.tip.cpy();
            lab.prepare(stock);
            check(combat.arrows().getFirst() == arrow && arrow.tip.equals(tip), "Preparation leaves the live projectile untouched");
            sample(lab, 1);
            check(!arrow.tip.equals(tip), "Production projectile advances on the following tick");
            lab.replay(bow);
            check(lab.frame().arrowsInFlight() == 0 && !lab.frame().drawing(), "Reset clears projectile and draw state");

            var lunge = find(stock, AttackAnimKey.LUNGE, Combat.AttackSlot.SECONDARY);
            lab.replay(new AttackRehearsal.Replay(stock, lunge, Combat.AttackSlot.SECONDARY, pose, 0));
            var lunging = sample(lab, 60);
            check(lunging.stream().anyMatch(f -> f.sensorLive() && f.pose().centerX() > pose.centerX()),
                "Production fixed-step lunge drives the actual body with a live sensor");
            var twirl = find(stock, AttackAnimKey.TWIRL, Combat.AttackSlot.SECONDARY);
            var fastTwirl = editAttack(stock, twirl, Combat.AttackSlot.SECONDARY, a -> new WeaponData.AttackData(
                new WeaponData.AttackAnimation(1000f, AttackAnimKey.TWIRL, a.animation().soundFrame(),
                    a.animation().frameInterval()), a.bounds(), a.stats(), a.sounds(), a.collisionType()));
            rejects(() -> lab.replay(new AttackRehearsal.Replay(fastTwirl, twirl, Combat.AttackSlot.SECONDARY, pose, 0)),
                "Twirl too fast to sample every direction");
            lab.replay(new AttackRehearsal.Replay(stock, twirl, Combat.AttackSlot.SECONDARY, pose, 0));
            var spinning = sample(lab, 60);
            check(spinning.getFirst().sensorLive() && spinning.stream().filter(AttackRehearsal.Frame::sensorLive)
                .map(f -> f.pose().facing()).distinct().count() == Facing.Direction.values().length,
                "Twirl starts live and uses all four real fixture facings");

            // Each automatic take must reproduce the same production poses, cues and projectiles.
            for (var request : java.util.List.of(melee, bow)) {
                lab.replay(request);
                lab.setLooping(true);
                lab.setPaused(false);
                var trace = new ArrayList<AttackRehearsal.Frame>();
                int passes = 0;
                long previousTick = 0;
                for (int i = 0; passes < 3 && i < 3000; i++) {
                    lab.update(lab.tickSeconds());
                    var frame = lab.frame();
                    if (frame.tick() < previousTick) { passes++; }
                    if (frame.tick() > 0) {
                        if (passes == 0) { trace.add(frame); }
                        else { check(trace.get((int) frame.tick() - 1).equals(frame), "Automatic take diverged"); }
                    }
                    previousTick = frame.tick();
                }
                check(passes == 3 && trace.stream().anyMatch(f -> f.sensorLive() || f.arrowsInFlight() > 0),
                    "Repeated production input created native attack effects on every pass");
                lab.setLooping(false);
            }
            check(!lab.step(), "Running lab rejects manual step");
            for (int i = 0; i < (int) Math.ceil(31 / lab.tickSeconds()); i++) { lab.update(lab.tickSeconds()); }
            check(engine.getEntities().size() == entities && world.getBodyCount() == bodies, "Replay and wave time cannot accumulate actors or bodies");
            check(lab.prepare(draft).frameCount(slash, Combat.AttackSlot.PRIMARY, pose.facing())
                == prepared.frameCount(slash, Combat.AttackSlot.PRIMARY, pose.facing()), "Clip count does not depend on update delta or current take");
            lab.close();
            tiled.hideMap();
            check(world.getBodyCount() == 0 && tiled.playerHealth() == null, "Exit destroys bodies and releases rehearsal player state");
        } finally {
            engine.removeSystem(tiled);
            engine.removeSystem(combat);
            world.dispose();
            map.dispose();
            assets.dispose();
            atlases.values().forEach(TextureAtlas::dispose);
        }
        System.out.println("Attack rehearsal checks passed");
    }

    private static void checkCountWithRounding(AttackRehearsal lab, WeaponsData draft, String slash,
                                               TextureAtlas base, TextureAtlas weapons, Animation2D animation) {
        var facing = Facing.Direction.RIGHT;
        var key = animation.regionKey("slash", facing);
        // Add frames to this facing only in memory, including matching weapon overlays.
        var extras = new HashMap<TextureAtlas, ArrayList<TextureAtlas.AtlasRegion>>();
        int count = base.findRegions(key).size + 1;
        if (Integer.bitCount(count) == 1) { count++; }
        int added = count - base.findRegions(key).size;
        try {
            for (var atlas : new TextureAtlas[]{base, weapons}) {
                var copies = new ArrayList<TextureAtlas.AtlasRegion>();
                for (var region : atlas.getRegions()) {
                    if (atlas == base ? !region.name.equals(key) : !region.name.endsWith("/slash_right")) { continue; }
                    if (atlas.findRegions(region.name).peek().index != region.index) { continue; }
                    for (int i = 0; i < added; i++) {
                        var extra = new TextureAtlas.AtlasRegion(region);
                        extra.index += i + 1;
                        copies.add(extra);
                    }
                }
                extras.put(atlas, copies);
                copies.forEach(atlas.getRegions()::add);
            }
            float interval = .035f;
            for (int ms = 36; ms <= 250 && (int) (count * interval / interval) == count; ms++) {
                interval = ms / 1000f;
            }
            check((int) (count * interval / interval) != count, "Fixture must expose a lossy count calculation");
            final float imprecise = interval;
            for (float speed : new float[]{1f, 2f}) {
                var timed = editPrimary(draft, slash, a -> withAnimation(a, speed, imprecise, a.animation().soundFrame()));
                var prepared = lab.prepare(timed);
                check(prepared.frameCount(slash, Combat.AttackSlot.PRIMARY, facing) == count,
                    "Clip count survives lossy duration division and changes of speed");
                check(prepared.frameCount(slash, Combat.AttackSlot.PRIMARY, Facing.Direction.LEFT)
                    == base.findRegions(animation.regionKey("slash", Facing.Direction.LEFT)).size,
                    "Prepared count uses the requested facing, not a shared assumption");
            }
        } finally {
            extras.forEach((atlas, copies) -> copies.forEach(region -> atlas.getRegions().removeValue(region, true)));
        }
    }

    private static TiledMap map() {
        var map = new TiledMap();
        var properties = map.getProperties();
        properties.put("orientation", "orthogonal");
        properties.put("width", 64);
        properties.put("height", 64);
        properties.put("tilewidth", 32);
        properties.put("tileheight", 32);
        var layer = new MapLayer();
        layer.setName("Trigger");
        var marker = new PointMapObject(325, 425);
        marker.setName("practice");
        marker.getProperties().put("type", "SpawnPoint");
        marker.getProperties().put("spawnType", "PLAYER");
        marker.getProperties().put("facing", "UP");
        layer.getObjects().add(marker);
        map.getLayers().add(layer);
        return map;
    }

    private static ArrayList<AttackRehearsal.Frame> sample(AttackRehearsal lab, int ticks) {
        var frames = new ArrayList<AttackRehearsal.Frame>();
        for (int i = 0; i < ticks; i++) {
            check(lab.step(), "Queue an inspection tick");
            lab.update(0);
            frames.add(lab.frame());
        }
        return frames;
    }

    private static String find(WeaponsData weapons, AttackAnimKey key, Combat.AttackSlot slot) {
        return weapons.weapons().keySet().stream().sorted().filter(id -> {
            var stats = weapons.requireWeapon(id).attackStats();
            return (slot == Combat.AttackSlot.PRIMARY ? stats.primary() : stats.secondary()).animation().animKey() == key;
        }).findFirst().orElseThrow();
    }

    private static WeaponsData editPrimary(WeaponsData stock, String id, UnaryOperator<WeaponData.AttackData> edit) {
        return editAttack(stock, id, Combat.AttackSlot.PRIMARY, edit);
    }

    private static WeaponsData editAttack(WeaponsData stock, String id, Combat.AttackSlot slot,
                                          UnaryOperator<WeaponData.AttackData> edit) {
        var result = new HashMap<>(stock.weapons());
        var weapon = stock.requireWeapon(id);
        var attacks = weapon.attackStats();
        var updated = slot == Combat.AttackSlot.PRIMARY
            ? new WeaponData.AttackStats(edit.apply(attacks.primary()), attacks.secondary())
            : new WeaponData.AttackStats(attacks.primary(), edit.apply(attacks.secondary()));
        result.put(id, new WeaponData(updated, weapon.atlasKey()));
        return new WeaponsData(stock.atlas(), result);
    }

    private static WeaponData.AttackData withHitFrame(WeaponData.AttackData attack, int hitFrame) {
        var stats = attack.stats();
        return new WeaponData.AttackData(attack.animation(), attack.bounds(),
            new WeaponData.Stats(stats.damage(), stats.cost(), hitFrame, stats.cooldownSeconds(), stats.knockback()),
            attack.sounds(), attack.collisionType());
    }

    private static WeaponData.AttackData withAnimation(WeaponData.AttackData attack, float speed,
                                                       float interval, int soundFrame) {
        return new WeaponData.AttackData(new WeaponData.AttackAnimation(speed, attack.animation().animKey(), soundFrame,
            interval), attack.bounds(), attack.stats(), attack.sounds(), attack.collisionType());
    }

    private static void bind(String field, Object value) throws Exception {
        var target = GameCore.class.getDeclaredField(field);
        target.setAccessible(true);
        target.set(GameCore.INSTANCE, value);
    }

    private static void rejects(Runnable action, String label) {
        try { action.run(); }
        catch (IllegalArgumentException expected) { return; }
        throw new AssertionError(label + " accepted");
    }

    private static void check(boolean condition, String message) {
        if (!condition) { throw new AssertionError(message); }
    }
}

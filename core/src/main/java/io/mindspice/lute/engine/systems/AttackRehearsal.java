package io.mindspice.lute.engine.systems;

import com.badlogic.ashley.core.Engine;
import io.mindspice.lute.engine.components.Animation2D;
import io.mindspice.lute.engine.components.BowAim;
import io.mindspice.lute.engine.components.Combat;
import io.mindspice.lute.engine.components.CombatWeapon;
import io.mindspice.lute.engine.components.Controller;
import io.mindspice.lute.engine.components.Facing;
import io.mindspice.lute.engine.components.Transform;
import io.mindspice.lute.engine.data.json.AttackAnimKey;
import io.mindspice.lute.engine.data.json.WeaponsData;
import io.mindspice.lute.engine.input.InputAction;
import io.mindspice.lute.engine.singletons.GameConsts;

import java.util.Map;
import java.util.Objects;

/** Render-thread controls for a mounted, wave-free Test Area visit. */
public final class AttackRehearsal {
    /** Character logical center in map pixels, Y up. */
    public record Pose(float centerX, float centerY, Facing.Direction facing) {
        public Pose {
            if (!Float.isFinite(centerX) || !Float.isFinite(centerY)) {
                throw new IllegalArgumentException("Rehearsal center must be finite");
            }
            Objects.requireNonNull(facing, "facing");
        }
    }

    /** One input take. Shot holds the normal primary input for drawTicks; all melee uses zero. */
    public record Replay(WeaponsData weapons, String weaponId, Combat.AttackSlot slot, Pose pose, int drawTicks) {
        public Replay {
            Objects.requireNonNull(weapons, "weapons");
            Objects.requireNonNull(slot, "slot");
            Objects.requireNonNull(pose, "pose");
            var definition = weapons.requireWeapon(weaponId).attackStats();
            var attack = slot == Combat.AttackSlot.PRIMARY ? definition.primary() : definition.secondary();
            if (attack.animation().animKey() == AttackAnimKey.SHOT ? drawTicks <= 0 : drawTicks != 0) {
                throw new IllegalArgumentException("Shot requires positive drawTicks; melee requires zero");
            }
        }
    }

    record Clip(String action, Facing.Direction facing) { }

    /** Validated catalog metadata. Frame counts refer to loaded art, not sampled playback ticks. */
    public static final class PreparedCatalog {
        private final Map<String, CombatWeapon.Weapon> weapons;
        private final Map<Clip, Integer> frameCounts;

        PreparedCatalog(Map<String, CombatWeapon.Weapon> weapons, Map<Clip, Integer> frameCounts) {
            this.weapons = weapons;
            this.frameCounts = Map.copyOf(frameCounts);
        }

        Map<String, CombatWeapon.Weapon> weapons() { return weapons; }

        public int frameCount(String weaponId, Combat.AttackSlot slot, Facing.Direction facing) {
            var weapon = weapons.get(weaponId);
            if (weapon == null) { throw new IllegalArgumentException("Unknown weapon: " + weaponId); }
            var attack = switch (slot) {
                case PRIMARY -> weapon.primary();
                case SECONDARY -> weapon.secondary();
            };
            return frameCounts.get(new Clip(attack.animation().action(), Objects.requireNonNull(facing, "facing")));
        }
    }

    public record Frame(long tick, Pose pose, String animationAction, int animationFrame,
                        boolean attacking, boolean drawing, boolean sensorLive, int arrowsInFlight) { }

    private static final double LOOP_TAIL_SECONDS = 0.25;

    private final Engine engine;
    private final TiledSystem tiled;
    private final WeaponsData runtimeWeapons;
    private final Pose spawnPose;
    private final float tickSeconds;
    private boolean paused = true;
    private boolean stepPending;
    private boolean physicsDebug = true;
    private boolean closed;
    private double accumulated;
    private long tick;
    private Replay replay;
    private PreparedCatalog replayCatalog;
    private boolean looping;
    private long idleTicks;

    public AttackRehearsal(Engine engine, TiledSystem tiled, WeaponsData runtimeWeapons) {
        this.engine = engine;
        this.tiled = tiled;
        this.runtimeWeapons = runtimeWeapons;
        this.tickSeconds = engine.getSystem(PhysicSystem.class).stepInterval();
        this.spawnPose = currentPose();
    }

    public WeaponsData runtimeWeapons() { return runtimeWeapons; }
    public Pose spawnPose() { return spawnPose; }
    public float tickSeconds() { return tickSeconds; }
    public double simulationSeconds() { return tick * (double) tickSeconds; }
    public boolean isPaused() { return paused; }
    public boolean isLooping() { return looping; }

    public void setLooping(boolean looping) {
        requireOpen();
        this.looping = looping;
    }
    public boolean isPhysicsDebug() { return physicsDebug; }

    /** Validate the full candidate against loaded assets for Preview or Save, without changing the take. */
    public PreparedCatalog prepare(WeaponsData candidate) {
        requireOpen();
        validateAssetCompatibility(runtimeWeapons, candidate);
        return tiled.prepareRehearsalCatalog(candidate, tickSeconds);
    }

    /** Validate the request and mount a fresh take. Failed validation leaves the current take intact. */
    public void replay(Replay request) {
        var catalog = prepare(request.weapons());
        tiled.replayAttack(request, catalog.weapons());
        replay = request;
        replayCatalog = catalog;
        idleTicks = 0;
        tick = 0;
        accumulated = 0;
        stepPending = false;
    }

    public void setPaused(boolean paused) {
        requireOpen();
        if (this.paused == paused) { return; }
        this.paused = paused;
        accumulated = 0;
        stepPending = false;
    }

    /** Queue one simulation tick on the next render. Returns false if running or already queued. */
    public boolean step() {
        requireOpen();
        if (!paused || stepPending) { return false; }
        stepPending = true;
        return true;
    }

    public void setPhysicsDebug(boolean enabled) {
        requireOpen();
        physicsDebug = enabled;
    }

    public Frame frame() {
        requireOpen();
        var player = tiled.activePlayer();
        var animation = Animation2D.MAPPER.get(player);
        var combat = Combat.MAPPER.get(player);
        var aim = BowAim.MAPPER.get(player);
        return new Frame(tick, currentPose(), animation.getAction(), animation.getFrameIndex(),
            combat.isAttacking(), aim.isAiming(), combat.getSensor() != null,
            engine.getSystem(CombatSystem.class).arrows().size());
    }

    /** Screen render plumbing: advance simulation only; drawing is independent of the rehearsal clock. */
    public void update(float delta) {
        requireOpen();
        if (paused) {
            if (stepPending) {
                stepPending = false;
                advanceTick();
            }
            return;
        }
        if (!(delta > 0f)) { return; }
        accumulated += Math.min(delta, 1f / 30f);
        while (accumulated >= tickSeconds) {
            accumulated -= tickSeconds;
            advanceTick();
        }
    }

    /** Called by the owning screen when the map is unmounted. */
    public void close() {
        replay = null;
        replayCatalog = null;
        looping = false;
        closed = true;
    }

    private void advanceTick() {
        if (looping && replay != null && idleTicks * (double) tickSeconds >= LOOP_TAIL_SECONDS) {
            // Remount between fixed ticks without discarding the render accumulator or changing pause state.
            tiled.replayAttack(replay, replayCatalog.weapons());
            tick = 0;
            idleTicks = 0;
        }
        if (replay != null && (tick == 0 || tick == replay.drawTicks())) {
            var input = Controller.MAPPER.get(tiled.activePlayer()).getInputListener();
            if (tick == 0) {
                input.offer(replay.slot() == Combat.AttackSlot.PRIMARY
                    ? InputAction.ATTACK_PRIMARY : InputAction.ATTACK_SECONDARY, 1);
            } else if (replay.drawTicks() == tick) {
                input.offer(InputAction.ATTACK_PRIMARY, 0);
            }
        }
        engine.update(tickSeconds);
        tick++;
        if (replay != null) {
            var player = tiled.activePlayer();
            boolean active = tick <= replay.drawTicks() || Combat.MAPPER.get(player).isAttacking()
                || BowAim.MAPPER.get(player).isAiming() || !engine.getSystem(CombatSystem.class).arrows().isEmpty();
            idleTicks = active ? 0 : idleTicks + 1;
        }
    }

    private Pose currentPose() {
        var player = tiled.activePlayer();
        var transform = Transform.MAPPER.get(player);
        return new Pose(transform.centerX() / GameConsts.UNIT_SCALE, transform.centerY() / GameConsts.UNIT_SCALE,
            Facing.MAPPER.get(player).getDirection());
    }

    private void requireOpen() {
        if (closed) { throw new IllegalStateException("Attack rehearsal is closed"); }
    }

    private static void validateAssetCompatibility(WeaponsData runtime, WeaponsData draft) {
        if (!draft.atlas().equals(runtime.atlas()) || !draft.weapons().keySet().equals(runtime.weapons().keySet())) {
            throw new IllegalArgumentException("Rehearsal requires the generated weapon IDs and atlas; regenerate runtime assets");
        }
        draft.weapons().forEach((id, definition) -> {
            var base = runtime.requireWeapon(id);
            if (!definition.atlasKey().equals(base.atlasKey())
                || !definition.attackStats().primary().sounds().equals(base.attackStats().primary().sounds())
                || !definition.attackStats().secondary().sounds().equals(base.attackStats().secondary().sounds())) {
                throw new IllegalArgumentException(id + ": atlas_key or sound paths differ from generated assets; regenerate runtime assets");
            }
        });
    }
}

package io.mindspice.lute.engine.systems;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.physics.box2d.World;
import io.mindspice.lute.engine.GameCore;
import io.mindspice.lute.engine.components.Controller;
import io.mindspice.lute.engine.components.Facing;
import io.mindspice.lute.engine.components.Loadout;
import io.mindspice.lute.engine.input.InputManager;
import io.mindspice.lute.engine.tiled.MapTriggers;

import java.util.Arrays;
import java.util.List;
import java.util.function.BiFunction;
import java.util.random.RandomGenerator;

/** Unscored, map-scoped combat practice using the production simulation. */
public final class TestAreaSystem extends ArenaSystem {
    private static final int ENEMIES_PER_ZONE = 10;
    private static final double WAVE_SECONDS = 30;
    private List<MapTriggers.SpawnArea> zones = List.of();
    private RandomGenerator waveRandom;
    private int[] remaining;
    private double waveIn;
    private double retryIn;
    private boolean ended;
    private final boolean rehearsal;

    public TestAreaSystem(InputManager input) { this(input, false); }

    public static TestAreaSystem forRehearsal(InputManager input) { return new TestAreaSystem(input, true); }

    private TestAreaSystem(InputManager input, boolean rehearsal) {
        super(input);
        this.rehearsal = rehearsal;
    }

    public boolean isRehearsal() { return rehearsal; }

    @Override MapRules rulesFor(String mapId, MapTriggers triggers) {
        if (!"hoard_mode".equals(mapId)) { return null; }
        var areas = rehearsal ? List.<MapTriggers.SpawnArea>of() : HoardSystem.waveAreas(triggers);
        var weapons = GameCore.INSTANCE.getGameData().weaponsData().weapons().keySet().stream().sorted().toList();
        return new MapRules() {
            @Override public List<MapTriggers.SpawnArea> enemyAreas() { return areas; }
            @Override public boolean includeAuthoredEnemyAreas() { return false; }
            @Override public boolean spawnPoint(MapTriggers.SpawnPoint point) {
                return !rehearsal && point.type() != MapTriggers.SpawnType.ENEMY && point.type() != MapTriggers.SpawnType.NPC;
            }
            @Override public Controller setupLoadout(Loadout loadout) {
                loadout.setWeapon("basic_axe");
                return rehearsal ? new Controller(List.of()) : Controller.forArenaInventory(weapons);
            }
            @Override public void validate(EntityFactory factory, Entity player,
                                           BiFunction<String, Facing.Direction, Rectangle> enemyFootprint) {
                if (!rehearsal) { validateKillDrop(factory); }
            }
            @Override public void start(TiledSystem tiled, RandomGenerator random) {
                zones = areas;
                waveRandom = random;
                remaining = new int[zones.size()];
                waveIn = WAVE_SECONDS;
                retryIn = WAVE_SECONDS;
            }
        };
    }

    @Override public AwarenessSystem createAwareness(World world) { return new AwarenessSystem(world, false); }
    @Override void advance(TiledSystem tiled, float interval) {
        if (rehearsal) { return; }
        waveIn -= interval;
        retryIn -= interval;
        if (waveIn <= 0) {
            waveIn += WAVE_SECONDS;
            Arrays.fill(remaining, ENEMIES_PER_ZONE);
        } else if (retryIn > 0) {
            return;
        }

        boolean needsRetry = false;
        for (int i = 0; i < zones.size(); i++) {
            while (remaining[i] > 0 && tiled.trySpawnAreaEnemy(zones.get(i), waveRandom) != null) {
                remaining[i]--;
            }
            needsRetry |= remaining[i] > 0;
        }
        // Give occupied zones time to clear without building a backlog across waves.
        retryIn = needsRetry ? 1 : waveIn;
    }

    @Override void clearRun() {
        ended = false;
        zones = List.of();
        waveRandom = null;
        remaining = null;
    }

    @Override boolean creditKill(Entity enemy) { return !rehearsal; }
    @Override boolean isGameOver() { return ended; }
    @Override void endRun() { ended = true; }
    @Override String statusText() {
        if (rehearsal) { return "Attack Rehearsal"; }
        return ended ? "Test Area   Game Over" : "Test Area   Next wave in " + (int) Math.ceil(waveIn) + "s";
    }
}

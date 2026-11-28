package io.mindspice.lute.engine.systems;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.physics.box2d.World;
import io.mindspice.lute.engine.GameCore;
import io.mindspice.lute.engine.components.Controller;
import io.mindspice.lute.engine.components.Facing;
import io.mindspice.lute.engine.components.Health;
import io.mindspice.lute.engine.components.Loadout;
import io.mindspice.lute.engine.input.InputManager;
import io.mindspice.lute.engine.tiled.MapTriggers;

import java.util.List;
import java.util.function.BiFunction;
import java.util.random.RandomGenerator;

/** Unscored, map-scoped combat practice using the production simulation. */
public final class TestAreaSystem extends ArenaSystem {
    private static final int DREDGE_HEALTH = 1_000;
    private boolean ended;

    public TestAreaSystem(InputManager input) { super(input); }

    @Override MapRules rulesFor(String mapId, MapTriggers triggers) {
        if (!"hoard_mode".equals(mapId)) { return null; }
        var dredge = HoardSystem.dredgePoint(triggers);
        var weapons = GameCore.INSTANCE.getGameData().weaponsData().weapons().keySet().stream().sorted().toList();
        return new MapRules() {
            @Override public List<MapTriggers.SpawnArea> enemyAreas() { return List.of(); }
            @Override public boolean includeAuthoredEnemyAreas() { return false; }
            @Override public boolean spawnPoint(MapTriggers.SpawnPoint point) {
                return switch (point.type()) {
                    case ENEMY -> point == dredge;
                    case NPC -> false;
                    default -> true;
                };
            }
            @Override public Component pointEnemyComponent(String key) { return new Health(DREDGE_HEALTH); }
            @Override public Controller setupLoadout(Loadout loadout) {
                loadout.setWeapon("basic_axe");
                return Controller.forArenaInventory(weapons);
            }
            @Override public void validate(EntityFactory factory, Entity player,
                                           BiFunction<String, Facing.Direction, Rectangle> enemyFootprint) {
                validateKillDrop(factory);
            }
            @Override public void start(TiledSystem tiled, RandomGenerator random) { }
        };
    }

    @Override public AwarenessSystem createAwareness(World world) { return new AwarenessSystem(world, false); }
    @Override void advance(TiledSystem tiled, float interval) { } // No waves in the duel.
    @Override void clearRun() { ended = false; }
    @Override boolean creditKill(Entity enemy) { return true; } // The arena only owns one enemy.
    @Override boolean isGameOver() { return ended; }
    @Override void endRun() { ended = true; }
    @Override String statusText() { return ended ? "Test Area   Game Over" : "Test Area   Dredge Duel"; }
}

package io.mindspice.lute.engine.systems;

import com.badlogic.gdx.physics.box2d.*;
import io.mindspice.lute.engine.data.json.CollisionData;
import io.mindspice.lute.engine.procgen.GeneratedMap;
import io.mindspice.lute.engine.singletons.GameConsts;

/** Test the exported world with the game's actual solid player fixture. No spawns added to scenery maps. */
public final class ProcgenPlayerWalk {
    public static void verify(World world, GeneratedMap map, CollisionData feet) {
        if (!feet.equals(map.movement().collision())) { throw new AssertionError("packed player differs from route input"); }
        float cell = map.catalog().cellSize() * GameConsts.UNIT_SCALE;
        var b = feet.bounds();
        float ox = (b.x1() + b.x2()) * .5f * GameConsts.UNIT_SCALE;
        float oy = (b.y1() + b.y2()) * .5f * GameConsts.UNIT_SCALE;
        var def = new BodyDef();
        def.type = BodyDef.BodyType.DynamicBody;
        def.fixedRotation = true;
        def.bullet = true;
        var player = world.createBody(def);
        int edges = 0;
        try {
            // Same factory, body origin, sensor flag and local offsets as EntityFactory.createCharacterPhysics.
            CharacterFixtures.create(player, feet, false, 0, 0);
            int height = map.settings().height();
            // Positive control: a broken collision mask must not make every route pass.
            if (!map.objects().isEmpty()) {
                var solid = map.objects().getFirst().fixture(0);
                float unit = GameConsts.UNIT_SCALE;
                player.setTransform((float)(solid.x() + solid.width() / 2) * unit - ox,
                    height * cell - (float)(solid.y() + solid.height() / 2) * unit - oy, 0);
                world.step(1f / 60, 6, 2);
                if (!touching(world, player)) { throw new AssertionError("player did not hit known solid scenery"); }
            }
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < map.settings().width(); x++) {
                    float startX = (x + .5f) * cell - ox, startY = (height - y - .5f) * cell - oy;
                    if (map.routeEast(x, y)) { walk(world, player, startX, startY, cell, 0); edges++; }
                    if (map.routeSouth(x, y)) { walk(world, player, startX, startY, 0, -cell); edges++; }
                }
            }
        } finally { world.destroyBody(player); }
        if (edges == 0) { throw new AssertionError("empty route certificate"); }
        System.out.printf("Box2D player %s: %d edges clear%n", map.settings().biome(), edges);
    }

    private static boolean touching(World world, Body player) {
        for (Contact contact : world.getContactList()) {
            if (contact.isTouching() && (contact.getFixtureA().getBody() == player || contact.getFixtureB().getBody() == player)) {
                return true;
            }
        }
        return false;
    }

    private static void walk(World world, Body body, float x, float y, float dx, float dy) {
        body.setTransform(x, y, 0);
        body.setLinearVelocity(dx * 15, dy * 15);
        for (int i = 0; i < 4; i++) {
            world.step(1f / 60, 6, 2);
            if (touching(world, body)) {
                throw new AssertionError("player hit scenery sweeping from (" + x + ", " + y + ") by (" + dx + ", " + dy + ")");
            }
        }
        if (!body.getPosition().epsilonEquals(x + dx, y + dy, .0001f)) {
            throw new AssertionError("Box2D player did not reach certified edge endpoint: " + body.getPosition());
        }
    }
}

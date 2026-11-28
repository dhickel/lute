package io.mindspice.lute.engine.systems;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.BodyDef;
import io.mindspice.lute.engine.components.*;
import io.mindspice.lute.engine.data.json.Knockback;
import io.mindspice.lute.engine.singletons.GameConsts;

final class HitImpulse {
    static Vector2 center(Entity entity) {
        return Actor.MAPPER.has(entity) ? AwarenessSystem.feet(entity).cpy()
            : Physic.MAPPER.get(entity).getBody().getWorldCenter().cpy();
    }

    static Vector2 forward(Facing.Direction facing) {
        return switch (facing) {
            case RIGHT -> new Vector2(1, 0);
            case LEFT -> new Vector2(-1, 0);
            case UP -> new Vector2(0, 1);
            case DOWN -> new Vector2(0, -1);
        };
    }

    // Before retirement, dying enemies and their final poses use the same physical hurtbox.
    static boolean canKnockCorpse(Entity target, Knockback hit) {
        var actor = Actor.MAPPER.get(target);
        return hit.speedPxS() > 0f && actor != null && actor.role() == Actor.Role.ENEMY && hasDynamicBody(target);
    }

    private static boolean hasDynamicBody(Entity target) {
        var physics = Physic.MAPPER.get(target);
        if (physics == null) { return false; }
        var body = physics.getBody();
        return body.isActive() && body.getType() == BodyDef.BodyType.DynamicBody;
    }

    static void apply(Entity target, Knockback hit, Vector2 origin, Vector2 forward) {
        if (hit.speedPxS() == 0 || !hasDynamicBody(target)) { return; }
        var body = Physic.MAPPER.get(target).getBody();
        var outward = center(target).sub(origin);
        var direction = switch (hit.direction()) {
            case OUTWARD -> outward.isZero() ? forward : outward.nor();
            case FORWARD -> forward;
            case ASIDE -> forward.cpy().rotate90(forward.crs(outward) < 0 ? -1 : 1);
        };
        float impulse = hit.speedPxS() * GameConsts.UNIT_SCALE * body.getMass();
        body.applyLinearImpulse(direction.x * impulse, direction.y * impulse,
            body.getWorldCenter().x, body.getWorldCenter().y, true);
        var move = Move.MAPPER.get(target);
        var health = Health.MAPPER.get(target);
        if (move != null && (health == null || health.isAlive())) { move.yieldToHit(direction); }
    }
}

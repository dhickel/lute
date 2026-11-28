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

    static void apply(Entity target, Knockback hit, Vector2 origin, Vector2 forward) {
        var physics = Physic.MAPPER.get(target);
        if (physics == null || hit.speedPxS() == 0) { return; }
        var body = physics.getBody();
        if (!body.isActive() || body.getType() != BodyDef.BodyType.DynamicBody) { return; }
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
        if (move != null) { move.yieldToHit(direction); }
    }
}

package io.mindspice.lute.engine.systems;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.BodyDef;
import io.mindspice.lute.engine.behaviorgraph.BehaviorGraphs;
import io.mindspice.lute.engine.components.*;
import io.mindspice.lute.engine.singletons.GameConsts;

/** Walk and sprint share one traction budget per physics tick. Dash and lunge own their drives. */
final class ActorMotor {
    private static final float ACCELERATION = 160f, BRAKING = 300f; // world units/s²
    private static final float HIT_BRAKING_PX = 720f; // Only along the received impulse, briefly.
    private final Vector2 correction = new Vector2();

    void step(Entity entity, float multiplier, float dt) {
        var health = Health.MAPPER.get(entity);
        if (health != null && !health.isAlive()) { return; }
        var move = Move.MAPPER.get(entity);
        var body = Physic.MAPPER.get(entity).getBody();
        if (move == null || !body.isActive() || body.getType() != BodyDef.BodyType.DynamicBody) { return; }
        float yieldTime = move.consumeHitTraction(dt);
        if (CombatSystem.isLunging(Combat.MAPPER.get(entity))) { return; }
        var controller = Controller.MAPPER.get(entity);
        if (controller != null && controller.dash.active()) { return; }
        boolean planted = move.isRooted() || move.getDirection().isZero()
            || (controller == null && BehaviorGraphs.attackLocksMovement(entity));
        if (planted) { correction.setZero(); }
        else { correction.set(move.getDirection()).nor().scl(move.getMaxSpeed() * multiplier); }
        float traction = planted ? BRAKING : ACCELERATION;
        correction.sub(body.getLinearVelocity()).limit(traction * dt);
        if (yieldTime > 0f) {
            var axis = move.hitDirection();
            float opposing = -correction.dot(axis);
            float limit = HIT_BRAKING_PX * GameConsts.UNIT_SCALE * yieldTime + traction * (dt - yieldTime);
            if (opposing > limit) { correction.mulAdd(axis, opposing - limit); }
        }
        if (!correction.isZero()) {
            body.applyLinearImpulse(correction.scl(body.getMass()), body.getWorldCenter(), true);
        }
    }
}

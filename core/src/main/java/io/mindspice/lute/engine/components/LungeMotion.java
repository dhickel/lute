package io.mindspice.lute.engine.components;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import io.mindspice.lute.engine.singletons.GameConsts;

/** Per-actor drive state for fixed-step lunge playback. */
public final class LungeMotion {
    private static final float DRIVE_DISTANCE = 48f;
    private final Vector2 direction = new Vector2();
    private long swing = -1;
    private float elapsed;

    public void commitDirection(Facing.Direction facing, Vector2 movement) {
        if (movement != null && !movement.isZero()) {
            direction.set(movement).nor();
        } else {
            switch (facing) {
                case LEFT -> direction.set(-1, 0);
                case RIGHT -> direction.set(1, 0);
                case UP -> direction.set(0, 1);
                case DOWN -> direction.set(0, -1);
            }
        }
    }

    public boolean beginStep(long attackId) {
        if (swing == attackId) { return true; }
        // The first fixed boundary accepts the commitment; frame zero is sampled on the next tick.
        swing = attackId;
        elapsed = 0;
        return false;
    }

    /** Returns true only for the natural last step with a live sensor. */
    public boolean driveStep(Body body, Combat combat, Animation2D animation, float interval) {
        if (!combat.isAttacking() || combat.getSensor() == null) {
            // A second tick in the same frame can inherit a contact impulse from the first.
            body.setLinearVelocity(0f, 0f);
            return false;
        }
        float frame = animation.getFrameDuration() / animation.getSpeed();
        float window = (float) animation.getPlaybackDuration() - combat.getActiveAttack().hitFrame() * frame;
        float from = Math.min(1f, elapsed / window);
        // The accelerated windup can cross the hit cue between ticks. Finish the drive
        // on the last live tick even when that leaves a fraction of the nominal window.
        boolean lastLiveStep = animation.attackFinishesAfter(interval);
        float to = lastLiveStep ? 1f : Math.min(1f, (elapsed + interval) / window);
        // Integrate the easing over this tick so the full hitbox window covers the configured distance.
        float fraction = (to - from) * (1.4f - .4f * (from + to));
        float speed = DRIVE_DISTANCE * GameConsts.UNIT_SCALE * fraction / interval;
        body.setLinearVelocity(direction.x * speed, direction.y * speed);
        elapsed = to == 1f ? window : elapsed + interval;
        return lastLiveStep;
    }
}

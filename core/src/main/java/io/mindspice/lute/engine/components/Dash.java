package io.mindspice.lute.engine.components;

import com.badlogic.gdx.math.Vector2;

/** Per-controller input latch and fixed-step movement clock. */
public final class Dash {
    private static final double DURATION = 7.0 / 60.0;
    // Float physics intervals can sum to slightly less than half a second (e.g. 25 * .02f).
    private static final double COOLDOWN_ROUNDOFF = Math.ulp(.5f) / 2;
    private final Vector2 direction = new Vector2();
    private int holds;
    private double remaining, cooldown;

    public boolean active() { return remaining > 0; }
    public float activeTimeWithin(float deltaTime, float pendingPhysicsTime) {
        return (float) Math.min(deltaTime, Math.max(0, remaining - pendingPhysicsTime));
    }
    public Vector2 direction() { return direction; }

    /** Strong first step, easing linearly toward walking speed. Sample before each physics step. */
    public float speedScale() { return 1.95f + 1.05f * (float) (remaining / DURATION); }

    public void input(boolean down, Facing.Direction facing) {
        if (!down) {
            holds = Math.max(0, holds - 1);
            return;
        }
        if (holds++ != 0 || facing == null || cooldown > COOLDOWN_ROUNDOFF) { return; }
        switch (facing) {
            case UP -> direction.set(0, -1);
            case DOWN -> direction.set(0, 1);
            case LEFT -> direction.set(1, 0);
            case RIGHT -> direction.set(-1, 0);
        }
        remaining = DURATION;
        cooldown = .5;
    }

    public void cancel() { remaining = 0; }

    public void resetInput() {
        cancel();
        holds = 0;
    }

    public void step(float interval) {
        remaining = Math.max(0, remaining - interval);
        cooldown = Math.max(0, cooldown - interval);
    }
}

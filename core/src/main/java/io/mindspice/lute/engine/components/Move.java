package io.mindspice.lute.engine.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.gdx.math.Vector2;

public class Move implements Component {
    public static final ComponentMapper<Move> MAPPER = ComponentMapper.getFor(Move.class);

    private float maxSpeed = 0;
    private final Vector2 direction;
    private boolean isRooted = false;
    private final Vector2 hitDirection = new Vector2();
    private float reducedTraction;

    public void yieldToHit(Vector2 direction) {
        hitDirection.set(direction);
        reducedTraction = .10f;
    }

    public Vector2 hitDirection() { return hitDirection; }

    public float consumeHitTraction(float dt) {
        float time = Math.min(dt, reducedTraction);
        reducedTraction -= time;
        return time;
    }

    public Move(float maxSpeed) {
        this.maxSpeed = maxSpeed;
        this.direction = new Vector2();
    }

    public float getMaxSpeed() {
        return maxSpeed;
    }

    public Vector2 getDirection() {
        return direction;
    }

    public boolean isRooted() {
        return isRooted;
    }

    public void setRooted(boolean rooted) {
        isRooted = rooted;
    }
}

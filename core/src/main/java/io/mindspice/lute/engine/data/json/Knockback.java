package io.mindspice.lute.engine.data.json;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import tools.jackson.databind.JsonNode;

/** Authored change in target speed, in logical pixels per second. */
public record Knockback(@JsonProperty("speed_px_s") float speedPxS, Direction direction) {
    public enum Direction { OUTWARD, ASIDE, FORWARD }
    public static final Knockback NONE = new Knockback(0, Direction.OUTWARD);

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    static Knockback parse(JsonNode node) {
        var speed = node.required("speed_px_s");
        var direction = node.required("direction");
        if (node.size() != 2 || !speed.isNumber() || !Float.isFinite(speed.floatValue())
            || speed.doubleValue() < 0 || !direction.isString()) {
            throw new IllegalArgumentException("Expected knockback {speed_px_s: finite nonnegative number, direction}");
        }
        return new Knockback(speed.floatValue(), Direction.valueOf(direction.stringValue()));
    }
}

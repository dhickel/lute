package io.mindspice.lute.engine.procgen;

import io.mindspice.lute.engine.data.json.CollisionData;
import io.mindspice.lute.engine.data.json.PlayerData;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import tools.jackson.databind.JsonNode;

/** All route coordinates locate the center of the movement fixture, NOT the player's sprite or body origin. */
public record MovementProfile(CollisionData collision, double unitScale, double terrainScaleX, double terrainScaleY) {
    public MovementProfile {
        if (collision == null || !positive(unitScale) || !positive(terrainScaleX) || !positive(terrainScaleY)) {
            throw new IllegalArgumentException("Invalid player collision or runtime scales");
        }
    }

    public static MovementProfile load(Path playerJson, Path gameSettings) throws IOException {
        var player =
            CatalogLoader.context(playerJson.toString(),
                                  () -> CatalogLoader.JSON.readValue(Files.readAllBytes(playerJson), PlayerData.class));
        return CatalogLoader.context(gameSettings.toString(), () -> {
            var settings = CatalogLoader.JSON.readTree(Files.readAllBytes(gameSettings));
            var scale = settings.required("physicScaling");
            return new MovementProfile(player.collision(), scalar(settings, "unitScale"), scalar(scale, "x"),
                                       scalar(scale, "y"));
        });
    }

    private static float scalar(JsonNode node, String key) {
        var value = node.required(key);
        if (!value.isNumber()) { throw new IllegalArgumentException("Expected number for " + key); }
        return value.floatValue();
    }

    private static boolean positive(double v) { return Double.isFinite(v) && v > 0; }

    // Conservative rotated bounds (including for the runtime octagon/triangle), enlarged by both Box2D polygon skins.
    double halfExtent(boolean horizontal) {
        var b = collision.bounds();
        double x = (b.x2() - b.x1()) * .5, y = (b.y2() - b.y1()) * .5;
        double angle = collision.shape() == CollisionData.Shape.CIRCLE ? 0 : Math.toRadians(collision.rotation() % 360);
        double cos = Math.abs(Math.cos(angle)), sin = Math.abs(Math.sin(angle));
        return (horizontal ? x * cos + y * sin : x * sin + y * cos) + .02 / unitScale;
    }
}

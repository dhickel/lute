package io.mindspice.lute.engine.input;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.Box2D;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import io.mindspice.lute.engine.components.*;
import io.mindspice.lute.engine.data.json.CharacterBounds;
import io.mindspice.lute.engine.systems.*;

import static io.mindspice.lute.engine.input.InputAction.*;
import static io.mindspice.lute.engine.input.InputSystemTest.check;

final class DashTest {
    private static final float DT = 1f / 60;
    private final World world = new World(Vector2.Zero, true);
    private final Engine engine = new Engine();
    private final Controller controller = new Controller(java.util.List.of("basic_sword"));
    private final Facing facing = new Facing(Facing.Direction.RIGHT);
    private final Body body;

    private DashTest() {
        var def = new BodyDef();
        def.type = BodyDef.BodyType.DynamicBody;
        def.fixedRotation = true;
        body = world.createBody(def);
        CharacterFixtures.ellipse(body, new CharacterBounds(20, 4, 44, 14), false);
        engine.addSystem(new ControllerSystem());
        engine.addSystem(new FacingSystem());
        engine.addSystem(new PhysicMoveSystem());
        engine.addSystem(new PhysicSystem(world, DT));
        engine.addEntity(new Entity().add(controller).add(facing).add(new Move(4))
            .add(new Physic(body, new Vector2())).add(new Transform(new Vector2(), 0, new Vector2(2, 2), new Vector2(1, 1), 0, 0)));
    }

    static void run() {
        com.badlogic.gdx.utils.GdxNativesLoader.load();
        Box2D.init();
        cooldownAtTwentyMilliseconds();
        for (var direction : Facing.Direction.values()) {
            var stationary = new DashTest();
            try { stationary.neutralBackpedal(direction); } finally { stationary.world.dispose(); }
        }
        var test = new DashTest();
        try { test.burst(); } finally { test.world.dispose(); }
        test = new DashTest();
        try { test.wallAndPause(); } finally { test.world.dispose(); }
    }

    private void edge(InputAction action, int value) { controller.getInputListener().offer(action, value); }
    private void tick() { engine.update(DT); }

    private static void cooldownAtTwentyMilliseconds() {
        var dash = new Dash();
        dash.input(true, Facing.Direction.LEFT);
        for (int i = 0; i < 24; i++) { dash.step(.02f); }
        dash.input(false, null);
        dash.input(true, Facing.Direction.LEFT);
        check(!dash.active(), "Still cooling down at 480 ms");
        dash.step(.02f);
        dash.input(false, null);
        dash.input(true, Facing.Direction.LEFT);
        check(dash.active(), "Ready at exactly 25 20 ms steps");
    }

    private void neutralBackpedal(Facing.Direction direction) {
        facing.setDirection(direction);
        edge(DASH, 1);
        tick();
        var expected = switch (direction) {
            case UP -> new Vector2(0, -12);
            case DOWN -> new Vector2(0, 12);
            case LEFT -> new Vector2(12, 0);
            case RIGHT -> new Vector2(-12, 0);
        };
        check(controller.dash.active() && facing.getDirection() == direction
            && body.getLinearVelocity().epsilonEquals(expected, .001f), "Neutral input backpedals from " + direction);
    }

    private void burst() {
        edge(DASH, 1); // Pad reports the dash button before the stick in this snapshot.
        edge(MOVE_RIGHT, 1);
        edge(MOVE_DOWN, 1);
        tick();
        check(controller.dash.active() && facing.getDirection() == Facing.Direction.RIGHT, "backpedal keeps facing");
        edge(MOVE_RIGHT, 0);
        edge(MOVE_DOWN, 0);
        float lastSpeed = body.getLinearVelocity().len();
        check(Math.abs(lastSpeed - 12f) < .001f, "immediate first-step push");
        for (int i = 1; i < 6; i++) {
            tick();
            float speed = body.getLinearVelocity().len();
            check(speed < lastSpeed, "burst eases rather than coasting");
            lastSpeed = speed;
        }
        check(controller.dash.active(), "burst lasts through step seven");
        engine.update(2 * DT); // Final burst step, then neutral in the same frame.
        var pos = body.getPosition();
        check(Math.abs(pos.x + 1.19f) < .001f && Math.abs(pos.y) < .001f,
            "backpedal ignores diagonal stick input and lasts exactly seven steps");
        edge(MOVE_LEFT, 1);
        for (int i = 8; i < 29; i++) { tick(); }
        edge(DASH, 0);
        edge(DASH, 1);
        tick();
        check(!controller.dash.active(), "press one step before cooldown rejected");
        edge(DASH, 2);
        tick();
        check(!controller.dash.active(), "held or repeated input never retries after cooldown");
        edge(DASH, 0);
        edge(DASH, 1);
        tick();
        check(controller.dash.active(), "fresh ready press accepted");
    }

    private void wallAndPause() {
        var shape = new PolygonShape();
        shape.setAsBox(2f, .01f, new Vector2(1, 1), 0);
        world.createBody(new BodyDef()).createFixture(shape, 0);
        shape.dispose();
        facing.setDirection(Facing.Direction.DOWN);
        edge(DASH, 1);
        for (int i = 0; i < 7; i++) { tick(); }
        check(body.getPosition().y > .50f && body.getPosition().y < .57f, "feet stop at thin solid wall");
        for (int i = 7; i < 30; i++) { tick(); }
        edge(DASH, 0);
        edge(DASH, 1);
        tick();
        check(controller.dash.active(), "ready at exactly 30 steps from acceptance");
        var listener = controller.getInputListener();
        edge(DASH, 0);
        edge(DASH, 1);
        listener.invalidateContext();
        engine.getSystem(ControllerSystem.class).update(0f);
        check(!controller.dash.active(), "pause cancels burst and discards stale activation");
        for (int i = 0; i < 120; i++) { engine.update(0f); }
        edge(MOVE_LEFT, 1);
        edge(DASH, 1);
        tick();
        check(!controller.dash.active(), "paused time grants no cooldown credit");
    }
}

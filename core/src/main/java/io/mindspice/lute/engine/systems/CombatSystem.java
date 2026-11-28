package io.mindspice.lute.engine.systems;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntityListener;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import io.mindspice.lute.engine.animation.AnimationState;
import io.mindspice.lute.engine.components.*;
import io.mindspice.lute.engine.components.Transform;
import io.mindspice.lute.engine.data.json.AttackAnimKey;
import io.mindspice.lute.engine.data.json.WeaponsData.WeaponData.CollisionType;
import io.mindspice.lute.engine.data.json.ProjectilesData.Projectile;
import io.mindspice.lute.engine.events.Event;
import io.mindspice.lute.engine.events.EventEmitter;
import io.mindspice.lute.engine.singletons.GameConsts;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public class CombatSystem extends IteratingSystem implements ContactListener, EntityListener, EventEmitter {
    private static final float LUNGE_WINDUP_RATE = 2f;
    private final World world;
    private final List<ArrowFlight> arrows = new ArrayList<>();
    private final Projectile arrowType;

    List<ArrowFlight> arrows() { return arrows; }

    void drawBow(Entity owner, BowAim aim, CombatWeapon.Weapon weapon) {
        var combat = Combat.MAPPER.get(owner);
        if (combat == null || combat.isCoolingDown(weapon.id(), Combat.AttackSlot.PRIMARY)
            || combat.hasAttackRequest()) { return; }
        var controller = Controller.MAPPER.get(owner);
        if (usesFixedAttackPlayback(combat) || (combat.isAttacking() && controller != null && !controller.getHeldDirection().isZero())) {
            combat.requestAttack(Combat.AttackSlot.PRIMARY);
            return;
        }
        // Bow input runs before combat. Resolve contacts from the preceding physics step first.
        applyPendingHits(null, false);
        var health = Health.MAPPER.get(owner);
        if (health != null && !health.isAlive()) { return; }
        if (combat.isAttacking()) { stopAttack(owner); }
        startDraw(owner, aim, weapon);
    }

    private void startDraw(Entity owner, BowAim aim, CombatWeapon.Weapon weapon) {
        Animation2D.MAPPER.get(owner).queueAttack(weapon.primary().animation());
        AnimationPlayer.MAPPER.get(owner).getAnimationFsm().changeState(AnimationState.ATTACK);
        aim.start(weapon, Transform.MAPPER.get(owner), Facing.MAPPER.get(owner).getDirection());
    }

    void launch(Entity owner, BowAim aim) {
        applyPendingHits(null, false);
        var health = Health.MAPPER.get(owner);
        if (health != null && !health.isAlive()) {
            aim.cancel();
            return;
        }
        var start = launchCenter(owner);
        var target = new Vector2(aim.getTargetX(), aim.getTargetY());
        float dx = target.x - start.x, dy = target.y - start.y;
        var facing = Facing.MAPPER.get(owner);
        if (Math.abs(dx) > Math.abs(dy)) {
            facing.setDirection(dx > 0 ? Facing.Direction.RIGHT : Facing.Direction.LEFT);
        } else if (dy != 0) { // Vertical wins ties, as in FacingSystem. At center, keep facing.
            facing.setDirection(dy > 0 ? Facing.Direction.UP : Facing.Direction.DOWN);
        }
        var attack = aim.getWeapon().primary();
        var animation = Animation2D.MAPPER.get(owner);
        int drawFrame = animation.isAttackReady() ? animation.getFrameIndex() : 0;
        float damageScale = Math.min(drawFrame + 1, 4) / 4f;
        arrows.add(new ArrowFlight(owner, arrowType, start, target, attack.damage(), damageScale, attack.knockback()));
        var combat = Combat.MAPPER.get(owner);
        combat.beginAttack(Combat.AttackSlot.PRIMARY, attack, facing.getDirection());
        mountedCombat.put(owner, combat);
        animation.releaseBow();
        aim.cancel();
    }

    private static Vector2 launchCenter(Entity owner) {
        var transform = Transform.MAPPER.get(owner);
        return transform.getPosition().cpy().mulAdd(transform.getSize(), .5f);
    }

    private final List<Hit> pendingHits = new ArrayList<>();
    private final List<Fixture> finishingLunges = new ArrayList<>();
    private final Map<Body, MeleePush> meleePushes = new IdentityHashMap<>();
    // Family removal may arrive after Ashley has detached the component, even mid-handoff.
    private final Map<Entity, Combat> mountedCombat = new IdentityHashMap<>();

    public CombatSystem(World world, Projectile arrowType) {
        super(Family.all(Combat.class, Loadout.class, Animation2D.class, Physic.class, Transform.class, Facing.class).get());
        this.world = world;
        this.arrowType = arrowType;
    }

    @Override
    public void addedToEngine(Engine engine) {
        super.addedToEngine(engine);
        world.setContactListener(this);
        engine.addEntityListener(getFamily(), this);
    }

    @Override
    public void removedFromEngine(Engine engine) {
        // Removing the system must not leave active attack fixtures behind.
        for (var entity : getEntities()) { cancelCombat(entity); }
        world.setContactListener(null);
        engine.removeEntityListener(this);
        clearMap();
        var marked = engine.getEntitiesFor(HealthFeedback.FAMILY);
        for (int i = marked.size() - 1; i >= 0; i--) { marked.get(i).remove(HealthFeedback.class); }
        super.removedFromEngine(engine);
    }

    @Override
    public void update(float deltaTime) {
        // Contact damage is queued. Health changes and fixture mutations happen unlocked.
        if (world.isLocked()) { return; }
        var marked = getEngine().getEntitiesFor(HealthFeedback.FAMILY);
        for (int i = marked.size() - 1; i >= 0; i--) {
            var entity = marked.get(i);
            var feedback = HealthFeedback.MAPPER.get(entity);
            feedback.advance(deltaTime);
            if (feedback.numbers.isEmpty()) { entity.remove(HealthFeedback.class); }
        }
        applyPendingHits(null, false);
        var awareness = getEngine().getSystem(AwarenessSystem.class);
        arrows.removeIf(arrow -> {
            if (!arrow.finished(world, deltaTime)) { return false; }
            var victim = arrow.damagedVictim;
            // Flight and damage do not depend on the shooter. Attribution and retaliation do.
            var owner = arrow.owner;
            if (victim != null && getEngine().getEntities().contains(owner, true)) {
                var health = Health.MAPPER.get(owner);
                if (health == null || health.isAlive()) {
                    if (!Health.MAPPER.get(victim).isAlive()) { creditKill(owner, victim); }
                    else if (awareness != null) { awareness.retaliateAfterArrow(victim, owner); }
                }
            }
            return true;
        });
        super.update(deltaTime);
    }

    void resolveFixedAttackHits() {
        // Resolve through the last fixed-playback contact before its attack can advance or end.
        // Ordinary contacts after that point still wait for the next combat update.
        applyPendingHits(null, true);
    }

    /** Drain this unlocked arena tick and return its casualties in contact order. */
    List<Entity> resolveArenaStepHits(Predicate<Entity> ownsArrivingEnemy) {
        if (world.isLocked()) { return List.of(); }
        return applyPendingHits(ownsArrivingEnemy, false);
    }

    // Only the arena's fixed-tick drain can hit a still-registering enemy and returns casualties.
    private List<Entity> applyPendingHits(Predicate<Entity> ownsArrivingEnemy, boolean throughFixedPlayback) {
        int count = pendingHits.size();
        if (throughFixedPlayback) {
            while (count > 0 && !usesFixedAttackPlayback(pendingHits.get(count - 1).animKey())) { count--; }
        }
        if (count == 0) { return List.of(); }
        var killed = new ArrayList<Entity>();
        var entities = getEngine().getEntities();
        var awareness = getEngine().getSystem(AwarenessSystem.class);
        for (var it = pendingHits.iterator(); count > 0; count--) {
            var hit = it.next();
            it.remove();
            if (!entities.contains(hit.attacker(), true)) { continue; }
            if (!entities.contains(hit.target(), true)
                && (ownsArrivingEnemy == null || !ownsArrivingEnemy.test(hit.target()))) {
                continue;
            }
            var combat = Combat.MAPPER.get(hit.attacker());
            var health = Health.MAPPER.get(hit.target());

            var attackerHealth = Health.MAPPER.get(hit.attacker());
            if ((attackerHealth == null || attackerHealth.isAlive())
                && combat != null && combat.isAttacking() && combat.getAttackId() == hit.attackId()
                && health != null) {
                var knockback = combat.getActiveAttack().knockback();
                boolean alive = health.isAlive();
                boolean impulse = (hit.burst() || hit.animKey() != AttackAnimKey.LUNGE) && knockback.speedPxS() > 0f
                    && Physic.MAPPER.has(hit.target());
                if (!alive && (!impulse || !HitImpulse.canKnockCorpse(hit.target(), knockback))) { continue; }
                boolean lungeAgainstActor = hit.animKey() == AttackAnimKey.LUNGE && Actor.MAPPER.has(hit.target());
                boolean blocked = (impulse || lungeAgainstActor) && !clearOfCover(hit.attacker(), hit.target());
                // Blocked live ordinary hits still do damage, but a blocked corpse contact is not a hit.
                if (blocked && (!alive || lungeAgainstActor)) { continue; }
                if (!hit.burst() && !combat.markHit(hit.target())) { continue; }
                if (impulse && !blocked) {
                    HitImpulse.apply(hit.target(), knockback, HitImpulse.center(hit.attacker()), HitImpulse.forward(hit.facing()));
                }
                // The terminal overlap is independent of damage contacts. Corpses take impulse only.
                if (hit.burst() || !alive) { continue; }
                int damage = HealthFeedback.land(hit.target(), health, combat.getActiveAttack().damage(), 1f,
                    hit.facing());
                if (!health.isAlive()) {
                    if (ownsArrivingEnemy != null) { killed.add(hit.target()); }
                    creditKill(hit.attacker(), hit.target());
                } else if (damage > 0 && awareness != null && Actor.MAPPER.has(hit.attacker())
                    && Actor.MAPPER.get(hit.attacker()).role() != Actor.Role.NPC && Actor.MAPPER.has(hit.target())
                    && Actor.MAPPER.get(hit.target()).role() == Actor.Role.ENEMY) {
                    awareness.retaliateAfterDamage(hit.target(), hit.attacker());
                }
            }
        }
        return killed;
    }

    private boolean clearOfCover(Entity attacker, Entity target) {
        return AwarenessSystem.clearSight(world, HitImpulse.center(attacker), HitImpulse.center(target), attacker, target);
    }

    private void creditKill(Entity attacker, Entity victim) {
        var source = Actor.MAPPER.get(attacker);
        var target = Actor.MAPPER.get(victim);
        if (source != null && source.role() == Actor.Role.PLAYER && target != null && target.role() == Actor.Role.ENEMY) {
            var position = DeathSystem.LethalHitPosition.MAPPER.get(victim);
            eventEmitter.accept(new Event.Player.KilledEnemy(attacker, victim, position.x(), position.y()));
        }
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        var combat = Combat.MAPPER.get(entity);
        var health = Health.MAPPER.get(entity);
        boolean alive = health == null || health.isAlive();
        var animation = Animation2D.MAPPER.get(entity);
        var move = Move.MAPPER.get(entity);
        boolean movingPlayer = alive && Controller.MAPPER.has(entity) && move != null
            && !move.isRooted() && !move.getDirection().isZero();
        if (usesFixedAttackPlayback(combat)) {
            if (!alive) { stopAttack(entity); }
            return;
        }
        if (alive && combat.isAttacking() && (movingPlayer || combat.hasDeferredRequest())) {
            combat.deferRequest();
            // Input and animation precede combat; movement and fixed physics follow it.
            // Keep the first ready follow-up until the committed hit has had a physics step.
            boolean melee = combat.getActiveAttack().collisionType() == CollisionType.MELEE;
            if (melee && !combat.sensorHasStepped(physicsStep())) {
                activateMeleeSensor(entity, combat, animation);
            } else if (!combat.activeAttackCoolingDown() || (animation.isAttackReady() && animation.isFinished())) {
                stopAttack(entity);
            }
            return;
        }
        var target = combat.requestedTarget();
        var aim = BowAim.MAPPER.get(entity);
        var requested = combat.consumeAttackRequest();
        // Another hit in this update may have killed the AI's target since the awareness pass.
        if (target != null) {
            var targetHealth = Health.MAPPER.get(target);
            if (targetHealth == null || !targetHealth.isAlive() || !getEngine().getEntities().contains(target, true)) {
                requested = null;
            }
        }
        var ai = ActorAi.MAPPER.get(entity);
        if (aim != null && ai != null) {
            var weapon = Loadout.MAPPER.get(entity).getWeapon();
            if (alive && requested == Combat.AttackSlot.PRIMARY && target != null
                && weapon.primary().collisionType() == CollisionType.PROJECTILE) {
                if (!aim.isAiming() || aim.getWeapon() != weapon) {
                    aim.cancel();
                    drawBow(entity, aim, weapon);
                } else if (!aim.isLocked() && animation.hasReachedFrame(BowAim.FULL_DRAW_FRAME / 2)) {
                    lockEnemyAim(entity, aim, target, animation);
                } else if (aim.isLocked() && aim.advanceLock(deltaTime) && animation.hasReachedFrame(BowAim.FULL_DRAW_FRAME)) {
                    launch(entity, aim);
                    ai.clearOpportunity();
                }
                return;
            }
            // A draw requires a renewed request from the live-sight graph every tick.
            aim.cancel();
        }
        if (requested != null && alive && (aim == null || !aim.isAiming())) {
            var weapon = Loadout.MAPPER.get(entity).getWeapon();
            if (!combat.isCoolingDown(weapon.id(), requested)) {
                var next = requested == Combat.AttackSlot.PRIMARY ? weapon.primary() : weapon.secondary();
                stopAttack(entity);
                if (aim != null && Controller.MAPPER.has(entity) && requested == Combat.AttackSlot.PRIMARY
                    && next.collisionType() == CollisionType.PROJECTILE) {
                    startDraw(entity, aim, weapon);
                    if (move != null) { move.getDirection().setZero(); }
                    return;
                }
                animation.queueAttack(next.animation());
                if (ai != null && next.collisionType() == CollisionType.MELEE) {
                    ai.clearOpportunity();
                    if (next.animKey() != AttackAnimKey.TWIRL) {
                        float hitSeconds = next.hitFrame() * next.animation().frameInterval() / next.animation().speed();
                        animation.holdOpeningPose(Math.max(0f, .28f - hitSeconds));
                    }
                }
                var facing = Facing.MAPPER.get(entity).getDirection();
                if (next.animKey() == AttackAnimKey.LUNGE) {
                    var direction = Controller.MAPPER.has(entity) && move != null ? move.getDirection() : null;
                    combat.getLungeMotion().commitDirection(facing, direction);
                }
                combat.beginAttack(requested, next, facing);
                mountedCombat.put(entity, combat);
                return;
            }
        }
        if (!combat.isAttacking()) { return; }
        updateActiveAttack(entity, combat, animation, alive, ai);
    }

    private static AttackAnimKey activeAnimKey(Combat combat) {
        return combat != null && combat.isAttacking() ? combat.getActiveAttack().animKey() : null;
    }

    static boolean isLunging(Combat combat) {
        return activeAnimKey(combat) == AttackAnimKey.LUNGE;
    }

    static boolean usesFixedAttackPlayback(Combat combat) {
        return usesFixedAttackPlayback(activeAnimKey(combat));
    }

    private static boolean usesFixedAttackPlayback(AttackAnimKey key) {
        return key == AttackAnimKey.LUNGE || key == AttackAnimKey.TWIRL;
    }

    void beforeFixedAttackStep(Entity entity, float interval) {
        var combat = Combat.MAPPER.get(entity);
        var key = activeAnimKey(combat);
        if (!usesFixedAttackPlayback(key)) { return; }
        var health = Health.MAPPER.get(entity);
        if (health != null && !health.isAlive()) {
            stopAttack(entity);
            return;
        }
        if (key == AttackAnimKey.LUNGE) { beforeLungeStep(entity, combat, interval); }
        else { beforeTwirlStep(entity, combat, interval); }
    }

    private void beforeTwirlStep(Entity entity, Combat combat, float interval) {
        var animation = Animation2D.MAPPER.get(entity);
        var facing = Facing.MAPPER.get(entity);
        var previous = facing.getDirection();
        if (animation.getType() != Animation2D.AnimationType.ATTACK) {
            AnimationPlayer.MAPPER.get(entity).getAnimationFsm().changeState(AnimationState.ATTACK);
        } else { animation.restartQueuedAttack(); }
        if (animation.isAttackReady()) {
            double nextTime = animation.getStateTime() / animation.getSpeed() + interval;
            int turns = (int) Math.round(4 * Math.min(1, nextTime / animation.getPlaybackDuration()));
            var direction = combat.getAttackFacing();
            for (int i = 0; i < turns; i++) {
                direction = switch (direction) {
                    case UP -> Facing.Direction.RIGHT;
                    case RIGHT -> Facing.Direction.DOWN;
                    case DOWN -> Facing.Direction.LEFT;
                    case LEFT -> Facing.Direction.UP;
                };
            }
            facing.setDirection(direction);
        }
        getEngine().getSystem(AnimationSystem.class).advancePlayback(entity, interval);
        if (previous != facing.getDirection() && combat.getSensor() != null) {
            combat.getSensor().getBody().destroyFixture(combat.getSensor());
            combat.setSensor(null, physicsStep());
        }
        if (animation.isFinished()) {
            finishMeleeAnimation(entity, animation, ActorAi.MAPPER.get(entity), 0);
        } else if (combat.getSensor() == null) {
            // Twirl is live from its first pose, not the authored jab hit frame.
            createMeleeSensor(entity, combat);
        }
    }

    private void beforeLungeStep(Entity entity, Combat combat, float interval) {
        var lunge = combat.getLungeMotion();
        var animation = Animation2D.MAPPER.get(entity);
        if (lunge.beginStep(combat.getAttackId())) {
            float playbackDelta = combat.getSensor() == null ? interval * LUNGE_WINDUP_RATE : interval;
            getEngine().getSystem(AnimationSystem.class).advancePlayback(entity, playbackDelta);
            updateActiveAttack(entity, combat, animation, true, ActorAi.MAPPER.get(entity));
        } else if (animation.getType() != Animation2D.AnimationType.ATTACK) {
            AnimationPlayer.MAPPER.get(entity).getAnimationFsm().changeState(AnimationState.ATTACK);
        } else {
            // A heavy swing can replace an ordinary attack before the next render tick.
            animation.restartQueuedAttack();
        }
        if (lunge.driveStep(Physic.MAPPER.get(entity).getBody(), combat, animation, interval)
            && combat.getActiveAttack().knockback().speedPxS() > 0f) {
            finishingLunges.add(combat.getSensor());
        }
    }

    // Use persistent contacts, not beginContact: a target takes damage once but is
    // carried for every fixed step it remains in the moving hitbox.
    void beforeMeleePushStep() {
        for (var contact : world.getContactList()) {
            if (!contact.isTouching()) { continue; }
            pushFromMelee(contact.getFixtureA(), contact.getFixtureB());
            pushFromMelee(contact.getFixtureB(), contact.getFixtureA());
        }
    }

    private void pushFromMelee(Fixture sensor, Fixture target) {
        if (!(sensor.getUserData() instanceof AttackSensor attack) || attack.animKey() != AttackAnimKey.LUNGE
            || target.getUserData() != Hurtbox.INSTANCE
            || !(target.getBody().getUserData() instanceof Entity victim)) { return; }
        var actor = Actor.MAPPER.get(victim);
        var health = Health.MAPPER.get(victim);
        var body = target.getBody();
        if (actor == null || actor.role() == Actor.Role.NPC || health == null || !health.isAlive()
            || body.getType() != BodyDef.BodyType.DynamicBody || meleePushes.containsKey(body)
            || isLunging(Combat.MAPPER.get(victim))
            || !clearOfCover(attack.attacker(), victim)) { return; }

        var drive = sensor.getBody().getLinearVelocity();
        var direction = new Vector2(drive).nor();
        if (direction.isZero()) { return; }
        var velocity = body.getLinearVelocity();
        float baseline = velocity.dot(direction);
        float maxSpeed = 220f * GameConsts.UNIT_SCALE;
        float carrySpeed = Math.min(maxSpeed, drive.len() * .85f);
        if (carrySpeed <= 0f || baseline >= carrySpeed) { return; }
        body.setLinearVelocity(velocity.mulAdd(direction, carrySpeed - baseline));
        meleePushes.put(body, new MeleePush(direction, baseline, carrySpeed - baseline));
    }

    void finishMeleePushStep() {
        // The temporary carry isn't a lasting knockback impulse. Keep lateral
        // velocity and any independent forward motion from the contact solver.
        meleePushes.forEach((body, push) -> {
            var velocity = body.getLinearVelocity();
            float added = velocity.dot(push.direction()) - push.baseline();
            if (added > 0f) { body.setLinearVelocity(velocity.mulAdd(push.direction(), -Math.min(added, push.added()))); }
        });
        meleePushes.clear();
        for (var sensor : finishingLunges) { queueLungeBurst(sensor); }
        finishingLunges.clear();
    }

    // Box2D sensor contacts describe the start of this step. Sample the actual final polygon
    // after integration, including targets that just entered it and excluding those that left.
    private void queueLungeBurst(Fixture sensor) {
        var attack = (AttackSensor) sensor.getUserData();
        var polygon = (PolygonShape) sensor.getShape();
        var origin = sensor.getBody().getPosition().cpy();
        var vertices = new Vector2[polygon.getVertexCount()];
        float minX = Float.POSITIVE_INFINITY, minY = Float.POSITIVE_INFINITY;
        float maxX = Float.NEGATIVE_INFINITY, maxY = Float.NEGATIVE_INFINITY;
        for (int i = 0; i < vertices.length; i++) {
            var point = new Vector2();
            polygon.getVertex(i, point);
            point.set(sensor.getBody().getWorldPoint(point));
            minX = Math.min(minX, point.x); minY = Math.min(minY, point.y);
            maxX = Math.max(maxX, point.x); maxY = Math.max(maxY, point.y);
            vertices[i] = point.sub(origin);
        }
        var overlap = new ConvexSweep(origin, Vector2.X, vertices, 0f);
        var seen = new HashSet<Entity>();
        world.QueryAABB(target -> {
            var entity = hitTarget(attack, target);
            if (entity != null && Health.MAPPER.has(entity) && !seen.contains(entity)
                && acceptsSensor(sensor, target) && Float.isFinite(overlap.distance(target))) {
                seen.add(entity);
                pendingHits.add(new Hit(attack.attacker(), entity, attack.attackId(), attack.animKey(), attack.facing(), true));
            }
            return true;
        }, minX, minY, maxX, maxY);
    }

    private static boolean acceptsSensor(Fixture sensor, Fixture target) {
        var a = sensor.getFilterData(); var b = target.getFilterData();
        if (a.groupIndex != 0 && a.groupIndex == b.groupIndex) { return a.groupIndex > 0; }
        return (a.maskBits & b.categoryBits) != 0 && (b.maskBits & a.categoryBits) != 0;
    }

    private void updateActiveAttack(Entity entity, Combat combat, Animation2D animation, boolean alive, ActorAi ai) {
        if (!alive) {
            stopAttack(entity);
        } else if (animation.isAttackReady() && animation.isFinished()) {
            var attack = combat.getActiveAttack();
            if (attack.collisionType() == CollisionType.MELEE) {
                finishMeleeAnimation(entity, animation, ai, attack.hitFrame());
            } else { stopAttack(entity); }
        } else {
            activateMeleeSensor(entity, combat, animation);
        }
    }

    private void finishMeleeAnimation(Entity entity, Animation2D animation, ActorAi ai, int hitFrame) {
        if (ai != null) {
            // The authored follow-through counts, but the fixture never extends into recovery.
            float frame = animation.getFrameDuration() / animation.getSpeed();
            float tail = (float) animation.getPlaybackDuration() - hitFrame * frame;
            ai.recover(Math.max(.16f, .4f - tail));
        }
        stopAttack(entity);
    }

    private void lockEnemyAim(Entity archer, BowAim aim, Entity target, Animation2D animation) {
        // Snapshot once, including the remaining draw as well as flight. A late direction change beats the lead.
        float remaining = (BowAim.FULL_DRAW_FRAME / 2) * animation.getFrameDuration() / animation.getSpeed();
        var body = Physic.MAPPER.get(target).getBody();
        var center = body.getPosition().cpy().mulAdd(Transform.MAPPER.get(target).getSize(), .5f);
        var start = launchCenter(archer);
        var point = ArrowFlight.intercept(arrowType, start, center, body.getLinearVelocity(), remaining);
        aim.lockAt(point, remaining);
        Facing.MAPPER.get(archer).faceAlong(point.cpy().sub(start));
    }

    private long physicsStep() {
        var physics = getEngine().getSystem(PhysicSystem.class);
        return physics == null ? 0 : physics.completedSteps();
    }

    private void activateMeleeSensor(Entity entity, Combat combat, Animation2D animation) {
        var attack = combat.getActiveAttack();
        if (attack.collisionType() != CollisionType.MELEE
            || combat.getSensor() != null || !animation.hasReachedFrame(attack.hitFrame())) { return; }
        createMeleeSensor(entity, combat);
    }

    private void createMeleeSensor(Entity entity, Combat combat) {
        var body = Physic.MAPPER.get(entity).getBody();
        var size = Transform.MAPPER.get(entity).getSize();
        var anchor = new Vector2(size.x * 0.5f, size.y * 0.5f);
        var shape = new PolygonShape();
        try {
            var key = combat.getActiveAttack().animKey();
            var direction = key == AttackAnimKey.TWIRL ? Facing.MAPPER.get(entity).getDirection() : combat.getAttackFacing();
            var vertices = combat.getActiveAttack().vertices(anchor, direction);
            shape.set(vertices);
            var definition = new FixtureDef();
            definition.shape = shape;
            definition.isSensor = true;
            var sensor = body.createFixture(definition);
            body.setAwake(true);
            combat.setSensor(sensor, physicsStep());
            sensor.setUserData(new AttackSensor(entity, combat.getAttackId(), key, direction));
        } finally {
            shape.dispose();
        }
    }

    private void stopAttack(Entity entity) {
        var combat = mountedCombat.get(entity);
        if (combat == null || !combat.isAttacking()) { return; }
        var sensor = combat.getSensor();
        if (sensor != null) {
            finishingLunges.remove(sensor);
            sensor.getBody().destroyFixture(sensor);
        }
        var physics = Physic.MAPPER.get(entity);
        var health = Health.MAPPER.get(entity);
        if (physics != null && isLunging(combat) && (health == null || health.isAlive())) {
            physics.getBody().setLinearVelocity(0f, 0f);
        }
        if (activeAnimKey(combat) == AttackAnimKey.TWIRL) {
            var facing = Facing.MAPPER.get(entity);
            if (facing != null) { facing.setDirection(combat.getAttackFacing()); }
        }
        combat.endAttack();
    }

    @Override
    public void beginContact(Contact contact) {
        var a = contact.getFixtureA();
        var b = contact.getFixtureB();
        var sensors = getEngine() == null ? null : getEngine().getSystem(MapSensorSystem.class);
        if (sensors != null) { sensors.contact(a, b, true); }
        AwarenessSystem.guardBodyContact(a, b);
        queueHit(a, b);
        queueHit(b, a);
    }

    private void queueHit(Fixture sensor, Fixture target) {
        if (!(sensor.getUserData() instanceof AttackSensor attack)) { return; }
        var entity = hitTarget(attack, target);
        if (entity != null) {
            pendingHits.add(new Hit(attack.attacker(), entity, attack.attackId(), attack.animKey(), attack.facing(), false));
        }
    }

    private static Entity hitTarget(AttackSensor attack, Fixture target) {
        if (!(target.getBody().getUserData() instanceof Entity entity) || entity == attack.attacker()) { return null; }
        if (target.getUserData() != Hurtbox.INSTANCE) {
            if (target.isSensor()) { return null; }
            for (var fixture : target.getBody().getFixtureList()) {
                if (fixture.getUserData() == Hurtbox.INSTANCE) { return null; }
            }
        }
        return entity;
    }

    @Override
    public void endContact(Contact contact) {
        var sensors = getEngine() == null ? null : getEngine().getSystem(MapSensorSystem.class);
        if (sensors != null) { sensors.contact(contact.getFixtureA(), contact.getFixtureB(), false); }
    }
    @Override
    public void preSolve(Contact contact, Manifold oldManifold) {
        // Corpses still collide with terrain and have hurtbox contacts, but don't obstruct actors.
        if (contact.getFixtureA().getBody().getUserData() instanceof Entity a
            && contact.getFixtureB().getBody().getUserData() instanceof Entity b
            && Actor.MAPPER.has(a) && Actor.MAPPER.has(b)
            && (DeathSystem.isDeadActor(a) || DeathSystem.isDeadActor(b))) {
            contact.setEnabled(false);
        }
    }
    @Override public void postSolve(Contact contact, ContactImpulse impulse) { }
    @Override public void entityAdded(Entity entity) { }

    @Override
    public void entityRemoved(Entity entity) {
        cancelCombat(entity);
        pendingHits.removeIf(hit -> hit.target() == entity);
    }

    void clearMap() {
        arrows.clear();
        pendingHits.clear();
    }

    void cancelCombat(Entity entity) {
        var ai = ActorAi.MAPPER.get(entity);
        if (ai != null) { ai.clearOpportunity(); ai.recover(0f); }
        pendingHits.removeIf(hit -> hit.attacker() == entity);
        var aim = BowAim.MAPPER.get(entity);
        if (aim != null) { aim.cancel(); }
        var combat = Combat.MAPPER.get(entity);
        if (combat == null) { combat = mountedCombat.get(entity); }
        if (combat != null) { combat.consumeAttackRequest(); }
        stopAttack(entity);
        mountedCombat.remove(entity);
    }

    private record AttackSensor(Entity attacker, long attackId, AttackAnimKey animKey, Facing.Direction facing) { }
    private record Hit(Entity attacker, Entity target, long attackId, AttackAnimKey animKey, Facing.Direction facing, boolean burst) { }
    private record MeleePush(Vector2 direction, float baseline, float added) { }
}

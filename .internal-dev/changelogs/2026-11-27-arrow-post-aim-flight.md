# Arrow post-aim flight

## Date
2026-11-27

## Git Commit

3ded8cb9278da639c83ba70f6e43b444494ef908

## Change Summary
Use one continuous parabola and remove the north-angle lift taper and conditional apex expiry.

## Files
- `ArrowFlight.java`, `ArrowFlightTest.java`, and `TriggerDebugRenderSystemTest.java`.
- Composite Characters, Decisions, and Horizon Ideas specifications.

## Behavioral Impact
Arrows keep moving after crossing the aim point and despawn 0.5 simulation seconds later unless they hit something first. An arrow that cannot reach its aim within the authored lifetime still expires at that limit.

## Validation
CombatSystemTest (2,662 checks), AwarenessSystemTest (216 checks), TriggerDebugRenderSystemTest, and desktop TestAreaTest passed.

## Specification Impact
The arrow-flight decision and Composite Characters specify continuous motion and expiry after crossing the aim point.

## Risks
No manual visual playtest performed.

## Follow-up Items
None required.

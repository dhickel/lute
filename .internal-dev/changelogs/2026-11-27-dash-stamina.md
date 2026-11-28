# Use stamina instead of a dash cooldown

## Date
2026-11-27

## Git Commit

91749b3842942d10814821083d3f39beb01209dd

## Change Summary
Remove the backpedal dash cooldown. In Hoard and Test Area, each accepted dash spends 33% of maximum shared sprint stamina and restarts the normal recharge delay.

## Files
- `Dash.java`, `ControllerSystem.java`, `ArenaSystem.java`, `PhysicSystem.java`, and `GameScreen.java`.
- `DashTest.java`, `TestAreaTest.java`, and the backpedal decision in `decisions.md`.

## Behavioral Impact
A fresh press can chain another dash as soon as the current burst ends. Insufficient stamina blocks the dash without spending anything. Outside arena modes, there is no stamina meter or dash cost.

## Validation
InputSystemTest (1,461 checks), CombatSystemTest (2,662 checks), HoardArenaTest, and TestAreaTest passed. Integration coverage verifies three consecutive dashes from a full bar, rejection of a fourth, and continued sharing with sprint.

## Specification Impact
The backpedal decision replaces the cooldown with a shared stamina cost in arena modes.

## Risks
No manual playtest performed.

## Follow-up Items
None.

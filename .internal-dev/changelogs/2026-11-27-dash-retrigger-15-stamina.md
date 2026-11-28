# Allow immediate backpedal retriggers

## Date
2026-11-27

## Git Commit

c0c9990d64ddd24f13f51fa806d3efac004e61dc

## Change Summary
A fresh dash press replaces an active burst immediately. Reduce the arena dash cost to 15% of maximum shared sprint stamina.

## Files
- `ControllerSystem.java`, `ArenaSystem.java`, and `TestAreaTest.java`.
- `.internal-dev/specifications/decisions.md`.

## Behavioral Impact
Holding the binding does not repeat the dash. Each accepted press spends stamina once; a press without enough stamina leaves the current burst unchanged.

## Validation
InputSystemTest, CombatSystemTest, TestAreaTest, and HoardArenaTest passed. Test Area verifies six accepted presses from full stamina and a seventh that does not restart the burst or spend stamina.

## Specification Impact
Updated the backpedal decision to document active-burst replacement and the 15% cost.

## Risks
No manual playtest performed.

## Follow-up Items
None.

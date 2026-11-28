# Keep lunge hitbox size constant

## Date

2026-11-27

## Git Commit

c4b85522516f3162cc9f0d0c6f26553c314c2574

## Change Summary

Removed the final-tick lunge hitbox enlargement. The existing fixture keeps its authored size throughout the active window.

## Files

- `CombatSystem.java` and `LungeMotion.java` — removed the fixture swap and unused scaling path without changing movement.
- `HoardArenaTest.java` — checks constant width throughout the swing and confirms a target only reachable by the old enlargement takes no damage.
- `.internal-dev/specifications/composite-characters.md` — updated the lunge contract.

## Behavioral Impact

Player and enemy lunge hitboxes no longer grow at the end. Unobstructed travel remains 32 logical pixels; timing and damage are unchanged.

## Specification Impact

The Composite Characters specification now requires the authored hitbox size throughout the active window.

## Risks

Targets outside the authored reach no longer take damage on the final tick, as intended.

## Follow-up Items

Combat, Hoard Arena, and Test Area integration tests passed.

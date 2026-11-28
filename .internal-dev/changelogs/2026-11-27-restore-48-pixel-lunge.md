# Restore 48-pixel lunge travel

## Date
2026-11-27

## Git Commit

2016943c63dd53329a0d0f90ddf2059a23d207e6

## Change Summary
Restore unobstructed lunge travel from 32 to 48 logical pixels.

## Files
- `LungeMotion.java`
- `CombatSystemTest.java`
- `HoardArenaTest.java`
- `.internal-dev/specifications/composite-characters.md`

## Behavioral Impact
Player and AI lunges travel up to 48 logical pixels. Player diagonal travel remains normalized. Hitbox size, active timing, cooldown, and cover behavior are unchanged.

## Validation
CombatSystemTest (2,662 checks), HoardArenaTest, and TestAreaTest passed. Hoard covers cardinal and diagonal travel, unobstructed travel across frame deltas, and collision and out-of-reach cases.

## Specification Impact
Updated the Composite Characters lunge travel contract to 48 logical pixels.

## Risks
The larger travel distance extends practical reach without changing the hitbox.

## Follow-up Items
None.

# Shorten lunge movement to 32 pixels

## Date

2026-11-27

## Git Commit

2da2c87a2ef48d6ae1dd405d2a1e5ab0baf68351

## Change Summary

Reduced unobstructed lunge travel from 48 to 32 logical pixels.

## Files

- `core/src/main/java/io/mindspice/lute/engine/components/LungeMotion.java` — shared lunge travel distance.
- `CombatSystemTest.java` and `HoardArenaTest.java` — verify the new travel distance and retain hit and cover coverage.
- `.internal-dev/specifications/composite-characters.md` — updated movement contract.

## Behavioral Impact

Player and enemy lunges travel less far. Attack timing, hitbox geometry, cooldown, and AI commit range are unchanged.

## Specification Impact

The Composite Characters specification now calls for 32 logical pixels of unobstructed lunge travel.

## Risks

The shorter movement reduces the attack's effective reach without changing the distance at which AI can commit.

## Follow-up Items

The focused combat, Hoard arena, and Test Area tests passed.

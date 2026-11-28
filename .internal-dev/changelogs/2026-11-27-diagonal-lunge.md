# Allow diagonal player lunges

## Date

2026-11-27

## Git Commit

9c690be36c62d6fe24381836439c906d442c33d2

## Change Summary

Player lunges commit to the current movement direction, including diagonals, and fall back to facing when stationary. Both hammer lunges in the local asset pack now have a 1.2-second cooldown.

## Files

- `LungeMotion.java` and `CombatSystem.java` — capture and apply normalized direction at commitment.
- `HoardArenaTest.java` — verify diagonal travel remains 32 logical pixels after releasing input.
- `.internal-dev/specifications/composite-characters.md` — document direction and local cooldown.
- `raw_assets/data/weapons.json` and generated `assets/data/weapons.json` — ignored local cooldown data, not committed.

## Behavioral Impact

Movement can be diagonal, but animation and hitbox orientation remain four-way. Enemy drive direction is unchanged.

## Specification Impact

Documented committed player movement and the locally authored cooldown.

## Risks

Other asset packs must author the cooldown separately. No code override changes their values.

## Follow-up Items

Asset regeneration and the focused combat, Hoard Arena, and Test Area tests passed.

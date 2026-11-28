# Combat knockback demo

## Date
2026-11-28

## Git Commit

ed3776a5689e5adaf483654d34185538d570aa07

## Change Summary
Introduced per-attack knockback and a fixed-step Box2D character motor for the playtest branch. Documented the required attack fields and how to migrate the locally provisioned weapon catalog.

## Files
- `core/`: movement, melee and projectile impacts, weapon schema, and native combat tests.
- `lwjgl3/` and `weapon-tester/`: updated test coverage and fixtures.
- `util/migrate-knockback.py`, `docs/`, and `.internal-dev/specifications/composite-characters.md`: setup and behavior contracts.

## Behavioral Impact
A hammer lunge keeps its forward carry and adds an outward burst across the final overlap without repeating damage. Hammer primary gives a slight kick; axe primary nudges sideways and spin knocks back without continuous carry. Longsword primary and arrow hits add knockback; short sword does not.

## Specification Impact
Updated Composite Characters for the attack schema, real hit impulses, fixed-step movement, and terminal lunge overlap.

## Risks
Automated checks cover hit resolution and physics edge cases. They do not establish how the new movement and impact strengths feel during play.

## Follow-up Items
Playtest light versus heavy hits and movement reversals in Test Area before adopting the demo settings.

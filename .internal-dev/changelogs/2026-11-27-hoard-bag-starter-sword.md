# Exclude the starter sword from Dredge’s weapon bag

## Date
2026-11-27

## Git Commit

594225c812ad04cc4c0c07a2458f977a5b4591c3

## Change Summary
Add `basic_sword` to the weapon-bag exclusions. Keep the existing exclusions and collection behavior.

## Files
- `EntityFactory.java`
- `HoardArenaTest.java`
- `.internal-dev/specifications/decisions.md`

## Behavioral Impact
Dredge's Hoard bag cannot roll either starting weapon.

## Validation
Desktop `hoardArenaTest` and `testAreaTest` passed, including staged rolls from a catalog with both starters and one eligible candidate.

## Specification Impact
The Hoard arena decision now records both starter exclusions.

## Risks
Other already-owned weapons may still roll and are not duplicated.

## Follow-up Items
None.

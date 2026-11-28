# Test Area basic enemy waves

## Date
2026-11-28

## Git Commit

532d72a596541b0c751b01063c7ce0073213182e

## Change Summary
Replaced the Test Area Dredge duel with unscored basic enemy waves and a wave countdown.

## Files
`TestAreaSystem.java`, `HoardSystem.java`, `TestAreaTest.java`, and `.internal-dev/specifications/decisions.md`.

## Behavioral Impact
Every 30 simulation seconds Test Area attempts to place ten basic enemies in each of the four existing zones. Blocked placements retry until the next wave. Scored Hoard is unchanged.

## Specification Impact
Updated the Test Area rules in Durable Decisions.

## Risks
An occupied zone may finish spawning a wave after its scheduled time.

## Follow-up Items
None.

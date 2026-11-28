# Test Area Dredge duel

## Date

2026-11-27

## Git Commit

eb597dcda4256c6d2fa23ffa70734430b24c812b

## Change Summary

Replace the Test Area's timed waves with one Dredge at the existing authored marker when the arena loads. Dredge starts at 1,000/1,000 HP. The player starts with the basic axe equipped and all weapons available.

## Files

- `core/src/main/java/io/mindspice/lute/engine/systems/TestAreaSystem.java` — duel setup and status text.
- `core/src/main/java/io/mindspice/lute/engine/systems/HoardSystem.java` — share the existing Dredge marker lookup.
- `lwjgl3/src/test/java/io/mindspice/lute/engine/systems/TestAreaTest.java` — duel, no timed reinforcements, fresh remount, and scored Hoard isolation.
- `.internal-dev/specifications/decisions.md` — updated Test Area encounter contract.

## Behavioral Impact

No other enemies appear in Test Area. The duel uses normal production actor AI and combat. Scored Hoard is unchanged.

## Specification Impact

Replaces the timed-wave rules in the Test Area decision with the Dredge duel.

## Risks

Test Area depends on the shared arena's authored Dredge marker, which is validated during map preparation.

## Follow-up Items

`./gradlew --offline :lwjgl3:testAreaTest :lwjgl3:hoardArenaTest` passed. The full suite was not run.

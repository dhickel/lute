# LibGDX weapon attack lab

## Date

2026-11-30

## Git Commit

dc258938677933bd25dd2135305d0ddefd15d04e

## Change Summary

Replaced the JavaFX preview with an independent libGDX desktop editor that runs production weapon attacks. The player and attack effects are shown against a plain background with real hitbox overlays. Loop, replay, pause, and single-tick stepping support repeatable comparison of attack edits. The editor uses larger, higher-contrast text.

## Files

- `weapon-tester/`: desktop launcher, editor, authored-file persistence, and regression tests.
- `core/`: isolated rehearsal and integration with production systems.
- `settings.gradle`, `lwjgl3/build.gradle`: project and test wiring.
- `.internal-dev/specifications/composite-characters.md`, `.internal-dev/specifications/decisions.md`, `docs/asset-service.md`: updated authoring and mode contracts.

## Behavioral Impact

Live drafts can be rehearsed in both slots without writing files. Explicit Save writes the selected raw weapon data; generation remains separate. Normal gameplay and the main-menu Test Area retain their existing rendering and behavior.

## Specification Impact

Replaces the standalone JavaFX contract with a separate application that uses production playback and the Test Area rehearsal setup without rendering the arena.

## Risks

The graphical smoke test exercises rendering and transport but disables audio; audible playback was not independently verified.

## Follow-up Items

None.

# Add bow crosshair sensitivity

## Date
2026-11-27

## Git Commit

144e6957147c4b36737f2f8d00c16b9d866ae5ca

## Change Summary
Add the required `bowCrosshairSensitivity` multiplier to `game.settings.json` and provide a persistent override under Options → Bow Crosshair Sensitivity. Reset removes the override and restores the authored value.

## Files
- `GameConsts.java`, `GameCore.java`, `GameScreen.java`, `MenuScreen.java`, `MenuSettings.java`, and `ControllerSystem.java`.
- Settings fixtures, `WorldTimeSystemTest.java`, `LightingDataTest.java`, `MenuFlowTest.java`, and the living specifications.
- Local raw and generated `game.settings.json`, authored at `1.0`.

## Behavioral Impact
The multiplier changes only player crosshair steering while drawing a bow. At 1× the speed is unchanged. AI aim, projectiles, stamina, and dash are unchanged.

## Validation
Runtime asset generation, WorldTimeSystemTest, LightingDataTest, DataLoaderTest, CombatSystemTest, MenuFlowTest, and TestAreaTest passed. Menu coverage checks adjustment, reset, persistence, and the measured steering distance in a mounted session.

## Specification Impact
Documented the required 0.25–3.0 multiplier and the local Options override.

## Risks
Other asset trees must add `"bowCrosshairSensitivity": 1.0` to their raw game settings and regenerate before startup.

## Follow-up Items
None.

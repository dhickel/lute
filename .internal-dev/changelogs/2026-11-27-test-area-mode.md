# Test Area mode

## Date
2026-11-27

## Git Commit
28ec232aa6507b019e21b245a90a8bb872820f21 (checkout baseline)

## Change Summary
Rename the ordinary main-menu entry to Test Area and compose it over a separate, unscored arena runtime. Test Area owns the initial inventory, waves, targeting policy, and HUD status; both arena modes use the same fixed-step combat and survival mechanics.

## Files
- `GameCore`, `GameScreen`, `MenuScreen`: compose and launch the mode in the existing menu slot.
- `TestAreaSystem`, `ArenaSystem`, `HoardSystem`, `TiledSystem`, `AwarenessSystem`, `DeathSystem`, `PhysicSystem`, `WorldTimeSystem`, `RenderSystem`, `GameplayHud`: separate rules from shared map, simulation, and presentation mechanics. Remove `HoardDemoCombatant`.
- `TestAreaTest` (renamed), `MenuFlowTest`, and `lwjgl3/build.gradle`: integration coverage and `testAreaTest` task.

## Behavioral Impact
Test Area keeps the equipped axe and complete weapon cycle, standard arena HP/stamina/sprint and healing-drop chance, and ten central undead every fifteen simulation seconds. Enemy retaliation is disabled, but production melee collateral damage still applies. Scored Hoard retains its normal inventory and waves.

## Specification Impact
Implements the Test Area decision in `decisions.md`. The awareness paragraphs in `composite-characters.md` still call Test Area the separate demo.

## Risks
Validation used an isolated checkout snapshot with the provisioned runtime assets. It did not build the shared checkout or cover concurrent changes made after the copy.

## Follow-up Items
After coordinating with the combat correction, rerun the combined validation on the shared checkout. In the snapshot, `testAreaTest`, `hoardArenaTest`, `menuFlowTest`, `gameScreenLifecycleTest`, and `mapTravelTest` passed. The Test Area regression derives normal Hoard inventory from authored player data because the local starting weapon can differ from the specification default.

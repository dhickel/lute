# Death and combat lifetime

## Date
2026-11-28

## Git Commit

eb597dcda4256c6d2fa23ffa70734430b24c812b

## Change Summary
Keep corpses physically active and preserve released arrows after shooter death or retirement. Clear transient combat state during map teardown.

## Files
Combat, projectile, death, awareness, movement, map and arena systems; kill event records; focused core and desktop tests; gameplay specifications.

## Behavioral Impact
Corpses retain terrain collision and passive motion without blocking living actors or spawn placement. Released arrows can still damage living targets without awarding credit or triggering retaliation for an ineligible shooter. Queued health drops and weapon bags remain at the lethal hit position.

## Specification Impact
Updated combat, projectile, corpse, and arena drop contracts.

## Risks
The master PR does not contain the demo knockback tuning or hit reactions.

## Follow-up Items
Integrate and validate the hit reactions on the demo branch.

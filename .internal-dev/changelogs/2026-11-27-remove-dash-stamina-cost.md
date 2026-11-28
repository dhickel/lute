# Remove the backpedal stamina cost

## Date
2026-11-27

## Git Commit

0182c723417766b62de1086bdc136c0f3d88abdf

## Change Summary
Backpedal dash no longer checks or spends stamina and does not reset its recharge delay.

## Files
- `ArenaSystem.java`, `ControllerSystem.java`, `GameScreen.java`, and `TestAreaTest.java`.
- `.internal-dev/specifications/decisions.md`.

## Behavioral Impact
Dash remains cooldown-free and can restart on a fresh press during an active burst. Sprint still uses stamina and does not stack with dash.

## Validation
InputSystemTest, CombatSystemTest, TestAreaTest, and HoardArenaTest passed. Test Area checks that dashing and retriggering do not spend stamina, while sprint still does.

## Specification Impact
The backpedal decision now specifies that dashing has no stamina requirement or cost.

## Risks
No manual playtest performed.

## Follow-up Items
None.

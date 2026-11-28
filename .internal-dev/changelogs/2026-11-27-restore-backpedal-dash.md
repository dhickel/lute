# Restore the backpedal dash

## Date
2026-11-27

## Git Commit

f4e4bdce3129bd2c24f01c4981f4779e25eea34c

## Change Summary
Restore the facing-relative dash prototype as a separate bindable action. Defaults are Q and right bumper; controller B remains Sprint.

## Files
- `assets/input.setting.json` and gameplay input, physics, and animation systems.
- Input, menu, and Test Area regressions.
- `.internal-dev/specifications/decisions.md`.

## Behavioral Impact
A dash moves opposite the facing direction without turning, using an easing fixed-step burst, a half-second cooldown, and reversed walk playback. Collision still applies. Sprint does not stack with the burst or spend stamina during it.

## Validation
InputSystemTest (1,464 checks), CombatSystemTest (2,662 checks), MenuFlowTest, HoardArenaTest, and TestAreaTest passed. Regressions cover all four facings, cooldown, wall collision, invalidation, separate controls, and sprint priority.

## Specification Impact
Documented dash behavior and its bindings separately from Sprint.

## Risks
No manual visual or physical-controller playtest was performed.

## Follow-up Items
None.

# Attack knockback tuning

## Date
2026-11-28

## Git Commit

57e4da9b92805e4f441c6429225dd6eea4c8f9c8

## Change Summary
Increased 13 nonzero attack knockback speeds by approximately 20%, rounded to integers. The 11 zero-speed slots remain unchanged.

## Files
- Local raw and generated `weapons.json` assets.
- `util/migrate-knockback.py` defaults.

## Behavioral Impact
Affected attacks apply stronger knockback. Directions and continuous lunge carry are unchanged.

## Specification Impact
None; this is tuning only.

## Risks
Automated tests do not establish how the adjusted strengths feel during play.

## Validation
Asset regeneration and focused combat and Test Area integration tests passed.

## Follow-up Items
None.

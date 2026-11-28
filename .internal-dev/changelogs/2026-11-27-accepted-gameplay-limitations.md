## Date
2026-11-27

## Git Commit

a12b77e5e13f53225203dfc2ced1735f91041bc3

## Change Summary
Recorded two user-accepted limitations and linked the new specification from the index.

## Files
- `.internal-dev/specifications/known-issues.md`
- `.internal-dev/specifications/index.md`

## Behavioral Impact
None; no code changes.

## Specification Impact
Documents accepted input queue overflow and Hoard rollover scoring behavior.

## Risks
Overflow can leave movement latched; a kill delivered after rollover can receive a later multiplier.

## Follow-up Items
Revisit input overflow if it occurs in normal play. No Hoard scoring fix is planned ([#54](https://github.com/dhickel/lute/issues/54)).

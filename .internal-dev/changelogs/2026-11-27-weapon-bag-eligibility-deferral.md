## Date
2026-11-27

## Git Commit

a12b77e5e13f53225203dfc2ced1735f91041bc3

## Change Summary
Recorded explicit weapon-bag eligibility lists as deferred work.

## Files
- `.internal-dev/specifications/deferred-features.md`
- `.internal-dev/plans/architecture-audit-fixes/queue.md`

## Behavioral Impact
None. Existing weapon-bag eligibility and drop odds are unchanged.

## Specification Impact
Future bag definitions can specify eligible weapon IDs. Validate references at load and select uniformly from the authored list.

## Risks
A future migration must preserve the existing eligibility pool unless a balance change is separately approved.

## Follow-up Items
No implementation scheduled.

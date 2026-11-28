## Date
2026-11-21

## Git Commit

7560b947185010e6f84fc564f2eac572ea2e5a01

## Change Summary
Recorded the local checkout and generated asset mismatch and how to verify it in isolation.

## Files
- `.internal-dev/knowledge/asset-loading-and-ownership.md`

## Behavioral Impact
None. No runtime or branch changes.

## Specification Impact
None. This records how to diagnose an existing code and asset version mismatch; the asset contract is unchanged.

## Risks
None to runtime. Validation was a desktop startup smoke test only.

## Follow-up Items
Fast-forward the stale local master and regenerate runtime assets from matching local sources.

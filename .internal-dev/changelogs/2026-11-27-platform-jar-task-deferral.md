## Date
2026-11-27

## Git Commit

a12b77e5e13f53225203dfc2ced1735f91041bc3

## Change Summary
Documented interference between platform-specific JAR tasks and the deferred fix.

## Files
- `.internal-dev/specifications/known-issues.md`
- `.internal-dev/specifications/deferred-features.md`

## Behavioral Impact
None. Packaging tasks are unchanged.

## Specification Impact
Records the current shared-task limitation and the decision to check callers before removing or isolating platform-only tasks.

## Risks
Requesting multiple platform variants together can still combine incompatible native exclusions.

## Follow-up Items
When this work is scheduled, verify consumers and validate any retained variants together in one invocation.

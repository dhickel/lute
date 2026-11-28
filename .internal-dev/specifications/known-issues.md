# Known Issues

## Purpose
Record accepted current limitations, not scheduled fixes.

## Intended Contract
### Input queue overflow
The bounded input queue can drop a release event if it overflows, leaving movement latched. The current queue capacity is considered sufficient for normal gameplay.

### Hoard kill scoring across round rollover
Hoard scores queued kills in the round when their events are delivered. When delivery crosses a round boundary, a kill can receive the later round’s multiplier. Events delivered after the run ends do not change finalized results. Tracked in [#54](https://github.com/dhickel/lute/issues/54).

### Platform-specific JAR tasks
`jarMac`, `jarLinux`, and `jarWin` mutate the same shared JAR name and native filters. Requesting these tasks together can cause them to interfere with one another.

## Constraints
Keep the current queue capacity and delivery-round scoring behavior.

## Decisions
The input overflow and Hoard scoring limitations have no scheduled code fix. Revisit input overflow if it occurs in normal gameplay. The platform-specific JAR task fix is accepted but deferred; see [Deferred Features](deferred-features.md).

## Validation
These entries document existing behavior; no code change or runtime validation is part of recording them.

## Open Questions
None.

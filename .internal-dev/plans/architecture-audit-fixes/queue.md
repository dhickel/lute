# Architecture audit fix queue

## Context
Follow up the [senior architecture audit](../../reviews/2026-11-27-combat-architecture-and-records-review.md) one item at a time. The queue is conversational tracking, not a generated sprint plan. Items not discussed or approved are not approved implementation scope.

## Goal
Walk through each finding and its proposed fix with the user; dispatch one implementation agent at a time after agreement. Develop each fix on a dedicated branch from current `origin/master`, validate it independently, and open a focused PR against `master` without merging it.

## In Scope

| Item | State | Scope and evidence to collect |
|---|---|---|
| 1 — Startup rollback and loading screen ([#52](https://github.com/dhickel/lute/issues/52), startup only) | Validated; [PR #55](https://github.com/dhickel/lute/pull/55) open against master | Load shared assets before mounting gameplay; roll back failed loads and first mounts; menu shows an error and permits retry, direct-map reports the original error. Plain black loading frame, no artificial delay. Background cycling is deferred in the spec. Fault-inject load and first mount failures. Senior repaired both review findings (preserve pre-existing pending asset registrations; retain original mount error and finish cleanup). Final repair also restored pre-existing pending map assets and order. Independent review passed; six focused tasks passed, including 463 real-GL startup checks. |
| 2 — Leaked player body during failed map staging ([#52](https://github.com/dhickel/lute/issues/52), map staging) | Validated; [PR #56](https://github.com/dhickel/lute/pull/56) merged into master | Register staged player ownership immediately after the factory returns, before destination-specific setup. Investigate shared respawn path. Force post-allocation failure and verify body count, source player/input/assets, destination asset release, and successful retry. Separate PR; item 1 alone does not close #52. |
| 3 — Terrain collision ignores tile dimensions ([#53](https://github.com/dhickel/lute/issues/53)) | Validated; [PR #57](https://github.com/dhickel/lute/pull/57) merged into master | Scale cell origins by actual layer width and height and world scale; preserve tile-local fixture geometry. Use non-square native collision fixture and confirm existing 32 px maps. No new support for layer transforms in this item. |
| 4 — Loader tests pin pack-local values | Already addressed; no new implementation requested | Existing fix `b538c6b` on `combat-enhancement`; not on inspected `origin/master`. Twirl preview requires authored-attack feature and is separate. |
| 5 — Hoard starter inventory ownership | Validated after conflict resolution; [PR #58](https://github.com/dhickel/lute/pull/58) merged into master (`b20f100`) | Keep ordered defaults in Hoard; pass equipped weapon first, then deduplicated starter IDs to Controller for cycling. No JSON, profile API, balance changes, or import of combat-enhancement-only fixes. |
| 6 — Combat/Hoard fixed-tick handoff | Validated; [PR #59](https://github.com/dhickel/lute/pull/59) merged into master | Pass only the arriving-enemy check; return casualties to Hoard for immediate death handling, preserving contact, death, pickup and clock order. |
| 6b — Hoard kill-time round ([#54](https://github.com/dhickel/lute/issues/54)) | Accepted as known; no code fix | Document the delivery-round behavior and possible rollover difference. Preserve finalized-score rules. Not part of the handoff cleanup. |
| 7 — Audio subscription lifecycle ([#8](https://github.com/dhickel/lute/issues/8)) | Validated and merged in [PR #60](https://github.com/dhickel/lute/pull/60); #8 closed | Test remove/re-add with the same event bus and queued subscription/teardown. No multi-engine refactor. If clean, auto-merge the validated regression-test PR and resolve #8; file further defects on GitHub if found. |
| 8 — Camera follow and undersized map bounds | Validated; [PR #61](https://github.com/dhickel/lute/pull/61) merged into master | Follow authored logical actor bounds (64 px for the player, not the padded 128 px animation canvas). Clamp large map axes; center undersized axes. Test resize and compare existing framing. |
| 9 — Debug overlay viewport | Validated; [PR #62](https://github.com/dhickel/lute/pull/62) merged into master | Scope the gameplay viewport around world and both debug overlays, preserve standalone renderer state restoration, test menu handoff and resize with differing aspect ratios. No camera or simulation changes. |
| 10 — Input queue overflow | Documented; no code fix | Current capacity is considered sufficient for normal gameplay; revisit if overflow is observed. See `specifications/known-issues.md`. |
| 11 — Platform-specific JAR task interference | Documented; fix deferred | Known issue and deferred fix recorded in `specifications/`; no build changes. |
| 12 — Gradle mutates `assets/assets.txt` during configuration | Validated; [PR #63](https://github.com/dhickel/lute/pull/63) merged into master | Check consumers; remove the writer if unused, otherwise move to one declared build output. Verify resource processing and failed generation leave live assets unchanged, and smoke-test desktop packaging. |
| 13 — Generated weapon atlas name validation | Validated; [PR #64](https://github.com/dhickel/lute/pull/64) merged into master | Keep `weapons.atlas` as the generated-pack convention. Validate the authored name before packing; prove a mismatch does not publish changes. No runtime loader or path-remapping changes. |
| 14 — Duplicate weapon JSON keys | Validated; [PR #65](https://github.com/dhickel/lute/pull/65) merged into master | Enable parser-level duplicate detection in the runtime weapon reader to match the editor and actor reader; test duplicate IDs, duplicate fields, and a valid catalog. |
| 15 — Weapon-bag eligibility | Documented; fix deferred | Future: author eligible weapon IDs per bag in `objects.json`, validate references at load, and roll uniformly. Preserve current eligibility unless separately approved. |
| 16 — Repeated spawn validation and animation-cache scanning | Validated; [PR #66](https://github.com/dhickel/lute/pull/66) merged into master | Reuse validated immutable weapon data for equivalent actor/asset inputs; retain first-use validation and per-actor state. Remove per-frame atlas hot-replacement checks: no live atlas updating is supported. Preserve ordinary unload/reload and map travel; verify no stale regions are reused. |
| 17 — Dead code and redundant state | Validated; [PR #67](https://github.com/dhickel/lute/pull/67) against master | Prune verified dead code and deduplicate active-attack state if the invariant holds; preserve live lifecycle hooks and public helpers unless independently verified. |
| Combat-enhancement-only follow-ups | Awaiting feature on master | Twirl preview, Dredge loadout override, and Test Area marker payload check. Do not import unrelated feature changes into master PRs. |

## Out of Scope
Automatic merging except where explicitly approved (item 7 if clean), unrelated gameplay changes, speculative abstractions, loading backgrounds now, and edits for items still awaiting scope agreement.

## Implementation Steps
Update item status as discussion, assignment, implementation, validation, and PR publication progress. Add focused phase notes as scope is settled. Keep test results and PR URLs with the corresponding item.

## Validation
Require focused regressions and independent validation on each PR branch. Record blockers and distinguish existing failures from regressions. Preserve unrelated working tree changes.

## Exit Criteria
Each approved item has a validated PR, or a concrete blocker and the outstanding scope are recorded. Move the completed queue to the plan archive only after follow-up work is settled.

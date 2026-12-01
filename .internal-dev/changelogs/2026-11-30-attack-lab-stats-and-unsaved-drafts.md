# Attack Lab stats and unsaved drafts

## Date

2026-11-30

## Git Commit

7b247891bf9d78bc7b96127165963d63c24fb491

## Change Summary

Added Save, Discard, and Cancel before leaving unsaved authored settings through weapon, slot, or raw reload controls. Added editing of scalar or ranged damage, stamina cost, hit frame, cooldown, and knockback speed and direction for both attack slots.

## Files

- `weapon-tester/`: editor, raw file handling, and regression tests.
- `.internal-dev/specifications/composite-characters.md` and `docs/asset-service.md`: editor workflow.

## Behavioral Impact

A failed save keeps the draft in place. Preview-only settings do not trigger the prompt. Save still writes only raw weapon data. Gameplay is unchanged; stamina cost remains authored but unused in combat.

## Specification Impact

The composite character specification now covers draft navigation and the full attack stats form.

## Risks

Saving still requires a writable, current raw file and valid authored values.

## Follow-up Items

None.

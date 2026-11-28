# Demo corpse knockback

## Date
2026-11-28

## Git Commit

bc21bfdbc8731e40f16cf83d93e82bcd832b6439

## Change Summary
Integrated the shared corpse and projectile lifetime fix from PR #70 with the demo character motor and attack impulses.

## Files
`core/src/` combat and movement systems and tests, `lwjgl3/src/test/` arena and travel tests, and `.internal-dev/specifications/composite-characters.md`.

## Behavioral Impact
Lethal hits retain their impulse. Melee hits, terminal lunges, and arrows with authored knockback can shove eligible visible enemy corpses without applying damage or awarding credit. Zero-knockback arrows pass through corpses. The retirement timer is unchanged.

## Specification Impact
Updated Composite Characters to distinguish demo corpse impulses from the master branch's arrow pass-through behavior.

## Risks
Scored Hoard still transitions immediately to Results on lethal damage. Test Area continues death playback.

## Follow-up Items
Playtest lethal hits and follow-up corpse impacts in Test Area.

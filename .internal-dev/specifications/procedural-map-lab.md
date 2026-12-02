# Procedural Map Lab

## Purpose
The standalone lab generates finite orthogonal scenery for forest, city, cave, and dungeon presets.

## Intended Contract
Identical generator and catalog revisions, provisioned inputs, player collision and scale, seed, and settings reproduce a result; compatibility across revisions is not promised. Width and height are independently 64–512 tiles. The displayed result is distinct from draft controls and is the snapshot used for preview, collision overlay, and export.

## Constraints
The lab does not provide gameplay spawning, triggers, player control, or building interiors. See [the lab workflow](../../docs/procgen-lab.md) for prerequisites and operation and [deferred features](deferred-features.md) for next-sprint scope.

## Decisions
Canonical TSX owns reusable properties and collision; editor galleries are not runtime maps. Provisioning validates declared licensed inputs and produces local, versioned resources without rewriting authored files. Export publishes a new, non-overwriting raw map directory with a TMX, manifest, and map-local inputs for used objects. Shared terrain remains referenced through its provisioned revision. Export does not publish runtime assets, change startup, or add player, spawn, or trigger markers. Authors may add a player start in Tiled and run the standard asset generator separately.

## Validation
Generated routes account for the authored player movement collision, solid terrain, object fixtures, and boundaries. City buildings have street-facing approaches. Editing shared collision requires reprovisioning, regeneration, and a new export; retain revisions referenced by older maps.

## Open Questions
None for the accepted demo scope.

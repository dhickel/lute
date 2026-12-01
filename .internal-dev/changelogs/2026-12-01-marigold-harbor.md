# Marigold Harbor map

## Date

2026-12-01

## Git Commit

88da9b4dc1798e6d838705f862cb7368f0d48bb1

## Change Summary

Astra High built Marigold Harbor, a 250 × 250 map with ID `story_harbor`. It features a large timber quay with five berths, a walled market town, and a road to woodland. A clear player spawn sits beside the arrival boat, facing inland. Lamps and channel beacons serve as decorations.

## Files

- `raw_assets/maps/story_harbor/` and `raw_assets/tilesets/story_harbor/`: source assets.
- `assets/maps/story_harbor/`, `assets/tilesets/story_harbor/` and `assets/atlases/story_harbor*`: runtime assets.

## Behavioral Impact

No startup, Hoard mode or lighting behavior changes.

## Specification Impact

A horizon ideas bullet was added regarding future lighting. There is no runtime contract change.

## Risks

Both asset trees are Git-ignored by project convention and must be provisioned separately for another checkout.

## Follow-up Items

None specified.

## Validation

Tiled rendered the map. The desktop application loaded and rendered four views; the player moved eight tiles inland, and the pier edge blocked movement. A clearance check reached the pier tips, quay ends, market and woodland gate.

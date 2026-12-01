# Hartcrown map

## Date

2026-12-01

## Git Commit

69ac02fe79a25e6c37c9b8f107e3d7a3da509c75

## Change Summary

Astra High authored Hartcrown, a 250 × 250 map with ID `story_forest_castle` and 32 px tiles. It features more than 5,100 trees, a brook, tarn, ruined chapel, clearings and a timber bridge. A winding road climbs six rock terraces to an open castle gate. Elevation is visual only.

## Files

- `raw_assets/maps/story_forest_castle/` and `raw_assets/tilesets/story_forest_castle/`: source assets.
- `assets/maps/story_forest_castle/`, `assets/tilesets/story_forest_castle/` and `assets/atlases/story_forest_castle*`: runtime assets.
- `~/Exports/lute/story_forest_castle/story_forest_castle.tar.gz`: local portable archive.

## Behavioral Impact

No startup, travel, story logic, Hoard or Harbor changes.

## Specification Impact

Specification Impact: none. Existing contracts are unchanged.

## Risks

Both asset trees are Git-ignored and must be provisioned separately for another checkout.

## Follow-up Items

None specified.

## Validation

Tiled rendered the map at 8000 × 8000. The desktop application loaded it, and the player traversed 423 tiles from trailhead to castle court. The bridge rail and castle wall blocked movement. Independent collision clearance verified a route through the gate to both sides of the court.

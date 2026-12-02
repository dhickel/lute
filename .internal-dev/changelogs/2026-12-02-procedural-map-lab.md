# Procedural map lab

## Date
2026-12-02

## Git Commit

9984656d7538d526b841560b48eb6a2dcb86a47b

## Change Summary
Added a standalone four-preset procedural scenery lab, Tiled-authored collections, licensed local provisioning, and snapshot source export.

## Files
`procgen/authoring/`, `util/`, the core procgen package, `procgen-lab/`, associated tests and fixtures, `docs/procgen-lab.md`, `docs/asset-service.md`, and procedural-map internal records.

## Behavioral Impact
Authors can preview and export scenery without changing game startup. Exports require the matching provisioned terrain revision and a separate runtime asset build; they contain no player or gameplay markers.

## Specification Impact
Introduces the procedural-map lab contract and records TSX ownership, snapshot semantics, and deferred gameplay authoring.

## Risks
Licensed inputs and a matching baseline game pack are external. Automated and interaction checks do not by themselves establish aesthetic quality across all seeds, terrain joins, or zoom levels.

## Follow-up Items
Spawn areas, level data, and triggers remain deferred.

## Validation
`./gradlew check` passed. Phase 6 interaction checks, four-map pack/load, and the Tiled shared-cottage edit roundtrip passed: seven placements were checked in both revisions and old outputs remained intact. The `mapTravel` flake also reproduced on master; it is tracked as issue #71, and the feature run passed.

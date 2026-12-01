# Hartcrown Redesign

## Date
2026-12-01

## Git Commit

f782c00d016976d8e89de046a9399cc9da9ead74

## Change Summary
Astra High installed a new Hartcrown castle, replacing the curtain wall with an offset star tower, copper-domed keep, open arcades, and sun gate. Tree count changed from 5,196 to 2,550.

## Files
- Raw and generated Hartcrown map assets (Git-ignored).
- Updated export: `~/Exports/lute/hartcrown-solarium`; the previous export was retained.

## Behavioral Impact
Map ID, size, spawn, and winding trail were retained. Startup and gameplay code were unchanged.

## Specification Impact
Specification Impact: none. The redesign does not change the existing specifications.

## Risks
Git-ignored assets must be provisioned from the export in another checkout.

## Follow-up Items
None identified.

## Validation
- Rendered the full 8000 × 8000 map in Tiled.
- In the desktop build, traversed 446.6 tiles to the east arcade and verified collisions at the gate piers, terrace rail, basin, keep, arcade pier, and bridge rail.

# Fix vision debug overlay batch overflow

## Date
2026-11-27

## Git Commit

5255d74234cd41d7bd67ca23f74f8d73ff5a9bad

## Change Summary
LibGDX 1.14.2's line-mode arc reserves 34 vertices for 16 segments but writes 36. Render the semicircle as individually batched lines to avoid overflowing a nearly full debug buffer.

## Files
- `PhysicDebugRenderSystem.java`
- `HoardArenaTest.java`

## Behavioral Impact
Prevents the physics debug overlay from crashing; preserves the semicircle and diameter. Enemy detection, Dredge drops, and pickup behavior are unchanged.

## Validation
Desktop Hoard regression reproduced the reported `Index 20003` crash before the fix and passed afterward, including the Dredge bag collection check. MapTravelTest passed 2,124 real GL and Box2D checks, including vision outlines.

## Specification Impact
Specification Impact: none. The existing debug outline and pickup contracts are unchanged.

## Risks
The regression fixture intentionally targets the current renderer's default batch size.

## Follow-up Items
None.

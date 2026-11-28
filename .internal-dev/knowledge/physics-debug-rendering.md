# Physics debug rendering

## Topic
LibGDX line-mode arc batching.

## Source References
LibGDX 1.14.2 `ShapeRenderer.arc`; `HoardArenaTest`; `MapTravelTest`.

## Key Takeaways
The line-mode arc reserves `segments * 2 + 2` vertices but emits `segments * 2 + 4`. The failure depends on remaining batch capacity, not how the enemy or pickup spawned.

## Project Relevance
Render the vision outline with individually batched lines. `HoardArenaTest` fills the default batch to reproduce the overflow boundary with real OpenGL and Box2D; `MapTravelTest` checks the vision geometry.

## Open Questions
None.

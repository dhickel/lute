# Event system, audio playback, and NPC AI

## Scope
Source review of `EventSystem`, `GameScreen`, `AnimationSystem`, `AudioSystem`, and `TiledSystem`. No runtime tests or application changes.

## Findings
`AnimationSystem.java:61–64` emits an authored sound cue. `AudioSystem.java:24–42,108–115` handles playback. `TiledSystem.java:210–216` manages map music directly as part of map lifecycle.

## Risk Assessment
`EventSystem.java:53–88` holds up to 1,000 events and drops overflow across event types. Callbacks can append to the same drain; a callback exception escapes before queue cleanup. The bus runs before gameplay producers in `GameScreen.java:40–59,104–109`, so their events typically arrive next update. Map-bound notifications can outlive the world state they describe.

## Recommendations
Keep typed presentation cues and gameplay facts on the shared bus. Do not use playback as the source for NPC hearing. When needed, represent gameplay noise with a location and intensity independent of mixer volume. Keep sight and steering in ECS systems and use the existing combat request path. Do not put authoritative state changes behind the current lossy queue.

## Follow-ups
Before gameplay depends on delivery, define dispatch timing and test callback emissions, callback failure, overflow, and map travel. The existing [audio lifecycle report](../bugs/audio-system-event-subscription-lifecycle/report.md) and [screen lifecycle note](../knowledge/screen-lifecycle.md) describe missing cleanup. Current source stores and unsubscribes both audio callbacks in the system lifecycle, stops music on removal, and removes screen-owned systems in reverse order. This is a source discrepancy, not runtime validation or grounds by itself to close issue #8.

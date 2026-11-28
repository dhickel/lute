## Scope
Review PR #51 at `bfdfb3f` for definition-scoped and bulk Java authoring of `infight_chance`. Compare options without changing code or the PR. Static inspection only.

## Findings
- `ActorsData.withInfightChance(String, int)` matches the JSON/spawn-key catalog and rejects unknown IDs, but currently has only a test caller. It copies the catalog once per call, reconstructs the entire enemy record in the catalog, and requires rebuilding `GameData` to install the result before runtime. Looping it for a bulk change repeatedly copies the catalog.
- String keys are already the authored identity of enemy definitions. A Java enum would couple the data catalog to Java; a wrapper alone would not guarantee the ID exists. Exact overrides still need an identity; bulk calls do not.
- `EntityFactory` copies the victim definition's chance into `ActorAi` at spawn; `AwarenessSystem` uses that value for retaliation. The demo branch passes `!hammerDemo` separately, leaving authored values unchanged.

## Risk Assessment
A generic mapper exposed at startup could permit unrelated enemy edits and would need clear validation and ownership. A numeric runtime override would discard the per-enemy contract; live setters would introduce unclear effects on existing actors. A bulk default must not turn a required authored field into a fallback.

## Recommendations
Keep per-enemy JSON and the separate demo opt-out. If both Java use cases are required, offer a narrow immutable startup API: `GameData.withAllInfightChances(int)` and `GameData.withEnemyInfightChance(String, int)`. Copy the catalog once per operation and put the record-copy operation on `Enemy`. Use the transformed `GameData` before spawning. Keep required 0–100 validation; no global stored percentage and no new typed ID. If there is no actual bulk caller, avoid expanding the API or adding a startup hook yet.

## Follow-ups
If approved, verify that the original catalog stays unchanged, a bulk operation visits every enemy once, a subsequent named override changes only one definition, and the demo still disables retaliation even with an authored 100. No tests run for this review.

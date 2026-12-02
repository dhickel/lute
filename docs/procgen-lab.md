# Procgen lab

Run the provisioning command from the repository root. It requires Python 3, Pillow, and locally licensed source packs matching `procgen/authoring/imports.json`, including the specified license and PNG files and their SHA-256 hashes. The default pack root is `~/Assets/tilesets`:

```sh
python3 -B util/procgen/provision.py
```

If the packs are elsewhere, use `python3 -B util/procgen/provision.py --packs /path/to/tilesets`. The pack root must not overlap `procgen/authoring` or `raw_assets`. Provisioning validates the inputs, creates editor images under `procgen/authoring/.art/`, and prints the path to the provisioned `catalog.json` under `raw_assets/tilesets/lute-procgen/<revision>/`. Keep the licensed packs and generated art local.

## Source palette library

The full-source library is separate from the curated playable catalog. Build local Tiled boards from the licensed packs with:

```sh
python3 -B util/procgen/library.py
python3 -B util/procgen/library.py --audit --pieces
```

Both commands accept `--packs /path/to/tilesets` (default `~/Assets/tilesets`). The first builds or reuses `procgen/authoring/.art/library-<revision>/`; open a pack's `palette.tmx` in Tiled to browse original sheets at native size and use its external TSX entries for selectable cells. The second also authenticates excluded and duplicate files, rejects missing or unclassified files, and reports catalog coverage, playable member IDs, palette-only sheets, and exclusions. `--pieces` can be used without `--audit`; both options also build the boards. A palette-only sheet is not automatically available to the generator. Keep generated boards and licensed art local.

## Launch the standalone lab

From the repository root, with Java 25 and a working desktop display/OpenGL environment, run:

```sh
./gradlew :procgen-lab:run
```

The lab reads `raw_assets` by default. Preview requires only a provisioned catalog snapshot and its local images, plus `raw_assets/data/player.json` and `raw_assets/game.settings.json` for player and scale settings. It does not require the configured project file or generated runtime assets, and it does not start the game. The lab does not fetch provisioned resources; licensed source packs are needed for provisioning, not preview. Export additionally requires the project file configured in the settings and an existing `raw_assets/maps` directory.

To choose a particular provisioned revision, use the catalog path printed by provisioning:

```sh
./gradlew :procgen-lab:run --args='--catalog raw_assets/tilesets/lute-procgen/<revision>/catalog.json'
```

You can also pass `--raw /path/to/raw_assets` inside `--args` to use another raw asset root. Without `--catalog`, the lab uses the sole installed revision, or, when several exist, the unique revision matching the current authoring JSON and TSX files. If it cannot determine one, specify the catalog explicitly; it does not pick the newest revision.

## Desktop controls

- Choose **FOREST**, **CITY**, **CAVE**, or **DUNGEON**, then select an **Art kit** for that family and edit the seed, width and height (64–512), decoration percentage, and layout percentage. The layout field is labeled clearing density, block size, openness, or room density for the selected preset. Percentages are whole numbers from 0 to 100; the seed is a signed 64-bit integer.
- **Generate** submits the draft. **Reroll + generate** replaces the draft seed with a random seed and submits it. The lab also submits the initial draft at startup.
- Draft edits do not change the displayed map until a submission succeeds. The **Displayed map** summary shows the effective settings of the current preview. Invalid drafts, generation errors, or preview errors leave the previous map displayed; check the status message. A newer submission supersedes an older pending generation.
- Drag with the left mouse button over the map to pan, and scroll over the map to zoom at the cursor. **Fit** fits the map to the viewport; **1:1** selects native zoom. **Collision** toggles the collision overlay. Scroll the control panel to reach its lower controls.
- Enter a new map name and select **Export displayed map**. Export captures the displayed map at the moment you click, not unsubmitted draft settings or a pending generation. A new preview may appear while export is running, but the pending export retains its original snapshot. Only one export can run at a time; wait for the saved path or error in the export status before starting another. Names must start with a lowercase letter and contain only lowercase letters, digits, underscores, or hyphens (at most 80 characters); reserved device names and names conflicting with existing maps or atlas pages are rejected.

The current catalog provides 19 kits: forest has `ancient-forest` (primary), `fable-landscape`, `wilderness-camp`, `alpine`, `dryland`, `snowy-lands`, `strange-land`, `grassland`, `marshland`, and `wetland`; city has `fable-village` (primary), `adobe-bazaar`, `fortress-ward`, `harbor-settlement`, `mill-hamlet`, and `timber-market`; cave has `deep-cave` (primary); dungeon has `stone-vault` (primary) and `mp-crypt`. Kit selection changes the recipe used for generation; submit it to update the displayed map.

## Diagnostics

The ordinary tests are headless and do not require a desktop display:

```sh
./gradlew :procgen-lab:test
```

The separate GL interaction test opens a real desktop window and requires a usable display, OpenGL, and locally provisioned resources:

```sh
./gradlew :procgen-lab:glTest
```

It writes local diagnostic evidence, including renderer/host information and timings, under `procgen-lab/build/phase6-evidence/`. If the window cannot start, check the display and GL driver/environment; a headless test pass does not verify the desktop renderer. If catalog selection fails, provision the inputs and resolve the installed revision as described above. The GL test uses automatic catalog selection, so ensure it can resolve a unique revision.

## Author solid object collision in Tiled

All solid placeable art across every palette, pack, style, and variant, existing and future, must use collision fitted to its visible ground contact. For round or oval footprints, including tree trunk/root bases and cave pillars, use a native Tiled circle or ellipse fitted to the base. Use rectangles for actual angular foundations, not as substitutes for round footprints. Do not use a canopy or a generic scaled sprite footprint as collision. Author shared collision on the object's canonical tileset definition rather than on a gallery placement. Leave nonblocking decor unchanged. The authored TSX includes fitted ellipses for tree and pillar bases and rectangles for angular foundations; inspect the actual art at native pixels when changing or reviewing a fixture rather than assuming its shape from the category. This rule applies across existing and future variants.

## Edit a cottage foundation in Tiled

1. Open `raw_assets/game.tiled-project` in Tiled so the game's property classes are available. Open `procgen/authoring/village-yards.tmx` in that project. The map is a gallery of placements; its tileset reference points to the external `village-yards.tsx` beside it.
2. Open the external `procgen/authoring/village-yards.tsx` in the tileset editor. Select the cottage tile, local ID 3 (`atlasKey` `village-cottage`), then open the **Tile Collision Editor**. Select and adjust its `foundation` rectangle there, rather than editing the cottage placement on the map.
3. Keep the collision as a visible, unrotated, positive-size rectangle entirely within the native cottage image. Save the external TSX. The foundation belongs to the tile definition and is shared by its placements; it is not a placement property override.
4. Run the same provisioning command again. A changed TSX produces a new content-addressed revision and prints its catalog path; the previous revision remains in `raw_assets/tilesets/lute-procgen/`. An unchanged input reuses its existing revision. Do not edit the provisioned snapshot or generated `.art` images directly.
5. Relaunch the lab with `--catalog` pointing to the newly printed catalog path. Generate the map again, then export the displayed map under a new name; export does not overwrite the earlier map.

Placement properties can override tile properties for an individual placed object in the game, but they do not edit the shared TSX collision geometry. The cottage's tile-level `reserveImage` and `spacingPx` are separate placement metadata: `reserveImage` requests reservation of the image footprint, while `spacingPx` specifies spacing in pixels. Neither is the collision rectangle. The gallery validator does not accept arbitrary placement properties, so make this shared foundation change in the TSX rather than adding overrides to the gallery.

## Exported maps

A source export named `<name>` writes `raw_assets/maps/<name>/<name>.tmx`, its manifest, and an `objects/` directory. The TMX references the shared, immutable terrain tilesets in `raw_assets/tilesets/lute-procgen/<revision>/`; keep that provisioned revision alongside the map. Used object tilesets and images are copied into the map's own `objects/` directory for packing. Export does not overwrite an existing map name.

The exported map has no player start. To add one, open the exported TMX in the `raw_assets/game.tiled-project` project in Tiled. Add an object layer named `Triggers`, then place a named, unrotated point object of class `SpawnPoint` at the desired start. Set its `spawnType` to `PLAYER` and its `facing` as desired; the project defaults are `PLAYER` and `DOWN`. Only one `PLAYER` spawn point is allowed. Save the map.

Source export leaves `assets/` unchanged. Before using the map in the game, run the runtime asset generator from the repository root:

```sh
./generate-runtime-assets.sh
```

Exporting and generating assets do not change the game's startup map.

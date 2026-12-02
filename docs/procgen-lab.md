# Procgen lab: editing a cottage foundation

Run the provisioning command from the repository root. It requires Python 3, Pillow, and locally licensed source packs matching `procgen/authoring/imports.json`, including the specified license and PNG files and their SHA-256 hashes. The default pack root is `~/Assets/tilesets`:

```sh
python3 -B util/procgen/provision.py
```

If the packs are elsewhere, use `python3 -B util/procgen/provision.py --packs /path/to/tilesets`. The pack root must not overlap `procgen/authoring` or `raw_assets`. Provisioning validates the inputs, creates editor images under `procgen/authoring/.art/`, and prints the path to the provisioned `catalog.json` under `raw_assets/tilesets/lute-procgen/<revision>/`. Keep the licensed packs and generated art local.

## Edit in Tiled

1. Open `raw_assets/game.tiled-project` in Tiled so the game's property classes are available. Open `procgen/authoring/village-yards.tmx` in that project. The map is a gallery of placements; its tileset reference points to the external `village-yards.tsx` beside it.
2. Open the external `procgen/authoring/village-yards.tsx` in the tileset editor. Select the cottage tile, local ID 3 (`atlasKey` `village-cottage`), then open the **Tile Collision Editor**. Select and adjust its `foundation` rectangle there, rather than editing the cottage placement on the map.
3. Keep the collision as a visible, unrotated, positive-size rectangle entirely within the native cottage image. Save the external TSX. The foundation belongs to the tile definition and is shared by its placements; it is not a placement property override.
4. Run the same provisioning command again. A changed TSX produces a new content-addressed revision and prints its catalog path; the previous revision remains in `raw_assets/tilesets/lute-procgen/`. An unchanged input reuses its existing revision. Do not edit the provisioned snapshot or generated `.art` images directly.

Placement properties can override tile properties for an individual placed object in the game, but they do not edit the shared TSX collision geometry. The cottage's tile-level `reserveImage` and `spacingPx` are separate placement metadata: `reserveImage` requests reservation of the image footprint, while `spacingPx` specifies spacing in pixels. Neither is the collision rectangle. The gallery validator does not accept arbitrary placement properties, so make this shared foundation change in the TSX rather than adding overrides to the gallery.

## Exported maps

A source export named `<name>` writes `raw_assets/maps/<name>/<name>.tmx`, its manifest, and an `objects/` directory. The TMX references the shared, immutable terrain tilesets in `raw_assets/tilesets/lute-procgen/<revision>/`; keep that provisioned revision alongside the map. Used object tilesets and images are copied into the map's own `objects/` directory for packing. Export does not overwrite an existing map name.

The exported map has no player start. To add one, open the exported TMX in the `raw_assets/game.tiled-project` project in Tiled. Add an object layer named `Triggers`, then place a named, unrotated point object of class `SpawnPoint` at the desired start. Set its `spawnType` to `PLAYER` and its `facing` as desired; the project defaults are `PLAYER` and `DOWN`. Only one `PLAYER` spawn point is allowed. Save the map.

Source export leaves `assets/` unchanged. Before using the map in the game, run the runtime asset generator from the repository root:

```sh
./generate-runtime-assets.sh
```

Exporting and generating assets do not change the game's startup map.

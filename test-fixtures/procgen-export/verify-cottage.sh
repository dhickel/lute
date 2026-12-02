#!/usr/bin/env bash
# Real editor, lab and game. Licensed images and all map writes stay in a fresh retained workspace.
set -euo pipefail
cd "$(dirname "$0")/../.."
repo=$(pwd -P)
parent=$(realpath -e "${PROCGEN_SCRATCH_PARENT:-$HOME}")
case "$parent/" in "$repo/"*) echo 'Choose scratch outside the checkout' >&2; exit 1;; esac
work=$(mktemp -d "$parent/lute-cottage-XXXXXXXX")
echo "Scratch (retained): $work"
raw=$work/raw_assets
manifest() { find "$@" -type f -print0 | LC_ALL=C sort -z | xargs -0 -r sha256sum; }
manifest procgen/authoring raw_assets assets > "$work/checkout.before"
trap 'manifest procgen/authoring raw_assets assets > "$work/checkout.after"; cmp "$work/checkout.before" "$work/checkout.after" || exit 1' EXIT
if [[ -n $(find raw_assets -type l -print -quit) ]]; then echo 'Symlink in raw baseline' >&2; exit 1; fi
# Start the authoring/provisioner from tracked inputs only. Copy the ignored game baseline separately,
# not an installed revision, editor session, or built game. Never provision in the real checkout.
tar --exclude='.art' --exclude='__pycache__' --exclude='*.tiled-session' -cf - \
  procgen/authoring procgen/library util/procgen assets/input.setting.json | tar -xf - -C "$work"
tar --exclude='raw_assets/tilesets/lute-procgen' --exclude='*.tiled-session' -cf - raw_assets | tar -xf - -C "$work"
project=$(python3 -c 'import json,sys; print(json.load(open(sys.argv[1]))["projectPath"])' "$raw/game.settings.json")
ext=$work/config/tiled/extensions
mkdir -p "$ext"
if command -v tiled >/dev/null; then run=(env); else
  run=(flatpak run "--filesystem=$work" --command=env org.mapeditor.Tiled)
fi
run+=("XDG_CONFIG_HOME=$work/config" "XDG_DATA_HOME=$work/data" "XDG_CACHE_HOME=$work/cache" QT_QPA_PLATFORM=offscreen)
"${run[@]}" tiled --version
provision() { python3 -B "$work/util/procgen/provision.py" "$@"; }
preview() {
  COTTAGE_CATALOG="$1" COTTAGE_NAME="$2" ./gradlew --console=plain :procgen-lab:glTest --tests '*.CottagePreviewTest'
  test -s "$work/$2/preview.xywh"
}
old=$(provision "$@"); echo "Old: $old"
preview "$old" cottage_old
protected=("$(dirname "$old")" "$raw/maps/cottage_old")
manifest "${protected[@]}" > "$work/old.before"
# A scratch-only Tiled extension operates on the actual writable editor document, not a text rewrite.
cat > "$ext/edit.js" <<'JS'
const root = FileInfo.cleanPath(tiled.extensionsPath + '/../../..');
tiled.assetOpened.connect(ts => {
    if (ts.fileName !== root + '/procgen/authoring/village-yards.tsx') return;
    const receipt = new TextFile(root + '/editor.result', TextFile.WriteOnly);
    try {
        const tile = ts.tile(3), objects = tile.objectGroup.objects;
        if (tile.property('atlasKey') !== 'village-cottage' || objects.length !== 1 || objects[0].name !== 'foundation')
            throw new Error('Expected the shared cottage foundation');
        const r = objects[0], before = [r.x, r.y, r.width, r.height];
        if (r.width <= 32) throw new Error('Foundation too narrow for this edit');
        r.width -= 32;
        if (!ts.save()) throw new Error('TSX save failed');
        receipt.writeLine('SAVED ' + before + ' -> ' + [r.x, r.y, r.width, r.height]);
    } catch (e) { receipt.writeLine(String(e)); }
    finally { receipt.commit(); }
});
JS
# Stop only our private editor after save. Keep this supervisor inside the Flatpak if using it.
"${run[@]}" sh -eu -c '
  tiled --new-instance --project "$1" "$2" & pid=$!
  trap '\''kill "$pid" 2>/dev/null || :; wait "$pid" 2>/dev/null || :'\'' EXIT
  for i in $(seq 1 150); do
    if test -f "$3"; then cat "$3"; grep -q "^SAVED " "$3"; exit; fi
    kill -0 "$pid"; sleep .1
  done
  echo "Timed out waiting for Tiled editor receipt: $3" >&2; exit 1
' sh "$raw/$project" "$work/procgen/authoring/village-yards.tsx" "$work/editor.result"
new=$(provision "$@"); echo "New: $new"; test "$old" != "$new"
preview "$new" cottage_new
for phase in old new; do
  name=cottage_$phase
  "${run[@]}" tiled --project "$raw/$project" --export-map json "$raw/maps/$name/$name.tmx" "$work/$name.json"
done
python3 - "$work" "$old" "$new" <<'PY'
import json, sys, xml.etree.ElementTree as ET
from pathlib import Path
work, old, new = map(Path, sys.argv[1:])
def check(phase, catalog):
    name = 'cottage_' + phase
    refs = json.loads((work / (name + '.json')).read_bytes())['tilesets']
    terrain = catalog.parent / 'village-lanes.tsx'
    objects = work / 'raw_assets/maps' / name / 'objects/village-yards.tsx'
    resolved = {(work / ref['source']).resolve(strict=True) for ref in refs}
    assert terrain in resolved and objects in resolved
    assert all(path.parent in (catalog.parent, objects.parent) for path in resolved)
    tile = ET.parse(objects).find("tile[@id='3']")
    rect = tile.find("objectgroup/object[@name='foundation']")
    local = tuple(float(rect.get(k)) for k in ('x','y','width','height'))
    anchors = set()
    for line in (work / name / 'preview.xywh').read_text().splitlines():
        ax, bottom, x, y, w, h = map(int, line.split())
        assert (x-ax, y-bottom+int(tile.find('image').get('height')), w, h) == local, (phase, line, local)
        assert (ax, bottom) not in anchors
        anchors.add((ax, bottom))
    assert len(anchors) >= 2
    return local, anchors
before, a = check('old', old)
after, b = check('new', new)
x,y,w,h = before
assert a == b and after == (x,y,w-32,h), (a,b,before,after)
print(f'{len(a)} repeated anchors, GL pixels and Tiled export agree: {before} -> {after}')
PY
./gradlew --console=plain :util:generateRuntimeAssets "--args=\"$raw\" \"$work/assets\""
for phase in old new; do
  catalog=${!phase}; revision=$(basename "$(dirname "$catalog")")
  ./gradlew --console=plain :lwjgl3:procgenRuntimeTest "-PprocgenScratch=$work" "-PprocgenRevision=$revision" "-PprocgenCityName=cottage_$phase" | tee "$work/runtime-$phase.log"
done
manifest "${protected[@]}" > "$work/old.after"
cmp "$work/old.before" "$work/old.after"
echo 'Old revision and source export are byte-identical.'

#!/usr/bin/env bash
# Explicit provisioned test. All map writes, editor projections, packed assets and preferences stay in scratch.
set -euo pipefail
cd "$(dirname "$0")/../.."
repo=$(pwd -P)
parent=$(realpath -e "${PROCGEN_SCRATCH_PARENT:-$HOME}")
case "$parent/" in "$repo/"*) echo 'Choose scratch outside the checkout' >&2; exit 1;; esac
work=$(mktemp -d "$parent/lute-export-XXXXXXXX")
echo "Scratch (retained): $work"
df -h "$work"
if [[ -n $(find raw_assets -type l -print -quit) ]]; then echo 'Symlink in raw baseline' >&2; exit 1; fi
# Never inherit a provisioned revision (or a Tiled editor session) from the checkout.
tar --exclude='raw_assets/tilesets/lute-procgen' --exclude='*.tiled-session' -cf - raw_assets | tar -xf - -C "$work"
mkdir "$work/assets"
cp assets/input.setting.json "$work/assets/"
args=("-PprocgenScratch=$work" --console=plain)
if [[ $# == 1 && $1 == --synthetic-shapes ]]; then
  # Same exporter, packer and runtime, independent of geometry selected by the licensed samples.
  revision=$(python3 -B test-fixtures/procgen-export/synthetic-shapes.py "$work")
  args+=(-PprocgenShapeProof)
  licensed=false
else
  [[ ${1:-} != --licensed ]] || shift
  licensed=true
  # Provision the playable imports only. The optional editor library imports additional vendor sheets.
  tar --exclude='.art' --exclude='__pycache__' --exclude='*.tiled-session' -cf - \
    procgen/authoring util/procgen | tar -xf - -C "$work"
  catalog=$(python3 -B "$work/util/procgen/provision.py" "$@")
  revision=$(basename "$(dirname "$catalog")")
fi
echo "Provisioned revision: $revision (licensed=$licensed)"
args+=("-PprocgenRevision=$revision")
./gradlew :lwjgl3:procgenExportSamples "${args[@]}"
if command -v tiled >/dev/null && command -v tmxrasterizer >/dev/null; then
  run=(env)
else
  run=(flatpak run "--filesystem=$work" --command=env org.mapeditor.Tiled)
fi
run+=("XDG_CONFIG_HOME=$work/config" "XDG_DATA_HOME=$work/data" "XDG_CACHE_HOME=$work/cache" QT_QPA_PLATFORM=offscreen)
tiled=("${run[@]}" tiled); raster=("${run[@]}" tmxrasterizer)
"${tiled[@]}" --version
raw="$work/raw_assets"
project=$(python3 -c 'import json, sys; print(json.load(open(sys.argv[1]))["projectPath"])' "$raw/game.settings.json")
for file in "$raw"/maps/lab_check_*/*.tmx; do
  name=$(basename "$file" .tmx)
  "${tiled[@]}" --project "$raw/$project" --export-map json "$file" "$work/$name.json"
  "${raster[@]}" --no-smoothing --size 512 "$file" "$work/$name.png"
  test -s "$work/$name.png"
  if $licensed; then
    "${tiled[@]}" --project "$raw/$project" --embed-tilesets --export-map json "$file" "$work/$name.embedded.json"
    python3 -B test-fixtures/procgen-export/tiled-contacts.py "$file" "$work/$name.embedded.json" "$(dirname "$catalog")"
  fi
  python3 - "$work/$name.json" "$file" <<'PY'
import json, sys
from pathlib import Path
import xml.etree.ElementTree as ET
opened, source = map(Path, sys.argv[1:])
loaded = json.loads(opened.read_bytes())
tmx = ET.parse(source).getroot()
assert loaded['orientation'] == 'orthogonal' and not loaded['infinite']
assert (loaded['width'], loaded['height']) == tuple(int(tmx.get(k)) for k in ('width', 'height'))
assert [(opened.parent / s['source']).resolve(strict=True) for s in loaded['tilesets']] == [
    (source.parent / s.get('source')).resolve(strict=True) for s in tmx.findall('tileset')]
PY
done
./gradlew :util:generateRuntimeAssets --console=plain "--args=\"$raw\" \"$work/assets\""
./gradlew :lwjgl3:procgenRuntimeTest "${args[@]}"

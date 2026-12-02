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
catalog=$(python3 -B util/procgen/provision.py "$@")
revision=$(basename "$(dirname "$catalog")")
if [[ -n $(find raw_assets -type l -print -quit) ]]; then echo 'Symlink in raw baseline' >&2; exit 1; fi
cp -R raw_assets "$work/raw_assets"
mkdir "$work/assets"
cp assets/input.setting.json "$work/assets/"
args=("-PprocgenScratch=$work" "-PprocgenRevision=$revision" --console=plain)
./gradlew :lwjgl3:procgenExportSamples "${args[@]}"
if command -v tiled >/dev/null && command -v tmxrasterizer >/dev/null; then
  tiled=(tiled); raster=(tmxrasterizer)
else
  tiled=(flatpak run "--filesystem=$work" org.mapeditor.Tiled)
  raster=(flatpak run "--filesystem=$work" --command=tmxrasterizer org.mapeditor.Tiled)
fi
"${tiled[@]}" --version
raw="$work/raw_assets"
project=$(python3 -c 'import json, sys; print(json.load(open(sys.argv[1]))["projectPath"])' "$raw/game.settings.json")
for preset in forest city cave dungeon; do
  name=lab_check_$preset
  file="$raw/maps/$name/$name.tmx"
  "${tiled[@]}" --project "$raw/$project" --export-map json "$file" "$work/$name.json"
  "${raster[@]}" --no-smoothing --size 512 "$file" "$work/$name.png"
  test -s "$work/$name.png"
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

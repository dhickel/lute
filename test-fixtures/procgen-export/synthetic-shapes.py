"""Build the synthetic revision for verify.sh --synthetic-shapes, without touching authoring."""
import hashlib
import json
from pathlib import Path
import shutil
import sys
import xml.etree.ElementTree as ET

repo = Path(__file__).resolve().parents[2]
work = Path(sys.argv[1]).resolve(strict=True)
if work.is_relative_to(repo):
    sys.exit('Use verify.sh with a scratch workspace outside the checkout')
raw = work / 'raw_assets'
draft = work / 'shape-inputs'
shutil.copytree(repo / 'core/src/test/resources/procgen/inputs', draft)


def ellipses(tsx, tile_id, bounds, contact=None):
    path = draft / tsx
    doc = ET.parse(path)
    tile = doc.find(f"tile[@id='{tile_id}']")
    group = tile.find('objectgroup')
    group.clear()
    for i, (x, y, w, h) in enumerate(bounds, 1):
        obj = ET.SubElement(group, 'object', id=str(i), x=str(x), y=str(y), width=str(w), height=str(h))
        if contact is not None:
            obj.set('type', contact)
        ET.SubElement(obj, 'ellipse')
    doc.write(path)


# Objects load at native size; terrain loads at 0.5x horizontally and 1x vertically.
# Neither a stretched source circle nor an oval scaled to a square can use a Box2D CircleShape.
# City buildings retain their synthetic angular foundations.
ellipses('things.tsx', 3, [(3.5, 5.25, 4, 4), (2.5, 10, 7, 3)], contact='pillar')
ellipses('stone.tsx', 0, [(1.25, 2.5, 6, 6), (4.5, 7.5, 8, 4)])
settings = raw / 'game.settings.json'
conf = json.loads(settings.read_bytes())
conf['physicScaling'] = {'x': 0.5, 'y': 1}
settings.write_text(json.dumps(conf))

receipt = {p.relative_to(draft).as_posix(): hashlib.sha256(p.read_bytes()).hexdigest()
           for p in draft.rglob('*') if p.is_file()}
inventory = json.dumps(receipt, sort_keys=True).encode()
(draft / 'inventory.json').write_bytes(inventory)
revision = hashlib.sha256(inventory).hexdigest()
target = raw / 'tilesets/lute-procgen' / revision
target.parent.mkdir(parents=True, exist_ok=True)
draft.rename(target)
print(revision)

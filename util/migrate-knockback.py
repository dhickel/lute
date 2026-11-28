"""One-time migration: python3 util/migrate-knockback.py, then ./generate-runtime-assets.sh."""
import json
from pathlib import Path

catalog = Path(__file__).resolve().parents[1] / 'raw_assets/data/weapons.json'
data = json.loads(catalog.read_text())
melee = {
    'basic_hammer': ((103, 'OUTWARD'), (384, 'OUTWARD')),
    'black_hammer': ((103, 'OUTWARD'), (384, 'OUTWARD')),
    'basic_axe': ((60, 'ASIDE'), (270, 'OUTWARD')),
    'black_axe': ((60, 'ASIDE'), (270, 'OUTWARD')),
    'basic_longsword': ((222, 'OUTWARD'), (0, 'OUTWARD')),
    'advanced_longsword': ((222, 'OUTWARD'), (0, 'OUTWARD')),
}
changed = False
for weapon_id, weapon in data['weapons'].items():
    for index, slot in enumerate(('primary', 'secondary')):
        attack = weapon['attack_stats'][slot]
        if 'knockback' in attack['stats']:
            continue  # Keep subsequent local tuning.
        speed, direction = (0, 'OUTWARD')
        if weapon_id in melee:
            speed, direction = melee[weapon_id][index]
        elif attack['animation']['anim_key'] == 'shot':
            speed, direction = (252, 'FORWARD')
        attack['stats']['knockback'] = {'speed_px_s': speed, 'direction': direction}
        changed = True
if changed:
    catalog.write_text(json.dumps(data, indent=2, ensure_ascii=False) + '\n')

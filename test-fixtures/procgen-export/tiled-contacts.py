"""Check an actual Tiled --embed-tilesets JSON export against the provisioned TSX, not a fixture mirror."""
from collections import Counter
import json
from pathlib import Path
import sys
import xml.etree.ElementTree as ET


def check(tmx, opened, revision):
    source = ET.parse(tmx)
    loaded = json.loads(opened.read_bytes())
    # Tiled can compact firstgid when the source exporter prunes a sparse collection.
    # Compare qualified (tileset, local ID), not global IDs across the two documents.
    gids, reopened = {}, {}
    for ref, tileset in zip(source.findall('tileset'), loaded['tilesets'], strict=True):
        name = Path(ref.get('source')).stem
        assert tileset['name'] == name
        if 'image' in tileset:  # whole-sheet grid rather than placeable objects
            continue
        originals = {int(t.get('id')): t for t in ET.parse(revision / (name + '.tsx')).findall('tile')}
        for tile in tileset['tiles']:
            local = tile['id']
            canonical = originals[local]
            expected = canonical.findall('objectgroup/object')
            actual = tile.get('objectgroup', {}).get('objects', [])
            key = (name, local)
            gids[int(ref.get('firstgid')) + local] = key
            reopened[tileset['firstgid'] + local] = key, actual
            kind = canonical.find("properties/property[@name='footprintKind']")
            props = {p['name']: p['value'] for p in tile.get('properties', [])}
            assert props.get('footprintKind') == (kind.get('value') if kind is not None else None), key
            for src, obj in zip(expected, actual, strict=True):
                assert (obj['type'], obj.get('ellipse', False)) == (src.get('type'), src.find('ellipse') is not None), key
                assert obj['rotation'] == 0 and obj['visible'], key
                assert all(float(src.get(k)) == obj[k] for k in ('id', 'x', 'y', 'width', 'height')), key
    placements = source.findall("objectgroup[@name='Objects']/object")
    objects = next(l['objects'] for l in loaded['layers'] if l['name'] == 'Objects')
    contacts = Counter()
    compounds = 0
    for src, obj in zip(placements, objects, strict=True):
        key, fixtures = reopened[obj['gid']]
        assert key == gids[int(src.get('gid'))] and fixtures, (tmx, key)
        assert all(float(src.get(k)) == obj[k] for k in ('id', 'x', 'y', 'width', 'height')), (tmx, key)
        assert obj['rotation'] == 0 and obj['visible'], (tmx, key)
        compounds += len(fixtures) > 1
        contacts.update(f['type'] for f in fixtures)
    print(f'Tiled {tmx.stem}: {len(objects)} placements / {compounds} compound; contacts {dict(sorted(contacts.items()))}')


if __name__ == '__main__':
    check(*map(Path, sys.argv[1:]))

"""Build local, full-source Tiled palettes, separately from the curated playable catalog."""
import argparse
import io
from pathlib import Path
import re
import tempfile
import xml.etree.ElementTree as ET

from PIL import Image

from provision import (REPO, authenticated, file_bytes, publish, read_json, relative_path,
                       require, reusable, safe_path, sha, stage)


def xml(element):
    ET.indent(element)
    return ET.tostring(element, encoding='utf-8', xml_declaration=True)


def audit(packs, registry):
    # Excluded assets aren't prerequisites of generation. Audit mode also checks their identities
    # and calls out additions; never automatically promote a new file to licensed input.
    expected = set()
    for pack, record in registry.items():
        for name, entry in record['sheets'].items():
            expected.add(pack + '/' + name)
            authenticated(packs / pack, name, entry[0])
        for reason, excluded in record['excluded'].items():
            for name, digest in excluded.items():
                expected.add(pack + '/' + name)
                # Some original help PSDs start with '!'; these are inventory only, not import paths.
                require(sha(file_bytes(packs / relative_path(pack) / relative_path(name))) == digest,
                        f'{pack}/{name}: changed {reason} input')
        print(f'{pack}: {len(record["sheets"])} source palettes; ' + ', '.join(
            f'{len(paths)} {reason}' for reason, paths in record['excluded'].items()))
    actual = {f.relative_to(packs).as_posix() for f in packs.rglob('*') if f.is_file()
              and not f.relative_to(packs).parts[0].startswith('.')}
    require(actual == expected, f'unclassified: {sorted(actual - expected)}; missing: {sorted(expected - actual)}')


def coverage(workspace, pieces):
    """Join the source ledger to *used* catalog members (not every square of a terrain sheet)."""
    author = workspace / 'procgen/authoring'
    catalog = read_json(file_bytes(author / 'catalog.json'))
    imports = read_json(file_bytes(author / 'imports.json'))['packs']
    manifest = read_json(file_bytes(workspace / 'procgen/library/sources.json'))
    by_image = {}
    for name, spec in catalog['sets'].items():
        root = ET.parse(author / (name + '.tsx')).getroot()
        for member, tile in spec['members'].items():
            image = (root.find('image') if spec['kind'] == 'terrain' else
                     root.find(f"tile[@id='{tile['localId']}']/image"))
            key = Path(image.get('source')).stem
            by_image.setdefault(key, []).append(f"{name}:{member}#{tile['localId']} ({tile.get('use', tile['role'])})")
    for pack, entry in manifest['packs'].items():
        source = imports.get(pack, {})
        active = source.get('sheets', {})
        assemblies = source.get('assemblies', {})
        direct = [k for sheet in active.values() for k in sheet['cropsXYWH']]
        keys = direct + list(assemblies)
        print(f'{pack}: {len(active)}/{len(entry["sheets"])} sheets in generator; '
              f'{sum(len(by_image[k]) for k in keys)} playable members ({len(assemblies)} assembled)')
        for sheet in sorted(entry['sheets']):
            if sheet not in active:
                print('  palette only:', sheet)
            elif pieces:
                used = list(active[sheet]['cropsXYWH']) + [k for k, a in assemblies.items()
                                                          if any(layer['sheet'] == sheet for layer in a['layers'])]
                print(' ', sheet, '->', ', '.join(m for k in used for m in by_image[k]))
        if pieces:
            for why, paths in entry['excluded'].items():
                print(' ', why + ':', ', '.join(paths))
    for alias, source in manifest['identicalSheets'].items():
        print('  identical bytes:', alias, '=', source)


def build(workspace, packs, check_all=False):
    manifest = file_bytes(workspace / 'procgen/library/sources.json')
    registry = read_json(manifest)['packs']
    packs = safe_path(packs.expanduser().absolute()).resolve(strict=True)
    parent = safe_path(workspace / 'procgen/authoring/.art')
    require(not (packs.is_relative_to(parent) or parent.is_relative_to(packs)), 'library overlaps pack root')
    if check_all:
        audit(packs, registry)
    files = {}
    for pack, rec in registry.items():
        if not rec['sheets']:
            continue
        root = packs / relative_path(pack)
        label = re.sub(r'[^a-z0-9]+', '-', pack.lower()).strip('-')
        files[label + '/license.txt'] = authenticated(root, *rec['license'])
        board = ET.Element('map', orientation='orthogonal', renderorder='right-down', tilewidth='32', tileheight='32', infinite='0')
        first, x, y, shelf, max_w = 1, 0, 0, 0, 0
        layers = []
        for i, (name, (digest, tw, th)) in enumerate(rec['sheets'].items(), 1):
            png = authenticated(root, name, digest)
            with Image.open(io.BytesIO(png), formats=['PNG']) as sheet:
                w, h = sheet.size
                require(0 < tw <= w and 0 < th <= h and w % tw == 0, f'{name}: invalid native grid {tw}x{th}')
                if h % th:
                    tail = sheet.crop((0, h - h % th, w, h)).convert('RGBA')
                    require(tail.getchannel('A').getbbox() is None, f'{name}: artwork below last native frame')
            stem = re.sub(r'[^a-z0-9]+', '-', Path(name).stem.lower()).strip('-')
            tsx = f'{i:02d}-{stem}.tsx'
            image = f'../sheets/{digest}.png'
            files[f'sheets/{digest}.png'] = png
            count = w // tw * (h // th)
            tiles = ET.Element('tileset', name=name[:-4], tilewidth=str(tw), tileheight=str(th),
                               columns=str(w // tw), tilecount=str(count))
            ET.SubElement(tiles, 'image', source=image, width=str(w), height=str(h))
            files[f'{label}/{tsx}'] = xml(tiles)
            ET.SubElement(board, 'tileset', firstgid=str(first), source=tsx)
            first += count
            if x and x + w > 4096:
                x, y, shelf = 0, y + shelf + 64, 0
            # The board displays original sheets at native size. The associated external TSX
            # (not the image layer) supplies the selectable cells/frames to the tile brush.
            layer = ET.Element('imagelayer', id=str(i), name=name, offsetx=str(x), offsety=str(y))
            ET.SubElement(layer, 'image', source=image, width=str(w), height=str(h))
            layers.append(layer)
            max_w = max(max_w, x + w)
            x += w + 64
            shelf = max(shelf, h)
        board.extend(layers)
        board.set('width', str((max_w + 31) // 32))
        board.set('height', str((y + shelf + 31) // 32))
        files[f'{label}/palette.tmx'] = xml(board)
    destination = parent / ('library-' + sha(manifest)[:16])
    if not reusable(destination, files):
        parent.mkdir(parents=True, exist_ok=True)
        with tempfile.TemporaryDirectory(dir=parent, prefix='.stage-') as temp:
            scratch = Path(temp) / 'boards'
            stage(scratch, files)
            publish(scratch, destination, files)
    return destination


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--packs', type=Path, default=Path.home() / 'Assets/tilesets')
    parser.add_argument('--audit', action='store_true', help='also verify every excluded/duplicate file and report unclassified files')
    parser.add_argument('--pieces', action='store_true', help='list exact playable IDs, passive sheets, and exclusions per pack')
    args = parser.parse_args()
    print(build(REPO, args.packs, args.audit))
    if args.audit or args.pieces:
        coverage(REPO, args.pieces)

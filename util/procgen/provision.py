#!/usr/bin/env python3
import argparse
import hashlib
import io
import json
from pathlib import Path
import re
import tempfile

from PIL import Image

from catalog import context, fields, integer, mapping, read_json, require, slug, validate_catalog
from tiled import gallery, tileset


REPO = Path(__file__).resolve().parents[2]


def safe_path(path):
    require(not any(part.is_symlink() for part in (path, *path.parents)), f'symlink not allowed: {path}')
    return path


def relative_path(value):
    require(isinstance(value, str) and all(re.fullmatch(r'[\w !()-][\w (),.!-]*', p) and p == p.strip()
            for p in value.split('/')), f'unsafe pack path {value!r}')
    return value


def file_bytes(path):
    require(safe_path(path).is_file(), f'missing regular file: {path}')
    return path.read_bytes()


def sha(data):
    return hashlib.sha256(data).hexdigest()


def authenticated(root, name, digest):
    path = root / relative_path(name)
    data = file_bytes(path)
    actual = sha(data)
    require(actual == digest, f'{path}: SHA-256 mismatch (expected {digest}, got {actual})')
    return data


def int_list(value, length, low):
    require(isinstance(value, list) and len(value) == length, f'expected {length} integers')
    return [integer(v, low) for v in value]


def import_images(recipe, packs):
    fields(recipe, 'schema artEdition packs')
    version = integer(recipe['schema'], 1, 2)
    prefix = f'.art/{slug(recipe["artEdition"])}/'
    images = {}
    for pack, source in mapping(recipe['packs'], 'packs'):
        with context(pack):
            require('/' not in relative_path(pack), 'expected a single versioned pack directory')
            fields(source, 'license licenseSha256 sheets' + (' assemblies' if version == 2 else ''))
            sheets = {}
            require(authenticated(packs / pack, source['license'], source['licenseSha256']).strip(), 'empty license')
            for name, spec in mapping(source['sheets'], 'sheets'):
                with context(name):
                    fields(spec, 'sha256 size cropsXYWH')
                    data = authenticated(packs / pack, name, spec['sha256'])
                    with Image.open(io.BytesIO(data), formats=['PNG']) as sheet:
                        require(list(sheet.size) == int_list(spec['size'], 2, 1), f'unexpected PNG dimensions {sheet.size}')
                        if version == 2:
                            sheets[name] = sheet.convert('RGBA')
                        crops = spec['cropsXYWH']
                        require(isinstance(crops, dict), 'expected cropsXYWH object')
                        for key, rect in crops.items():
                            with context(key):
                                path = prefix + slug(key) + '.png'
                                require(path not in images, 'duplicate crop key')
                                x, y, w, h = int_list(rect, 4, 0)
                                require(0 < w <= sheet.width - x and 0 < h <= sheet.height - y, 'invalid native crop')
                                crop = sheet.crop((x, y, x+w, y+h)).convert('RGBA')
                                require(crop.getchannel('A').getbbox(), 'blank crop')
                                images[path] = crop
            if version == 2:
                assemblies = source['assemblies']
                require(isinstance(assemblies, dict), 'expected assemblies object')
                used = {name for name, spec in source['sheets'].items() if spec['cropsXYWH']}
                for key, piece in assemblies.items():
                    with context(slug(key)):
                        fields(piece, 'size layers')
                        w, h = int_list(piece['size'], 2, 1)
                        require(w <= 2048 and h <= 2048, 'assembly exceeds native pack page')
                        path = prefix + key + '.png'
                        require(path not in images, 'duplicate piece key')
                        require(isinstance(piece['layers'], list) and piece['layers'], 'empty assembly')
                        result = Image.new('RGBA', (w, h))
                        for layer in piece['layers']:
                            fields(layer, 'sheet rect at')
                            name = layer['sheet']
                            require(name in sheets, f'unknown assembly sheet {name}')
                            used.add(name)
                            sheet = sheets[name]
                            x, y, sw, sh = int_list(layer['rect'], 4, 0)
                            dx, dy = int_list(layer['at'], 2, 0)
                            require(0 < sw <= min(w - dx, sheet.width - x) and
                                    0 < sh <= min(h - dy, sheet.height - y), 'assembly layer outside native bounds')
                            result.alpha_composite(sheet.crop((x, y, x + sw, y + sh)), (dx, dy))
                        require(result.getchannel('A').getbbox(), 'blank assembly')
                        images[path] = result
                require(used == sheets.keys(), 'unreferenced assembly sheet')
    return images


def validate_sources(author, packs):
    files = {}

    def load(name):
        files[name] = file_bytes(author / name)
        return files[name]

    with context('imports.json'):
        imports = read_json(load('imports.json'))
        images = import_images(imports, packs)
    with context('catalog.json'):
        catalog = read_json(load('catalog.json'))
        validate_catalog(catalog)
    sets = catalog['sets']
    for suffix in ('.tsx', '.tmx'):
        require({p.stem for p in author.glob('*' + suffix)} == sets.keys(), f'{author}: stale or missing {suffix} set file')
    used = set()
    for name, spec in sets.items():
        with context(name + '.tsx'):
            members = tileset(load(name + '.tsx'), name, spec, catalog['cellSize'], images, used)
        with context(name + '.tmx'):
            gallery(file_bytes(author / (name + '.tmx')), name, members, catalog['cellSize'])
    require(used == images.keys(), f'unreferenced import crops: {sorted(images.keys() - used)}')
    art = {}
    for path, image in images.items():
        buffer = io.BytesIO()
        image.save(buffer, format='PNG')
        files[path] = art[Path(path).name] = buffer.getvalue()
    return files, imports['artEdition'], art


def inventory(files):
    return {name: sha(data) for name, data in files.items()}


def reusable(directory, files):
    if not safe_path(directory).exists():
        return False
    require(directory.is_dir(), f'occupied output: {directory}')
    expected_dirs = {p.as_posix() for key in files for p in Path(key).parents}
    found = set()
    for path in directory.rglob('*'):
        key = path.relative_to(directory).as_posix()
        safe_path(path)
        if path.is_dir() and key in expected_dirs:
            continue
        require(key in files and file_bytes(path) == files[key], f'occupied or modified output: {path}')
        found.add(key)
    require(found == files.keys(), f'occupied or incomplete output directory: {directory}')
    return True


def stage(directory, files):
    directory.mkdir()
    for name, data in files.items():
        path = directory / name
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(data)


def publish(temp, destination, files):
    if reusable(destination, files):
        return
    try:
        temp.rename(destination)
    except OSError:
        # A simultaneous import may already have installed the same complete revision.
        if not reusable(destination, files):
            raise


def provision(workspace, pack_root):
    author = safe_path(workspace / 'procgen/authoring')
    raw = safe_path(workspace / 'raw_assets/tilesets/lute-procgen')
    packs = safe_path(pack_root.expanduser().absolute()).resolve(strict=True)
    require(packs.is_dir() and all(not (p.is_relative_to(packs) or packs.is_relative_to(p))
            for p in (author.resolve(), (workspace / 'raw_assets').resolve())), 'pack root overlaps authoring or raw assets')
    files, edition, art = validate_sources(author, packs)
    receipt = (json.dumps(inventory(files), sort_keys=True, separators=(',', ':')) + '\n').encode()
    files['inventory.json'] = receipt
    target = raw / sha(receipt)
    editor = author / '.art' / edition
    # Preflight both destinations before making any new dependency visible. The raw
    # snapshot is renamed last; scratch directories never have revision names.
    have_art = reusable(editor, art)
    have_raw = reusable(target, files)
    if not (have_art and have_raw):
        raw.mkdir(parents=True, exist_ok=True)
        editor.parent.mkdir(exist_ok=True)
        with tempfile.TemporaryDirectory(prefix='.stage-', dir=raw) as raw_stage, \
             tempfile.TemporaryDirectory(prefix='.stage-', dir=editor.parent) as art_stage:
            raw_stage, art_stage = Path(raw_stage) / 'snapshot', Path(art_stage) / 'images'
            if not have_raw:
                stage(raw_stage, files)
            if not have_art:
                stage(art_stage, art)
                publish(art_stage, editor, art)
            if not have_raw:
                publish(raw_stage, target, files)
    return target


def main():
    parser = argparse.ArgumentParser(description='Provision immutable procgen inputs and editor art from licensed packs.')
    parser.add_argument('--packs', type=Path, default=Path.home() / 'Assets/tilesets')
    args = parser.parse_args()
    try:
        library = REPO / 'procgen/library/sources.json'
        if library.exists():
            from library import build
            build(REPO, args.packs)
        print(provision(REPO, args.packs) / 'catalog.json')
    except (ValueError, OSError, Image.DecompressionBombError) as error:
        parser.exit(1, f'provision: {error}\n')


if __name__ == '__main__':
    main()

#!/usr/bin/env python3
"""Run from any directory. All art, both Tiled projections and the packer's transaction stay in fresh scratch."""
import argparse
import hashlib
import json
from pathlib import Path
import shutil
import subprocess
import tempfile
import xml.etree.ElementTree as ET

from PIL import Image

HERE = Path(__file__).resolve().parent
REPO = HERE.parents[1]
NAME = 'procgen_spike'
VERSION = 'procgen-spike-v1'


def checked_input(root, relative, digest):
    path = (root / relative).resolve(strict=True)
    if not path.is_relative_to(root) or hashlib.sha256(path.read_bytes()).hexdigest() != digest:
        raise ValueError(f'{relative}: expected licensed input under {root} with SHA-256 {digest}')
    return path


def preview_inputs(packs, preview):
    recipe = json.loads((HERE / 'provenance.json').read_text())
    for path, digest in recipe['licenses'].items():
        checked_input(packs, path, digest)
    for spec in recipe['images']:
        source = checked_input(packs, spec['source'], spec['sha256'])
        with Image.open(source) as sheet:
            if list(sheet.size) != spec['size']:
                raise ValueError(f'{source}: expected {spec["size"]}, got {sheet.size}')
            for key, (x, y, w, h) in spec['cropsXYWH'].items():
                if not (0 <= x < x+w <= sheet.width and 0 <= y < y+h <= sheet.height):
                    raise ValueError(f'{source}: invalid crop for {key}')
                with (preview / f'{key}.png').open('xb') as out:
                    sheet.crop((x, y, x+w, y+h)).convert('RGBA').save(out, format='PNG')
    for file in ('preview.tmx', 'grass.tsx', 'path.tsx', 'props.tsx'):
        shutil.copyfile(HERE / file, preview / file)


def tiled_tools(work):
    if shutil.which('tiled') and shutil.which('tmxrasterizer'):
        return ['tiled'], ['tmxrasterizer']
    if shutil.which('flatpak') and subprocess.run(['flatpak', 'info', 'org.mapeditor.Tiled'],
                                                  stdout=subprocess.DEVNULL).returncode == 0:
        run = ['flatpak', 'run', f'--filesystem={work}']
        return run + ['org.mapeditor.Tiled'], run + ['--command=tmxrasterizer', 'org.mapeditor.Tiled']
    raise RuntimeError('Install Tiled with tmxrasterizer or the org.mapeditor.Tiled Flatpak')


def local_file(element, suffix):
    # The spike only supports flat fixture-local dependencies. Never copy through an authored path.
    name = element.attrib['source']
    if Path(name).name != name or '\\' in name or Path(name).suffix != suffix:
        raise ValueError(f'Expected a local {suffix} filename, got {name!r}')
    return name


def export_raw(preview, raw):
    # Rewrite only the dependency references. In particular there is no second placement or shape list.
    target = raw / 'maps' / NAME
    shared = raw / 'tilesets' / VERSION
    if target.exists() or shared.exists():
        raise FileExistsError(f'Occupied scratch projection: {target} or {shared}')
    shared.mkdir()
    stage = raw.parent / 'map-stage'
    stage.mkdir()
    objects = stage / 'objects'
    objects.mkdir()
    scene = ET.parse(preview / 'preview.tmx')
    used = {int(s) for layer in scene.findall('layer/data') for s in layer.text.split(',')}
    used.update(int(obj.attrib['gid']) for obj in scene.findall('objectgroup/object'))
    for ref in scene.findall('tileset'):
        name = local_file(ref, '.tsx')
        definition = ET.parse(preview / name)
        sheet = definition.find('image')
        if sheet is not None:
            for file in (name, local_file(sheet, '.png')):
                shutil.copyfile(preview / file, shared / file)
            ref.set('source', f'../../tilesets/{VERSION}/{name}')
        else:
            first = int(ref.attrib['firstgid'])
            for tile in definition.findall('tile'):
                if first + int(tile.attrib['id']) not in used:
                    definition.getroot().remove(tile)
                    continue
                image = local_file(tile.find('image'), '.png')
                shutil.copyfile(preview / image, objects / image)
            definition.getroot().set('tilecount', str(len(definition.findall('tile'))))
            definition.write(objects / name, encoding='utf-8', xml_declaration=True)
            ref.set('source', f'objects/{name}')
    (objects / 'pack.json').write_text(json.dumps(dict(combineSubdirectories=True, rotation=False,
                                                       stripWhitespaceX=False, stripWhitespaceY=False)))
    scene.write(stage / f'{NAME}.tmx', encoding='utf-8', xml_declaration=True)
    (stage / f'{NAME}.manifest.json').write_text(json.dumps(dict(map_asset=f'{NAME}/{NAME}.tmx',
        atlas_asset=f'{NAME}.atlas', start_music='', music_assets={}, sound_assets={})))
    stage.rename(target)
    return target / f'{NAME}.tmx'


def check_tiled(tiled, raster, project, tmx, output):
    # Both the editor's load/export path and the native rasterizer must accept the source map.
    subprocess.run(tiled + ['--project', project, '--export-map', 'json', tmx, output.with_suffix('.json')], check=True)
    subprocess.run(raster + ['--no-smoothing', tmx, output], check=True)
    opened = json.loads(output.with_suffix('.json').read_text())
    if opened['infinite'] or opened['orientation'] != 'orthogonal' or not output.is_file():
        raise RuntimeError(f'Expected a finite orthogonal map: {tmx}')
    for tileset in opened['tilesets']:
        # Tiled rebases external TSX references to the exported JSON directory. Each must still
        # resolve inside this projection (no dependency on the other projection or the vendor tree).
        source = Path(tileset['source'])
        resolved = (output.parent / source).resolve(strict=True)
        if source.is_absolute() or not resolved.is_relative_to(project.parent):
            raise ValueError(f'{tmx}: nonportable tileset reference {source}')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--packs', type=Path, default=Path.home() / 'Assets/tilesets')
    parser.add_argument('--raw', type=Path, default=REPO / 'raw_assets')
    parser.add_argument('--out', type=Path, help='new scratch directory outside the checkout and input trees')
    parser.add_argument('--tiled-only', action='store_true', help='stop after both source projections')
    args = parser.parse_args()
    packs, baseline = (p.resolve(strict=True) for p in (args.packs, args.raw))
    parent = args.out.resolve().parent if args.out else Path(tempfile.gettempdir()).resolve()
    if any(parent.is_relative_to(p) for p in (REPO, packs, baseline)):
        parser.error('scratch must be outside checkout, packs and baseline')
    if args.out:
        work = args.out.absolute()
        work.mkdir(mode=0o700)  # exclusive, even for an existing empty directory
        work = work.resolve()
    else:
        work = Path(tempfile.mkdtemp(prefix='lute-procgen-spike-', dir=parent))
    print(f'Scratch (retained): {work}', flush=True)
    preview = work / 'preview'
    preview.mkdir()
    preview_inputs(packs, preview)
    tiled, raster = tiled_tools(work)
    subprocess.run(tiled + ['--version'], check=True)
    project_name = json.loads((baseline / 'game.settings.json').read_text())['projectPath']
    if Path(project_name).name != project_name or not project_name.endswith('.tiled-project'):
        raise ValueError(f'Invalid baseline projectPath: {project_name}')
    project = preview / project_name
    shutil.copyfile(baseline / project_name, project)
    classes = json.loads(project.read_text())['propertyTypes']
    if not any(c['name'] == 'PhysicObject' and 'tile' in c['useAs'] and
               any(m['name'] == 'atlasKey' and m['type'] == 'string' for m in c['members']) for c in classes):
        raise ValueError(f'{project}: missing PhysicObject tile class with string atlasKey')
    check_tiled(tiled, raster, project, preview / 'preview.tmx', work / 'preview.png')

    # No symlink/hardlink farms: neither the exporter nor packer gets a writable path back to a source.
    if any(p.is_symlink() for p in baseline.rglob('*')):
        raise ValueError(f'Symlink in baseline {baseline}')
    raw = work / 'raw_assets'
    shutil.copytree(baseline, raw)
    tmx = export_raw(preview, raw)
    projected = tmx.parent / 'objects'
    if {p.name for p in projected.iterdir()} != {'cottage.png', 'flower.png', 'props.tsx', 'pack.json'}:
        raise AssertionError('Expected exactly the two placed collection members in raw objects/')
    check_tiled(tiled, raster, raw / project_name, tmx, work / 'raw.png')
    with Image.open(work / 'preview.png') as a, Image.open(work / 'raw.png') as b:
        if a.size != b.size or a.convert('RGBA').tobytes() != b.convert('RGBA').tobytes():
            raise AssertionError('Tiled preview and portable export render differently')
    if args.tiled_only:
        return
    assets = work / 'assets'
    # Gradle's JavaExec --args parser supports quoted paths (but not embedded quotes).
    if '"' in str(work):
        raise ValueError('Scratch path must not contain a double quote')
    gradle = [REPO / 'gradlew', '--console=plain']
    subprocess.run(gradle + [':util:generateRuntimeAssets', f'--args="{raw}" "{assets}"'], cwd=REPO, check=True)
    with (assets / 'input.setting.json').open('xb') as out:
        out.write((REPO / 'assets/input.setting.json').read_bytes())
    subprocess.run(gradle + [':lwjgl3:procgenSpikeTest', f'-PprocgenSpikeDir={work}'], cwd=REPO, check=True)


if __name__ == '__main__':
    main()

from contextlib import redirect_stdout
import hashlib
import io
import json
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import unittest
from unittest.mock import patch
import xml.etree.ElementTree as ET

from PIL import Image

TOOL = Path(__file__).resolve().parents[3] / 'procgen'
sys.path.insert(0, str(TOOL))
import library
import provision


def dump(path, value):
    path.write_text(json.dumps(value))


def digest(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def tree(path):
    return {p.relative_to(path): p.read_bytes() for p in path.rglob('*') if p.is_file()}


def tmx(name, cells, objects=''):
    return f'''<map orientation="orthogonal" width="4" height="1" tilewidth="4" tileheight="4">
    <tileset firstgid="1" source="{name}.tsx"/>
    <layer id="1" width="4" height="1"><data encoding="csv">{cells}</data></layer>
    {objects}</map>'''


class ProvisionTest(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.base = Path(temp.name)
        self.repo = self.base / 'game'
        self.author = self.repo / 'procgen/authoring'
        self.author.mkdir(parents=True)
        self.raw = self.repo / 'raw_assets'
        self.packs = self.base / 'outside packs'
        self.pack = self.packs / 'Test Pack'
        self.pack.mkdir(parents=True)
        license_file = self.pack / 'license.txt'
        license_file.write_text('Synthetic test material')
        sheet = Image.new('RGBA', (24, 4), 'teal')
        sheet.paste('orange', (16, 0, 21, 4))
        sheet_file = self.pack / 'shapes.png'
        sheet.save(sheet_file)
        self.crops = {'paving': [0, 0, 16, 4], 'shed': [16, 0, 5, 4], 'moss': [21, 1, 3, 3]}
        self.source = dict(sha256=digest(sheet_file), size=[24, 4], cropsXYWH=self.crops)
        self.imports = dict(schema=1, artEdition='test', packs={self.pack.name: dict(license=license_file.name,
                            licenseSha256=digest(license_file), sheets={sheet_file.name: self.source})})
        self.paving = dict(kind='terrain', biomes=['city'], members={
            name: dict(localId=i, role=role, weight=i+1) for i, (name, role) in enumerate([
                ('flat', 'ground'), ('way', 'route'), ('rim', 'transition'), ('wall', 'solid-terrain')])})
        self.paving['members']['rim']['edge'] = 'e'
        self.props = dict(kind='collection', biomes=['city'], members={
            'workshop': dict(localId=2, role='building', weight=2), 'leaf': dict(localId=8, role='decor', weight=7)})
        self.recipe = dict(terrain={'lanes': 3}, collections={'yards': 9}, landmarkTerrain={'lanes:way': 4})
        self.catalog = dict(schema=1, cellSize=4, sets=dict(lanes=self.paving, yards=self.props), recipes=dict(city=self.recipe))
        dump(self.author / 'catalog.json', self.catalog)
        dump(self.author / 'imports.json', self.imports)
        self.lanes = self.author / 'lanes.tsx'
        self.lanes.write_text('''<tileset name="lanes" tilewidth="4" tileheight="4" columns="4" tilecount="4">
        <image source=".art/test/paving.png" width="16" height="4"/>
        <tile id="3"><objectgroup><object id="1" x="2.5" y="0" width="1" height="3"/></objectgroup></tile></tileset>''')
        self.yards = self.author / 'yards.tsx'
        self.yards.write_text('''<tileset name="yards" tilewidth="5" tileheight="4" columns="0" tilecount="2">
        <tile id="2" type="PhysicObject"><properties><property name="atlasKey" value="shed"/>
        <property name="reserveImage" type="bool" value="true"/><property name="spacingPx" type="int" value="3"/>
        <property name="footprintKind" value="rectangle"/>
        <property name="streetSide" value="w"/><property name="doorOffsetPx" type="int" value="2"/></properties>
        <image source=".art/test/shed.png" width="5" height="4"/>
        <objectgroup><object id="1" type="foundation" x="2" y="1" width="2" height="3"/></objectgroup></tile>
        <tile id="8"><properties><property name="reserveImage" type="bool" value="false"/>
        <property name="spacingPx" type="int" value="1"/></properties><image source=".art/test/moss.png" width="3" height="3"/></tile></tileset>''')
        (self.author / 'lanes.tmx').write_text(tmx('lanes', '1,2,3,4'))
        self.gallery = self.author / 'yards.tmx'
        self.gallery.write_text(tmx('yards', '0,0,0,9', '<objectgroup id="2" name="Objects"><object id="1" '
                                    'gid="3" x="0" y="4" width="5" height="4"/></objectgroup>'))

    def run_tool(self):
        return provision.provision(self.repo, self.packs)

    def test_command_builds_self_contained_snapshot_without_maps_or_baseline(self):
        # Exercise the real command from another cwd with a fresh isolated checkout.
        shutil.copytree(TOOL, self.repo / 'util/procgen')
        result = subprocess.run([sys.executable, '-B', self.repo / 'util/procgen/provision.py', '--packs', self.packs],
                                cwd=self.base, check=True, capture_output=True, text=True)
        catalog = Path(result.stdout.strip())
        revision = catalog.parent
        self.assertEqual(revision.parent, self.raw / 'tilesets/lute-procgen')
        self.assertEqual(digest(revision / 'inventory.json'), revision.name)
        for path, expected in json.loads((revision / 'inventory.json').read_bytes()).items():
            self.assertEqual(digest(revision / path), expected)
        self.assertEqual(json.loads(catalog.read_bytes()), self.catalog)
        self.assertFalse((self.raw / 'maps').exists())
        self.assertFalse(list(revision.rglob('*.tmx')))
        shutil.rmtree(self.packs)
        for xml in revision.glob('*.tsx'):
            self.assertEqual(xml.read_bytes(), (self.author / xml.name).read_bytes())
            for image in ET.parse(xml).iter('image'):
                key = image.get('source')
                self.assertEqual((self.author / key).read_bytes(), (revision / key).read_bytes())
        with Image.open(revision / '.art/test/shed.png') as crop:
            self.assertEqual(crop.size, (5, 4))
            self.assertEqual(crop.getpixel((0, 0)), (255, 165, 0, 255))

    def test_local_full_sheet_board_and_audit(self):
        ledger = self.repo / 'procgen/library/sources.json'
        ledger.parent.mkdir()
        license_hash = digest(self.pack / 'license.txt')
        notes = self.pack / 'notes.txt'
        notes.write_text('Not a tile')
        record = dict(license=['license.txt', license_hash], sheets={'shapes.png': [self.source['sha256'], 6, 4]},
                      excluded={'license': {'license.txt': license_hash}, 'pack-notes': {notes.name: digest(notes)}})
        dump(ledger, dict(packs={self.pack.name: record}, identicalSheets={}))
        with redirect_stdout(io.StringIO()):
            output = library.build(self.repo, self.packs, True)
            self.assertEqual(output, library.build(self.repo, self.packs, True))
            alien = self.pack / 'not-reviewed.png'
            alien.write_bytes((self.pack / 'shapes.png').read_bytes())
            with self.assertRaisesRegex(ValueError, 'unclassified'):
                library.build(self.repo, self.packs, True)
            alien.unlink()
        board = next(output.glob('*/palette.tmx'))
        xml = ET.parse(board)
        selectable = ET.parse(board.parent / xml.find('tileset').get('source'))
        self.assertEqual(selectable.getroot().get('tilecount'), '4')
        for image in (xml.find('imagelayer/image'), selectable.find('image')):
            self.assertEqual(digest(board.parent / image.get('source')), self.source['sha256'])
        self.assertFalse(list(output.rglob('notes.txt')))
        record['sheets']['shapes.png'][2] = 3  # A partial final frame contains real pixels, not transparent padding.
        dump(ledger, dict(packs={self.pack.name: record}, identicalSheets={}))
        with self.assertRaisesRegex(ValueError, 'artwork below last native frame'):
            library.build(self.repo, self.packs)

    def test_native_assembly_alpha_front_and_schema_two_contract(self):
        # A two-part front cut from the same native sheet, with a smaller inset over the base.
        self.imports['schema'] = self.catalog['schema'] = 2
        del self.crops['shed']
        assembly = dict(size=[5, 4], layers=[dict(sheet='shapes.png', rect=[0, 0, 5, 4], at=[0, 0]),
                                               dict(sheet='shapes.png', rect=[16, 0, 2, 2], at=[1, 2])])
        self.imports['packs'][self.pack.name]['assemblies'] = {'shed': assembly}
        self.props['members']['workshop']['use'] = 'front'
        self.props['members']['leaf']['use'] = 'garden'
        self.recipe.update(family='city', primary=True, form='mill')
        self.catalog['recipes'] = {'mill-yard': self.recipe}
        dump(self.author / 'catalog.json', self.catalog)
        dump(self.author / 'imports.json', self.imports)
        image = self.run_tool() / '.art/test/shed.png'
        with Image.open(image) as piece:
            self.assertEqual(piece.getpixel((1, 2)), (255, 165, 0, 255))
            self.assertEqual(piece.getpixel((3, 2)), (0, 128, 128, 255))
        assembly['layers'][1]['at'] = [4, 2]
        dump(self.author / 'imports.json', self.imports)
        with self.assertRaisesRegex(ValueError, 'outside native bounds'):
            self.run_tool()

    def test_recipe_combines_two_sheets_and_shares_a_solid_collection(self):
        # Landmark/route and transition choices need not be on the ground sheet.
        flat = self.paving['members'].pop('flat')
        self.crops['grass'] = [1, 0, 4, 4]
        self.catalog['sets']['grass'] = dict(kind='terrain', biomes=['city', 'forest'], members={'tuft': flat})
        (self.author / 'grass.tsx').write_text('<tileset name="grass" tilewidth="4" tileheight="4" columns="1" tilecount="1">'
                                               '<image source=".art/test/grass.png" width="4" height="4"/></tileset>')
        (self.author / 'grass.tmx').write_text(tmx('grass', '1,0,0,0'))
        (self.author / 'lanes.tmx').write_text(tmx('lanes', '0,2,3,4'))
        self.recipe['terrain']['grass'] = 7
        self.paving['biomes'].append('forest')
        self.crops['stump'] = [4, 0, 4, 4]
        self.catalog['sets']['grove'] = dict(kind='collection', biomes=['city', 'forest'], members={
            'stump': dict(role='solid-prop', localId=33, weight=2)})
        (self.author / 'grove.tsx').write_text('''<tileset name="grove" tilewidth="4" tileheight="4" columns="0" tilecount="1">
            <tile id="33" type="PhysicObject"><properties><property name="atlasKey" value="stump"/>
            <property name="reserveImage" type="bool" value="true"/><property name="spacingPx" type="int" value="2"/>
            <property name="footprintKind" value="ellipse"/></properties><image source=".art/test/stump.png" width="4" height="4"/>
            <objectgroup><object id="1" type="tree" x="1" y="1" width="2" height="2"><ellipse/></object></objectgroup></tile></tileset>''')
        (self.author / 'grove.tmx').write_text(tmx('grove', '0,0,0,0', '<objectgroup id="2" name="Objects"><object id="1" '
                                                  'gid="34" x="3" y="4" width="4" height="4"/></objectgroup>'))
        self.recipe['collections']['grove'] = 2
        self.catalog['recipes']['forest'] = dict(terrain={'grass': 3, 'lanes': 1}, collections={'grove': 2},
                                              landmarkTerrain={'grass:tuft': 1})
        dump(self.author / 'imports.json', self.imports)
        dump(self.author / 'catalog.json', self.catalog)
        revision = self.run_tool()
        self.assertEqual({p.stem for p in revision.glob('*.tsx')}, self.catalog['sets'].keys())
        changes = self.catalog['recipes']['forest']['collections']
        changes['yards'] = 1
        dump(self.author / 'catalog.json', self.catalog)
        with self.assertRaisesRegex(ValueError, 'forest: unknown or incompatible collections set'):
            self.run_tool()
        self.assertEqual(list(revision.parent.iterdir()), [revision])

    def test_collision_edit_forks_snapshot_and_preserves_export(self):
        first = self.run_tool()
        before = tree(first)
        old_map = self.raw / 'maps/old/old.tmx'
        old_map.parent.mkdir(parents=True)
        old_map.write_text(f'<map><tileset source="../../tilesets/lute-procgen/{first.name}/lanes.tsx"/></map>')
        source = old_map.parent / ET.parse(old_map).find('tileset').get('source')
        self.assertEqual(first, self.run_tool())
        self.lanes.write_text(self.lanes.read_text().replace('x="2.5"', 'x="1.5"'))
        second = self.run_tool()
        self.assertNotEqual(first, second)
        self.assertEqual(before, tree(first))
        self.assertEqual(ET.parse(source).find('.//object').get('x'), '2.5')
        self.assertEqual(self.lanes.read_bytes(), (second / 'lanes.tsx').read_bytes())
        self.assertEqual(ET.parse(second / 'lanes.tsx').find('.//object').get('x'), '1.5')

    def reject(self, pattern):
        with self.assertRaisesRegex(ValueError, pattern):
            self.run_tool()
        self.assertFalse(self.raw.exists())
        self.assertFalse((self.author / '.art').exists())

    def test_authenticated_pack_input_and_crops(self):
        path = self.author / 'imports.json'
        source = self.imports['packs'][self.pack.name]
        for obj, key, bad, message in [
                (source, 'license', '../license.txt', 'unsafe pack path'),
                (source, 'license', '/tmp/foo', 'unsafe pack path'),
                (source, 'license', 'C:\\x', 'unsafe pack path'),
                (source, 'license', 'absent.txt', 'missing regular file'),
                (source, 'licenseSha256', '0'*64, 'SHA-256 mismatch'),
                (self.source, 'sha256', '0'*64, 'SHA-256 mismatch'),
                (self.source, 'size', [24, 3], 'PNG dimensions'),
                (self.crops, 'shed', [21, 0, 5, 4], 'invalid native crop'),
                (self.imports, 'artEdition', '../overwrite', 'unsafe identifier')]:
            with self.subTest(key=key, bad=bad):
                original = obj[key]
                obj[key] = bad
                dump(path, self.imports)
                self.reject(message)
                obj[key] = original
        (self.pack / 'shapes.png').rename(self.base / 'moved')
        (self.pack / 'shapes.png').symlink_to(self.base / 'moved')
        dump(path, self.imports)
        self.reject('symlink')

    def test_catalog_ids_roles_and_recipe_references(self):
        path = self.author / 'catalog.json'
        for obj, key, bad, message in [
                (self.props['members']['leaf'], 'localId', 2, 'duplicate localId'),
                (self.props['members']['leaf'], 'localId', 9, 'unknown or duplicate localId'),
                (self.props['members']['leaf'], 'role', 'route', 'unsupported collection role'),
                (self.props['members']['leaf'], 'role', 'solid-prop', 'incompatible tile type'),
                (self.paving['members']['rim'], 'edge', 'sideways', 'route edge'),
                (self.paving['members']['rim'], 'weight', False, 'integer'),
                (self.recipe, 'terrain', {'yards': 1}, 'incompatible terrain'),
                (self.recipe, 'collections', {'absent': 1}, 'incompatible collections'),
                (self.recipe, 'collections', {'yards': 0}, 'integer'),
                (self.recipe, 'landmarkTerrain', {'lanes:wall': 1}, 'landmark terrain'),
                (self.props, 'biomes', ['cave'], 'city-only'),
                (self.catalog, 'schema', 3, 'integer')]:
            with self.subTest(key=key, bad=bad):
                original = obj[key]
                obj[key] = bad
                dump(path, self.catalog)
                self.reject(message)
                obj[key] = original
        path.write_text('{"schema":1,"schema":1}')
        self.reject('duplicate key')

    def test_consistently_shifted_gallery_is_rejected(self):
        shifted = self.gallery.read_text().replace('firstgid="1"', 'firstgid="9"')
        self.gallery.write_text(shifted.replace('0,0,0,9', '0,0,0,17').replace('gid="3"', 'gid="11"'))
        self.reject('firstgid=1')

    def test_gallery_next_ids(self):
        gallery = ET.parse(self.gallery)
        root = gallery.getroot()
        root.find('objectgroup').set('id', '7')
        root.find('objectgroup/object').set('id', '12')
        for key, maximum in [('nextlayerid', 7), ('nextobjectid', 12)]:
            for value, message in [('1.5', 'decimal integer'), ('0', 'expected integer'),
                                   (str(maximum - 1), key), (str(maximum), key)]:
                with self.subTest(key=key, value=value):
                    root.set(key, value)
                    gallery.write(self.gallery)
                    self.reject(message)
            root.set(key, str(maximum + 1))
        gallery.write(self.gallery)
        self.run_tool()

    def test_tsx_and_actual_gallery_placements(self):
        for path, old, new, message in [
                (self.yards, '.art/test/shed.png', '../shed.png', 'not in import recipe'),
                (self.yards, 'type="PhysicObject"', 'type="AnimatedPhysicObject"', 'incompatible tile type'),
                (self.yards, 'value="shed"', 'value="other"', 'atlasKey'),
                (self.yards, '<property name="atlasKey" value="shed"/>', '', 'expected properties'),
                (self.yards, '<property name="footprintKind" value="rectangle"/>', '', 'footprintKind'),
                (self.yards, 'value="rectangle"', 'type="bool" value="true"', 'invalid footprintKind'),
                (self.yards, 'value="rectangle"', 'value="unknown"', 'invalid footprintKind'),
                (self.yards, 'type="foundation"', 'name="foundation"', 'missing type'),
                (self.yards, 'type="foundation"', 'type="wall"', 'invalid contact type'),
                (self.yards, 'type="int" value="2"', 'type="int" value="5"', 'doorOffsetPx'),
                (self.yards, 'x="2"', 'x="6"', 'collision outside'),
                (self.yards, 'height="3"/></objectgroup>', 'height="3"><polygon/></object></objectgroup>', 'polygon'),
                (self.yards, 'height="3"/></objectgroup>', 'height="3"><ellipse/><ellipse/></object></objectgroup>', 'expected one <ellipse>'),
                (self.yards, 'name="spacingPx" type="int" value="1"', 'name="spacingPx" type="int" value="-1"', 'spacingPx'),
                (self.yards, '<tile id="8"><properties>', '<tile id="8"><properties><property name="footprintKind" value="rectangle"/>', 'decor: expected properties'),
                (self.yards, '<tile id="8">', '<tile id="8"><objectgroup/>', 'decor: incompatible collision group'),
                (self.lanes, 'x="2.5"', 'type="foundation" x="2.5"', 'unsupported attributes'),
                (self.lanes, '<tile id="3">', '<tile id="2">', 'incompatible collision group'),
                (self.lanes, 'columns="4"', 'columns="3"', 'grid geometry'),
                (self.gallery, '0,0,0,9', '0,0,0,0_9', 'decimal integer'),
                (self.gallery, '0,0,0,9', '0,0,0,0', 'missing local IDs'),
                (self.gallery, '0,0,0,9', '9,0,0,0', 'overlapping'),
                (self.gallery, '0,0,0,9', '0,0,0,3', 'wrong placement layer'),
                (self.gallery, 'width="5"', 'width="4"', 'scaled'),
                (self.gallery, 'gid="3"', 'gid="2147483651"', 'transformed'),
                (self.gallery, 'x="0"', 'x="-1"', 'clipped'),
                (self.gallery, 'x="0"', 'rotation="90" x="0"', 'rotated'),
                (self.gallery, '<layer id=', '<layer visible="0" id=', 'hidden'),
                (self.gallery, '<object id=', '<object type="Override" id=', 'unsupported attributes'),
                (self.gallery, 'yards.tsx', '../yards.tsx', 'external tileset reference')]:
            with self.subTest(old=old, new=new):
                original = path.read_text()
                path.write_text(original.replace(old, new))
                try:
                    self.reject(message)
                finally:
                    path.write_text(original)

    def test_grid_footprint_declaration_remains_optional(self):
        tileset = ET.parse(self.lanes)
        tile = tileset.find('tile')
        prop = ET.SubElement(tile, 'properties')
        kind = ET.SubElement(prop, 'property', name='footprintKind', value='mixed')
        part = ET.SubElement(tile.find('objectgroup'), 'object', id='2', x='0', y='0', width='1', height='1')
        ET.SubElement(part, 'ellipse')
        tileset.write(self.lanes)
        self.reject('invalid footprintKind')  # The new mixed declaration is for placeables only.
        kind.set('value', 'rectangle')
        tileset.write(self.lanes)
        self.reject('footprintKind=rectangle conflicts with mixed')
        tile.remove(prop)
        tileset.write(self.lanes)
        self.run_tool()  # An undeclared heterogeneous grid group remains valid, without contact types.

    def test_contact_type_is_independent_of_footprint_kind(self):
        tileset = ET.parse(self.yards)
        tile = tileset.find('tile')
        foot = tile.find('objectgroup/object')
        kind = tile.find("properties/property[@name='footprintKind']")
        # Matching the declared group to a boxed base cannot legalize a boxed tree or pillar.
        for contact in ('tree', 'pillar', 'round'):
            with self.subTest(contact=contact):
                foot.set('type', contact)
                tileset.write(self.yards)
                self.reject(f'{contact} requires ellipse')
        foot.set('type', 'foundation')
        ET.SubElement(foot, 'ellipse')
        kind.set('value', 'ellipse')
        tileset.write(self.yards)
        self.reject('foundation requires rectangle')

    def test_compound_contact_groups_publish_only_with_exact_kind(self):
        tileset = ET.parse(self.yards)
        tile = tileset.find('tile')
        kind = tile.find("properties/property[@name='footprintKind']")
        pier = ET.SubElement(tile.find('objectgroup'), 'object', id='2', x='0', y='0', width='1', height='1')
        ET.SubElement(pier, 'ellipse')
        kind.set('value', 'mixed')
        tileset.write(self.yards)
        self.reject('missing type')  # Even the second part must be classified.
        pier.set('type', 'pillar')
        for wrong in ('rectangle', 'ellipse'):
            kind.set('value', wrong)
            tileset.write(self.yards)
            self.reject(f'footprintKind={wrong} conflicts with mixed')
        kind.set('value', 'mixed')
        tileset.write(self.yards)
        mixed = self.run_tool()
        foot = tile.find('objectgroup/object')
        foot.set('type', 'round')
        ET.SubElement(foot, 'ellipse')
        tileset.write(self.yards)
        with self.assertRaisesRegex(ValueError, 'footprintKind=mixed conflicts with ellipse'):
            self.run_tool()
        kind.set('value', 'ellipse')
        tileset.write(self.yards)
        compound = self.run_tool()
        self.assertNotEqual(mixed, compound)
        self.assertEqual((compound / 'yards.tsx').read_bytes(), self.yards.read_bytes())
        parts = ET.parse(mixed / 'yards.tsx').findall('tile/objectgroup/object')
        self.assertEqual([(o.get('type'), o.find('ellipse') is not None) for o in parts],
                         [('foundation', False), ('pillar', True)])

    def test_existing_outputs_never_repaired_or_adopted_partially(self):
        target = self.run_tool()
        image = self.author / '.art/test/shed.png'
        image.write_bytes(b'local edits')
        before = tree(target)
        with self.assertRaisesRegex(ValueError, 'modified output'):
            self.run_tool()
        self.assertEqual(tree(target), before)
        self.assertEqual(image.read_bytes(), b'local edits')
        shutil.rmtree(image.parent)
        (target / 'unrelated.txt').write_text('keep')
        before = tree(target)
        with self.assertRaisesRegex(ValueError, 'modified output'):
            self.run_tool()
        self.assertEqual(tree(target), before)
        self.assertFalse(image.exists())

    def test_refuse_symlink_destination_and_overlapping_inputs(self):
        (self.author / '.art').symlink_to(self.pack, target_is_directory=True)
        before = tree(self.pack)
        with self.assertRaisesRegex(ValueError, 'symlink'):
            self.run_tool()
        self.assertFalse(self.raw.exists())
        self.assertEqual(before, tree(self.pack))
        (self.author / '.art').unlink()
        self.raw.symlink_to(self.pack, target_is_directory=True)
        with self.assertRaisesRegex(ValueError, 'symlink'):
            self.run_tool()
        self.assertEqual(before, tree(self.pack))
        self.raw.unlink()
        with self.assertRaisesRegex(ValueError, 'overlaps'):
            provision.provision(self.repo, self.base)

    def test_interrupted_publication_keeps_previous_revision_usable(self):
        previous = self.run_tool()
        before = tree(previous)
        self.lanes.write_text(self.lanes.read_text().replace('x="2.5"', 'x="2"'))
        with patch.object(Path, 'rename', side_effect=OSError('interrupted')):
            with self.assertRaisesRegex(OSError, 'interrupted'):
                self.run_tool()
        self.assertEqual(list(previous.parent.iterdir()), [previous])
        self.assertEqual(before, tree(previous))
        self.assertNotEqual(previous, self.run_tool())


if __name__ == '__main__':
    unittest.main(verbosity=2)

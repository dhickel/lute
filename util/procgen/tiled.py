import math
import re
import xml.etree.ElementTree as ET

from catalog import context, integer, require


CONTACT_SHAPES = {'tree': 'ellipse', 'pillar': 'ellipse', 'round': 'ellipse', 'foundation': 'rectangle'}


def parse(data, tag):
    # Only native, static Tiled XML; never expand authored declarations.
    text = data.decode('utf-8-sig')
    require('<!DOCTYPE' not in text, 'DTD not supported')
    try:
        root = ET.fromstring(text)
    except ET.ParseError as error:
        raise ValueError(str(error)) from error
    require(root.tag == tag, f'expected <{tag}>')
    return root


def node(element, attrs, children=''):
    extra = set(element.attrib) - set(attrs.split())
    require(not extra, f'<{element.tag}> unsupported attributes: {sorted(extra)}')
    allowed = children.split()
    for child in element:
        require(child.tag in allowed, f'<{element.tag}> unsupported <{child.tag}>')


def attr(element, key):
    value = element.get(key)
    require(value is not None, f'<{element.tag}> missing {key}')
    return value


def decimal(text):
    require(re.fullmatch(r'-?[0-9]+', text), f'expected decimal integer, got {text!r}')
    return int(text)


def number(element, key, low=1):
    return integer(decimal(attr(element, key)), low)


def coord(element, key):
    text = attr(element, key)
    require(re.fullmatch(r'-?(?:[0-9]+\.?[0-9]*|\.[0-9]+)(?:[eE][+-]?[0-9]+)?', text), f'invalid {key}: {text}')
    value = float(text)
    require(math.isfinite(value), f'invalid {key}')
    return value


def single(element, tag, needed=True):
    children = element.findall(tag)
    require(len(children) == 1 or (not needed and not children), f'<{element.tag}> expected one <{tag}>')
    return children[0] if children else None


def native_object(obj, attrs, children=''):
    node(obj, 'id name x y width height rotation visible ' + attrs, children)
    require(obj.get('visible', '1') == '1' and ('rotation' not in obj.attrib or coord(obj, 'rotation') == 0),
            'hidden or rotated object')
    return coord(obj, 'x'), coord(obj, 'y'), coord(obj, 'width'), coord(obj, 'height')


def image(element, images, used):
    node(element, 'source width height')
    key = attr(element, 'source')
    require(key in images, f'image not in import recipe: {key}')
    require(images[key].size == (number(element, 'width'), number(element, 'height')), f'image size mismatch: {key}')
    require(key not in used, f'reused image/atlas key: {key}')
    used.add(key)
    return key


def validate_tile(tile, role, key, size):
    solid = role in ('solid-terrain', 'solid-prop', 'building')
    prop = role in ('solid-prop', 'building')
    require(tile.get('type') == ('PhysicObject' if prop else None), f'{role}: incompatible tile type')
    props = single(tile, 'properties', False)
    values = {}
    if props is not None:
        node(props, '', 'property')
        for p in props:
            node(p, 'name type value')
            name = attr(p, 'name')
            require(name not in values, f'duplicate property {name}')
            values[name] = (p.get('type', 'string'), attr(p, 'value'))
    dressing = prop or role == 'decor'
    expected = {'reserveImage', 'spacingPx'} if dressing else set()
    if prop:
        expected.update(('atlasKey', 'footprintKind'))
    elif solid and 'footprintKind' in values:
        expected.add('footprintKind')
    if role == 'building':
        expected.update(('streetSide', 'doorOffsetPx'))
    require(set(values) == expected, f'{role}: expected properties {sorted(expected)}')
    footprint = None
    if 'footprintKind' in values:
        kind, footprint = values['footprintKind']
        require(kind == 'string' and (footprint in ('rectangle', 'ellipse') or (prop and footprint == 'mixed')),
                'invalid footprintKind')
    if dressing:
        require(values['reserveImage'] in (('bool', 'true'), ('bool', 'false')), 'invalid reserveImage')
        kind, spacing = values['spacingPx']
        require(kind == 'int' and 0 <= decimal(spacing) < 2**31, 'invalid spacingPx')
    if prop:
        require(values['atlasKey'] == ('string', key.rsplit('/', 1)[-1][:-4]), 'atlasKey must match projected PNG stem')
    if role == 'building':
        t, side = values['streetSide']
        require(t == 'string' and side in ('n', 's', 'e', 'w'), 'invalid streetSide')
        t, offset = values['doorOffsetPx']
        require(t == 'int' and 0 <= decimal(offset) < size[0 if side in ('n', 's') else 1], 'invalid doorOffsetPx')
    group = single(tile, 'objectgroup', False)
    require((group is not None) == solid, f'{role}: incompatible collision group')
    if solid:
        node(group, 'id draworder', 'object')
        require(len(group) > 0, f'{role}: empty collision')
        ids, shapes = set(), set()
        for obj in group:
            oid = number(obj, 'id')
            require(oid not in ids, f'duplicate collision ID {oid}')
            ids.add(oid)
            x, y, w, h = native_object(obj, 'type' if prop else '', 'ellipse')
            ellipse = single(obj, 'ellipse', False)
            if ellipse is not None:
                node(ellipse, '')
            shape = 'ellipse' if ellipse is not None else 'rectangle'
            if prop:
                contact = attr(obj, 'type')
                require(contact in CONTACT_SHAPES, f'object {oid}: invalid contact type {contact!r}')
                require(CONTACT_SHAPES[contact] == shape, f'object {oid}: {contact} requires {CONTACT_SHAPES[contact]}')
            shapes.add(shape)
            require(0 <= x < x + w <= size[0] and 0 <= y < y + h <= size[1], 'collision outside native image')
        actual = 'mixed' if len(shapes) > 1 else shapes.pop()
        require(footprint is None or footprint == actual, f'footprintKind={footprint} conflicts with {actual} group')


def tileset(data, name, spec, cell, images, used):
    root = parse(data, 'tileset')
    terrain = spec['kind'] == 'terrain'
    node(root, 'version tiledversion name tilewidth tileheight columns tilecount objectalignment margin spacing',
         'image tile' if terrain else 'grid tile')
    require(attr(root, 'name') == name, 'stale tileset name')
    require(root.get('objectalignment', 'bottomleft') in ('unspecified', 'bottomleft') and
            decimal(root.get('margin', '0')) == decimal(root.get('spacing', '0')) == 0, 'unsupported alignment, margin or spacing')
    native = (number(root, 'tilewidth'), number(root, 'tileheight'))
    count, cols = number(root, 'tilecount'), number(root, 'columns', 0)
    roles = {m['localId']: m['role'] for m in spec['members'].values()}
    sizes = {}
    if terrain:
        key = image(single(root, 'image'), images, used)
        sheet = images[key]
        require(native == (cell, cell) and cols * cell == sheet.width and sheet.height % cell == 0 and
                count == cols * (sheet.height // cell), 'inconsistent grid geometry')
        for local_id in roles:
            require(local_id < count, f'stale grid localId {local_id}')
            x, y = local_id % cols * cell, local_id // cols * cell
            require(sheet.crop((x, y, x + cell, y + cell)).getchannel('A').getbbox() is not None,
                    f'blank grid member {local_id}')
            sizes[local_id] = native
    else:
        require(cols == 0 and count == len(roles), 'inconsistent collection count/columns')
        grid = single(root, 'grid', False)
        if grid is not None:
            node(grid, 'orientation width height')
            require(attr(grid, 'orientation') == 'orthogonal', 'unsupported collection grid')
            number(grid, 'width')
            number(grid, 'height')
    defined = set()
    for tile in root.findall('tile'):
        local_id = number(tile, 'id', 0)
        with context(f'tile {local_id}'):
            node(tile, 'id type', 'properties objectgroup' if terrain else 'properties objectgroup image')
            require(local_id in roles and local_id not in defined, 'unknown or duplicate localId')
            defined.add(local_id)
            if not terrain:
                key = image(single(tile, 'image'), images, used)
                sizes[local_id] = images[key].size
            validate_tile(tile, roles[local_id], key, sizes[local_id])
    if terrain:
        require(all(i in defined for i, role in roles.items() if role == 'solid-terrain'), 'missing solid terrain collision')
    else:
        require(defined == roles.keys(), 'missing collection tile')
        require(native == tuple(map(max, zip(*sizes.values()))), 'collection does not declare maximum native dimensions')
    return {i: (roles[i], *sizes[i]) for i in roles}


def gallery(data, name, members, cell):
    root = parse(data, 'map')
    node(root, 'version tiledversion orientation renderorder width height tilewidth tileheight infinite nextlayerid nextobjectid',
         'tileset layer objectgroup')
    width, height = number(root, 'width'), number(root, 'height')
    require(attr(root, 'orientation') == 'orthogonal' and root.get('infinite', '0') == '0' and
            root.get('renderorder', 'right-down') == 'right-down' and
            (number(root, 'tilewidth'), number(root, 'tileheight')) == (cell, cell), 'expected finite orthogonal gallery')
    ref = single(root, 'tileset')
    node(ref, 'firstgid source')
    require(number(ref, 'firstgid') == 1, 'single-tileset gallery requires firstgid=1')
    require(attr(ref, 'source') == f'{name}.tsx', 'invalid external tileset reference')
    seen, rectangles = set(), []

    def place(gid, x, bottom, obj=None):
        i = gid - 1
        require(i in members, f'unknown or transformed gallery GID {gid}')
        role, w, h = members[i]
        require((role in ('solid-prop', 'building')) == (obj is not None), f'wrong placement layer for {role}')
        require(obj is None or obj == (w, h), f'scaled object for {i}')
        y, right = bottom - h, x + w
        require(0 <= x < right <= width * cell and 0 <= y < bottom <= height * cell, f'clipped placement {i}')
        require(all(x >= r or l >= right or y >= b or t >= bottom for l, t, r, b in rectangles),
                f'overlapping gallery placement {i}')
        rectangles.append((x, y, right, bottom))
        seen.add(i)

    layers, objects = set(), set()
    for layer in root:
        if layer.tag == 'tileset':
            continue
        layer_id = number(layer, 'id')
        require(layer_id not in layers and layer.get('visible', '1') == '1', 'duplicate or hidden layer')
        layers.add(layer_id)
        if layer.tag == 'layer':
            node(layer, 'id name width height visible', 'data')
            require((number(layer, 'width'), number(layer, 'height')) == (width, height), 'wrong layer size')
            cells = single(layer, 'data')
            node(cells, 'encoding')
            require(attr(cells, 'encoding') == 'csv', 'expected CSV layer')
            gids = [decimal(s.strip()) for s in (cells.text or '').split(',')]
            require(len(gids) == width * height, 'wrong layer cell count')
            for n, gid in enumerate(gids):
                if gid:
                    place(gid, (n % width) * cell, (n // width + 1) * cell)
        else:
            node(layer, 'id name visible', 'object')
            require(attr(layer, 'name') == 'Objects', 'expected Objects layer')
            for obj in layer:
                oid = number(obj, 'id')
                require(oid not in objects, f'duplicate object ID {oid}')
                objects.add(oid)
                x, y, w, h = native_object(obj, 'gid')
                place(decimal(attr(obj, 'gid')), x, y, (w, h))
    for key, ids in (('nextlayerid', layers), ('nextobjectid', objects)):
        if key in root.attrib:
            require(number(root, key) > max(ids, default=0), f'{key} must exceed existing IDs')
    require(seen == members.keys(), f'gallery missing local IDs {sorted(members.keys() - seen)}')

import json
import re
from contextlib import contextmanager


BIOMES = {'forest', 'city', 'cave', 'dungeon'}
TERRAIN = {'ground', 'route', 'court', 'deck', 'transition', 'solid-terrain'}
COLLECTION = {'solid-prop', 'building', 'decor'}
EDGES = {'n', 's', 'e', 'w', 'nw', 'ne', 'sw', 'se', 'inner-nw', 'inner-ne', 'inner-sw', 'inner-se'}
MAX_ID = (1 << 28) - 2  # GID 0 is empty; Tiled reserves the high four bits.


def require(condition, message):
    if not condition:
        raise ValueError(message)


@contextmanager
def context(label):
    try:
        yield
    except (ValueError, OSError) as error:
        raise ValueError(f'{label}: {error}') from error


def read_json(data):
    def unique(pairs):
        result = {}
        for key, value in pairs:
            require(key not in result, f'duplicate key {key!r}')
            result[key] = value
        return result

    return json.loads(data, object_pairs_hook=unique)


def fields(obj, names):
    require(isinstance(obj, dict) and set(obj) == set(names.split()), f'expected fields: {names}')


def mapping(obj, label):
    require(isinstance(obj, dict) and obj, f'expected nonempty {label} object')
    return obj.items()


def integer(value, low, high=2**31 - 1):
    require(type(value) is int and low <= value <= high, f'expected integer in [{low}, {high}], got {value!r}')
    return value


def slug(value):
    require(isinstance(value, str) and re.fullmatch(r'[a-z][a-z0-9-]*', value), f'unsafe identifier {value!r}')
    return value


FORMS = {'forest': {'wild', 'fen', 'wash', 'ridge', 'heath', 'camp'}, 'city': {'settlement', 'citadel', 'quay', 'mill', 'bazaar'},
         'cave': {'cavern'}, 'dungeon': {'vault'}}
USES = {'canopy', 'understory', 'rock', 'accent', 'front', 'lamp', 'wares', 'work', 'garden', 'civic', 'ship', 'berth', 'dock', 'quay-wall', 'camp', 'bedroll', 'hearth', 'grave'}


def validate_set(spec, version):
    fields(spec, 'kind biomes members')
    kind = spec['kind']
    require(kind in ('terrain', 'collection'), 'invalid set kind')
    biomes = spec['biomes']
    require(isinstance(biomes, list) and biomes and all(isinstance(b, str) and b in BIOMES for b in biomes)
            and len(set(biomes)) == len(biomes), 'expected distinct supported biomes')
    seen = set()
    for name, member in mapping(spec['members'], 'members'):
        with context(slug(name)):
            transition = isinstance(member, dict) and member.get('role') == 'transition'
            keys = 'localId role weight' + (' edge' if transition else '')
            if version == 2 and kind == 'collection':
                keys += ' use'
            fields(member, keys)
            if version == 2 and kind == 'collection':
                require(isinstance(member['use'], str) and member['use'] in USES and
                        ((member['use'] == 'front') == (member['role'] == 'building')) and
                        (member['use'] != 'berth' or member['role'] == 'solid-prop'),
                        'invalid piece use')
            role = member['role']
            allowed = TERRAIN if kind == 'terrain' else COLLECTION
            require(isinstance(role, str) and role in allowed, f'unsupported {kind} role {role!r}')
            require(role != 'building' or biomes == ['city'], 'building needs a city-only collection')
            if transition:
                edge = member['edge']
                require(isinstance(edge, str) and edge in EDGES, f'unsupported route edge {edge!r}')
            local_id = integer(member['localId'], 0, MAX_ID)
            require(local_id not in seen, f'duplicate localId {local_id}')
            seen.add(local_id)
            integer(member['weight'], 1)


def validate_catalog(catalog):
    fields(catalog, 'schema cellSize sets recipes')
    version = integer(catalog['schema'], 1, 2)
    integer(catalog['cellSize'], 1)
    sets = catalog['sets']
    for name, spec in mapping(sets, 'sets'):
        with context(slug(name)):
            validate_set(spec, version)
    used, families, primaries = set(), set(), set()
    for style, recipe in mapping(catalog['recipes'], 'recipes'):
        with context(slug(style)):
            fields(recipe, 'terrain collections landmarkTerrain' + (' family primary form' if version == 2 else ''))
            biome = recipe['family'] if version == 2 else style
            require(biome in BIOMES, 'unsupported biome family')
            families.add(biome)
            if version == 2:
                require(type(recipe['primary']) is bool and recipe['form'] in FORMS[biome], 'invalid recipe primary/form')
                if recipe['primary']:
                    require(biome not in primaries, 'duplicate primary recipe')
                    primaries.add(biome)
            for group, kind in [('terrain', 'terrain'), ('collections', 'collection')]:
                for name, weight in mapping(recipe[group], group):
                    require(name in sets and sets[name]['kind'] == kind and biome in sets[name]['biomes'],
                            f'unknown or incompatible {group} set {name!r}')
                    integer(weight, 1)
                    used.add(name)
            roles = {member['role'] for name in recipe['terrain'] for member in sets[name]['members'].values()}
            require({'ground', 'route'} <= roles and ('transition' in roles or version == 2), 'recipe needs floor terrain')
            if recipe.get('form') == 'quay':
                require('deck' in roles, 'quay needs walkable pier terrain')
            if biome in ('cave', 'dungeon') or recipe.get('form') in ('quay', 'fen'):
                require('solid-terrain' in roles, 'recipe needs solid terrain')
            for key, weight in mapping(recipe['landmarkTerrain'], 'landmarkTerrain'):
                name, _, member = key.partition(':')
                require(name in recipe['terrain'] and member in sets[name]['members'] and
                        sets[name]['members'][member]['role'] in ('ground', 'route', 'court'), f'invalid landmark terrain {key!r}')
                integer(weight, 1)
            if biome == 'city':
                require(any(m['role'] == 'building' for name in recipe['collections']
                            for m in sets[name]['members'].values()), 'city needs a building collection')
    require(version == 1 or primaries == families, 'each family needs one primary recipe')
    require(used == set(sets), f'sets not used by recipes: {sorted(set(sets) - used)}')

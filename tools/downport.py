#!/usr/bin/env python3
"""Generates the resources of an older version from those of the 1.21.1 module.

Usage: downport.py VERSION            (1.20.1, 1.19.2, 1.18.2, 1.16.5)

Reads 1.21.1-neoforge/src/main/resources and rewrites VERSION-forge/src/main/resources/{assets,data}, which are wiped
first (nothing there is edited by hand: files that only exist for one version live in tools/overlay/VERSION).
The ids known by the target version are read from the client-extra jar of the ForgeGradle cache.
"""
import functools
import glob
import gzip
import json
import os
import re
import shutil
import struct
import sys
import zipfile

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from remap_nbt import COMPOUND, LIST, STRING, Reader, get, palettes, write_payload  # noqa: E402

ROOT = os.path.dirname(HERE)
SRC = os.path.join(ROOT, '1.21.1-neoforge/src/main/resources')
V = sys.argv[1]
N = tuple(int(x) for x in V.split('.'))
DST = os.path.join(ROOT, V + '-forge/src/main/resources')
CACHE = os.path.expanduser('~/.gradle/caches/forge_gradle/minecraft_repo/versions/%s/client-extra.jar' % V)
DATA_VERSION = {'1.20.1': 3465, '1.19.2': 3120, '1.18.2': 2975, '1.16.5': 2586}[V]

names = set(zipfile.ZipFile(CACHE).namelist())
BLOCKS = {n.split('/')[-1][:-5] for n in names if n.startswith('assets/minecraft/blockstates/')}
ITEMS = BLOCKS | {n.split('/')[-1][:-5] for n in names if n.startswith('assets/minecraft/models/item/')}
FLOWER_LIKE = {'cherry_leaves', 'cherry_log', 'cherry_sapling', 'cherry_fence', 'pink_petals'}
DIRS = {'tags/block': 'tags/blocks', 'tags/item': 'tags/items', 'tags/entity_type': 'tags/entity_types',
        'recipe': 'recipes', 'loot_table': 'loot_tables', 'advancement': 'advancements', 'structure': 'structures'}
BLOCK_REPLACE = {'short_grass': 'grass'}
if N < (1, 20):
    BLOCK_REPLACE.update({'bamboo_fence': 'jungle_fence', 'cherry_fence': 'birch_fence', 'cherry_log': 'birch_log',
                          'cherry_leaves': 'birch_leaves', 'cherry_sapling': 'birch_sapling', 'pink_petals': 'air'})
CAVES_AND_CLIFFS = set()
if N < (1, 17):
    BLOCK_REPLACE.update({'dirt_path': 'grass_path', 'powder_snow': 'snow_block', 'water_cauldron': 'cauldron', 'tuff': 'andesite'})
    # Blocks of the later versions that the Caves and Cliffs backport has here, always optional.
    path = os.path.join(ROOT, '../CavesAndCliffsBackport/1.16.5-forge/src/main/resources/assets/cavesandcliffs/blockstates')
    CAVES_AND_CLIFFS = {f[:-5] for f in os.listdir(path)}
# Structure of the older explorer maps (one structure, not a tag); the others do not exist yet.
MAP_STRUCTURES = {'desert_pyramid': 'desert_pyramid', 'jungle_explorer': 'jungle_pyramid', 'jungle_pyramid': 'jungle_pyramid', 'mineshaft': 'mineshaft',
                  'ocean_ruin_warm': 'ocean_ruin', 'woodland_explorer': 'mansion'}
OLD_BIOMES = {'old_growth_birch_forest': 'tall_birch_forest', 'old_growth_pine_taiga': 'giant_tree_taiga',
              'old_growth_spruce_taiga': 'giant_spruce_taiga', 'sparse_jungle': 'jungle_edge', 'windswept_forest': 'wooded_mountains',
              'wooded_badlands': 'wooded_badlands_plateau'}
VANILLA_TAGS = os.path.expanduser('~/.gradle/caches/neoformruntime/artifacts/minecraft_1.21.1_server.jar')
MISSING = {}
MAP_ICONS = {'target_x', 'target_point', 'mansion', 'monument', 'red_x', 'red_marker', 'blue_marker'}
WRAPPED = {'uniform', 'clamped', 'clamped_normal', 'biased_to_bottom', 'trapezoid'}
# Vanilla placed features added after the target version.
MISSING_FEATURES = {'minecraft:ore_diamond_medium'}
UNKNOWN_BIOMES = set() if N >= (1, 20) else {'minecraft:cherry_grove'}
if N < (1, 19):
    UNKNOWN_BIOMES |= {'minecraft:mangrove_swamp', 'minecraft:deep_dark'}


def load(path):
    with open(path, encoding='utf-8') as f:
        return json.load(f)


def save(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf-8') as f:
        json.dump(data, f, indent=2, ensure_ascii=False)
        f.write('\n')


def out_path(rel):
    parts = rel.split('/')
    if parts[0] != 'data':
        return rel
    ns, rest = parts[1], '/'.join(parts[2:])
    ns = {'c': 'forge', 'neoforge': 'forge'}.get(ns, ns)
    rest = re.sub(r'^neoforge/', 'forge/', rest)
    for a, b in DIRS.items():
        if rest.startswith(a + '/'):
            rest = b + rest[len(a):]
            break
    if N < (1, 17):
        # The game of this version would try to read these files itself: common/gen/GenFeatures does.
        rest = re.sub(r'^worldgen/(placed_feature|configured_feature)/', r'gen/\1/', rest)
    if N < (1, 19):
        rest = re.sub(r'^(tags/)?worldgen/structure/', r'\1worldgen/configured_structure_feature/', rest)
    return 'data/%s/%s' % (ns, rest)


def known(kind, value):
    """Whether a vanilla id exists in the target version (only blocks and items are checked)."""
    if not value.startswith('minecraft:'):
        return True
    pool = {'block': BLOCKS, 'item': ITEMS}.get(kind)
    if pool is None:
        return value not in UNKNOWN_BIOMES
    return value[10:] in pool or value == 'minecraft:air'


def vanilla_entries(kind, name):
    """The entries of a 1.21.1 vanilla tag that exist in the target version, without references."""
    out = []
    for v in json.loads(vanilla_server().read('data/minecraft/tags/%s/%s.json' % (kind, name)))['values']:
        v = v['id'] if isinstance(v, dict) else v
        if v.startswith('#'):
            out += vanilla_entries(kind, v[11:])
        elif known(kind, v):
            out.append({'id': v, 'required': False})
        elif v[10:] in CAVES_AND_CLIFFS:
            out.append({'id': 'cavesandcliffs:' + v[10:], 'required': False})
    return out


def tag(kind, data):
    values = []
    for v in data['values']:
        ident = v['id'] if isinstance(v, dict) else v
        if N < (1, 17) and ident.startswith('minecraft:') and kind in ('block', 'item') and not known(kind, ident):
            name = BLOCK_REPLACE.get(ident[10:], ident[10:])
            if name == 'calcite':
                values.append('twentysix:calcite')
            if name in CAVES_AND_CLIFFS:
                values.append({'id': 'cavesandcliffs:' + name, 'required': False})
            elif known(kind, 'minecraft:' + name):
                values.append('minecraft:' + name)
            continue
        if not ident.startswith('#') and not known(kind, ident):
            continue
        if N < (1, 20) and re.search('twentysix:.*(cherry_grove|hanging_sign)', ident):
            continue
        if ident.startswith('#c:'):
            v = {'id': '#forge:' + ident[3:], 'required': False}
        elif ident.startswith('#minecraft:'):
            path = 'data/minecraft/tags/%s/%s.json' % (kind, ident[11:])
            if os.path.exists(os.path.join(SRC, path)) or out_path(path) in names:
                # Always there, so not optional: 1.16.5 drops an optional tag that is loaded later than this one.
                v = ident
            else:
                # The target version does not have this tag: its content is written instead.
                values += [i for i in vanilla_entries(kind, ident[11:]) if i not in values]
                continue
        elif kind not in ('block', 'item') and (ident.startswith('minecraft:') or 'abandoned_camp' in ident):
            v = {'id': ident, 'required': False}
        values.append(v)
    return {'replace': bool(data.get('replace')), 'values': values}


def conditions(data, key):
    if 'neoforge:conditions' in data:
        value = data.pop('neoforge:conditions')
        data = {**data, key: value}
    return data


def calcite_or_none(data):
    """1.16.5: calcite is a block of the mod, and the deepslate recipes need the Caves and Cliffs backport."""
    text = json.dumps(data).replace('{"item": "minecraft:calcite"}', '{"tag": "twentysix:calcite"}').replace('minecraft:calcite', 'twentysix:calcite')
    extra = set()
    for name in set(re.findall(r'"minecraft:(\w+)"', text)):
        if name not in ITEMS and name in CAVES_AND_CLIFFS:
            text = text.replace('"minecraft:%s"' % name, '"cavesandcliffs:%s"' % name)
            extra.add('cavesandcliffs:' + name)
    data = json.loads(text)
    if extra:
        data['conditions'] = data.get('conditions', []) + [{'type': 'forge:item_exists', 'item': i} for i in sorted(extra)]
    return data


def recipe(data):
    data = conditions(data, 'conditions')
    if N < (1, 17):
        data = calcite_or_none(data)
    result = data.get('result')
    if isinstance(result, dict):
        components = result.pop('components', None)
        if data['type'] == 'minecraft:stonecutting':
            data['result'] = result['id']
            data['count'] = result.get('count', 1)
        else:
            data['result'] = {'item': result['id'], 'count': result.get('count', 1)}
        if components:
            assert set(components) == {'minecraft:suspicious_stew_effects'}
            # Saturation (23) for 7 ticks: the old NBT form of the suspicious stew.
            data['result']['nbt'] = '{Effects:[{EffectId:23b,EffectDuration:7}]}'
            if N >= (1, 20):
                data['result']['nbt'] = '{Effects:[{EffectId:23,EffectDuration:7,"forge:effect_id":"minecraft:saturation"}]}'
    return data


def item_predicate(p):
    out = {}
    items = p.get('items')
    if isinstance(items, str):
        if items.startswith('#'):
            out['tag'] = items[1:]
        else:
            out['items'] = [items]
    elif items:
        out['items'] = items
    if N < (1, 17) and 'items' in out:
        if len(out['items']) > 1:
            raise ValueError(p)
        out['item'] = out.pop('items')[0]
    ench = p.get('predicates', {}).get('minecraft:enchantments')
    if ench:
        out['enchantments'] = [{'enchantment': e['enchantments'], 'levels': e.get('levels', {'min': 1})} for e in ench]
    return out


def map_structure(destination):
    name = re.sub(r'^\w+:on_|_maps$', '', destination)
    if name.startswith('abandoned_camp') and 'cherry' not in name:
        return 'twentysix:abandoned_camp'
    return MAP_STRUCTURES.get(name)


def loot(o):
    if isinstance(o, list):
        return [x for x in (loot(v) for v in o) if x is not None]
    if not isinstance(o, dict):
        return o
    if o.get('type') == 'minecraft:item' and not known('item', o.get('name', '')):
        return None
    o = dict(o)
    if N < (1, 17):
        for f in o.get('functions', []):
            if f.get('function') == 'minecraft:exploration_map' and map_structure(f['destination']) is None:
                return None
        if o.get('function') == 'minecraft:set_potion':
            return {'function': 'minecraft:set_nbt', 'tag': '{Potion:"%s"}' % o['id']}
    if N < (1, 20) and o.get('name') == 'twentysix:poplar_hanging_sign':
        o['name'] = 'twentysix:poplar_sign'
    if o.get('function') == 'minecraft:enchanted_count_increase':
        o['function'] = 'minecraft:looting_enchant'
        o.pop('enchantment')
    elif o.get('function') == 'minecraft:exploration_map':
        icon = o['decoration'].split(':')[-1]
        o['decoration'] = icon if icon in MAP_ICONS else 'red_x'
        o['destination'] = o['destination'].replace('minecraft:on_jungle_explorer_maps', 'twentysix:on_jungle_pyramid_maps')
        if N < (1, 17):
            o['destination'] = map_structure(o['destination'])
    elif o.get('function') == 'minecraft:set_name':
        o.pop('target', None)
        o['name'] = {**o['name'], 'italic': False}
    condition = o.get('condition')
    if condition == 'minecraft:match_tool':
        o['predicate'] = item_predicate(o['predicate'])
        return o
    if condition == 'minecraft:location_check':
        biome = o['predicate'].pop('biomes', None)
        if biome in UNKNOWN_BIOMES:
            biome = None
            o['predicate'] = {'dimension': 'minecraft:the_end'}
        if biome and N < (1, 17):
            biome = 'minecraft:' + OLD_BIOMES.get(biome.split(':')[1], biome.split(':')[1]) if biome.startswith('minecraft:') else biome
        if biome:
            o['predicate'] = {**o['predicate'], 'biome': biome}
        return o
    if condition == 'minecraft:any_of' and N < (1, 20):
        o['condition'] = 'minecraft:alternative'
    if condition == 'neoforge:loot_table_id':
        o['condition'] = 'forge:loot_table_id'
    return {k: loot(v) for k, v in o.items()}


def worldgen(o, key=''):
    if isinstance(o, list):
        return [worldgen(v) for v in o]
    if not isinstance(o, dict):
        return o
    kind = str(o.get('type', '')).replace('minecraft:', '')
    if kind in WRAPPED and 'value' not in o:
        numbers = [k for k, v in o.items() if k.startswith(('min', 'max')) and isinstance(v, (int, float))]
        if numbers:
            return {'type': o['type'], 'value': {k: worldgen(v) for k, v in o.items() if k != 'type'}}
    if 'Name' in o and o['Name'].startswith('minecraft:'):
        o = {**o, 'Name': 'minecraft:' + BLOCK_REPLACE.get(o['Name'][10:], o['Name'][10:])}
    return {k: worldgen(v, k) for k, v in o.items()}


def advancement(data):
    text = json.dumps(data)
    data = json.loads(text)
    icon = data['display']['icon']
    data['display']['icon'] = {'item': icon['id']}
    for c in data['criteria'].values():
        item = c.get('conditions', {}).get('item')
        if item:
            c['conditions']['item'] = item_predicate(item)
        blow = c.get('conditions', {}).get('killing_blow')
        if blow and N < (1, 19, 4):
            for t in blow.pop('tags', []):
                blow[t['id'].split(':')[-1]] = t['expected']
    return data


def template(src, dst):
    reader = Reader(gzip.decompress(open(src, 'rb').read()))
    root_tag = reader.take('b')
    root_name = reader.string()
    root = reader.payload(root_tag)
    for palette in palettes(root):
        for index, entry in enumerate(palette):
            name = get(entry, 'Name')[1]
            new = 'minecraft:' + BLOCK_REPLACE.get(name[10:], name[10:]) if name.startswith('minecraft:') else name
            if new.startswith('minecraft:') and new != 'minecraft:air' and new[10:] not in BLOCKS:
                MISSING.setdefault(new, src)
            palette[index] = [(k, t, new if k == 'Name' else v) for k, t, v in entry if new != 'minecraft:air' or k == 'Name']
    for block in get(root, 'blocks')[1][1]:
        for i, (k, t, v) in enumerate(block):
            if k == 'nbt':
                nbt = [(a, b, c) for a, b, c in v if a not in ('components', 'placement_priority', 'selection_priority')]
                block[i] = (k, t, [(a, b, re.sub(r'^minecraft:(\w+)', lambda m: 'minecraft:' + BLOCK_REPLACE.get(m[1], m[1]), c)
                                    if a == 'final_state' else c) for a, b, c in nbt])
    for i, (k, t, v) in enumerate(root):
        if k == 'DataVersion':
            root[i] = (k, t, DATA_VERSION)
    out = bytearray(struct.pack('>b', root_tag))
    write_payload(out, STRING, root_name)
    write_payload(out, root_tag, root)
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    with open(dst, 'wb') as f:
        f.write(gzip.compress(bytes(out), mtime=0))


def convert(rel):
    src = os.path.join(SRC, rel)
    target = out_path(rel)
    dst = os.path.join(DST, target)
    if N < (1, 20) and rel.startswith('data/') and re.search(r'cherry_grove|/trees/cherry|hanging_sign', rel):
        return None
    if rel.endswith('.nbt'):
        return template(src, dst)
    if '/biome_modifier/' in rel and N < (1, 19):
        return None  # common/worldgen/BiomeSpawns
    if not rel.endswith('.json'):
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        return shutil.copyfile(src, dst)
    if N < (1, 17) and (re.search(r'/tags/(worldgen|damage_type)/|/damage_type/|/tags/block/mineable/', rel)
                        or '/worldgen/' in rel and not re.search(r'/(placed_feature|configured_feature|template_pool)/', rel)):
        return None
    if '/data_maps/' in rel or '/jukebox_song/' in rel:
        return None
    data = load(src)
    m = re.match(r'data/\w+/tags/(\w+)/', rel)
    if m:
        data = tag(m[1], data)
    elif '/recipe/' in rel:
        data = recipe(data)
    elif '/loot_table/' in rel or '/loot_modifiers/' in rel:
        data = loot(data)
    elif '/advancement/' in rel:
        data = advancement(data)
    elif '/biome_modifier/' in rel:
        data = conditions(data, 'forge:conditions')
        data['type'] = data['type'].replace('neoforge:', 'forge:')
    elif '/worldgen/' in rel:
        data = worldgen(data)
        if '/biome/' in rel:
            data['features'] = [[f for f in step if f not in MISSING_FEATURES] for step in data['features']]
        if '/biome/' in rel and N < (1, 19, 4):
            snow = data['temperature'] < 0.15
            data['precipitation'] = ('snow' if snow else 'rain') if data.pop('has_precipitation') else 'none'
        if '/template_pool/' in rel and N < (1, 19, 4):
            data['name'] = 'twentysix:' + rel.split('/template_pool/')[1][:-5]
            data.setdefault('fallback', 'minecraft:empty')
            if N < (1, 17):
                text = json.dumps(data).replace('_checked"', '"').replace('minecraft:spruce_on_snow', 'minecraft:spruce_snowy')
                data = json.loads(text)
        if '/biome/' in rel and N < (1, 19):
            data['category'] = 'underground' if rel.endswith('caves.json') else 'forest'
        if '/worldgen/structure/' in rel and N < (1, 19):
            # The village feature is the plain jigsaw structure of this version (on the surface, 80 blocks).
            data = {'type': 'minecraft:village', 'config': {'start_pool': data['start_pool'], 'size': data['size']},
                    'biomes': data['biomes'], 'adapt_noise': data['terrain_adaptation'] != 'none',
                    'spawn_overrides': data['spawn_overrides']}
        if '/structure_set/' in rel and N < (1, 20):
            data['structures'] = [s for s in data['structures'] if 'cherry_grove' not in s['structure']]
    elif rel.startswith('assets/') and '/models/' in rel and data.get('parent') == 'minecraft:item/template_music_disc' and N < (1, 20):
        data['parent'] = 'minecraft:item/generated'
    elif rel.startswith('assets/') and '/models/block/' in rel and N < (1, 19):
        door = re.fullmatch(r'minecraft:block/door_(top|bottom)_(left|right)(_open)?', data.get('parent', ''))
        if door:
            data['parent'] = 'minecraft:block/door_%s%s' % (door[1], '_rh' if (door[2] == 'left') == bool(door[3]) else '')
        data.pop('render_type', None)
        if N < (1, 17):
            data = json.loads(json.dumps(data).replace('minecraft:block/calcite', 'twentysix:block/calcite')
                              .replace('minecraft:block/pointed_dripstone', 'minecraft:block/cross'))
    if N < (1, 17) and '/blockstates/' in rel:
        data = json.loads(json.dumps(data).replace('minecraft:block/calcite', 'twentysix:block/calcite'))
    save(dst, data)
    return dst


def data_maps():
    """NeoForge data maps are applied by code in Forge (common/VanillaMaps)."""
    out = {}
    base = os.path.join(SRC, 'data/neoforge/data_maps')
    out['compostables'] = {k: v['chance'] for k, v in load(base + '/item/compostables.json')['values'].items()}
    out['furnace_fuels'] = {k: v['burn_time'] for k, v in load(base + '/item/furnace_fuels.json')['values'].items()}
    out['parrot_imitations'] = {k: v['sound'] for k, v in load(base + '/entity_type/parrot_imitations.json')['values'].items()}
    save(os.path.join(DST, 'data/twentysix/vanilla_maps.json'), out)


def render_layers():
    """Before 1.19 the models cannot name their render layer: block -> layer, read by common/client/RenderLayers."""
    out = {}
    models = os.path.join(SRC, 'assets/twentysix/models')

    def layer(model):
        while model.startswith('twentysix:'):
            data = load(os.path.join(models, model.split(':')[1] + '.json'))
            if 'render_type' in data:
                return data['render_type'].split(':')[-1]
            model = data.get('parent', '')
        return None

    for path in sorted(glob.glob(os.path.join(SRC, 'assets/twentysix/blockstates/*.json'))):
        found = {layer(m) for m in re.findall(r'"model": *"([^"]+)"', open(path, encoding='utf-8').read())} - {None, 'solid'}
        if found:
            assert len(found) == 1, path
            out[os.path.basename(path)[:-5]] = found.pop()
    save(os.path.join(DST, 'assets/twentysix/render_layers.json'), out)


@functools.lru_cache(None)
def vanilla_server():
    outer = zipfile.ZipFile(VANILLA_TAGS)
    name = 'META-INF/versions/1.21.1/server-1.21.1.jar'
    return zipfile.ZipFile(outer.open(name)) if name in outer.namelist() else outer


def vanilla_tag(name, server):
    path = 'data/minecraft/tags/block/%s.json' % name
    return json.loads(server.read(path))['values'] if path in server.namelist() else None


def gen_tags():
    """Block tags of the world generation files, resolved to blocks: common/gen/Gen reads them before any datapack."""
    server = vanilla_server()

    def resolve(ident):
        ns, name = ident.split(':')
        values = []
        path = os.path.join(SRC, 'data', ns, 'tags/block', name + '.json')
        if os.path.exists(path):
            values += load(path)['values']
        if ns == 'minecraft':
            values += vanilla_tag(name, server) or []
        if not values:
            raise ValueError('Empty block tag ' + ident)
        out = []
        for v in values:
            v = v['id'] if isinstance(v, dict) else v
            if v.startswith('#'):
                out += [] if v.startswith('#c:') else resolve(v[1:])
                continue
            if known('block', v):
                out.append(v)
            else:
                short = BLOCK_REPLACE.get(v[10:], v[10:])
                out += ['minecraft:' + short] if short in BLOCKS else []
                out += ['twentysix:calcite'] if short == 'calcite' else []
                out += ['cavesandcliffs:' + short] if short in CAVES_AND_CLIFFS else []
        return sorted(set(out))

    wanted = {'minecraft:air', 'minecraft:base_stone_overworld'}
    for path in glob.glob(os.path.join(DST, 'data/twentysix/gen/**/*.json'), recursive=True):
        text = open(path, encoding='utf-8').read()
        wanted |= set(re.findall(r'"#([\w:/]+)"', text)) | set(re.findall(r'"tag": *"([\w:/]+)"', text))
    save(os.path.join(DST, 'data/twentysix/gen_tags.json'),
         {t: ['minecraft:air', 'minecraft:cave_air', 'minecraft:void_air'] if t == 'minecraft:air' else resolve(t) for t in sorted(wanted)})


def calcite():
    """The plain calcite block, vanilla since 1.17."""
    ident = 'twentysix:block/calcite'
    save(os.path.join(DST, 'assets/twentysix/blockstates/calcite.json'), {'variants': {'': {'model': ident}}})
    save(os.path.join(DST, 'assets/twentysix/models/block/calcite.json'), {'parent': 'minecraft:block/cube_all', 'textures': {'all': ident}})
    save(os.path.join(DST, 'assets/twentysix/models/item/calcite.json'), {'parent': ident})
    save(os.path.join(DST, 'data/twentysix/loot_tables/blocks/calcite.json'),
         {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'twentysix:calcite'}],
                                                'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
    save(os.path.join(DST, 'data/twentysix/tags/items/calcite.json'),
         {'replace': False, 'values': ['twentysix:calcite', {'id': 'cavesandcliffs:calcite', 'required': False}]})


def tools():
    """The tool is a property of the block before 1.17: block -> tool, applied by common/HarvestTools."""
    out = {'twentysix:calcite': 'pickaxe'}
    for path in glob.glob(os.path.join(SRC, 'data/minecraft/tags/block/mineable/*.json')):
        for v in load(path)['values']:
            v = v['id'] if isinstance(v, dict) else v
            blocks = [v]
            if v.startswith('#twentysix:'):
                blocks = load(os.path.join(SRC, 'data/twentysix/tags/block', v.split(':')[1] + '.json'))['values']
            for b in blocks:
                assert b.startswith('twentysix:'), b
                out[b] = os.path.basename(path)[:-5]
    save(os.path.join(DST, 'data/twentysix/tools.json'), dict(sorted(out.items())))


def main():
    for d in ('assets', 'data'):
        shutil.rmtree(os.path.join(DST, d), ignore_errors=True)
    for folder, _, files in os.walk(SRC):
        for name in files:
            rel = os.path.relpath(os.path.join(folder, name), SRC)
            if rel.startswith(('assets/', 'data/')):
                convert(rel)
    if MISSING:
        raise ValueError('Blocks missing in the templates: %s' % MISSING)
    data_maps()
    discs = {'replace': False, 'values': ['twentysix:music_disc_flurry', 'twentysix:music_disc_bounce']}
    save(os.path.join(DST, 'data/minecraft/tags/items/music_discs.json'), discs)
    save(os.path.join(DST, 'data/minecraft/tags/blocks/air.json'),
         {'replace': False, 'values': ['minecraft:air', 'minecraft:cave_air', 'minecraft:void_air']})
    if N < (1, 19):
        render_layers()
    if N < (1, 17):
        gen_tags()
        calcite()
        tools()
    if N >= (1, 17):
        save(os.path.join(DST, out_path('data/twentysix/tags/worldgen/structure/on_jungle_pyramid_maps.json')),
             {'replace': False, 'values': ['minecraft:jungle_pyramid']})
    if N < (1, 19, 3):
        # Particles without sprites need a (empty) description file here.
        for name in ('noxious_gas_cloud', 'geyser'):
            save(os.path.join(DST, 'assets/twentysix/particles', name + '.json'), {})
    overlay = os.path.join(HERE, 'overlay', V)
    if os.path.isdir(overlay):
        shutil.copytree(overlay, DST, dirs_exist_ok=True)


main()

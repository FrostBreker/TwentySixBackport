#!/usr/bin/env python3
"""
Converts the 26.x vanilla reference data (vanilla_reference/26.4.1, local only, never shipped)
into TwentySixBackport resources for one target version.

Usage: python3 -I tools/convert26.py <module> [<module> ...]
Modules: deepfreeze, chaoscubed, wildernessbound, tinytakeover (see tools/modules/*.py).

What it writes:
- common-resources/assets/twentysix/: textures, sounds (OGG + sounds.json), lang (en_us, fr_fr)
- 1.21.1-neoforge/src/main/resources/: blockstates, block/item models, recipes, loot tables

Assets (textures, sounds, models) are copied like the rest of the ecosystem does; recipes and
loot tables are rebuilt in the 1.21.1 format from the 26.x description, not copied.
The script is idempotent: it rewrites the files it owns and leaves the others alone.
"""
import json
import os
import shutil
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
REF = os.path.join(ROOT, 'vanilla_reference', '26.4.1')
COMMON = os.path.join(ROOT, 'common-resources', 'assets', 'twentysix')
TARGET = os.path.join(ROOT, '1.21.1-neoforge', 'src', 'main', 'resources')
MODID = 'twentysix'

sys.path.insert(0, os.path.join(ROOT, 'tools'))


# ---------------------------------------------------------------------------- helpers

def load(path):
    with open(path, encoding='utf-8') as f:
        return json.load(f)


def save(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf-8') as f:
        json.dump(data, f, indent=2, ensure_ascii=False)
        f.write('\n')


def ref(*parts):
    return os.path.join(REF, *parts)


class Module:
    """Description of one drop module: which IDs and assets belong to the mod."""

    def __init__(self, name, feature, blocks=(), items=(), textures=(), sound_events=(),
                 sound_dirs=(), lang_keys=None, extra_models=(), recipes=(), loot_blocks=(),
                 model_overrides=None, item_models=None, keep_vanilla=()):
        self.name = name
        self.feature = feature  # FrostBackportLib feature id gating the recipes
        self.blocks = list(blocks)
        self.items = list(items)
        self.textures = list(textures)
        self.sound_events = list(sound_events)
        self.sound_dirs = list(sound_dirs)
        self.lang_keys = lang_keys
        self.extra_models = list(extra_models)
        self.recipes = list(recipes)
        self.loot_blocks = dict(loot_blocks)
        self.model_overrides = model_overrides or {}
        self.item_models = item_models or {}
        self.keep_vanilla = set(keep_vanilla)
        self.lang_ids = set(self.blocks) | set(self.items)
        self.lang_prefixes = ()
        self.own_models = set()
        self.sound_fallbacks = {}

    def keep_lang(self, key):
        return key.startswith(self.lang_prefixes)

    @property
    def ids(self):
        return set(self.blocks) | set(self.items)


# Vanilla ids renamed after 1.21.1 (26.x name -> 1.21.1 name).
RENAMED_26 = {'minecraft:iron_chain': 'minecraft:chain'}


def ns(module, value):
    """minecraft:x -> twentysix:x when x is mod content."""
    if not isinstance(value, str):
        return value
    tag = value.startswith('#')
    v = value[1:] if tag else value
    v = RENAMED_26.get(v, v)
    if v.startswith('minecraft:'):
        path = v[len('minecraft:'):]
        if path in module.ids and path not in module.keep_vanilla:
            v = MODID + ':' + path
    elif ':' not in v and v in module.ids:
        v = MODID + ':' + v
    return ('#' if tag else '') + v


def tex_ns(module, value):
    """minecraft:block/x -> twentysix:block/x when the texture or model is shipped by the mod."""
    if not isinstance(value, str) or value.startswith('#'):
        return value
    if ':' not in value:
        value = 'minecraft:' + value
    if not value.startswith('minecraft:'):
        return value
    path = value[len('minecraft:'):]
    if path in module.textures or path in module.own_models:
        return MODID + ':' + path
    return value


# ---------------------------------------------------------------------------- assets

def copy_textures(module):
    for t in module.textures:
        src = ref('assets', 'minecraft', 'textures', t + '.png')
        dst = os.path.join(COMMON, 'textures', t + '.png')
        if not os.path.exists(src):
            raise SystemExit('missing texture ' + src)
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        shutil.copyfile(src, dst)
        meta = src + '.mcmeta'
        if os.path.exists(meta):
            data = load(meta)
            # 26.x-only keys (mipmap_strategy…) are unknown to 1.21.1: keep animation only.
            data = {k: v for k, v in data.items() if k == 'animation'}
            if data:
                save(dst + '.mcmeta', data)


def sound_file_exists_in_ref(name):
    return os.path.exists(ref('assets', 'minecraft', 'sounds', name + '.ogg'))


def gen_sounds(module):
    vanilla = load(ref('assets', 'minecraft', 'sounds.json'))
    path = os.path.join(COMMON, 'sounds.json')
    out = load(path) if os.path.exists(path) else {}
    for event in module.sound_events:
        entry = json.loads(json.dumps(vanilla[event]))
        sounds = []
        for s in entry['sounds']:
            obj = {'name': s} if isinstance(s, str) else dict(s)
            name = obj['name']
            if obj.get('type') == 'event':
                # Points to another event: a mod event of this module, or a vanilla one.
                obj['name'] = (MODID + ':' + name) if name in module.sound_events else 'minecraft:' + name
            elif sound_file_exists_in_ref(name):
                obj['name'] = MODID + ':' + name
                copy_sound(name)
            elif sound_in_vanilla_1211(name):
                obj['name'] = 'minecraft:' + name  # file already in 1.21.1
            elif name in module.sound_fallbacks:
                print('  sound %s not available: using minecraft:%s' % (name, module.sound_fallbacks[name]))
                obj['name'] = 'minecraft:' + module.sound_fallbacks[name]
            else:
                raise SystemExit('sound file missing everywhere: ' + name)
            sounds.append(obj if len(obj) > 1 else obj['name'])
        entry['sounds'] = sounds
        out[event] = entry
    save(path, dict(sorted(out.items())))


_SOUND_INDEX = None


def sound_in_vanilla_1211(name):
    global _SOUND_INDEX
    if _SOUND_INDEX is None:
        idx = os.path.expanduser('~/.gradle/caches/neoformruntime/assets/indexes/17.json')
        _SOUND_INDEX = set(load(idx)['objects'])
    return 'minecraft/sounds/' + name + '.ogg' in _SOUND_INDEX


def copy_sound(name):
    src = ref('assets', 'minecraft', 'sounds', name + '.ogg')
    dst = os.path.join(COMMON, 'sounds', name + '.ogg')
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    shutil.copyfile(src, dst)


def gen_lang(module):
    for lang in ('en_us', 'fr_fr'):
        keys = load(ref(module.lang_keys.replace('<lang>', lang)))
        path = os.path.join(COMMON, 'lang', lang + '.json')
        out = load(path) if os.path.exists(path) else {}
        for k, v in keys.items():
            nk = rename_lang_key(module, k)
            if nk is not None:
                out[nk] = v
        out.update(module_lang_extra(module, lang))
        save(path, dict(sorted(out.items())))


def rename_lang_key(module, key):
    parts = key.split('.')
    if len(parts) >= 3 and parts[1] == 'minecraft':
        kind, path = parts[0], '.'.join(parts[2:])
        base = path.split('.')[0]
        if kind in ('block', 'item', 'entity', 'effect', 'biome', 'jukebox_song') and base in module.lang_ids:
            return '.'.join([kind, MODID] + parts[2:])
        if kind == 'item' and parts[2] in ('potion', 'splash_potion', 'lingering_potion', 'tipped_arrow'):
            return key  # potion keys are built from the potion name without its domain
        return None
    if key.startswith(('subtitles.', 'advancements.', 'death.')):
        return key if module.keep_lang(key) else None
    return None


# ---------------------------------------------------------------------------- models

def convert_model_json(module, data):
    data = json.loads(json.dumps(data))
    if 'parent' in data:
        data['parent'] = tex_ns(module, data['parent'])
    if 'textures' in data:
        data['textures'] = {k: tex_ns(module, v) for k, v in data['textures'].items()}
    for element in data.get('elements', []):
        # 26.x shade_direction_override does not exist in 1.21.1 (only the "shade" boolean).
        element.pop('shade_direction_override', None)
    return data


def with_render_type(module, name, data):
    """1.21.1 has no automatic render layer from texture alpha: NeoForge reads render_type in the model."""
    for prefix, render_type in getattr(module, 'render_types', {}).items():
        if name.startswith(prefix):
            data = dict(data)
            data['render_type'] = render_type
            break
    return data


def convert_blockstate_json(module, data):
    text = json.dumps(data)
    for m in sorted(module.own_models, key=len, reverse=True):
        text = text.replace('"minecraft:' + m + '"', '"' + MODID + ':' + m + '"')
    return json.loads(text)


def gen_block_assets(module):
    for block in module.blocks:
        if block in getattr(module, 'sign_blocks', ()):
            continue
        bs = load(ref('assets', 'minecraft', 'blockstates', block + '.json'))
        save(os.path.join(TARGET, 'assets', MODID, 'blockstates', block + '.json'),
             convert_blockstate_json(module, bs))
    for m in module.own_models:
        if m in module.model_overrides:
            data = module.model_overrides[m]
        else:
            data = convert_model_json(module, load(ref('assets', 'minecraft', 'models', m + '.json')))
        save(os.path.join(TARGET, 'assets', MODID, 'models', m + '.json'), with_render_type(module, m, data))
    # 26.x item definitions (assets/minecraft/items) do not exist in 1.21.1: write models/item.
    for item in module.blocks + module.items:
        if item in module.item_models:
            model = module.item_models[item]
            if model is None:
                continue
        else:
            definition = load(ref('assets', 'minecraft', 'items', item + '.json'))['model']
            if definition.get('type') != 'minecraft:model':
                raise SystemExit('item definition needs a manual model: ' + item)
            target = definition['model']
            if target.startswith('minecraft:item/'):
                model = convert_model_json(module, load(ref('assets', 'minecraft', 'models', target[len('minecraft:'):] + '.json')))
            else:
                model = {'parent': tex_ns(module, target)}
        save(os.path.join(TARGET, 'assets', MODID, 'models', 'item', item + '.json'), model)


# ---------------------------------------------------------------------------- recipes

def ingredient(module, value):
    if isinstance(value, list):
        return [ingredient(module, v) for v in value]
    v = ns(module, value)
    if v.startswith('#'):
        return {'tag': v[1:]}
    return {'item': v}


def result(module, value):
    out = {'id': ns(module, value['id'])}
    if value.get('count', 1) != 1:
        out['count'] = value['count']
    return out


def conditions(module):
    return [{'type': 'frostbackport:feature_enabled', 'feature': module.feature}]


def convert_recipe(module, data):
    t = data['type']
    if t == 'minecraft:crafting_shaped':
        out = {'type': t, 'category': data.get('category', 'misc'),
               'key': {k: ingredient(module, v) for k, v in data['key'].items()},
               'pattern': data['pattern'], 'result': result(module, data['result'])}
        if 'group' in data:
            out['group'] = data['group']
    elif t == 'minecraft:crafting_shapeless':
        out = {'type': t, 'category': data.get('category', 'misc'),
               'ingredients': [ingredient(module, v) for v in data['ingredients']],
               'result': result(module, data['result'])}
        if 'group' in data:
            out['group'] = data['group']
    elif t == 'minecraft:stonecutting':
        out = {'type': t, 'ingredient': ingredient(module, data['ingredient']),
               'result': result(module, data['result'])}
        out['result'].setdefault('count', 1)
    elif t in ('minecraft:smelting', 'minecraft:blasting', 'minecraft:smoking', 'minecraft:campfire_cooking'):
        out = {'type': t, 'category': data.get('category', 'misc'),
               'ingredient': ingredient(module, data['ingredient']),
               'result': result(module, data['result']),
               'experience': data.get('experience', 0.0), 'cookingtime': data.get('cookingtime', 200)}
    else:
        raise SystemExit('unsupported recipe type ' + t)
    out['neoforge:conditions'] = conditions(module)
    return out


def gen_recipes(module):
    for name in module.recipes:
        data = load(ref('data', 'minecraft', 'recipe', name + '.json'))
        save(os.path.join(TARGET, 'data', MODID, 'recipe', name + '.json'), convert_recipe(module, data))


# ---------------------------------------------------------------------------- loot tables

def loot_self(block):
    return {'type': 'minecraft:block', 'pools': [{
        'bonus_rolls': 0.0, 'rolls': 1.0,
        'conditions': [{'condition': 'minecraft:survives_explosion'}],
        'entries': [{'type': 'minecraft:item', 'name': MODID + ':' + block}]}],
        'random_sequence': MODID + ':blocks/' + block}


def loot_slab(block):
    return {'type': 'minecraft:block', 'pools': [{
        'bonus_rolls': 0.0, 'rolls': 1.0,
        'entries': [{'type': 'minecraft:item', 'name': MODID + ':' + block, 'functions': [
            {'function': 'minecraft:set_count', 'add': False, 'count': 2.0, 'conditions': [{
                'condition': 'minecraft:block_state_property', 'block': MODID + ':' + block,
                'properties': {'type': 'double'}}]},
            {'function': 'minecraft:explosion_decay'}]}]}],
        'random_sequence': MODID + ':blocks/' + block}


def loot_silk_touch(block):
    return {'type': 'minecraft:block', 'pools': [{
        'bonus_rolls': 0.0, 'rolls': 1.0,
        'conditions': [{'condition': 'minecraft:match_tool', 'predicate': {'predicates': {
            'minecraft:enchantments': [{'enchantments': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}}],
        'entries': [{'type': 'minecraft:item', 'name': MODID + ':' + block}]}],
        'random_sequence': MODID + ':blocks/' + block}


LOOT_KINDS = {'self': loot_self, 'slab': loot_slab, 'silk_touch': loot_silk_touch}


def gen_loot(module):
    for block, kind in module.loot_blocks.items():
        if isinstance(kind, dict):
            data = kind
        else:
            data = LOOT_KINDS[kind](block)
        save(os.path.join(TARGET, 'data', MODID, 'loot_table', 'blocks', block + '.json'), data)


# ---------------------------------------------------------------------------- tags

def gen_tags(module):
    """module.tags: {'<namespace>:<registry>/<path>': [values]}; 1.21 singular folders (block, item, entity_type)."""
    for key, values in getattr(module, 'tags', {}).items():
        namespace, rest = key.split(':', 1)
        registry, path = rest.split('/', 1)
        vals = []
        for v in values:
            optional = v.endswith('?')
            v = ns(module, v.rstrip('?'))
            vals.append({'id': v, 'required': False} if optional else v)
        # Several modules add to the same tag (mineable/pickaxe, speleothems…): merge with the file.
        dest = os.path.join(TARGET, 'data', namespace, 'tags', registry, path + '.json')
        if os.path.exists(dest):
            merged = load(dest)['values']
            for v in vals:
                if v not in merged:
                    merged.append(v)
            vals = merged
        save(dest, {'replace': False, 'values': vals})


# ---------------------------------------------------------------------------- discovery

_VANILLA_1211 = None


def vanilla_1211_names():
    """Asset paths present in vanilla 1.21.1 (read from the NeoForge resources jar of a local build)."""
    global _VANILLA_1211
    if _VANILLA_1211 is None:
        import glob
        import zipfile
        jars = glob.glob(os.path.join(ROOT, '1.21.1-neoforge', 'build', 'moddev', 'artifacts', '*client-extra*.jar'))
        jars += glob.glob(os.path.join(ROOT, '..', 'FrostBackportLib', '1.21.1-neoforge', 'build', 'moddev', 'artifacts', '*client-extra*.jar'))
        if not jars:
            raise SystemExit('run a 1.21.1 Gradle build first: the vanilla 1.21.1 resources jar is needed')
        with zipfile.ZipFile(jars[0]) as z:
            _VANILLA_1211 = set(z.namelist())
    return _VANILLA_1211


def in_vanilla_1211(kind, path):
    return 'assets/minecraft/' + kind + '/' + path + ('.png' if kind == 'textures' else '.json') in vanilla_1211_names()


def discover(module):
    """Models referenced by the module's blockstates and item definitions (and their parents)
    that vanilla 1.21.1 does not have, and the textures they use that 1.21.1 does not have."""
    todo = []
    for block in module.blocks:
        if block in getattr(module, 'sign_blocks', ()):
            continue  # 26.x block-model signs: the module writes the 1.21.1 assets
        bs = load(ref('assets', 'minecraft', 'blockstates', block + '.json'))
        collect_models(bs, todo)
    for item in module.blocks + module.items:
        if item in module.item_models:
            continue
        p = ref('assets', 'minecraft', 'items', item + '.json')
        if os.path.exists(p):
            collect_models(load(p), todo)
    todo += list(module.extra_models)
    seen = set()
    while todo:
        m = todo.pop()
        if m in seen or m.startswith('builtin/') or m in ('item/generated', 'item/handheld'):
            continue
        if m in module.model_overrides:
            seen.add(m)
            continue
        if in_vanilla_1211('models', m) and m not in module.extra_models:
            continue
        seen.add(m)
        data = load(ref('assets', 'minecraft', 'models', m + '.json'))
        if 'parent' in data:
            todo.append(data['parent'].replace('minecraft:', ''))
        for t in data.get('textures', {}).values():
            if t.startswith('minecraft:') or ':' not in t and not t.startswith('#'):
                tp = t.replace('minecraft:', '')
                if not in_vanilla_1211('textures', tp) and tp not in module.textures:
                    module.textures.append(tp)
    module.own_models = seen


def collect_models(node, out):
    if isinstance(node, dict):
        for k, v in node.items():
            if k == 'model' and isinstance(v, str):
                out.append(v.replace('minecraft:', ''))
            else:
                collect_models(v, out)
    elif isinstance(node, list):
        for v in node:
            collect_models(v, out)


# ---------------------------------------------------------------------------- main

def run(module):
    discover(module)
    copy_textures(module)
    gen_sounds(module)
    gen_lang(module)
    gen_block_assets(module)
    gen_recipes(module)
    gen_loot(module)
    gen_tags(module)
    gen_particles(module)
    gen_extra_loot(module)
    gen_data_files(module)
    gen_worldgen(module)
    gen_vanilla_assets(module)
    if hasattr(module, 'after'):
        module.after(globals())
    print(module.name + ': ok')


def gen_particles(module):
    """Particle definitions (textures renamed to the twentysix namespace)."""
    for name in getattr(module, 'particles', ()):
        data = load(ref('assets', 'minecraft', 'particles', name + '.json'))
        # Particle textures are relative to textures/particle/.
        data['textures'] = [MODID + ':' + t.split(':', 1)[-1]
                            if 'particle/' + t.split(':', 1)[-1] in module.textures else t
                            for t in data['textures']]
        save(os.path.join(TARGET, 'assets', MODID, 'particles', name + '.json'), data)


def convert_loot_26(module, node):
    """26.x loot JSON to 1.21.1: "modifier" lists become "functions", their "type" becomes "function"."""
    if isinstance(node, list):
        return [convert_loot_26(module, n) for n in node]
    if not isinstance(node, dict):
        return ns(module, node)
    out = {}
    for k, v in node.items():
        if k == 'modifier':
            out['functions'] = [dict({'function': ns(module, f['type'])},
                                     **{fk: convert_loot_26(module, fv) for fk, fv in f.items() if fk != 'type'})
                                for f in v]
        elif k == 'random_sequence':
            out[k] = ns(module, v)
        else:
            out[k] = convert_loot_26(module, v)
    return out


def gen_extra_loot(module):
    """module.extra_loot: 26.x loot tables (path under loot_table) converted to the twentysix namespace."""
    for path in getattr(module, 'extra_loot', ()):
        data = convert_loot_26(module, load(ref('data', 'minecraft', 'loot_table', path + '.json')))
        data['random_sequence'] = MODID + ':' + path
        save(os.path.join(TARGET, 'data', MODID, 'loot_table', path + '.json'), data)


def gen_data_files(module):
    """module.data_files: {'<namespace>/<path>': json} written as-is under data/ (hand-made 1.21.1 data)."""
    for path, data in getattr(module, 'data_files', {}).items():
        save(os.path.join(TARGET, 'data', path + '.json'), data)


# ---------------------------------------------------------------------------- worldgen (26.x -> 1.21.1)

STATE_FIELDS = ('base_block', 'pointed_block', 'state')
PROVIDER_FIELDS = ('fill_block', 'surface_block', 'to_place', 'fluid', 'barrier', 'root_state_provider',
                   'hanging_root_state_provider')


def wg_state(module, value):
    """26.x block state ("id"/"properties" or a bare id) -> 1.21.1 ("Name"/"Properties")."""
    if isinstance(value, str):
        return {'Name': ns(module, value)}
    out = {'Name': ns(module, value['id'])}
    if value.get('properties'):
        out['Properties'] = value['properties']
    return out


def wg_id(module, value):
    """Ids of features, tags and blocks: the module's renames first, then ns()."""
    if not isinstance(value, str):
        return value
    tag = value.startswith('#')
    v = value[1:] if tag else value
    v = module.worldgen_ids.get(v, v)
    return ('#' if tag else '') + ns(module, v)


def wg_node(module, node):
    if isinstance(node, list):
        return [wg_node(module, n) for n in node]
    if not isinstance(node, dict):
        return wg_id(module, node) if isinstance(node, str) else node
    replaced = module.worldgen_replace.get(json.dumps(node, sort_keys=True))
    if replaced is not None:
        return replaced
    out = {}
    for key, value in node.items():
        if key in STATE_FIELDS:
            out[key] = wg_state(module, value)
        elif key in PROVIDER_FIELDS:
            out[key] = {'type': 'minecraft:simple_state_provider', 'state': wg_state(module, value)}
        elif key == 'feature' and isinstance(value, dict) and 'type' in value:
            out[key] = wg_configured(module, value)
        else:
            out[key] = wg_node(module, value)
    kind = out.get('type')
    # int provider "trapezoid" (min/max/plateau) is new; the height provider of the same name exists in 1.21.1
    if kind == 'minecraft:trapezoid' and 'min' in out:
        out['type'] = MODID + ':trapezoid'
    if kind == 'minecraft:offset':
        return wg_offset(out)
    if out.get('predicate_type') in ('minecraft:height_match', 'minecraft:any_of', 'minecraft:all_of'):
        out['predicate_type'] = MODID + ':' + out['predicate_type'].split(':')[1]
    return out


def wg_offset(node):
    """26.x offset (x, y, z providers) -> 1.21.1 random_offset (one xz provider, sampled for x then z)."""
    x, y, z = node['x'], node['y'], node['z']
    if x != z:
        raise ValueError('offset with different x and z: %r' % node)
    return {'type': 'minecraft:random_offset', 'xz_spread': x, 'y_spread': y}


def wg_weighted_selector(module, data):
    """26.x weighted_random_selector -> 1.21.1 random_selector with the same probabilities (sequential chances)."""
    entries = data['features']
    remaining = float(sum(e['weight'] for e in entries))
    features = []
    for e in entries[:-1]:
        features.append({'feature': wg_node(module, e['data']), 'chance': e['weight'] / remaining})
        remaining -= e['weight']
    return {'type': 'minecraft:random_selector',
            'config': {'features': features, 'default': wg_node(module, entries[-1]['data'])}}


def wg_configured(module, data):
    """26.x feature record (inline config) -> 1.21.1 configured feature {type, config}."""
    kind = data['type']
    if kind == 'minecraft:weighted_random_selector':
        return wg_weighted_selector(module, data)
    config = {k: v for k, v in data.items() if k != 'type'}
    kind = module.worldgen_types.get(kind, kind)
    return {'type': kind, 'config': wg_node(module, config)}


def gen_worldgen(module):
    """module.worldgen_features / worldgen_placed: 26.4.1 worldgen files rewritten under data/twentysix/worldgen."""
    if not hasattr(module, 'worldgen_features'):
        return
    for name in module.worldgen_features:
        data = load(ref('data', 'minecraft', 'worldgen', 'feature', name + '.json'))
        save(os.path.join(TARGET, 'data', MODID, 'worldgen', 'configured_feature', name + '.json'),
             wg_configured(module, data))
    for name in module.worldgen_placed:
        data = load(ref('data', 'minecraft', 'worldgen', 'placed_feature', name + '.json'))
        save(os.path.join(TARGET, 'data', MODID, 'worldgen', 'placed_feature', name + '.json'),
             wg_node(module, data))


def gen_vanilla_assets(module):
    """module.vanilla_assets: 26.4.1 files that replace vanilla assets (common-resources/assets/minecraft)."""
    for path in getattr(module, 'vanilla_assets', ()):
        dest = os.path.join(ROOT, 'common-resources', 'assets', 'minecraft', path)
        os.makedirs(os.path.dirname(dest), exist_ok=True)
        shutil.copyfile(ref('assets', 'minecraft', path), dest)


def module_lang_extra(module, lang):
    return getattr(module, 'lang_extra', {}).get(lang, {})


def main(argv):
    import importlib
    for name in argv or ['deepfreeze']:
        mod = importlib.import_module('modules.' + name)
        run(mod.MODULE)


if __name__ == '__main__':
    main(sys.argv[1:])

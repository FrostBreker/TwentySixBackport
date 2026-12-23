#!/usr/bin/env python3
"""Generates the 1.12.2 resources from the 1.16.5 ones (run tools/downport.py 1.16.5 first).

Assets get the 1.12 formats (models, blockstates, .lang files, recipes, loot tables, advancements). The world
generation files keep the 1.16 block names: the mod reads them through data/twentysix/flattening.json.
"""
import json
import os
import re
import shutil
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, '1.16.5-forge/src/main/resources')
DST = os.path.join(ROOT, '1.12.2-forge/src/main/resources')
A, D = 'assets/twentysix/', 'data/twentysix/'
FLAT = json.load(open(os.path.join(ROOT, 'tools/flattening_1122.json')))
VANILLA = zipfile.ZipFile(os.path.expanduser('~/.gradle/caches/forge_gradle/minecraft_repo/versions/1.16.5/client-extra.jar'))
ORE_TAGS = {'twentysix:mushrooms': 'twentysixMushroom', 'twentysix:metal_nuggets': 'twentysixMetalNugget',
            'twentysix:calcite': 'twentysixCalcite', 'twentysix:poplar_logs': 'twentysixPoplarLog'}
PARENTS = {'slab': 'half_slab', 'slab_top': 'upper_slab', 'template_fence_gate': 'fence_gate_closed',
           'template_fence_gate_open': 'fence_gate_open', 'template_fence_gate_wall': 'wall_gate_closed',
           'template_fence_gate_wall_open': 'wall_gate_open', 'template_orientable_trapdoor_bottom': 'trapdoor_bottom',
           'template_orientable_trapdoor_open': 'trapdoor_open', 'template_orientable_trapdoor_top': 'trapdoor_top',
           'template_wall_post': 'wall_post', 'template_wall_side': 'wall_side', 'template_wall_side_tall': 'wall_side',
           'cube_column_horizontal': 'cube_column'}


def read(path):
    return json.load(open(os.path.join(SRC, path)))


def write(path, data):
    path = os.path.join(DST, path)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w') as f:
        json.dump(data, f, indent=2, ensure_ascii=False)
        f.write('\n')


def names(path):
    out = []
    for base, _, files in os.walk(os.path.join(SRC, path)):
        out += [os.path.relpath(os.path.join(base, f), os.path.join(SRC, path)) for f in files if f.endswith('.json')]
    return sorted(out)


def texture(name):
    m = re.match(r'minecraft:block/(.+)_(wool|concrete)$', name)
    if not m:
        return name
    color = 'silver' if m[1] == 'light_gray' else m[1]
    return 'blocks/' + ('wool_colored_' if m[2] == 'wool' else 'concrete_') + color


def models():
    for n in names(A + 'models'):
        m = read(A + 'models/' + n)
        p = m.get('parent', '')
        if p.startswith('minecraft:block/'):
            p = p[len('minecraft:block/'):]
            m['parent'] = 'block/' + PARENTS.get(p, p)
        elif p.startswith('minecraft:'):
            m['parent'] = p[len('minecraft:'):]
        if 'textures' in m:
            m['textures'] = {k: texture(v) for k, v in m['textures'].items()}
        write(A + 'models/' + n, m)


def apply_model(v):
    if isinstance(v, list):
        return [apply_model(x) for x in v]
    v = dict(v)
    v['model'] = v['model'].replace(':block/', ':').replace('minecraft:', '')
    return v


def blockstates():
    for n in names(A + 'blockstates'):
        s = read(A + 'blockstates/' + n)
        if 'multipart' in s:
            seen, parts = [], []
            for part in s['multipart']:
                part = {'apply': apply_model(part['apply']), **({'when': part['when']} if 'when' in part else {})}
                for k, v in part.get('when', {}).items():
                    part['when'][k] = 'true' if v in ('low', 'tall') else v
                key = json.dumps([part.get('when')], sort_keys=True)
                if key in seen:
                    continue
                seen.append(key)
                parts.append(part)
            write(A + 'blockstates/' + n, {'multipart': parts})
            continue
        out = {}
        for k, v in s['variants'].items():
            p = dict(x.split('=') for x in k.split(',') if x)
            if 'face' in p:
                face = p.pop('face')
                if face != 'wall':
                    p['facing'] = 'up' if face == 'floor' else 'down'
            out.setdefault(','.join(f'{a}={b}' for a, b in sorted(p.items())) or 'normal', apply_model(v))
        # The vanilla models of the light gray wool and concrete are named after silver here.
        text = re.sub(r'"(?:minecraft:)?(?:block/)?light_gray_(wool|concrete)"', r'"silver_\1"', json.dumps({'variants': out}))
        write(A + 'blockstates/' + n, json.loads(text))


def lang():
    for code in ('en_us', 'fr_fr'):
        src = json.load(open(os.path.join(ROOT, 'common-resources', A, 'lang', code + '.json')))
        lines = []
        for k, v in src.items():
            if re.match(r'(block|item|entity)\.twentysix\.[^.]+$', k):
                kind, _, name = k.split('.')
                if name in ('poplar_door', 'poplar_sign') and kind == 'block':
                    lines.append('item.twentysix.' + name + '.name=' + v)
                k = {'block': 'tile', 'item': 'item', 'entity': 'entity'}[kind] + '.twentysix.' + name + '.name'
            # item.minecraft.potion.effect.x: this version has no item.minecraft prefix.
            k = re.sub(r'^item\.minecraft\.((?:splash_|lingering_)?potion|tipped_arrow)\.effect\.', r'\1.effect.', k)
            lines.append(k + '=' + v.replace('\n', '\\n'))
        path = os.path.join(DST, A, 'lang', code + '.lang')
        os.makedirs(os.path.dirname(path), exist_ok=True)
        open(path, 'w', encoding='utf8').write('\n'.join(lines) + '\n')


def item(name):
    """(old name, data) of a 1.16 item."""
    if name.startswith('minecraft:') and name in FLAT['items']:
        return FLAT['items'][name]
    return [name, 0]


def ingredient(x):
    if isinstance(x, list):
        return [ingredient(i) for i in x]
    if 'tag' in x:
        return {'type': 'forge:ore_dict', 'ore': ORE_TAGS[x['tag']]}
    m = re.match(r'minecraft:(\w+)_dye$', x['item'])
    if m:
        w = m[1].split('_')
        return {'type': 'forge:ore_dict', 'ore': 'dye' + ''.join(p.capitalize() for p in w)}
    n, d = item(x['item'])
    return {'item': n, 'data': d}


def recipes():
    for n in names(D + 'recipes'):
        r = read(D + 'recipes/' + n)
        if not r['type'].startswith('minecraft:crafting') or 'suspicious_stew' in json.dumps(r):
            continue
        res, d = item(r['result']['item'])
        out = {'type': r['type'], 'conditions': r.get('conditions', []), 'result': {'item': res, 'data': d, 'count': r['result'].get('count', 1)}}
        if 'group' in r:
            out['group'] = r['group'] if ':' in r['group'] else 'twentysix:' + r['group']
        if 'key' in r:
            out['pattern'] = r['pattern']
            out['key'] = {k: ingredient(v) for k, v in r['key'].items()}
        else:
            out['ingredients'] = [ingredient(v) for v in r['ingredients']]
        write(A + 'recipes/' + n, out)


def amount(v):
    return {'min': v['min'], 'max': v['max']} if isinstance(v, dict) else v


# Treasure map -> structure of 1.12 or variant of camp. Those of the 1.21.1 table that 1.16.5 leaves out are added by loot().
MAPS = {'buried_mineshaft': 'Mineshaft', 'desert_pyramid': 'desert_pyramid', 'jungle_pyramid': 'jungle_pyramid', 'woodland_mansion': 'Mansion',
        'birch_forest_camp': 'camp/birch_forest', 'dappled_forest_camp': 'camp/dappled_forest', 'flower_forest_camp': 'camp/flower_forest',
        'swamp_camp': 'camp/swamp', 'windswept_forest_camp': 'camp/windswept_forest'}


def loot():
    for sub in ('chests', 'barrels', 'entities'):
        for n in names(D + 'loot_tables/' + sub):
            t = read(D + 'loot_tables/' + sub + '/' + n)
            pools = []
            for i, p in enumerate(t.get('pools', [])):
                entries = []
                for e in p['entries']:
                    found = re.search(r'filled_map\.twentysix\.(\w+)_map', json.dumps(e))
                    if found:
                        if found[1] in MAPS:
                            entries.append({'type': 'item', 'name': 'minecraft:map', 'weight': e.get('weight', 1), 'entryName': found[1],
                                            'functions': [{'function': 'twentysix:treasure_map', 'destination': MAPS[found[1]], 'name': found[0]}]})
                        continue
                    name, data = item(e['name'])
                    functions = []
                    for f in e.get('functions', []):
                        kind = f['function'].split(':')[1]
                        if kind == 'set_count':
                            functions.append({'function': 'set_count', 'count': amount(f['count'])})
                        elif kind == 'looting_enchant':
                            functions.append({'function': 'looting_enchant', 'count': amount(f['count'])})
                        elif kind == 'set_nbt':
                            functions.append({'function': 'set_nbt', 'tag': f['tag']})
                    if data:
                        functions.append({'function': 'set_data', 'data': data})
                    out = {'type': 'item', 'name': name, 'weight': e.get('weight', 1), 'entryName': f'{name}#{len(entries)}'}
                    if functions:
                        out['functions'] = functions
                    entries.append(out)
                if entries:
                    pools.append({'name': f'pool{i}', 'rolls': amount(p['rolls']), 'entries': entries})
            write(A + 'loot_tables/' + sub + '/' + n, {'pools': pools})


def advancements():
    """The criteria are granted by the mod: 1.12 has no matching trigger."""
    for n in names(D + 'advancements'):
        a = read(D + 'advancements/' + n)
        parent = {'minecraft:adventure/kill_a_mob': 'minecraft:adventure/kill_a_mob', 'minecraft:husbandry/root': 'minecraft:husbandry/root'}[a['parent']]
        write(A + 'advancements/' + n, {'parent': parent, 'display': a['display'], 'criteria': {'done': {'trigger': 'minecraft:impossible'}}})


def expand(kind, tag):
    """The entries of a tag of the mod or of vanilla 1.16.5, without references."""
    ns, path = tag.split(':')
    out = set()
    sources = []
    own = os.path.join(SRC, f'data/{ns}/tags/{kind}/{path}.json')
    if os.path.exists(own):
        sources.append(json.load(open(own)))
    name = f'data/{ns}/tags/{kind}/{path}.json'
    if name in VANILLA.namelist():
        sources.append(json.loads(VANILLA.read(name)))
    for source in sources:
        for v in source['values']:
            v = v if isinstance(v, str) else v['id']
            out |= expand(kind, v[1:]) if v.startswith('#') else {v}
    return out


def data():
    for d in ('gen', 'structures', 'worldgen'):
        shutil.copytree(os.path.join(SRC, D, d), os.path.join(DST, D, d), ignore=shutil.ignore_patterns('.DS_Store'))
    for f in ('gen_tags.json', 'tools.json', 'vanilla_maps.json'):
        shutil.copy(os.path.join(SRC, D, f), os.path.join(DST, D, f))
    shutil.copy(os.path.join(ROOT, 'tools/flattening_1122.json'), os.path.join(DST, D, 'flattening.json'))
    write(D + 'tags.json', {kind: {f'twentysix:{n[:-5]}': sorted(expand(kind, f'twentysix:{n[:-5]}'))
                                   for n in names(D + 'tags/' + kind)} for kind in ('blocks', 'items', 'entity_types')})
    particles = {n[:-5]: read(A + 'particles/' + n).get('textures', []) for n in names(A + 'particles')}
    write(D + 'particles.json', particles)


def main():
    for d in (A, D):
        shutil.rmtree(os.path.join(DST, d), ignore_errors=True)
    for step in (models, blockstates, lang, recipes, loot, advancements, data):
        step()


if __name__ == '__main__':
    main()

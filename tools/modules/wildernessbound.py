"""Wilderness Bound (26.3) module description for tools/convert26.py."""
from convert26 import Module

COLORS = ['white', 'orange', 'magenta', 'light_blue', 'yellow', 'lime', 'pink', 'gray', 'light_gray', 'cyan',
          'purple', 'blue', 'brown', 'green', 'red', 'black']

# ---------------------------------------------------------------------------- Phase A: wool and concrete (02 §1)
WOOL_STAIRS = [c + '_wool_stairs' for c in COLORS]
WOOL_SLABS = [c + '_wool_slab' for c in COLORS]
CONCRETE_STAIRS = [c + '_concrete_stairs' for c in COLORS]
CONCRETE_SLABS = [c + '_concrete_slab' for c in COLORS]
PHASE_A = [b for c in COLORS for b in (c + '_wool_stairs', c + '_wool_slab')] + \
          [b for c in COLORS for b in (c + '_concrete_stairs', c + '_concrete_slab')]

RECIPES_A = WOOL_STAIRS + WOOL_SLABS + CONCRETE_STAIRS + CONCRETE_SLABS + \
    ['%s_concrete_%s_from_%s_concrete_stonecutting' % (c, s, c) for c in COLORS for s in ('stairs', 'slab')]

MODULE = Module(
    name='wildernessbound',
    feature='twentysix:wilderness_bound',
    blocks=PHASE_A,
    items=[],
    textures=[],
    sound_events=[],
    lang_keys='<lang>_26.3_wildernessbound_keys.json',
    recipes=RECIPES_A,
    loot_blocks={b: 'slab' if b.endswith('_slab') else 'self' for b in PHASE_A},
)
MODULE.lang_prefixes = ()
MODULE.tags = {
    'twentysix:block/wool_stairs': WOOL_STAIRS, 'twentysix:item/wool_stairs': WOOL_STAIRS,
    'twentysix:block/wool_slabs': WOOL_SLABS, 'twentysix:item/wool_slabs': WOOL_SLABS,
    'twentysix:block/concrete_stairs': CONCRETE_STAIRS, 'twentysix:item/concrete_stairs': CONCRETE_STAIRS,
    'twentysix:block/concrete_slabs': CONCRETE_SLABS, 'twentysix:item/concrete_slabs': CONCRETE_SLABS,
    'minecraft:block/stairs': ['#twentysix:wool_stairs', '#twentysix:concrete_stairs'],
    'minecraft:item/stairs': ['#twentysix:wool_stairs', '#twentysix:concrete_stairs'],
    'minecraft:block/slabs': ['#twentysix:wool_slabs', '#twentysix:concrete_slabs'],
    'minecraft:item/slabs': ['#twentysix:wool_slabs', '#twentysix:concrete_slabs'],
    'minecraft:block/mineable/pickaxe': ['#twentysix:concrete_stairs', '#twentysix:concrete_slabs'],
    'minecraft:block/dampens_vibrations': ['#twentysix:wool_stairs', '#twentysix:wool_slabs'],
    'minecraft:block/occludes_vibration_signals': ['#twentysix:wool_stairs', '#twentysix:wool_slabs'],
}
# 01 §2.1: wool stairs 100 ticks, wool slabs 50 ticks (NeoForge data map).
MODULE.data_files = {
    'neoforge/data_maps/item/furnace_fuels': {'values': {
        **{'twentysix:' + b: {'burn_time': 100} for b in WOOL_STAIRS},
        **{'twentysix:' + b: {'burn_time': 50} for b in WOOL_SLABS},
    }},
}


# ---------------------------------------------------------------------------- Phases B–C: poplar, red shrub, shelf mushroom
import json  # noqa: E402
import os  # noqa: E402

from convert26 import ref  # noqa: E402

POPLAR = ['poplar_sapling', 'potted_poplar_sapling', 'poplar_log', 'stripped_poplar_log', 'poplar_wood',
          'stripped_poplar_wood', 'poplar_planks', 'poplar_stairs', 'poplar_slab', 'poplar_fence', 'poplar_fence_gate',
          'poplar_door', 'poplar_trapdoor', 'poplar_pressure_plate', 'poplar_button', 'poplar_sign', 'poplar_wall_sign',
          'poplar_hanging_sign', 'poplar_wall_hanging_sign',
          'red_poplar_leaves', 'orange_poplar_leaves', 'yellow_poplar_leaves']
LEAVES = ['red_poplar_leaves', 'orange_poplar_leaves', 'yellow_poplar_leaves']
NO_ITEM = ['potted_poplar_sapling', 'poplar_wall_sign', 'poplar_wall_hanging_sign']
PHASE_BC = POPLAR + ['red_shrub', 'shelf_mushroom']
MODULE.blocks += PHASE_BC
MODULE.items += ['poplar_boat', 'poplar_chest_boat']
MODULE.lang_ids |= set(MODULE.blocks) | set(MODULE.items) | {'dappled_forest'}
for _b in NO_ITEM:
    MODULE.item_models[_b] = None
MODULE.recipes += ['poplar_planks', 'poplar_wood', 'stripped_poplar_wood', 'poplar_stairs', 'poplar_slab', 'poplar_fence',
                   'poplar_fence_gate', 'poplar_door', 'poplar_trapdoor', 'poplar_pressure_plate', 'poplar_button',
                   'poplar_sign', 'poplar_hanging_sign', 'poplar_boat', 'poplar_chest_boat']
MODULE.textures += ['entity/boat/poplar', 'entity/chest_boat/poplar', 'gui/hanging_signs/poplar',
                    *['particle/%s_poplar_%d' % (c, i) for c in ('red', 'orange', 'yellow') for i in (1, 2, 3, 4)]]
MODULE.particles = LEAVES
MODULE.sound_events += ['block.poplar_leaves.' + s for s in ('ambient', 'break', 'fall', 'hit', 'place', 'step')] + \
    ['block.red_shrub.break', 'block.red_shrub.place'] + \
    ['block.shelf_mushroom.' + s for s in ('bounce', 'break', 'fall', 'place', 'step')]
MODULE.lang_prefixes += ('subtitles.block.poplar_leaves', 'subtitles.block.red_shrub', 'subtitles.block.shelf_mushroom')
MODULE.render_types = {
    'block/poplar_sapling': 'minecraft:cutout', 'block/potted_poplar_sapling': 'minecraft:cutout',
    'block/poplar_door': 'minecraft:cutout', 'block/poplar_trapdoor': 'minecraft:cutout',
    'block/red_shrub': 'minecraft:cutout', 'block/shelf_mushroom': 'minecraft:cutout',
    'block/red_poplar_leaves': 'minecraft:cutout_mipped', 'block/orange_poplar_leaves': 'minecraft:cutout_mipped',
    'block/yellow_poplar_leaves': 'minecraft:cutout_mipped',
}


def _vanilla_1211_loot(path):
    import glob
    import zipfile
    jar = glob.glob(os.path.expanduser('~/.gradle/caches/neoformruntime/artifacts/minecraft_1.21.1_client.jar'))[0]
    with zipfile.ZipFile(jar) as z:
        return json.loads(z.read('data/minecraft/loot_table/blocks/' + path + '.json'))


def _loot_like(name, template, renames):
    """26.x block loot rewritten on the 1.21.1 table of the closest vanilla block (26.x loot JSON is a new format)."""
    text = json.dumps(_vanilla_1211_loot(template))
    for old, new in renames.items():
        text = text.replace('"minecraft:%s"' % old, '"twentysix:%s"' % new)
    data = json.loads(text)
    data['random_sequence'] = 'twentysix:blocks/' + name
    return data


_OAK = {'oak_' + p: 'poplar_' + p for p in ('sapling', 'door', 'sign', 'hanging_sign', 'slab')}
_OAK['potted_oak_sapling'] = 'potted_poplar_sapling'
for _b in ['poplar_log', 'stripped_poplar_log', 'poplar_wood', 'stripped_poplar_wood', 'poplar_planks', 'poplar_stairs',
           'poplar_fence', 'poplar_fence_gate', 'poplar_trapdoor', 'poplar_pressure_plate', 'poplar_button', 'red_shrub']:
    MODULE.loot_blocks[_b] = 'self'
MODULE.loot_blocks['poplar_slab'] = 'slab'
for _b, _t in (('poplar_sapling', 'oak_sapling'), ('potted_poplar_sapling', 'potted_oak_sapling'), ('poplar_door', 'oak_door'),
               ('poplar_sign', 'oak_sign'), ('poplar_hanging_sign', 'oak_hanging_sign')):
    MODULE.loot_blocks[_b] = _loot_like(_b, _t, _OAK)
# Cherry leaves: the oak chances without the apple pool (01 §5).
for _b in LEAVES:
    MODULE.loot_blocks[_b] = _loot_like(_b, 'cherry_leaves', {'cherry_leaves': _b, 'cherry_sapling': 'poplar_sapling'})
# 01 §5: 1, or 2 when age = 1; explosion decay.
MODULE.loot_blocks['shelf_mushroom'] = {'type': 'minecraft:block', 'pools': [{'bonus_rolls': 0.0, 'rolls': 1.0, 'entries': [{
    'type': 'minecraft:item', 'name': 'twentysix:shelf_mushroom', 'functions': [
        {'function': 'minecraft:set_count', 'add': False, 'count': 2.0, 'conditions': [{
            'condition': 'minecraft:block_state_property', 'block': 'twentysix:shelf_mushroom', 'properties': {'age': '1'}}]},
        {'function': 'minecraft:explosion_decay'}]}]}], 'random_sequence': 'twentysix:blocks/shelf_mushroom'}
# 26.x sign blocks use their own block models: 1.21.1 signs are block entities (particle-only block models).
for _b in ('poplar_sign', 'poplar_wall_sign', 'poplar_hanging_sign', 'poplar_wall_hanging_sign'):
    MODULE.item_models.setdefault(_b, None)
MODULE.item_models['poplar_sign'] = {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'twentysix:item/poplar_sign'}}
MODULE.item_models['poplar_hanging_sign'] = {'parent': 'minecraft:item/generated',
                                             'textures': {'layer0': 'twentysix:item/poplar_hanging_sign'}}
MODULE.textures += ['item/poplar_sign', 'item/poplar_hanging_sign']
MODULE.sign_blocks = {'poplar_sign', 'poplar_wall_sign', 'poplar_hanging_sign', 'poplar_wall_hanging_sign'}

MODULE.tags.update({
    'twentysix:block/poplar_logs': ['poplar_log', 'poplar_wood', 'stripped_poplar_log', 'stripped_poplar_wood'],
    'twentysix:item/poplar_logs': ['poplar_log', 'poplar_wood', 'stripped_poplar_log', 'stripped_poplar_wood'],
    'minecraft:block/logs_that_burn': ['#twentysix:poplar_logs'], 'minecraft:item/logs_that_burn': ['#twentysix:poplar_logs'],
    'minecraft:block/planks': ['poplar_planks'], 'minecraft:item/planks': ['poplar_planks'],
    'minecraft:block/wooden_stairs': ['poplar_stairs'], 'minecraft:item/wooden_stairs': ['poplar_stairs'],
    'minecraft:block/wooden_slabs': ['poplar_slab'], 'minecraft:item/wooden_slabs': ['poplar_slab'],
    'minecraft:block/wooden_fences': ['poplar_fence'], 'minecraft:item/wooden_fences': ['poplar_fence'],
    'minecraft:block/fence_gates': ['poplar_fence_gate'], 'minecraft:item/fence_gates': ['poplar_fence_gate'],
    'minecraft:block/wooden_doors': ['poplar_door'], 'minecraft:item/wooden_doors': ['poplar_door'],
    'minecraft:block/wooden_trapdoors': ['poplar_trapdoor'], 'minecraft:item/wooden_trapdoors': ['poplar_trapdoor'],
    'minecraft:block/wooden_buttons': ['poplar_button'], 'minecraft:item/wooden_buttons': ['poplar_button'],
    'minecraft:block/wooden_pressure_plates': ['poplar_pressure_plate'],
    'minecraft:item/wooden_pressure_plates': ['poplar_pressure_plate'],
    'minecraft:block/standing_signs': ['poplar_sign'], 'minecraft:block/wall_signs': ['poplar_wall_sign'],
    'minecraft:item/signs': ['poplar_sign'],
    'minecraft:block/ceiling_hanging_signs': ['poplar_hanging_sign'],
    'minecraft:block/wall_hanging_signs': ['poplar_wall_hanging_sign'], 'minecraft:item/hanging_signs': ['poplar_hanging_sign'],
    'minecraft:block/saplings': ['poplar_sapling'], 'minecraft:item/saplings': ['poplar_sapling'],
    'minecraft:block/flower_pots': ['potted_poplar_sapling'],
    'minecraft:block/leaves': LEAVES, 'minecraft:item/leaves': LEAVES,
    'minecraft:block/mineable/hoe': LEAVES + ['shelf_mushroom?'],
    'minecraft:item/boats': ['poplar_boat'], 'minecraft:item/chest_boats': ['poplar_chest_boat'],
    'minecraft:block/replaceable': ['red_shrub'], 'minecraft:block/replaceable_by_trees': ['red_shrub', 'shelf_mushroom'],
    'minecraft:block/sword_efficient': ['red_shrub'],
    # 01 §6.1: 26.4.1 #overworld_natural_logs (1.21.2+) written out with the 1.21.1 natural logs.
    'twentysix:block/required_for_poplar_leaf_ambience': [
        'minecraft:oak_log', 'minecraft:spruce_log', 'minecraft:birch_log', 'minecraft:jungle_log', 'minecraft:acacia_log',
        'minecraft:dark_oak_log', 'minecraft:mangrove_log', 'minecraft:cherry_log', 'poplar_log'],
})
MODULE.tags['minecraft:block/mineable/hoe'] = [t for t in MODULE.tags['minecraft:block/mineable/hoe'] if t != 'shelf_mushroom?']
MODULE.tags['minecraft:block/mineable/axe'] = ['#twentysix:poplar_logs', 'poplar_planks', 'poplar_stairs', 'poplar_slab',
                                               'poplar_fence', 'poplar_fence_gate', 'poplar_door', 'poplar_trapdoor',
                                               'poplar_pressure_plate', 'poplar_button', 'poplar_sign', 'poplar_wall_sign',
                                               'poplar_hanging_sign', 'poplar_wall_hanging_sign', 'shelf_mushroom']
# 1.21.1 NeoForge data maps: stripping (05 §4.3) and composting (01 §2.2).
MODULE.data_files['neoforge/data_maps/block/strippables'] = {'values': {
    'twentysix:poplar_log': {'stripped_block': 'twentysix:stripped_poplar_log'},
    'twentysix:poplar_wood': {'stripped_block': 'twentysix:stripped_poplar_wood'},
}}
MODULE.data_files['neoforge/data_maps/item/compostables'] = {'values': {
    **{'twentysix:' + b: {'chance': 0.3} for b in ['poplar_sapling', 'red_shrub'] + LEAVES},
    'twentysix:shelf_mushroom': {'chance': 0.65},
}}


def _after(g):
    import glob
    import subprocess
    import sys
    common = g['COMMON']
    jar = glob.glob(os.path.join(g['ROOT'], '1.21.1-neoforge', 'build', 'moddev', 'artifacts', '*client-extra*.jar'))[0]
    os.makedirs(os.path.join(common, 'textures', 'entity', 'signs', 'hanging'), exist_ok=True)
    # PIL lives in the user site-packages, which the isolated (-I) converter run does not see.
    tools = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    script = ('import sys; sys.path.insert(0, %r); import sign_textures as s; '
              's.convert(%r, %r, s.SIGN); s.convert(%r, %r, s.HANGING, vanilla_jar=%r)') % (
        tools, ref('assets', 'minecraft', 'textures', 'block', 'poplar_sign.png'),
        os.path.join(common, 'textures', 'entity', 'signs', 'poplar.png'),
        ref('assets', 'minecraft', 'textures', 'block', 'poplar_hanging_sign.png'),
        os.path.join(common, 'textures', 'entity', 'signs', 'hanging', 'poplar.png'), jar)
    subprocess.run([sys.executable, '-c', script], check=True, cwd=tools)
    # 1.21.1 sign blocks: particle-only block models (the sign itself is drawn by the block entity renderer).
    for b in ('poplar_sign', 'poplar_wall_sign', 'poplar_hanging_sign', 'poplar_wall_hanging_sign'):
        g['save'](os.path.join(g['TARGET'], 'assets', 'twentysix', 'blockstates', b + '.json'),
                  {'variants': {'': {'model': 'twentysix:block/' + b}}})
        g['save'](os.path.join(g['TARGET'], 'assets', 'twentysix', 'models', 'block', b + '.json'),
                  {'textures': {'particle': 'twentysix:block/poplar_planks'}})


MODULE.after = _after


# ---------------------------------------------------------------------------- Phase D: straw bed (02 §5)
MODULE.blocks += ['straw_bed']
MODULE.lang_ids |= {'straw_bed'}
MODULE.recipes += ['straw_bed']
MODULE.sound_events += ['block.straw_bed.' + s for s in ('break', 'break_leave', 'fall', 'hit', 'place', 'step')]
MODULE.lang_prefixes += ('subtitles.block.straw_bed',)
MODULE.loot_blocks['straw_bed'] = _loot_like('straw_bed', 'white_bed', {'white_bed': 'straw_bed'})
MODULE.tags['minecraft:block/mineable/hoe'] = MODULE.tags['minecraft:block/mineable/hoe'] + ['straw_bed']
MODULE.data_files['neoforge/data_maps/item/compostables']['values']['twentysix:straw_bed'] = {'chance': 0.85}
MODULE.lang_extra = {lang: {} for lang in ('en_us', 'fr_fr')}
for _lang in ('en_us', 'fr_fr'):
    _keys = json.load(open(ref('%s_26.3_wildernessbound_keys.json' % _lang)))
    MODULE.lang_extra[_lang]['stat.twentysix.sleep_in_straw_bed'] = _keys['stat.minecraft.sleep_in_straw_bed']


def _straw_bed_item_model():
    """26.x draws the item as a composite of the head and foot models turned 180 degrees (head at z 0..1, foot at z 1..2);
    1.21.1 has no composite item model, so both are merged into one model with the same display."""
    swap = {'north': 'south', 'south': 'north', 'east': 'west', 'west': 'east', 'up': 'up', 'down': 'down'}
    elements = []
    # 1.21.1 keeps elements within -16..32: the merged bed (z -3..35) is moved 3 px toward -z.
    shift = -3
    head = json.load(open(ref('assets', 'minecraft', 'models', 'block', 'straw_bed_head.json')))
    for part, dz in (('head', 16), ('foot', 32)):
        model = json.load(open(ref('assets', 'minecraft', 'models', 'block', 'straw_bed_%s.json' % part)))
        for e in model['elements']:
            f, t = e['from'], e['to']
            faces = {}
            for side, face in e['faces'].items():
                face = {k: v for k, v in face.items() if k != 'cullface'}
                if side in ('up', 'down'):
                    face['rotation'] = (face.get('rotation', 0) + 180) % 360
                faces[swap[side]] = face
            elements.append({'from': [16 - t[0], f[1], dz - t[2] + shift], 'to': [16 - f[0], t[1], dz - f[2] + shift],
                             'faces': faces})
    display = {k: v for k, v in head['display'].items() if k != 'on_shelf'}
    return {'textures': {'all': 'twentysix:block/straw_bed', 'particle': 'twentysix:block/straw_bed_particle'},
            'elements': elements, 'display': display}


MODULE.item_models['straw_bed'] = _straw_bed_item_model()


# ---------------------------------------------------------------------------- Phase E: cushion (03)
CUSHIONS = [c + '_cushion' for c in COLORS]
MODULE.items += CUSHIONS
MODULE.lang_ids |= set(CUSHIONS) | {'cushion'}
MODULE.recipes += CUSHIONS + ['dye_' + c for c in CUSHIONS]
MODULE.textures += ['entity/cushion/' + c for c in CUSHIONS]
MODULE.sound_events += ['entity.cushion.' + s for s in ('break', 'get_up', 'place', 'sit')]
MODULE.lang_prefixes += ('subtitles.entity.cushion',)
MODULE.tags['twentysix:item/cushions'] = CUSHIONS
MODULE.tags['twentysix:block/cushion_uses_collision_shape'] = ['#minecraft:cauldrons']


# ---------------------------------------------------------------------------- Phase F: worldgen (04)
def _state(name, **props):
    out = {'Name': name}
    if props:
        out['Properties'] = {k: str(v).lower() for k, v in props.items()}
    return out


def _simple(name, **props):
    return {'type': 'minecraft:simple_state_provider', 'state': _state(name, **props)}


def _uniform(lo, hi):
    return {'type': 'minecraft:uniform', 'min_inclusive': lo, 'max_inclusive': hi}


def _poplar(color):
    """04 §3.1, 26.4.1 feature/<color>_poplar in the 1.21.1 tree format (soil_beneath_tree = dirt provider)."""
    return {'type': 'minecraft:tree', 'config': {
        'ignore_vines': True, 'force_dirt': False,
        'dirt_provider': _simple('minecraft:dirt'),
        'minimum_size': {'type': 'minecraft:two_layers_feature_size', 'limit': 1, 'lower_size': 0, 'upper_size': 2},
        'trunk_provider': _simple('twentysix:poplar_log', axis='y'),
        'foliage_provider': _simple('twentysix:%s_poplar_leaves' % color, distance=7, persistent=False, waterlogged=False),
        'trunk_placer': {'type': 'twentysix:poplar_trunk_placer', 'base_height': 7, 'height_rand_a': 4, 'height_rand_b': 0,
                         'trunk_height_above_branches': 4, 'branch_amount': _uniform(1, 4)},
        'foliage_placer': {'type': 'twentysix:poplar_foliage_placer', 'offset': 0, 'height': _uniform(5, 6),
                           'side_hole_chance': 0.15,
                           'radius': {'type': 'minecraft:weighted_list', 'distribution': [
                               {'data': 5, 'weight': 5}, {'data': 6, 'weight': 5}, {'data': 7, 'weight': 1},
                               {'data': 8, 'weight': 1}]}},
        'decorators': [{'type': 'twentysix:shelf_mushroom', 'probability': 0.4}]}}


_SURVIVE = [{'type': 'minecraft:block_predicate_filter',
             'predicate': {'type': 'minecraft:would_survive', 'state': _state('twentysix:poplar_sapling', stage=0)}}]
_WG = 'twentysix/worldgen/'
for _c in ('red', 'orange', 'yellow'):
    MODULE.data_files[_WG + 'configured_feature/%s_poplar' % _c] = _poplar(_c)
    MODULE.data_files[_WG + 'placed_feature/%s_poplar' % _c] = {'feature': 'twentysix:%s_poplar' % _c, 'placement': _SURVIVE}
# 04 §4: 1.21.5 fallen_tree and attached_to_logs, rewritten in the mod.
MODULE.data_files[_WG + 'configured_feature/fallen_poplar_tree'] = {'type': 'twentysix:fallen_tree', 'config': {
    'trunk_provider': _simple('twentysix:poplar_log', axis='y'), 'log_length': _uniform(4, 7), 'stump_decorators': [],
    'log_decorators': [
        {'type': 'twentysix:attached_to_logs', 'probability': 0.1, 'block_provider': _simple('minecraft:brown_mushroom'),
         'directions': ['up']},
        {'type': 'twentysix:shelf_mushroom', 'probability': 0.8}]}}
MODULE.data_files[_WG + 'placed_feature/fallen_poplar_tree'] = {'feature': 'twentysix:fallen_poplar_tree', 'placement': _SURVIVE}
# 04 §8: weighted selector 200/240/90/27/120 as the 1.21.1 sequential random_selector (the *_leaf_litter trees are
# the same trees with leaf litter decorators, absent from 1.21.1: the plain trees are used).
_weights = [('twentysix:red_poplar', 200), ('twentysix:orange_poplar', 240), ('twentysix:yellow_poplar', 90),
            ('minecraft:spruce_checked', 27)]
_left = 677
_features = []
for _f, _w in _weights:
    _features.append({'feature': _f, 'chance': round(_w / _left, 6)})
    _left -= _w
MODULE.data_files[_WG + 'configured_feature/trees_dappled_forest'] = {'type': 'minecraft:random_selector', 'config': {
    'features': _features, 'default': 'twentysix:fallen_poplar_tree'}}
MODULE.data_files[_WG + 'placed_feature/trees_dappled_forest'] = {'feature': 'twentysix:trees_dappled_forest', 'placement': [
    {'type': 'minecraft:count', 'count': 6}, {'type': 'minecraft:in_square'},
    {'type': 'minecraft:surface_water_depth_filter', 'max_water_depth': 0},
    {'type': 'minecraft:heightmap', 'heightmap': 'OCEAN_FLOOR'}, {'type': 'minecraft:biome'}]}
# 26.x count + trapezoid offset (-7..7, -3..3, plateau 0) = the 1.21.1 random_patch spread (triangular).
_AIR = [{'type': 'minecraft:block_predicate_filter', 'predicate': {'type': 'minecraft:matching_blocks', 'blocks': 'minecraft:air'}}]
MODULE.data_files[_WG + 'configured_feature/red_shrub'] = {'type': 'minecraft:simple_block', 'config': {
    'to_place': _simple('twentysix:red_shrub')}}
MODULE.data_files[_WG + 'configured_feature/patch_red_shrub'] = {'type': 'minecraft:random_patch', 'config': {
    'tries': 8, 'xz_spread': 7, 'y_spread': 3, 'feature': {'feature': 'twentysix:red_shrub', 'placement': _AIR}}}
MODULE.data_files[_WG + 'placed_feature/patch_red_shrub'] = {'feature': 'twentysix:patch_red_shrub', 'placement': [
    {'type': 'minecraft:in_square'}, {'type': 'minecraft:heightmap', 'heightmap': 'WORLD_SURFACE_WG'}, {'type': 'minecraft:biome'}]}
# 1.21.1 patch_brown_mushroom: 96 tries, spread 7/3, air filter; simple_block checks canSurvive (light or the tag).
MODULE.data_files[_WG + 'placed_feature/brown_mushroom_dappled_forest'] = {'feature': 'minecraft:patch_brown_mushroom', 'placement': [
    {'type': 'minecraft:rarity_filter', 'chance': 2}, {'type': 'minecraft:in_square'},
    {'type': 'minecraft:heightmap', 'heightmap': 'MOTION_BLOCKING'}, {'type': 'minecraft:biome'}]}
MODULE.data_files[_WG + 'noise/small_patch'] = {'firstOctave': -3, 'amplitudes': [3.0]}


def _color(hexa):
    return int(hexa[1:], 16)


def _spawner(entity, weight, lo, hi):
    return {'type': entity, 'weight': weight, 'minCount': lo, 'maxCount': hi}


# 04 §2.1 (26.4.1 attributes written in the 1.21.1 biome format; dry foliage color ignored).
MODULE.data_files[_WG + 'biome/dappled_forest'] = {
    'has_precipitation': True, 'temperature': 0.6, 'downfall': 0.6,
    'effects': {
        'fog_color': _color('#ccd8e2'), 'sky_color': _color('#7ca3ff'),
        'water_color': _color('#375154'), 'water_fog_color': _color('#375154'),
        'grass_color': _color('#df6827'), 'foliage_color': _color('#e68e30'),
        'mood_sound': {'sound': 'minecraft:ambient.cave', 'tick_delay': 6000, 'block_search_extent': 8, 'offset': 2.0},
        'music': {'sound': 'minecraft:music.overworld.forest', 'min_delay': 12000, 'max_delay': 24000,
                  'replace_current_music': False}},
    'spawners': {
        'creature': [_spawner('minecraft:sheep', 12, 4, 4), _spawner('minecraft:pig', 10, 4, 4),
                     _spawner('minecraft:chicken', 10, 4, 4), _spawner('minecraft:cow', 8, 4, 4),
                     _spawner('minecraft:rabbit', 4, 2, 4), _spawner('minecraft:fox', 4, 2, 4)],
        'ambient': [_spawner('minecraft:bat', 10, 8, 8)],
        'monster': [_spawner('minecraft:spider', 100, 4, 4), _spawner('minecraft:zombie', 95, 4, 4),
                    _spawner('minecraft:zombie_villager', 5, 1, 1), _spawner('minecraft:skeleton', 100, 4, 4),
                    _spawner('minecraft:creeper', 100, 4, 4), _spawner('minecraft:slime', 100, 4, 4),
                    _spawner('minecraft:enderman', 10, 1, 4), _spawner('minecraft:witch', 5, 1, 1)],
        'underground_water_creature': [_spawner('minecraft:glow_squid', 10, 4, 6)],
        'water_creature': [], 'water_ambient': [], 'axolotls': [], 'misc': []},
    'spawn_costs': {},
    'carvers': {'air': ['minecraft:cave', 'minecraft:cave_extra_underground', 'minecraft:canyon']},
    'features': [
        [],
        ['minecraft:lake_lava_underground', 'minecraft:lake_lava_surface'],
        ['minecraft:amethyst_geode'],
        ['minecraft:monster_room', 'minecraft:monster_room_deep'],
        [],
        [],
        ['minecraft:ore_dirt', 'minecraft:ore_gravel', 'minecraft:ore_granite_upper', 'minecraft:ore_granite_lower',
         'minecraft:ore_diorite_upper', 'minecraft:ore_diorite_lower', 'minecraft:ore_andesite_upper',
         'minecraft:ore_andesite_lower', 'minecraft:ore_tuff', 'minecraft:ore_coal_upper', 'minecraft:ore_coal_lower',
         'minecraft:ore_iron_upper', 'minecraft:ore_iron_middle', 'minecraft:ore_iron_small', 'minecraft:ore_gold',
         'minecraft:ore_gold_lower', 'minecraft:ore_redstone', 'minecraft:ore_redstone_lower', 'minecraft:ore_diamond',
         'minecraft:ore_diamond_medium', 'minecraft:ore_diamond_large', 'minecraft:ore_diamond_buried',
         'minecraft:ore_lapis', 'minecraft:ore_lapis_buried', 'minecraft:ore_copper', 'minecraft:underwater_magma',
         'minecraft:disk_sand', 'minecraft:disk_clay', 'minecraft:disk_gravel'],
        [],
        ['minecraft:spring_water', 'minecraft:spring_lava'],
        ['minecraft:glow_lichen', 'twentysix:trees_dappled_forest', 'twentysix:brown_mushroom_dappled_forest',
         'twentysix:patch_red_shrub', 'minecraft:patch_grass_forest'],
        ['minecraft:freeze_top_layer']]}
for _tag in ('is_forest', 'is_overworld', 'has_structure/trial_chambers'):
    MODULE.tags['minecraft:worldgen/biome/' + _tag] = ['twentysix:dappled_forest']
for _tag in ('is_forest', 'is_overworld', 'is_temperate'):
    MODULE.tags['c:worldgen/biome/' + _tag] = ['twentysix:dappled_forest']


# ---------------------------------------------------------------------------- Phase F: abandoned camp (04 §5)
CAMP_BIOMES = ['bamboo_jungle', 'birch_forest', 'cherry_grove', 'dappled_forest', 'flower_forest', 'forest', 'meadow',
               'old_growth_birch_forest', 'old_growth_pine_taiga', 'old_growth_spruce_taiga', 'savanna', 'snowy_taiga',
               'sparse_jungle', 'swamp', 'taiga', 'windswept_forest', 'wooded_badlands']  # no pale_garden in 1.21.1
_REF = ref('data', 'minecraft', 'worldgen')


def _camp_id(value):
    """minecraft:abandoned_camp/... and the mod features of the pools move to twentysix:."""
    if value.startswith('minecraft:abandoned_camp'):
        return 'twentysix:' + value[len('minecraft:'):]
    if value in ('minecraft:red_poplar', 'minecraft:orange_poplar', 'minecraft:yellow_poplar', 'minecraft:bamboo_in_structure'):
        return 'twentysix:' + value[len('minecraft:'):]
    return value


def _camp_pool(path):
    data = json.load(open(os.path.join(_REF, 'template_pool', 'abandoned_camp', path + '.json')))
    for e in data['elements']:
        el = e['element']
        for key in ('location', 'feature'):
            if key in el:
                el[key] = _camp_id(el[key])
    return data


for _b in CAMP_BIOMES:
    for _kind in ('tent', 'camp'):
        MODULE.data_files['twentysix/worldgen/template_pool/abandoned_camp/%s/%s' % (_kind, _b)] = _camp_pool('%s/%s' % (_kind, _b))
    _s = json.load(open(os.path.join(_REF, 'structure', 'abandoned_camp_%s.json' % _b)))
    _s['biomes'] = '#twentysix:has_structure/abandoned_camp_' + _b
    _s['start_pool'] = _camp_id(_s['start_pool'])
    MODULE.data_files['twentysix/worldgen/structure/abandoned_camp_' + _b] = _s
    MODULE.tags['twentysix:worldgen/biome/has_structure/abandoned_camp_' + _b] = [
        'twentysix:dappled_forest' if _b == 'dappled_forest' else 'minecraft:' + _b]
for _t in os.listdir(os.path.join(_REF, 'template_pool', 'abandoned_camp', 'trees')):
    if _t != 'pale_oak.json':
        MODULE.data_files['twentysix/worldgen/template_pool/abandoned_camp/trees/' + _t[:-5]] = _camp_pool('trees/' + _t[:-5])
# 04 §5.4: bamboo_in_structure = bamboo_no_podzol on air only.
MODULE.data_files['twentysix/worldgen/placed_feature/bamboo_in_structure'] = {'feature': 'minecraft:bamboo_no_podzol',
                                                                             'placement': _AIR}
MODULE.data_files['twentysix/worldgen/structure_set/abandoned_camp'] = {
    'placement': {'type': 'twentysix:camp_spread', 'salt': 91231127},
    'structures': [{'structure': 'twentysix:abandoned_camp_' + b, 'weight': 1} for b in CAMP_BIOMES]}
MODULE.tags['twentysix:worldgen/structure/abandoned_camp'] = ['twentysix:abandoned_camp_' + b for b in CAMP_BIOMES]

# ---------------------------------------------------------------------------- Phase G: camp loot (05 §2-3)
# 05 §2.4, 1.21.1 column: items added after 1.21.1 (the bundle is experimental in 1.21.1: leather).
LOOT_ITEMS_1211 = {'minecraft:bundle': 'minecraft:leather', 'minecraft:copper_axe': 'minecraft:stone_axe',
                   'minecraft:copper_sword': 'minecraft:stone_sword', 'minecraft:copper_spear': 'minecraft:stone_sword',
                   'minecraft:iron_spear': 'minecraft:iron_sword', 'minecraft:copper_boots': 'minecraft:chainmail_boots',
                   'minecraft:copper_chestplate': 'minecraft:chainmail_chestplate',
                   'minecraft:copper_leggings': 'minecraft:chainmail_leggings',
                   'minecraft:white_cushion': 'twentysix:white_cushion', 'minecraft:straw_bed': 'twentysix:straw_bed'}
# 26.x named explorer maps -> (destination, 1.21.1 decoration). 26.3 map icons do not exist in 1.21.1: target_x.
SECRET_MAPS = {
    'minecraft:buried_ancient_city_map': ('#twentysix:on_ancient_city_maps', 'minecraft:target_x'),
    'minecraft:buried_trial_chambers_map': ('#minecraft:on_trial_chambers_maps', 'minecraft:trial_chambers'),
    'minecraft:buried_mineshaft_map': ('#twentysix:on_mineshaft_maps', 'minecraft:target_x'),
    'minecraft:desert_pyramid_map': ('#twentysix:on_desert_pyramid_maps', 'minecraft:target_x'),
    'minecraft:jungle_pyramid_map': ('#minecraft:on_jungle_explorer_maps', 'minecraft:jungle_temple'),
    'minecraft:warm_ocean_ruins_map': ('#twentysix:on_ocean_ruin_warm_maps', 'minecraft:target_x'),
    'minecraft:woodland_mansion_map': ('#minecraft:on_woodland_explorer_maps', 'minecraft:mansion'),
}
MODULE.tags['twentysix:worldgen/structure/on_ancient_city_maps'] = ['minecraft:ancient_city']
MODULE.tags['twentysix:worldgen/structure/on_mineshaft_maps'] = ['minecraft:mineshaft', 'minecraft:mineshaft_mesa']
MODULE.tags['twentysix:worldgen/structure/on_desert_pyramid_maps'] = ['minecraft:desert_pyramid']
MODULE.tags['twentysix:worldgen/structure/on_ocean_ruin_warm_maps'] = ['minecraft:ocean_ruin_warm']
_MAP_LANG = {}


def _map_functions(destination, decoration, name_key):
    # 1.21.1 exploration_map makes a new stack: the name is set after it (26.x sets it before).
    return [{'function': 'minecraft:exploration_map', 'destination': destination.lstrip('#'), 'decoration': decoration, 'zoom': 2,
             'search_radius': 50, 'skip_existing_chunks': True},
            {'function': 'twentysix:discard_unfilled_map'},
            {'function': 'minecraft:set_name', 'target': 'item_name', 'name': {'translate': name_key}}]


def _loot_node(node):
    """26.x loot (single or listed "modifier"/"condition", "type" keys) to the 1.21.1 format."""
    if isinstance(node, list):
        return [_loot_node(n) for n in node]
    if not isinstance(node, dict):
        if node == 'minecraft:dappled_forest':
            return 'twentysix:dappled_forest'
        return LOOT_ITEMS_1211.get(node, node) if isinstance(node, str) else node
    out = {}
    for k, v in node.items():
        if k == 'modifier':
            out['functions'] = [_loot_fn(f) for f in (v if isinstance(v, list) else [v])]
        elif k == 'condition':
            out['conditions'] = [_loot_cond(c) for c in (v if isinstance(v, list) else [v])]
        else:
            out[k] = _loot_node(v)
    return out


def _loot_fn(f):
    return dict({'function': f['type']}, **{k: _loot_node(v) for k, v in f.items() if k != 'type'})


def _loot_cond(c):
    out = {'condition': c['type']}
    for k, v in c.items():
        if k == 'term':
            out['term'] = _loot_cond(v)
        elif k == 'terms':
            out['terms'] = [_loot_cond(t) for t in v]
        elif k != 'type':
            out[k] = _loot_node(v)
    return out


def _camp_loot(path):
    data = json.load(open(ref('data', 'minecraft', 'loot_table', path + '.json')))
    for pool in data['pools']:
        entries = []
        for e in pool['entries']:
            fns = e.get('modifier', [])
            fns = fns if isinstance(fns, list) else [fns]
            explore = [f for f in fns if f['type'] == 'minecraft:exploration_map']
            if not explore:
                entries.append(_loot_node(e))
                continue
            dest = explore[0]['destination']
            if 'pale_garden' in dest:
                continue  # no pale garden camp in 1.21.1
            if e['name'] in SECRET_MAPS:
                dest, deco = SECRET_MAPS[e['name']]
                item = e['name'][len('minecraft:'):]
                key = 'filled_map.twentysix.' + item
                _MAP_LANG[key] = 'item.minecraft.' + item
            else:
                dest, deco = '#twentysix:' + dest[len('#minecraft:'):], 'minecraft:target_x'
                old = [f for f in fns if f['type'] == 'minecraft:set_name'][0]['name']['translate']
                key = 'filled_map.twentysix.' + old[len('filled_map.'):]
                _MAP_LANG[key] = old
            out = {'type': 'minecraft:item', 'name': 'minecraft:map', 'functions': _map_functions(dest, deco, key)}
            if 'condition' in e:
                out['conditions'] = [_loot_cond(c) for c in (e['condition'] if isinstance(e['condition'], list) else [e['condition']])]
            entries.append(out)
        pool['entries'] = entries
    out = _loot_node({k: v for k, v in data.items() if k != 'pools'})
    out['pools'] = [dict(_loot_node({k: v for k, v in p.items() if k != 'entries'}), entries=p['entries']) for p in data['pools']]
    out['random_sequence'] = 'twentysix:' + path
    return out


for _p in ('barrels/abandoned_camp_barrel', 'chests/abandoned_camp_common_chest', 'chests/abandoned_camp_secret_chest'):
    MODULE.data_files['twentysix/loot_table/' + _p] = _camp_loot(_p)
for _b in ('bamboo_jungle', 'birch_forest', 'cherry_grove', 'dappled_forest', 'flower_forest', 'swamp', 'windswept_forest'):
    MODULE.tags['twentysix:worldgen/structure/on_abandoned_camp_' + _b] = ['twentysix:abandoned_camp_' + _b]
for _lang in ('en_us', 'fr_fr'):
    _keys = json.load(open(ref('%s_26.3_wildernessbound_keys.json' % _lang)))
    for _k, _src in _MAP_LANG.items():
        MODULE.lang_extra[_lang][_k] = _keys[_src]


def _convert_camp_templates(g):
    import camp_nbt
    camp_nbt.convert_all(ref('data', 'minecraft', 'structure', 'abandoned_camp'),
                         os.path.join(g['TARGET'], 'data', 'twentysix', 'structure', 'abandoned_camp'))


_after_bc = MODULE.after


def _after_all(g):
    _after_bc(g)
    _convert_camp_templates(g)


MODULE.after = _after_all


# ---------------------------------------------------------------------------- Phase G: stews (05 §4.1)
STEW_COND = [{'type': 'frostbackport:feature_enabled', 'feature': 'twentysix:wilderness_bound_stews'}]
MODULE.tags['twentysix:item/mushrooms'] = ['minecraft:brown_mushroom', 'minecraft:red_mushroom', 'twentysix:shelf_mushroom']


def _stew(ingredients, result, group=None):
    out = {'type': 'minecraft:crafting_shapeless', 'category': 'misc',
           'ingredients': [{'tag': i[1:]} if i.startswith('#') else {'item': i} for i in ingredients],
           'result': {'id': result, 'count': 1}, 'neoforge:conditions': STEW_COND}
    if group:
        out['group'] = group
    return out


MODULE.data_files['twentysix/recipe/mushroom_stew_from_shelf_mushroom'] = _stew(
    ['#twentysix:mushrooms', 'twentysix:shelf_mushroom', 'minecraft:bowl'], 'minecraft:mushroom_stew', 'mushroom_stew')
MODULE.data_files['twentysix/recipe/mushroom_stew_from_two_brown'] = _stew(
    ['minecraft:brown_mushroom', 'minecraft:brown_mushroom', 'minecraft:bowl'], 'minecraft:mushroom_stew', 'mushroom_stew')
MODULE.data_files['twentysix/recipe/mushroom_stew_from_two_red'] = _stew(
    ['minecraft:red_mushroom', 'minecraft:red_mushroom', 'minecraft:bowl'], 'minecraft:mushroom_stew', 'mushroom_stew')
MODULE.data_files['twentysix/recipe/rabbit_stew_from_shelf_mushroom'] = _stew(
    ['minecraft:baked_potato', 'minecraft:cooked_rabbit', 'minecraft:bowl', 'minecraft:carrot', 'twentysix:shelf_mushroom'],
    'minecraft:rabbit_stew', 'rabbit_stew')
MODULE.data_files['twentysix/recipe/suspicious_stew_extra'] = {'type': 'twentysix:suspicious_stew_extra',
                                                              'category': 'misc', 'neoforge:conditions': STEW_COND}

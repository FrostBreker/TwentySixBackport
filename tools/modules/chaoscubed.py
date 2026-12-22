"""Chaos Cubed (26.2) module description for tools/convert26.py."""
import os

from convert26 import Module, ref

FAMILIES = {
    'sulfur': ['sulfur', 'sulfur_stairs', 'sulfur_slab', 'sulfur_wall',
               'polished_sulfur', 'polished_sulfur_stairs', 'polished_sulfur_slab', 'polished_sulfur_wall',
               'sulfur_bricks', 'sulfur_brick_stairs', 'sulfur_brick_slab', 'sulfur_brick_wall', 'chiseled_sulfur'],
}
FAMILIES['cinnabar'] = [b.replace('sulfur', 'cinnabar') for b in FAMILIES['sulfur']]

BLOCKS = [
    # Phase A: building blocks
    *FAMILIES['sulfur'], *FAMILIES['cinnabar'],
    # Phase B: sulfur spike; phase C: potent sulfur
    'sulfur_spike', 'potent_sulfur',
]

ITEMS = []

SOUND_EVENTS = [
    *['block.%s.%s' % (b, s) for b in ('sulfur', 'cinnabar', 'potent_sulfur', 'sulfur_spike')
      for s in ('break', 'fall', 'hit', 'place', 'step')],
    'block.sulfur_spike.land',
    'block.potent_sulfur.noxious_gas', 'block.potent_sulfur.geyser_eruption', 'block.potent_sulfur.geyser_eruption_active',
    'block.potent_sulfur.geyser_continuous_eruption', 'block.potent_sulfur.geyser_continuous_eruption_active',
]


def recipes():
    out = []
    for f in sorted(os.listdir(ref('data', 'minecraft', 'recipe'))):
        name = f[:-5]
        if f.endswith('.json') and ('sulfur' in name or 'cinnabar' in name):
            out.append(name)
    return out


MODULE = Module(
    name='chaoscubed',
    feature='twentysix:chaos_cubed',
    blocks=BLOCKS,
    items=ITEMS,
    textures=[],
    sound_events=SOUND_EVENTS,
    lang_keys='<lang>_26.2_chaoscubed_keys.json',
    recipes=recipes(),
    loot_blocks={b: 'slab' if b.endswith('_slab') else 'self' for b in BLOCKS},
)
MODULE.lang_ids |= {'sulfur_caves', 'bounce'}
MODULE.lang_prefixes = (
    'subtitles.block.potent_sulfur', 'subtitles.block.sulfur_spike',
)

SLABS = [b for b in BLOCKS if b.endswith('_slab')]
STAIRS = [b for b in BLOCKS if b.endswith('_stairs')]
WALLS = [b for b in BLOCKS if b.endswith('_wall')]

MODULE.tags = {
    'minecraft:block/mineable/pickaxe': BLOCKS,
    'minecraft:block/slabs': SLABS, 'minecraft:item/slabs': SLABS,
    'minecraft:block/stairs': STAIRS, 'minecraft:item/stairs': STAIRS,
    'minecraft:block/walls': WALLS, 'minecraft:item/walls': WALLS,
    'minecraft:block/sculk_replaceable': ['sulfur', 'cinnabar'],
    'minecraft:block/dangerous_for_teleportation': ['sulfur_spike'],
    # 01 §7.1
    'twentysix:block/sulfur_spike_replaceable_blocks': ['sulfur', 'cinnabar'],
    'twentysix:block/speleothems': ['minecraft:pointed_dripstone', 'sulfur_spike'],
    'twentysix:block/causes_periodic_geyser_eruptions': ['minecraft:magma_block'],
    'twentysix:block/causes_continuous_geyser_eruptions': ['minecraft:lava'],
    'twentysix:block/suppresses_bounce': ['minecraft:honey_block'],
    'twentysix:entity_type/not_affected_by_geysers': ['minecraft:ender_dragon'],
}

# Sulfur spike: cutout like pointed dripstone.
MODULE.render_types = {'block/sulfur_spike': 'minecraft:cutout'}

MODULE.particles = ['sulfur_bubbles', 'noxious_gas', 'geyser_base', 'geyser_plume', 'geyser_poof']
MODULE.textures += ['particle/bubble_white', 'particle/sulfur_cube_goo'] + \
    ['particle/%s_%02d' % (p, i) for p in ('geyser_base', 'geyser_plume', 'geyser_poof', 'noxious_gas') for i in range(1, 9)]


# ---------------------------------------------------------------------------- Phase D: sulfur cube (03)

from convert26 import load  # noqa: E402
from modules import deepfreeze as _df  # noqa: E402

MODULE.items += ['sulfur_cube_bucket', 'sulfur_cube_spawn_egg']
MODULE.lang_ids |= {'sulfur_cube', 'sulfur_cube_bucket', 'sulfur_cube_spawn_egg'}
MODULE.lang_prefixes += (
    'subtitles.entity.sulfur_cube', 'subtitles.entity.small_sulfur_cube', 'subtitles.item.bucket.fill_sulfur_cube',
    'death.attack.sulfurCubeHot',
)
MODULE.sound_events += [
    'entity.small_sulfur_cube.death', 'entity.small_sulfur_cube.eat', 'entity.small_sulfur_cube.hurt',
    'entity.small_sulfur_cube.jump', 'entity.small_sulfur_cube.squish',
    'entity.sulfur_cube.absorb', 'entity.sulfur_cube.bounce', 'entity.sulfur_cube.death', 'entity.sulfur_cube.eject',
    'entity.sulfur_cube.hurt', 'entity.sulfur_cube.jump', 'entity.sulfur_cube.squish',
    *['entity.sulfur_cube.%s.%s' % (a, k) for a in ('bouncy', 'explosive', 'fast_flat', 'fast_sliding', 'high_resistance',
                                                    'hot', 'light', 'regular', 'slow_bouncy', 'slow_flat', 'slow_sliding',
                                                    'sticky') for k in ('hit', 'push')],
    'item.bucket.fill_sulfur_cube', 'item.bucket.empty_sulfur_cube',
]
MODULE.textures += ['entity/sulfur_cube/sulfur_cube_%s' % t for t in ('outer', 'outer_small', 'inner', 'inner_small')]
MODULE.textures += ['particle/sulfur_cube_goo']
MODULE.particles = MODULE.particles + ['sulfur_cube_goo']
MODULE.item_models = {
    # 26.x uses a dedicated spawn egg texture (same choice as the Frostbite egg).
    'sulfur_cube_spawn_egg': {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'twentysix:item/sulfur_cube_spawn_egg'}},
}
MODULE.textures += ['item/sulfur_cube_spawn_egg']
MODULE.extra_loot = ['entities/sulfur_cube']

ARCHETYPES = ['regular', 'bouncy', 'slow_bouncy', 'slow_flat', 'fast_flat', 'light', 'fast_sliding', 'slow_sliding',
              'sticky', 'high_resistance', 'explosive', 'hot', 'cold']
_DF_IDS = set(_df.BLOCKS) | set(_df.ITEMS)


def _tag_values(path):
    """26.4.1 tag entries, all optional (1.21.1 lacks some blocks: resin, pale moss…); Deep Freeze blocks renamed."""
    out = []
    for v in load(ref('data', 'minecraft', 'tags', path + '.json'))['values']:
        if v.startswith('#minecraft:sulfur_cube_archetype/'):
            out.append('#twentysix:' + v[len('#minecraft:'):])
            continue
        if v.startswith('minecraft:') and v[len('minecraft:'):] in _DF_IDS:
            v = 'twentysix:' + v[len('minecraft:'):]
        out.append(v + '?')
    return out


for _a in ARCHETYPES:
    MODULE.tags['twentysix:item/sulfur_cube_archetype/' + _a] = _tag_values('item/sulfur_cube_archetype/' + _a)
MODULE.tags['twentysix:item/sulfur_cube_swallowable'] = _tag_values('item/sulfur_cube_swallowable')
MODULE.tags['twentysix:item/sulfur_cube_food'] = ['minecraft:slime_ball']
MODULE.tags['twentysix:damage_type/sulfur_cube_with_block_immune_to'] = [
    v.replace('minecraft:sulfur_cube_hot', 'twentysix:sulfur_cube_hot').replace('twentysix:sulfur_cube_hot?', 'twentysix:sulfur_cube_hot')
    for v in _tag_values('damage_type/sulfur_cube_with_block_immune_to')]
for _t in ('is_fire', 'burn_from_stepping', 'no_knockback', 'bypasses_shield', 'panic_environmental_causes', 'no_wolf_retaliation'):
    MODULE.tags['minecraft:damage_type/' + _t] = ['twentysix:sulfur_cube_hot']
MODULE.tags.update({
    'minecraft:entity_type/not_scary_for_pufferfish': ['twentysix:sulfur_cube'],
})
MODULE.data_files = {
    # 01 §8 (26.x "message_id" / "effects" are the 1.21.1 field names too).
    'twentysix/damage_type/sulfur_cube_hot': {'effects': 'burning', 'exhaustion': 0.1, 'message_id': 'sulfurCubeHot',
                                             'scaling': 'when_caused_by_living_non_player'},
}


# ---------------------------------------------------------------------------- Phase E: Sulfur Caves (04)

import json  # noqa: E402

MODULE.sound_events += ['music.overworld.sulfur_caves', 'music_disc.bounce']
MODULE.worldgen_features = ['rooted_sulfur_spring', 'sulfur_spring', 'sulfur_pool', 'sulfur_spike', 'sulfur_spike_cluster']
MODULE.worldgen_placed = ['rooted_sulfur_spring', 'sulfur_pool', 'sulfur_spike', 'sulfur_spike_cluster']
# 26.x feature types -> mod feature types (configs keep the 26.x field names).
MODULE.worldgen_types = {
    'minecraft:speleothem': 'twentysix:speleothem',
    'minecraft:speleothem_cluster': 'twentysix:speleothem_cluster',
    'minecraft:sequence': 'twentysix:sequence',
    'minecraft:template': 'twentysix:template',
    'minecraft:root_system': 'twentysix:root_system',
    'minecraft:lake': 'twentysix:lake',
}
MODULE.worldgen_ids = {'minecraft:' + n: 'twentysix:' + n for n in
                       MODULE.worldgen_features + ['sulfur_spike_replaceable_blocks'] +
                       ['spring/sulfur_spring_%s' % s for s in ('small_1', 'small_2', 'small_3', 'small_4', 'medium_1',
                                                                'medium_2', 'medium_3', 'large_1', 'large_2', 'extra_large_1')]}
# 1.21.1 matching_fluids has no "state": the water fluid (not flowing_water) is already a source.
MODULE.worldgen_replace = {
    json.dumps({'type': 'minecraft:matching_fluids', 'fluids': 'minecraft:water', 'offset': [0, 1, 0],
                'state': {'source': 'true'}}, sort_keys=True):
        {'type': 'minecraft:matching_fluids', 'fluids': 'minecraft:water', 'offset': [0, 1, 0]},
}

for _tag in ['is_overworld', 'stronghold_biased_to', 'has_structure/mineshaft', 'has_structure/ruined_portal_standard',
             'has_structure/trial_chambers']:
    MODULE.tags['minecraft:worldgen/biome/' + _tag] = ['twentysix:sulfur_caves']
for _tag in ['is_cave', 'is_underground']:
    MODULE.tags['c:worldgen/biome/' + _tag] = ['twentysix:sulfur_caves']


def _color(hex_color):
    return int(hex_color.lstrip('#'), 16)


def _spawner(entity, weight, min_count, max_count):
    return {'type': entity, 'weight': weight, 'minCount': min_count, 'maxCount': max_count}


# 04 §1 (26.4.1 attributes written in the 1.21.1 biome format).
MODULE.data_files['twentysix/worldgen/biome/sulfur_caves'] = {
    'has_precipitation': True,
    'temperature': 0.8,
    'downfall': 0.4,
    'effects': {
        'fog_color': _color('#8cb831'),
        'sky_color': _color('#78a7ff'),
        'water_color': _color('#34bf89'),
        'water_fog_color': _color('#17543c'),
        'grass_color': _color('#aba64f'),
        'mood_sound': {'sound': 'minecraft:ambient.cave', 'tick_delay': 6000, 'block_search_extent': 8, 'offset': 2.0},
        'music': {'sound': 'twentysix:music.overworld.sulfur_caves', 'min_delay': 12000, 'max_delay': 24000,
                  'replace_current_music': False},
    },
    'spawners': {
        'ambient': [_spawner('minecraft:bat', 10, 8, 8)],
        'monster': [
            _spawner('twentysix:sulfur_cube', 100, 2, 4), _spawner('minecraft:creeper', 50, 2, 2),
            _spawner('minecraft:skeleton', 50, 2, 2), _spawner('minecraft:slime', 25, 1, 1),
            _spawner('minecraft:cave_spider', 20, 1, 1), _spawner('minecraft:zombie', 50, 2, 2),
            _spawner('minecraft:enderman', 10, 1, 1), _spawner('minecraft:witch', 1, 1, 1),
            _spawner('minecraft:zombie_villager', 5, 1, 1)],
        'creature': [], 'water_creature': [], 'water_ambient': [], 'underground_water_creature': [], 'axolotls': [], 'misc': [],
    },
    'spawn_costs': {},
    'carvers': {'air': ['minecraft:cave', 'minecraft:cave_extra_underground', 'minecraft:canyon']},
    'features': [
        [],
        ['minecraft:lake_lava_underground', 'minecraft:lake_lava_surface', 'twentysix:rooted_sulfur_spring', 'twentysix:sulfur_pool'],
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
        ['twentysix:sulfur_spike_cluster', 'twentysix:sulfur_spike'],
        ['minecraft:spring_water', 'minecraft:spring_lava'],
        ['minecraft:glow_lichen', 'minecraft:patch_tall_grass_2'],
        ['minecraft:freeze_top_layer'],
    ],
}
# 04 §3: 26.4.1 noise sulfur_cave_gradient (base_octave -5, amplitude_modifiers [1, 0, 1]) in the 1.21.1 format.
MODULE.data_files['twentysix/worldgen/noise/sulfur_cave_gradient'] = {'firstOctave': -5, 'amplitudes': [1.0, 0.0, 1.0]}


# ---------------------------------------------------------------------------- Phase F: disc, loot, advancement (05)

MODULE.items += ['music_disc_bounce']
MODULE.lang_ids |= {'music_disc_bounce'}
MODULE.textures += ['item/music_disc_bounce']
MODULE.lang_prefixes += ('advancements.husbandry.uh_oh',)
# 05 §1: Bounce, 234 s, comparator 8 (1.21.1 data-driven jukebox songs); not in #creeper_drop_music_discs.
MODULE.data_files['twentysix/jukebox_song/bounce'] = {
    'comparator_output': 8,
    'description': {'translate': 'jukebox_song.twentysix.bounce'},
    'length_in_seconds': 234.0,
    'sound_event': 'twentysix:music_disc.bounce',
}
MODULE.tags['c:item/music_discs'] = ['music_disc_bounce']

# 05 §5: 26.4.1 husbandry/uh_oh in the 1.21.1 predicate format (both vanilla triggers exist in 1.21.1).
_ADULT_CUBE = [{'condition': 'minecraft:entity_properties', 'entity': 'this',
                'predicate': {'type': 'twentysix:sulfur_cube', 'flags': {'is_baby': False}}}]
_EXPLOSIVE = {'items': '#twentysix:sulfur_cube_archetype/explosive'}
MODULE.data_files['twentysix/advancement/husbandry/uh_oh'] = {
    'parent': 'minecraft:husbandry/root',
    'criteria': {
        'give_tnt_directly': {'trigger': 'minecraft:player_interacted_with_entity',
                              'conditions': {'entity': _ADULT_CUBE, 'item': _EXPLOSIVE}},
        'pick_up_dropped_tnt': {'trigger': 'minecraft:thrown_item_picked_up_by_entity',
                                'conditions': {'entity': _ADULT_CUBE, 'item': _EXPLOSIVE}},
    },
    'display': {
        'icon': {'id': 'minecraft:tnt'},
        'title': {'translate': 'advancements.husbandry.uh_oh.title'},
        'description': {'translate': 'advancements.husbandry.uh_oh.description'},
    },
    'requirements': [['pick_up_dropped_tnt', 'give_tnt_directly']],
    'sends_telemetry_event': True,
}


# ---------------------------------------------------------------------------- Phase G: config gates (00 §6)

def _gate_springs(g):
    """enableSulfurSprings: config filter first in the rooted_sulfur_spring placement."""
    import os
    path = os.path.join(g['TARGET'], 'data', g['MODID'], 'worldgen', 'placed_feature', 'rooted_sulfur_spring.json')
    data = g['load'](path)
    flag = {'type': 'twentysix:config_flag', 'flag': 'sulfur_springs'}
    if data['placement'][0] != flag:
        data['placement'].insert(0, flag)
    g['save'](path, data)


MODULE.after = _gate_springs

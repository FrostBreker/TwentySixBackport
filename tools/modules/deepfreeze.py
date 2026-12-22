"""Deep Freeze (26.4) module description for tools/convert26.py."""
import json
import os

from convert26 import Module, ref

FAMILIES = ['calcite', 'polished_calcite', 'polished_calcite_brick', 'packed_ice_brick', 'snow_brick']

BLOCKS = [
    # Phase A: building blocks
    'calcite_pillar', 'calcite_slab', 'calcite_stairs', 'calcite_wall',
    'polished_calcite', 'polished_calcite_slab', 'polished_calcite_stairs', 'polished_calcite_wall',
    'polished_calcite_bricks', 'polished_calcite_brick_slab', 'polished_calcite_brick_stairs', 'polished_calcite_brick_wall',
    'packed_ice_bricks', 'packed_ice_brick_slab', 'packed_ice_brick_stairs', 'packed_ice_brick_wall',
    'chiseled_packed_ice',
    'snow_bricks', 'snow_brick_slab', 'snow_brick_stairs', 'snow_brick_wall',
    'chiseled_soulshale',
    # Phase B: ice blocks
    'brittle_ice', 'ice_crystal', 'icicle',
]

ITEMS = ['ice_ball', 'music_disc_flurry', 'frostbite_spawn_egg']

SOUND_EVENTS = [
    *['block.%s.%s' % (b, s) for b in ('blue_ice', 'brittle_ice', 'frosted_ice', 'ice', 'ice_crystal', 'icicle',
                                       'packed_ice', 'chiseled_soulshale')
      for s in ('break', 'fall', 'hit', 'place', 'step')],
    'block.brittle_ice.crack', 'block.ice.ambient', 'block.ice_crystal.ambient', 'block.icicle.land',
    'entity.frostbite.ambient', 'entity.frostbite.death', 'entity.frostbite.hurt', 'entity.frostbite.step',
    'entity.frostbite.throw', 'entity.frostbite.converted_to_zombie', 'entity.zombie.converted_to_frostbite',
    'entity.drowned.converted_to_zombie',
    'entity.ice_ball.break', 'entity.ice_ball.throw', 'entity.parrot.imitate.frostbite',
    'event.mob_effect.freezing', 'music_disc.flurry',
]


def recipes():
    out = []
    for f in sorted(os.listdir(ref('data', 'minecraft', 'recipe'))):
        name = f[:-5]
        if not f.endswith('.json') or name in ('blue_ice', 'packed_ice', 'jukebox'):
            continue
        if any(name == b or name.startswith(b + '_') for b in BLOCKS):
            out.append(name)
    return out


def loot():
    out = {}
    for b in BLOCKS:
        if b.endswith('_slab'):
            out[b] = 'slab'
        elif b == 'brittle_ice':
            out[b] = 'silk_touch'
        else:
            out[b] = 'self'
    return out


MODULE = Module(
    name='deepfreeze',
    feature='twentysix:deep_freeze',
    blocks=BLOCKS,
    items=ITEMS,
    textures=[
        'item/ice_ball', 'item/music_disc_flurry', 'item/frostbite_spawn_egg',
        'entity/zombie/frostbite', 'entity/zombie/frostbite_outer_layer',
        'mob_effect/freezing',
        *['particle/freezing_%d' % i for i in range(6)],
    ],
    sound_events=SOUND_EVENTS,
    lang_keys='<lang>_deepfreeze_keys.json',
    recipes=recipes(),
    loot_blocks=loot(),
    item_models={
        # 26.x uses a dedicated spawn egg texture: keep it (item/generated), more faithful than the 1.21.1 template.
        'frostbite_spawn_egg': {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'twentysix:item/frostbite_spawn_egg'}},
    },
)
MODULE.lang_ids |= {'frostbite', 'freezing', 'ice_caves', 'flurry'}
MODULE.lang_prefixes = (
    'subtitles.block.brittle_ice', 'subtitles.block.ice.', 'subtitles.block.ice_crystal', 'subtitles.block.icicle',
    'subtitles.entity.frostbite', 'subtitles.entity.ice_ball', 'subtitles.entity.parrot.imitate.frostbite',
    'subtitles.entity.zombie.converted_to_frostbite', 'subtitles.event.mob_effect.freezing',
    'advancements.adventure.what_goes_around_comes_around',
)
MODULE.sound_fallbacks = {
    # Files new in 26.x that were not part of the approved Deep Freeze download.
    'mob/zombie/convert1': 'mob/drowned/convert1',
    'mob/zombie/convert2': 'mob/drowned/convert2',
    'mob/drowned/convert_to_zombie1': 'mob/drowned/convert2',
    'mob/drowned/convert_to_zombie2': 'mob/drowned/convert3',
    # Chiseled soulshale: stone sounds until its 26.4 files are downloaded.
    **{'block/chiseled_soulshale/%s%d' % (k, i): ('dig/stone%d' % (1 + (i - 1) % 4) if k in ('break', 'place') else 'step/stone%d' % i)
       for k in ('break', 'place', 'hit', 'step') for i in range(1, 6)},
}
MODULE.lang_extra = {
    'en_us': {
        'itemGroup.twentysix': 'TwentySix Backport',
        'record.playingNext': 'Playing Next',
        # Subtitles used by 26.x sounds, absent from 1.21.1 (text from 26.4.1 en_us).
        'subtitles.block.generic.fall': 'Something falls on a block',
        'subtitles.entity.drowned.converted_to_zombie': 'Drowned converts to Zombie',
    },
    'fr_fr': {
        # No 26.4.1 fr_fr source for these two: written for the mod (see PORTAGE_NOTES).
        'subtitles.block.generic.fall': 'Quelque chose tombe sur un bloc',
        'subtitles.entity.drowned.converted_to_zombie': 'Noyé converti en zombie',
        'itemGroup.twentysix': 'TwentySix Backport',
        # 08 §4 (no 26.4.1 fr_fr source).
        'record.playingNext': 'Disque suivant',
    },
}


def _family(prefix):
    return [b for b in BLOCKS if b == prefix or b.startswith(prefix + '_')]


SLABS = [b for b in BLOCKS if b.endswith('_slab')]
STAIRS = [b for b in BLOCKS if b.endswith('_stairs')]
WALLS = [b for b in BLOCKS if b.endswith('_wall')]
SNOW = _family('snow_brick') + ['snow_bricks']
PICKAXE = [b for b in BLOCKS if b not in SNOW]

MODULE.tags = {
    'minecraft:block/mineable/pickaxe': PICKAXE,
    'minecraft:block/mineable/shovel': SNOW,
    'minecraft:block/slabs': SLABS, 'minecraft:item/slabs': SLABS,
    'minecraft:block/stairs': STAIRS, 'minecraft:item/stairs': STAIRS,
    'minecraft:block/walls': WALLS, 'minecraft:item/walls': WALLS,
    # 26.4 #immune_to_freezing = polar bear, snow golem, #undead (1.21.1 tag lacks most undead) (04 §5).
    'minecraft:entity_type/freeze_immune_entity_types': ['#minecraft:undead'],
    'minecraft:entity_type/impact_projectiles': ['twentysix:ice_ball'],
    # Frostbite (04 §1.1): a zombie, undead, walks on powder snow.
    'minecraft:entity_type/zombies': ['twentysix:frostbite'],
    'minecraft:entity_type/undead': ['twentysix:frostbite'],
    'minecraft:entity_type/powder_snow_walkable_mobs': ['twentysix:frostbite'],
    'minecraft:entity_type/no_anger_from_wind_charge': ['twentysix:frostbite'],
    'twentysix:item/frostbite_preferred_weapons': ['ice_ball'],
    'minecraft:block/ice': ['packed_ice_bricks', 'chiseled_packed_ice', 'brittle_ice'],
    # 26.4 tags that 1.21.1 does not have: twentysix namespace (see ModTags).
    'twentysix:block/face_occluding_ice_blocks': ['minecraft:ice', 'brittle_ice', 'minecraft:frosted_ice'],
    'twentysix:block/triggers_ambient_ice_block_sounds': ['minecraft:ice'],
    'twentysix:block/triggers_ambient_ice_crystal_sounds': ['minecraft:packed_ice'],
    'twentysix:block/melts_icicle_above': ['minecraft:magma_block'],
    'twentysix:block/speleothems': ['icicle'],
    'twentysix:entity_type/does_not_break_brittle_ice': ['minecraft:stray', 'twentysix:frostbite'],
}

# Translucent like vanilla ice (26.x picks the layer from texture alpha, 1.21.1 needs it in the model).
MODULE.render_types = {
    'block/brittle_ice': 'minecraft:translucent',
    'block/ice_crystal': 'minecraft:translucent',
    'block/icicle': 'minecraft:translucent',
}

MODULE.particles = ['freezing']

MODULE.extra_loot = ['entities/frostbite']


def _spawns(feature, entity, weights, group=4):
    """NeoForge biome modifiers, one per weight, gated by a FrostBackportLib feature (config)."""
    files = {}
    by_weight = {}
    for biome, weight in weights.items():
        by_weight.setdefault(weight, []).append(biome if ":" in biome else "minecraft:" + biome)
    for weight, biomes in sorted(by_weight.items()):
        files['twentysix/neoforge/biome_modifier/%s_spawns_%d' % (entity, weight)] = {
            'neoforge:conditions': [{'type': 'frostbackport:feature_enabled', 'feature': feature}],
            'type': 'neoforge:add_spawns',
            'biomes': sorted(biomes),
            'spawners': {'type': ('twentysix:' if entity == 'frostbite' else 'minecraft:') + entity,
                         'weight': weight, 'minCount': group, 'maxCount': group},
        }
    return files


# 04 §1.4 and §4 (Ice Caves spawns come with the biome, phase E).
MODULE.data_files = {}
MODULE.data_files.update(_spawns('twentysix:frostbite_spawns', 'frostbite', {
    'snowy_plains': 10, 'ice_spikes': 25, 'frozen_ocean': 25, 'deep_frozen_ocean': 25,
    'frozen_river': 25, 'frozen_peaks': 25, 'jagged_peaks': 10, 'snowy_slopes': 10}))
MODULE.data_files.update(_spawns('twentysix:stray_extra_biomes', 'stray', {
    'frozen_ocean': 95, 'deep_frozen_ocean': 95, 'frozen_river': 95,
    'frozen_peaks': 95, 'jagged_peaks': 95, 'snowy_slopes': 95}))


# ---------------------------------------------------------------------------- Phase E: Ice Caves (05)

_ORE_FEATURES = ['andesite', 'coal', 'coal_buried', 'copper_small', 'diamond_buried', 'diamond_large',
                 'diamond_medium', 'diamond_small', 'diorite', 'gold_buried', 'gravel', 'iron', 'iron_small',
                 'lapis', 'lapis_buried', 'redstone']
_ORE_PLACED = ['andesite_lower', 'andesite_upper', 'coal_lower', 'coal_upper', 'copper', 'diamond',
               'diamond_buried', 'diamond_large', 'diamond_medium', 'diorite_lower', 'diorite_upper', 'gold',
               'gold_lower', 'gravel', 'iron_middle', 'iron_small', 'iron_upper', 'lapis', 'lapis_buried',
               'redstone', 'redstone_lower']
MODULE.worldgen_features = ['ice_crevasse', 'ice_crystal', 'snow_layer', 'icicle_cluster', 'large_icicle'] + \
    ['ice_cave_ore_' + n for n in _ORE_FEATURES]
MODULE.worldgen_placed = ['ice_crevasse', 'ice_crystals', 'snow_layers', 'icicle_cluster', 'large_icicle'] + \
    ['ice_cave_ore_' + n for n in _ORE_PLACED]

# 26.4 feature types -> mod feature types (the configs keep the 26.4 field names).
MODULE.worldgen_types = {
    'minecraft:crevasse': 'twentysix:crevasse',
    'minecraft:large_speleothem': 'twentysix:large_speleothem',
    'minecraft:speleothem_cluster': 'twentysix:speleothem_cluster',
    'minecraft:sequence': 'twentysix:sequence',
}
# Feature and tag ids of 26.4 that become twentysix ids (block ids go through ns()).
MODULE.worldgen_ids = {'minecraft:' + n: 'twentysix:' + n for n in
                       MODULE.worldgen_features + MODULE.worldgen_placed +
                       ['ice_crevasse_replaceables', 'ice_cave_ore_replaceables',
                        'height_specific_ore_replaceables', 'large_icicle_replaceable']}
# 26.x #blocks_fluid_flow = #blocks_motion + #all_signs; 1.21.1 has no blocks_motion tag: "solid" is the
# same test (BlockState.blocksMotion = isSolid except cobweb and bamboo sapling).
MODULE.worldgen_replace = {
    json.dumps({'type': 'minecraft:matching_block_tag', 'tag': 'minecraft:blocks_fluid_flow'}, sort_keys=True): {
        'type': 'minecraft:any_of', 'predicates': [
            {'type': 'minecraft:solid'},
            {'type': 'minecraft:matching_block_tag', 'tag': 'minecraft:all_signs'}]},
}

MODULE.tags.update({
    'twentysix:block/ice_cave_ore_replaceables': ['minecraft:calcite', 'minecraft:packed_ice'],
    'twentysix:block/height_specific_ore_replaceables': ['minecraft:tuff'],
    'twentysix:block/ice_crevasse_replaceables': ['#minecraft:stone_ore_replaceables', '#minecraft:deepslate_ore_replaceables',
                                                  '#twentysix:height_specific_ore_replaceables', '#twentysix:ice_cave_ore_replaceables'],
    'twentysix:block/large_icicle_replaceable': ['minecraft:calcite', 'minecraft:stone', 'minecraft:deepslate', 'minecraft:packed_ice'],
})
# 26.4 biome tags that hold ice_caves and exist in 1.21.1, plus the NeoForge common tags.
for _tag in ['is_overworld', 'stronghold_biased_to', 'spawns_cold_variant_frogs', 'spawns_white_rabbits',
             'spawns_snow_foxes', 'has_structure/mineshaft', 'has_structure/ruined_portal_standard',
             'has_structure/trial_chambers']:
    MODULE.tags['minecraft:worldgen/biome/' + _tag] = ['twentysix:ice_caves']
for _tag in ['is_cave', 'is_underground', 'is_cold/overworld', 'is_icy']:
    MODULE.tags['c:worldgen/biome/' + _tag] = ['twentysix:ice_caves']


def _color(hex_color):
    return int(hex_color.lstrip('#'), 16)


def _spawner(entity, weight, min_count, max_count):
    return {'type': entity, 'weight': weight, 'minCount': min_count, 'maxCount': max_count}


# 05 §1. No 26.2 music (default Overworld music). Frostbite is added by a biome modifier (config gate).
MODULE.data_files['twentysix/worldgen/biome/ice_caves'] = {
    'has_precipitation': True,
    'temperature': 0.0,
    'downfall': 0.0,
    'effects': {
        'fog_color': _color('#14559b'),
        'sky_color': _color('#7fa1ff'),
        'water_color': _color('#14559b'),
        'water_fog_color': _color('#14559b'),
        'mood_sound': {'sound': 'minecraft:ambient.cave', 'tick_delay': 6000, 'block_search_extent': 8, 'offset': 2.0},
    },
    'spawners': {
        'ambient': [_spawner('minecraft:bat', 10, 8, 8)],
        'monster': [
            _spawner('minecraft:creeper', 100, 4, 4), _spawner('minecraft:skeleton', 90, 4, 4),
            _spawner('minecraft:stray', 10, 4, 4), _spawner('minecraft:slime', 100, 4, 4),
            _spawner('minecraft:spider', 100, 4, 4), _spawner('minecraft:zombie', 50, 4, 4),
            _spawner('minecraft:enderman', 10, 1, 4), _spawner('minecraft:witch', 5, 1, 1),
            _spawner('minecraft:zombie_villager', 5, 1, 1)],
        'underground_water_creature': [_spawner('minecraft:glow_squid', 10, 2, 4)],
        'creature': [], 'water_creature': [], 'water_ambient': [], 'axolotls': [], 'misc': [],
    },
    'spawn_costs': {},
    'carvers': {'air': ['minecraft:cave', 'minecraft:cave_extra_underground', 'minecraft:canyon']},
    'features': [
        [],
        ['minecraft:lake_lava_underground', 'minecraft:lake_lava_surface'],
        ['minecraft:amethyst_geode', 'twentysix:large_icicle'],
        ['minecraft:monster_room', 'minecraft:monster_room_deep'],
        [],
        [],
        ['minecraft:ore_tuff'] + ['twentysix:ice_cave_ore_' + n for n in [
            'coal_upper', 'coal_lower', 'iron_upper', 'iron_middle', 'iron_small', 'gold', 'gold_lower',
            'redstone', 'redstone_lower', 'diamond', 'diamond_medium', 'diamond_large', 'diamond_buried',
            'lapis', 'lapis_buried', 'copper', 'gravel', 'diorite_upper', 'diorite_lower', 'andesite_upper',
            'andesite_lower']] + ['minecraft:disk_sand', 'minecraft:disk_clay', 'minecraft:disk_gravel'],
        ['twentysix:snow_layers', 'twentysix:ice_crystals', 'twentysix:icicle_cluster', 'twentysix:ice_crevasse'],
        ['minecraft:spring_water', 'minecraft:spring_lava'],
        [],
        ['minecraft:freeze_top_layer'],
    ],
}
# 05 §3: 26.4 noise ice_cave_gradient (base_octave -4, amplitude_modifiers [1, 0, 1]) in the 1.21.1 format.
MODULE.data_files['twentysix/worldgen/noise/ice_cave_gradient'] = {'firstOctave': -4, 'amplitudes': [1.0, 0.0, 1.0]}
# 05 §1: frostbite 50 (4) in the Ice Caves, gated like the other frostbite spawns.
MODULE.data_files.update(_spawns('twentysix:frostbite_spawns', 'frostbite', {"twentysix:ice_caves": 50}))


# ---------------------------------------------------------------------------- Phase F: jukebox, loot, tweaks (06)

# 03 §4: Flurry, 154 s, comparator 7 (1.21.1 data-driven jukebox songs).
MODULE.data_files['twentysix/jukebox_song/flurry'] = {
    'comparator_output': 7,
    'description': {'translate': 'jukebox_song.twentysix.flurry'},
    'length_in_seconds': 154.0,
    'sound_event': 'twentysix:music_disc.flurry',
}
MODULE.tags.update({
    'minecraft:item/creeper_drop_music_discs': ['music_disc_flurry'],
    'c:item/music_discs': ['music_disc_flurry'],
    # 06 §1.2: 26.4 #jukebox_containers without the 26.x copper chests.
    'twentysix:block/jukebox_containers': ['minecraft:chest', 'minecraft:trapped_chest'],
})
# 06 §1.3: 26.4 jukebox texture and model (cube_bottom_top with the new bottom texture).
MODULE.vanilla_assets = ['textures/block/jukebox_top.png', 'textures/block/jukebox_side.png',
                         'textures/block/jukebox_bottom.png', 'models/block/jukebox.json']
# 04 §6: the parrot imitates the frostbite (NeoForge data map, 1.21.1 MOB_SOUND_MAP is not needed).
MODULE.data_files['neoforge/data_maps/entity_type/parrot_imitations'] = {
    'values': {'twentysix:frostbite': {'sound': 'twentysix:entity.parrot.imitate.frostbite'}},
}

# ---------------------------------------------------------------------------- Phase G: advancement (09 §2.1)

# 26.4.1 adventure/what_goes_around_comes_around, in the 1.21.1 predicate format. Vanilla advancements are not
# changed (09 §2.2 default decision).
MODULE.data_files['twentysix/advancement/adventure/what_goes_around_comes_around'] = {
    'parent': 'minecraft:adventure/kill_a_mob',
    'criteria': {
        'kill_frostbite_with_ice_ball': {
            'trigger': 'minecraft:player_killed_entity',
            'conditions': {
                'entity': [{'condition': 'minecraft:entity_properties', 'entity': 'this',
                            'predicate': {'type': 'twentysix:frostbite'}}],
                'killing_blow': {
                    'direct_entity': {'type': 'twentysix:ice_ball'},
                    'tags': [{'id': 'minecraft:is_projectile', 'expected': True}],
                },
            },
        },
    },
    'display': {
        'icon': {'id': 'twentysix:ice_ball'},
        'title': {'translate': 'advancements.adventure.what_goes_around_comes_around.title'},
        'description': {'translate': 'advancements.adventure.what_goes_around_comes_around.description'},
    },
    'requirements': [['kill_frostbite_with_ice_ball']],
}

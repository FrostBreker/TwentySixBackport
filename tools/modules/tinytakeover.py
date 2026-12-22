"""Tiny Takeover (26.1) module description for tools/convert26.py."""
import os

from convert26 import Module, ref

SOUND_PREFIXES = ('entity.baby_cat.', 'entity.baby_chicken.', 'entity.baby_horse.', 'entity.baby_pig.',
                  'entity.baby_wolf.', 'entity.cat_royal.', 'entity.chicken_picky.', 'entity.cow_moody.',
                  'entity.pig_mini.', 'entity.pig_big.', 'item.golden_dandelion.', 'block.note_block.trumpet')
import json  # noqa: E402

_VANILLA_SOUNDS = json.load(open(ref('assets', 'minecraft', 'sounds.json')))
SOUNDS = sorted(k for k in _VANILLA_SOUNDS if k.startswith(SOUND_PREFIXES)) + ['entity.pig.eat']

# 04 §2: baby textures of the mobs that exist in 1.21.1 (no happy ghast, nautilus); the frostbite one is drawn by the
# same baby model code, so it is shipped here too.
_TEX_ROOT = ref('assets', 'minecraft', 'textures')
BABY_TEXTURES = []
for _folder, _, _files in os.walk(os.path.join(_TEX_ROOT, 'entity')):
    for _f in _files:
        _rel = os.path.relpath(os.path.join(_folder, _f), _TEX_ROOT)[:-4]
        if not _f.endswith('.png'):
            continue
        if ('baby' in _rel) and not any(x in _rel for x in ('happy_ghast', 'nautilus')):
            BABY_TEXTURES.append(_rel)
BABY_TEXTURES.sort()

MODULE = Module(
    name='tinytakeover',
    feature='twentysix:tiny_takeover',
    blocks=['golden_dandelion', 'potted_golden_dandelion'],
    items=[],
    textures=['block/golden_dandelion', 'particle/glint'] + BABY_TEXTURES,
    sound_events=SOUNDS,
    lang_keys='<lang>_26.1_tinytakeover_keys.json',
    recipes=['golden_dandelion', 'yellow_dye_from_golden_dandelion'],
    loot_blocks={'golden_dandelion': 'self'},
)
MODULE.lang_prefixes = ('subtitles.',)
MODULE.particles = ['pause_mob_growth', 'reset_mob_growth']
MODULE.render_types = {'golden_dandelion': 'cutout', 'potted_golden_dandelion': 'cutout'}
MODULE.item_models = {'golden_dandelion': {'parent': 'minecraft:item/generated',
                                           'textures': {'layer0': 'twentysix:block/golden_dandelion'}}}

GOLDEN_COND = [{'type': 'frostbackport:feature_enabled', 'feature': 'twentysix:tiny_takeover_golden_dandelion'}]
NAME_TAG_COND = [{'type': 'frostbackport:feature_enabled', 'feature': 'twentysix:tiny_takeover_name_tag'}]
STONECUTTER_COND = [{'type': 'frostbackport:feature_enabled', 'feature': 'twentysix:tiny_takeover_stonecutter'}]

MODULE.tags = {
    'minecraft:block/small_flowers': ['twentysix:golden_dandelion'],
    'minecraft:item/small_flowers': ['twentysix:golden_dandelion'],
    'minecraft:item/piglin_loved': ['twentysix:golden_dandelion'],
    'minecraft:block/flower_pots': ['twentysix:potted_golden_dandelion'],
    'twentysix:entity_type/cannot_be_age_locked': ['minecraft:zombie_horse', 'minecraft:skeleton_horse', 'minecraft:villager'],
    # 26.x #metal_nuggets = iron, gold, copper; no copper nugget in 1.21.1 (optional common tag of other mods).
    'twentysix:item/metal_nuggets': ['minecraft:iron_nugget', 'minecraft:gold_nugget',
                                     '#c:nuggets/copper?'],
    # 03 §4.2: blocks under a note block that give the trumpet, by oxidation state.
    'twentysix:block/trumpet_unaffected': ['minecraft:copper_block', 'minecraft:cut_copper', 'minecraft:chiseled_copper',
                                           'minecraft:cut_copper_stairs', 'minecraft:cut_copper_slab',
                                           'minecraft:waxed_copper_block', 'minecraft:waxed_cut_copper',
                                           'minecraft:waxed_chiseled_copper', 'minecraft:waxed_cut_copper_stairs',
                                           'minecraft:waxed_cut_copper_slab'],
}
for _state in ('exposed', 'weathered', 'oxidized'):
    MODULE.tags['twentysix:block/trumpet_' + _state] = [
        'minecraft:%s%s_%s' % (w, _state, b) for w in ('', 'waxed_')
        for b in ('copper', 'cut_copper', 'chiseled_copper', 'cut_copper_stairs', 'cut_copper_slab')]

MODULE.data_files = {
    'twentysix/loot_table/blocks/potted_golden_dandelion': {
        'type': 'minecraft:block', 'random_sequence': 'twentysix:blocks/potted_golden_dandelion',
        'pools': [{'bonus_rolls': 0.0, 'rolls': 1.0, 'conditions': [{'condition': 'minecraft:survives_explosion'}],
                   'entries': [{'type': 'minecraft:item', 'name': 'minecraft:flower_pot'}]},
                  {'bonus_rolls': 0.0, 'rolls': 1.0, 'conditions': [{'condition': 'minecraft:survives_explosion'}],
                   'entries': [{'type': 'minecraft:item', 'name': 'twentysix:golden_dandelion'}]}]},
    # 26.4.1 name_tag: diagonal nugget + paper (category equipment).
    'twentysix/recipe/name_tag': {
        'type': 'minecraft:crafting_shaped', 'category': 'equipment',
        'key': {'#': {'item': 'minecraft:paper'}, 'X': {'tag': 'twentysix:metal_nuggets'}},
        'pattern': [' X', '# '], 'result': {'id': 'minecraft:name_tag', 'count': 1},
        'neoforge:conditions': NAME_TAG_COND},
    # 26.4.1 suspicious_stew_from_golden_dandelion: bowl + 2 #mushrooms + golden dandelion (saturation 7 ticks).
    'twentysix/recipe/suspicious_stew_from_golden_dandelion': {
        'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'group': 'suspicious_stew',
        'ingredients': [{'item': 'minecraft:bowl'}, {'tag': 'twentysix:mushrooms'}, {'tag': 'twentysix:mushrooms'},
                        {'item': 'twentysix:golden_dandelion'}],
        'result': {'id': 'minecraft:suspicious_stew', 'count': 1,
                   'components': {'minecraft:suspicious_stew_effects': [{'id': 'minecraft:saturation', 'duration': 7}]}},
        'neoforge:conditions': GOLDEN_COND},
}
# #twentysix:mushrooms is defined by Wilderness Bound (same mod).

# 05 §3: stonecutter recipes absent from 1.21.1.
_SC = {'deepslate': ['cobbled_deepslate', 'cobbled_deepslate_stairs', 'cobbled_deepslate_slab', 'cobbled_deepslate_wall',
                     'polished_deepslate', 'polished_deepslate_stairs', 'polished_deepslate_slab', 'polished_deepslate_wall',
                     'deepslate_bricks', 'deepslate_brick_stairs', 'deepslate_brick_slab', 'deepslate_brick_wall',
                     'deepslate_tiles', 'deepslate_tile_stairs', 'deepslate_tile_slab', 'deepslate_tile_wall',
                     'chiseled_deepslate'],
       'stone': ['cobblestone', 'cobblestone_stairs', 'cobblestone_slab', 'cobblestone_wall']}
for _src, _outs in _SC.items():
    for _o in _outs:
        MODULE.data_files['twentysix/recipe/%s_from_%s_stonecutting' % (_o, _src)] = {
            'type': 'minecraft:stonecutting', 'ingredient': {'item': 'minecraft:' + _src},
            'result': {'id': 'minecraft:' + _o, 'count': 2 if _o.endswith('_slab') else 1},
            'neoforge:conditions': STONECUTTER_COND}

# 05 §1.2: name tag removed from the woodland mansion and ancient city chests (global loot modifier).
MODULE.data_files['twentysix/loot_modifiers/remove_name_tag'] = {
    'type': 'twentysix:remove_items', 'items': ['minecraft:name_tag'],
    'conditions': [{'condition': 'minecraft:any_of', 'terms': [
        {'condition': 'neoforge:loot_table_id', 'loot_table_id': 'minecraft:chests/woodland_mansion'},
        {'condition': 'neoforge:loot_table_id', 'loot_table_id': 'minecraft:chests/ancient_city'}]}]}
MODULE.data_files['neoforge/loot_modifiers/global_loot_modifiers'] = {'replace': False, 'entries': ['twentysix:remove_name_tag']}
MODULE.item_models['potted_golden_dandelion'] = None

# 26.1 sounds.json uses subtitles.entity.baby_chicken.hurt while its lang files only define "...hurts": alias it.
MODULE.lang_extra = {}
for _lang in ('en_us', 'fr_fr'):
    with open(ref('%s_26.1_tinytakeover_keys.json' % _lang), encoding='utf-8') as _f:
        _keys = json.load(_f)
    MODULE.lang_extra[_lang] = {'subtitles.entity.baby_chicken.hurt': _keys['subtitles.entity.baby_chicken.hurts']}


def _after(g):
    # The golden dandelion recipes follow enableGoldenDandelion, not only the module switch.
    for name in ('golden_dandelion', 'yellow_dye_from_golden_dandelion'):
        path = os.path.join(g['TARGET'], 'data', 'twentysix', 'recipe', name + '.json')
        with open(path, encoding='utf-8') as f:
            recipe = json.load(f)
        recipe['neoforge:conditions'] = GOLDEN_COND
        g['save'](path, recipe)


MODULE.after = _after

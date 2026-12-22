#!/usr/bin/env python3
"""Converts the 26.x abandoned camp templates (Wilderness Bound, PLAN 04 §5.5 and §6) to NeoForge 1.21.1.

Usage: camp_nbt.py SRC_DIR DST_DIR

SRC_DIR is vanilla_reference/26.4.1/data/minecraft/structure/abandoned_camp; every .nbt under it is rewritten to the
same relative path under DST_DIR, except the pale_garden variant (no pale garden in 1.21.1).

- palette: 26.x "id"/"properties" become "Name"/"Properties"; mod blocks move to twentysix:, blocks missing from
  1.21.1 are replaced by the table REPLACE (04 §6, 1.20.1 column adapted to 1.21.1);
- block entities: loot tables and jigsaw pools move to twentysix:, the empty 26.x "components" list is dropped, the
  block entity of a block replaced by air is dropped;
- entities: minecraft:cushion becomes twentysix:cushion; its 26.x "block_pos" is dropped (the cushion takes the block
  from its position once placed);
- DataVersion is set to 3955 (1.21.1).
Only the standard library is used.
"""
import gzip
import os
import struct
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from remap_nbt import COMPOUND, LIST, STRING, Reader, write_payload  # noqa: E402

DATA_VERSION = 3955
MOD_BLOCKS = {'poplar_fence', 'poplar_log', 'poplar_sapling', 'red_poplar_leaves', 'orange_poplar_leaves',
              'yellow_poplar_leaves', 'straw_bed', 'white_wool_stairs'}
# 26.x block -> (1.21.1 block, keep the properties)
REPLACE = {
    'minecraft:oxidized_copper_chest': ('minecraft:chest', True),
    'minecraft:oxidized_copper_lantern': ('minecraft:lantern', True),
    'minecraft:oxidized_copper_golem_statue': ('minecraft:air', False),
    'minecraft:leaf_litter': ('minecraft:air', False),
    'minecraft:wildflowers': ('minecraft:air', False),
    'minecraft:bush': ('minecraft:air', False),
    'minecraft:cactus_flower': ('minecraft:air', False),
    'minecraft:firefly_bush': ('minecraft:fern', False),
    'minecraft:short_dry_grass': ('minecraft:short_grass', False),
    # 26.x tall_dry_grass is one block high; tall_grass needs two halves.
    'minecraft:tall_dry_grass': ('minecraft:short_grass', False),
}
SKIP_DIRS = ('pale_garden',)


def mod_id(value):
    if isinstance(value, str) and value.startswith('minecraft:') and value[len('minecraft:'):] in MOD_BLOCKS:
        return 'twentysix:' + value[len('minecraft:'):]
    return value


def find(compound, key):
    for i, (name, _, _) in enumerate(compound):
        if name == key:
            return i
    return -1


def convert_palette(palette):
    """Returns the palette indexes whose block became air (their block entity is dropped)."""
    to_air = set()
    for index, entry in enumerate(palette):
        new_entry = []
        name = None
        props = None
        for key, t, v in entry:
            key = {'id': 'Name', 'properties': 'Properties'}.get(key, key)
            if key == 'Name':
                name = v
            elif key == 'Properties':
                props = (t, v)
        keep = True
        if name in REPLACE:
            name, keep = REPLACE[name]
        name = mod_id(name)
        if name == 'minecraft:air':
            to_air.add(index)
        new_entry.append(('Name', STRING, name))
        if props is not None and keep:
            new_entry.append(('Properties', props[0], props[1]))
        palette[index] = new_entry
    return to_air


def convert_block_nbt(nbt):
    out = []
    for key, t, v in nbt:
        if key == 'components' and t == LIST and not v[1]:
            continue
        if key == 'LootTable' and v.startswith('minecraft:') and 'abandoned_camp' in v:
            v = 'twentysix:' + v[len('minecraft:'):]
        elif key == 'pool' and v.startswith('minecraft:abandoned_camp/'):
            v = 'twentysix:' + v[len('minecraft:'):]
        elif key == 'final_state':
            v = mod_id(v)
        out.append((key, t, v))
    return out


def convert_entity_nbt(nbt):
    out = []
    for key, t, v in nbt:
        if key == 'block_pos':
            continue
        if key == 'id' and v == 'minecraft:cushion':
            v = 'twentysix:cushion'
        out.append((key, t, v))
    return out


def convert(src, dst):
    reader = Reader(gzip.decompress(open(src, 'rb').read()))
    root_tag = reader.take('b')
    root_name = reader.string()
    root = reader.payload(root_tag)
    to_air = set()
    i = find(root, 'palette')
    if i >= 0:
        to_air = convert_palette(root[i][2][1])
    i = find(root, 'blocks')
    if i >= 0:
        for block in root[i][2][1]:
            state = block[find(block, 'state')][2]
            j = find(block, 'nbt')
            if j >= 0:
                if state in to_air:
                    del block[j]
                else:
                    block[j] = ('nbt', COMPOUND, convert_block_nbt(block[j][2]))
    i = find(root, 'entities')
    if i >= 0:
        for entity in root[i][2][1]:
            j = find(entity, 'nbt')
            if j >= 0:
                entity[j] = ('nbt', COMPOUND, convert_entity_nbt(entity[j][2]))
    i = find(root, 'DataVersion')
    if i >= 0:
        root[i] = ('DataVersion', root[i][1], DATA_VERSION)
    out = bytearray()
    out += struct.pack('>b', root_tag)
    write_payload(out, STRING, root_name)
    write_payload(out, root_tag, root)
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    with open(dst, 'wb') as f:
        f.write(gzip.compress(bytes(out)))


def convert_all(src_dir, dst_dir):
    count = 0
    for folder, _, files in os.walk(src_dir):
        rel = os.path.relpath(folder, src_dir)
        if any(part in SKIP_DIRS for part in rel.split(os.sep)):
            continue
        for name in files:
            if name.endswith('.nbt') and not any(s in name for s in SKIP_DIRS):
                convert(os.path.join(folder, name), os.path.join(dst_dir, rel, name))
                count += 1
    return count


if __name__ == '__main__':
    print(convert_all(sys.argv[1], sys.argv[2]))

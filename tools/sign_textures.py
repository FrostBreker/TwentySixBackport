"""26.x sign block textures (32x32, block models) -> 1.21.1 sign entity textures (64x32, SignRenderer layout).

Only moves pixels of the 26.4.1 texture (UV regions of template_sign_rot_0 / template_wall_hanging_sign, x2 for 32 px).
The hanging sign chains come from the vanilla 1.21.1 oak hanging sign texture (the chains are the same for every wood).
"""
import io
import zipfile

from PIL import Image

# (26.x source box in px) -> (1.21.1 target top-left), box sizes are equal.
SIGN = [
    ((0, 2, 24, 14), (2, 2)),     # board front (26 south)
    ((0, 16, 24, 28), (28, 2)),   # board back (26 north)
    ((24, 2, 26, 14), (26, 2)),   # board right (26 east)
    ((24, 16, 26, 28), (0, 2)),   # board left (26 west)
    ((0, 0, 24, 2), (2, 0)),      # board top
    ((0, 28, 24, 30), (26, 0)),   # board bottom
    ((28, 0, 30, 14), (2, 16)),   # stick front
    ((30, 0, 32, 14), (4, 16)),   # stick right
    ((28, 16, 30, 30), (6, 16)),  # stick back
    ((30, 16, 32, 30), (0, 16)),  # stick left
    ((28, 30, 30, 32), (4, 14)),  # stick bottom
    ((28, 30, 30, 32), (2, 14)),  # stick top (hidden in 26.x: bottom pixels)
]
HANGING = [
    ((2, 16, 16, 26), (2, 14)),   # board front (26 south)
    ((18, 16, 32, 26), (18, 14)),  # board back (26 north)
    ((16, 16, 18, 26), (16, 14)),  # board right (26 east)
    ((0, 16, 2, 26), (0, 14)),    # board left (26 west)
    ((2, 14, 16, 16), (2, 12)),   # board top
    ((2, 26, 16, 28), (16, 12)),  # board bottom
    ((0, 0, 16, 4), (4, 0)),      # plank top
    ((0, 9, 16, 13), (20, 0)),    # plank bottom
    ((0, 4, 16, 6), (4, 4)),      # plank front (26 south)
    ((0, 7, 16, 9), (24, 4)),     # plank back (26 north)
    ((16, 4, 20, 6), (20, 4)),    # plank right (26 east)
    ((16, 7, 20, 9), (0, 4)),     # plank left (26 west)
]
CHAINS = (0, 6, 38, 12)


def convert(src_png, dst_png, layout, vanilla_jar=None):
    src = Image.open(src_png).convert('RGBA')
    out = Image.new('RGBA', (64, 32), (0, 0, 0, 0))
    for box, at in layout:
        out.paste(src.crop(box), at)
    if vanilla_jar is not None:
        with zipfile.ZipFile(vanilla_jar) as z:
            oak = Image.open(io.BytesIO(z.read('assets/minecraft/textures/entity/signs/hanging/oak.png'))).convert('RGBA')
        out.paste(oak.crop(CHAINS), CHAINS[:2])
    out.save(dst_png)

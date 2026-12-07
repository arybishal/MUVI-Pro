"""Package the MUVI Pro logo (logo/muvi dark logo.jpg + logo/muvi light logo.jpg) for the icon generator.

Requires Pillow. Run from anywhere: python assets/branding/muvi-pro/prepare.py
Derived, never redrawn: the grey tile + white M emblem, the stacked logo and the MUVI Pro wordmark.
The generator (npm run icons:build) trims 40px from the emblem and 32px from the wordmarks,
so those files carry exactly that padding.
"""
from collections import deque
from pathlib import Path
from PIL import Image, ImageChops

ROOT = Path(__file__).resolve().parent
LOGO_DIR = ROOT.parents[2] / 'logo'
dark = Image.open(LOGO_DIR / 'muvi dark logo.jpg').convert('RGB')
light = Image.open(LOGO_DIR / 'muvi light logo.jpg').convert('RGB')
TILE_BOX = (235, 171, 789, 691)  # measured grey-tile bounds in the dark logo


def flood_alpha(image):
    """Alpha 0 for edge-connected near-black background; the grey tile stops the flood."""
    width, height = image.size
    pixels = image.load()
    mask = Image.new('L', image.size)
    seen = mask.load()
    pending = deque()
    for x in range(width):
        pending.extend(((x, 0), (x, height - 1)))
    for y in range(height):
        pending.extend(((0, y), (width - 1, y)))
    while pending:
        x, y = pending.popleft()
        if not (0 <= x < width and 0 <= y < height) or seen[x, y]:
            continue
        if max(pixels[x, y]) > 30:
            continue
        seen[x, y] = 255
        pending.extend(((x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)))
    return mask.point(lambda value: 255 - value)


def with_alpha(image, alpha):
    rgba = image.convert('RGBA')
    rgba.putalpha(alpha)
    return rgba


def padded(image, padding):
    canvas = Image.new('RGBA', (image.width + 2 * padding, image.height + 2 * padding))
    canvas.alpha_composite(image, (padding, padding))
    return canvas


def square_padded(image):
    size = max(image.size) + 80
    canvas = Image.new('RGBA', (size, size))
    canvas.alpha_composite(image, ((size - image.width) // 2, (size - image.height) // 2))
    return canvas


def bbox_where(image, predicate):
    """Bounding box of pixels where predicate(r, g, b) holds (image is RGB)."""
    width, height = image.size
    px = image.load()
    min_x, min_y, max_x, max_y = width, height, -1, -1
    for y in range(height):
        for x in range(width):
            if predicate(*px[x, y]):
                min_x, max_x = min(min_x, x), max(max_x, x)
                min_y, max_y = min(min_y, y), max(max_y, y)
    return min_x, min_y, max_x + 1, max_y + 1


# Emblem: the grey tile alone, the black around its rounded corners made transparent.
tile = dark.crop(TILE_BOX)
square_padded(with_alpha(tile, flood_alpha(tile))).save(ROOT / 'muvi-emblem-transparent.png')

# Stacked dark: tile + lettering, black background removed.
stacked_dark = with_alpha(dark, flood_alpha(dark))
padded(stacked_dark.crop(stacked_dark.getchannel('A').getbbox()), 40).save(ROOT / 'muvi-stacked-transparent.png')

# Wordmark dark: white lettering, alpha from brightness so the counters stay transparent.
box = bbox_where(dark.crop((0, 680, 1024, 1024)), lambda r, g, b: r + g + b > 510)
word = dark.crop((box[0], box[1] + 680, box[2], box[3] + 680))
channels = word.split()
alpha = ImageChops.lighter(ImageChops.lighter(channels[0], channels[1]), channels[2])
padded(with_alpha(word, alpha), 32).save(ROOT / 'muvi-wordmark-transparent.png')

# Light artwork: alpha from distance to white, so the white tile drops out and
# the cobalt/orange M and lettering stay at full strength on a light background.
def white_out_alpha(image):
    r, g, b = image.split()
    return ImageChops.darker(ImageChops.darker(r, g), b).point(lambda value: 255 - value)


light_alpha = white_out_alpha(light)
stacked_light = with_alpha(light, light_alpha)
# Crop to the coloured artwork itself, not the tile's neutral drop shadow.
light_box = bbox_where(light, lambda r, g, b: min(r, g, b) < 210 and max(r, g, b) - min(r, g, b) > 40)
padded(stacked_light.crop(light_box), 40).save(ROOT / 'muvi-stacked-light.png')

word_box = bbox_where(light.crop((0, 650, 1024, 1024)),
                      lambda r, g, b: min(r, g, b) < 210 and max(r, g, b) - min(r, g, b) > 40)
word_light = light.crop((word_box[0], word_box[1] + 650, word_box[2], word_box[3] + 650))
padded(with_alpha(word_light, white_out_alpha(word_light)), 32).save(ROOT / 'muvi-wordmark-light.png')

for name in ('muvi-emblem-transparent', 'muvi-stacked-transparent', 'muvi-wordmark-transparent',
             'muvi-stacked-light', 'muvi-wordmark-light'):
    image = Image.open(ROOT / f'{name}.png')
    assert image.mode == 'RGBA' and image.getextrema()[3][0] == 0, name
    print(name, image.size)
print('Saved MUVI Pro emblem, stacked and wordmark PNGs (dark + light).')

"""Make static review sheets from paired, unmodified 960x540 driver captures (Pillow)."""
from pathlib import Path
import sys
from PIL import Image, ImageChops, ImageDraw, ImageFont

root, out = map(Path, sys.argv[1:])
out.mkdir(parents=True, exist_ok=True)
font = ImageFont.load_default(size=18)


def frame(side, number):
    image = Image.open(root / side / f'frame-{number}.png').convert('RGB')
    assert image.size == (960, 540)
    return image


def sheet(name, rows, cols, width, height, images):
    result = Image.new('RGB', (cols * width, rows * (height + 32)), '#142331')
    draw = ImageDraw.Draw(result)
    for i, (label, image) in enumerate(images):
        x, y = i % cols * width, i // cols * (height + 32)
        draw.text((x + 10, y + 5), label, fill='white', font=font)
        result.paste(image, (x, y + 32))
    result.save(out / name)


for suffix in ('', '-shader'):
    if not (root / ('before' + suffix)).is_dir():
        continue
    pairs = []
    for number, mode in [(0, 'First person'), (24, 'Third person')]:
        a, b = [frame(side + suffix, number) for side in ('before', 'after')]
        diff = ImageChops.difference(a, b)
        print(suffix or 'Forge', mode, 'changed bounds:', diff.getbbox())
        if not suffix:
            assert diff.getbbox() is None if number == 24 else diff.getbbox() is not None
            for edge in (0, 800):
                assert diff.crop((edge, 0, edge + 160, 540)).getbbox() is None
        pairs.extend([(mode + '  /  Before', a), (mode + '  /  After', b)])
    sheet('comparison' + suffix + '.png', 2, 2, 960, 540, pairs)
    for side in ('before', 'after'):
        sheet(side + suffix + '-sequence.png', 5, 3, 320, 144, [
            (f'{i:02}   /   {0.35 + i * 0.05:.2f} blocks',
             frame(side + suffix, i).crop((320, 198, 640, 342))) for i in range(1, 16)])

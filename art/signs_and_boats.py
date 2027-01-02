"""Makes the signs and the boats of the woods of the mod from those of the game, with the colors of each wood.

    python art/signs_and_boats.py <minecraft .jar> <images>

The drawing is that of the mangrove ones, which the .jar has; <images> is what texture-gen leaves of the planks and the
logs. What is not of the wood (the chains, the letters, the chest) stays as it is. It needs Pillow.
"""

import colorsys
import io
import json
import sys
import zipfile
from pathlib import Path

from PIL import Image

ASSETS = Path(__file__).parent.parent / "src/main/resources/assets/magi"
TEXTURES = ("entity/signs", "entity/signs/hanging", "gui/hanging_signs", "entity/boat", "entity/chest_boat")
ITEMS = ("sign", "hanging_sign", "boat", "chest_boat")
# Where the post of a standing sign is: it is of the log, and not of the planks.
POST = (0, 14, 8, 32)
# The veins of the blood willow: along the darkest lines of its planks.
VEIN = ("#4a0b18", "#7c1226", "#7c1226", "#a81c30", "#a81c30", "#a81c30", "#7c1226", "#7c1226", "#4a0b18")
# Where the paddles of a boat begin: they are too narrow for a vein.
PADDLES = 62

jar = images = None


def game(path):
    return Image.open(io.BytesIO(jar.read(f"assets/minecraft/textures/{path}.png"))).convert("RGBA")


def light(color):
    return 0.3 * color[0] + 0.59 * color[1] + 0.11 * color[2]


def tones(name, red=True):
    """The colors of a drawing, from the darkest to the lightest. Without the blood, if it is not ``red``."""
    colors = {c[:3] for _, c in Image.open(images / name / f"{name}.png").convert("RGBA").getcolors() if c[3]}
    if not red:
        colors = {c for c in colors if colorsys.rgb_to_hsv(*(v / 255 for v in c))[1] < 0.65}
    return sorted(colors, key=light)


def paint(path, planks, log, wood):
    """Of the wood is what another wood has in another color."""
    source, other = game(path.format("mangrove")), game(path.format("dark_oak"))
    made = source.copy()
    of_wood = [(x, y) for y in range(source.height) for x in range(source.width)
               if source.getpixel((x, y))[3] and source.getpixel((x, y)) != other.getpixel((x, y))]
    post = {(x, y) for x, y in of_wood if path.startswith("entity/signs/{") and POST[0] <= x < POST[2] and POST[1] <= y < POST[3]}
    for spots, ramp in ((post, log), (set(of_wood) - post, planks)):
        if not spots:
            continue
        levels = [light(source.getpixel(spot)) for spot in spots]
        low, high = min(levels), max(levels)
        for spot in spots:
            step = (light(source.getpixel(spot)) - low) / max(1, high - low)
            made.putpixel(spot, (*ramp[round(step * (len(ramp) - 1))], source.getpixel(spot)[3]))
    if wood == "blood_willow" and not path.startswith("item/"):
        veins(source, made, {spot for spot in set(of_wood) - post if "boat" not in path or spot[0] < PADDLES})
    return made


def veins(source, made, spots):
    dark = sorted({light(source.getpixel(spot)) for spot in spots})
    limit = dark[len(dark) // 5]
    for y in range(source.height):
        run = []
        for x in range(source.width + 1):
            if (x, y) in spots and light(source.getpixel((x, y))) <= limit:
                run.append(x)
                continue
            if len(run) >= len(VEIN) + 2 and (run[0] + 3 * y) % 5 < 4:
                start = run[0] + (run[0] + y * 7) % (len(run) - len(VEIN))
                for i, color in enumerate(VEIN):
                    made.putpixel((start + i, y), (*bytes.fromhex(color[1:]), 255))
            run = []


def main():
    for wood in ("fairy", "ancient", "blood_willow", "gloom", "coconut", "shipwreck"):
        planks = tones(f"{wood}_planks", red=wood != "blood_willow")
        log = tones(f"{wood}_log")
        for folder in TEXTURES:
            to = ASSETS / f"textures/{folder}/{wood}.png"
            to.parent.mkdir(parents=True, exist_ok=True)
            paint(folder + "/{}", planks, log, wood).save(to, optimize=True)
        for item in ITEMS:
            name = f"{wood}_{item}"
            paint("item/{}_" + item, planks, log, wood).save(ASSETS / f"textures/item/{name}.png", optimize=True)
            model = {"parent": "minecraft:item/generated", "textures": {"layer0": f"magi:item/{name}"}}
            (ASSETS / f"models/item/{name}.json").write_text(json.dumps(model, indent=2) + "\n")
        for kind, particle in (("sign", f"{wood}_planks"), ("hanging_sign", f"stripped_{wood}_log")):
            (ASSETS / f"models/block/{wood}_{kind}.json").write_text(
                json.dumps({"textures": {"particle": f"magi:block/{particle}"}}, indent=2) + "\n")
            for block in (f"{wood}_{kind}", f"{wood}_wall_{kind}"):
                states = {"variants": {"": {"model": f"magi:block/{wood}_{kind}"}}}
                (ASSETS / f"blockstates/{block}.json").write_text(json.dumps(states, indent=2) + "\n")


if __name__ == "__main__":
    if len(sys.argv) != 3:
        sys.exit(__doc__)
    jar, images = zipfile.ZipFile(sys.argv[1]), Path(sys.argv[2])
    main()

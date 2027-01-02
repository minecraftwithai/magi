"""Takes the armors, tools and weapons of art/equipamentos to the game.

    python art/gear_to_game.py <images>

<images> has one folder for each drawing, as texture-gen leaves them, with <name>.png and, if some of it shines,
<name>_emissive.png. It writes the icons, the worn armors, the pieces in 3D (assets/magi/pieces) and the models of the items,
with how each one lies in the hand. It needs anima3d and Pillow, as to_game.py.
"""

import json
import math
import sys
from pathlib import Path

import numpy as np
from PIL import Image

from anima3d.core.bbmodel.read import parse_bbmodel
from to_game import ASSETS, boxes, shape, short

DRAWINGS = Path(__file__).parent / "equipamentos"
TRIANGLE = Path(__file__).parent / "triangulo"
ARMOR = ("helmet", "chestplate", "leggings", "boots")
TOOLS = ("sword", "pickaxe", "axe", "shovel", "hoe")
KITS = {
    # kit: (names of its armor, names of its tools, its relief)
    "snake_skin": ([f"snake_skin{c}" for c in ("", "_sand", "_black", "_teal")], [f"snake_fang{c}" for c in ("", "_sand", "_black", "_teal")], "scales"),
    "eel_skin": ([f"eel_skin{c}" for c in ("", "_violet", "_red", "_abyss")], None, "scales"),
    "salamander": ([f"salamander{c}" for c in ("", "_soul", "_crimson", "_warped")], None, "plumes"),
    "basilisk": (["basilisk"], None, "relief"),
    **{f"{e}_dragon": ([f"{e}_dragon"], None, "relief") for e in ("fire", "ice", "lightning", "water")},
}
FLAT = ("reinforced_gold_ingot", "reinforced_gold_shears", "fire_dragon_hide", "ice_dragon_hide", "lightning_dragon_hide", "water_dragon_hide",
        "griffin_arrow", "ghost_arrow", "wolf_hood", "invisibility_cloak")
WORN = ("wolf_hood_worn", "invisibility_cloak_worn", "spider_gloves_worn", "golem_gauntlet_worn")
SOLID = {"trench_anchor": "trench_anchor_model", "salamander_staff": "salamander_staff_model",
         "salamander_staff_soul": "salamander_staff_soul_model", "crystal_ray": "crystal_ray_model", "giant_shield": "giant_shield_model",
         "tusk_shield": "tusk_shield_model", "ogre_club": None}

# ------------------------------------------------------------------ how they lie in the hand


def turn(axis, degrees):
    c, s = math.cos(math.radians(degrees)), math.sin(math.radians(degrees))
    return np.array({"x": [[1, 0, 0], [0, c, -s], [0, s, c]], "y": [[c, 0, s], [0, 1, 0], [-s, 0, c]], "z": [[c, -s, 0], [s, c, 0], [0, 0, 1]]}[axis])


def matrix(turned=None, moved=(0, 0, 0)):
    out = np.eye(4)
    if turned is not None:
        out[:3, :3] = turned
    out[:3, 3] = moved
    return out


def hand(raised, inward=0.0):
    """From where the game draws an item in the right hand to the player, in pixels: up is up, the front is -z and the right is +x."""
    arm = matrix(moved=(-5, 2, 0)) @ matrix(turn("y", -inward) @ turn("x", -raised))
    held = matrix(turn("x", -90) @ turn("y", 180)) @ matrix(moved=(1, 2, -10))
    return matrix(np.diag([-1, -1, 1]), (0, 24, 0)) @ arm @ held


def display(place, raised=18.0, inward=0.0):
    """The numbers of the model for a piece that must be at ``place`` of the player while the arm is so."""
    m = np.linalg.inv(hand(raised, inward)) @ place
    scale = float(np.cbrt(np.linalg.det(m[:3, :3])))
    r = m[:3, :3] / scale
    # The game turns around x, then y, then z, each one over the one before.
    y = math.asin(max(-1, min(1, r[0, 2])))
    x, z = math.atan2(-r[1, 2], r[2, 2]), math.atan2(-r[0, 1], r[0, 0])
    return {"rotation": short(np.degrees([x, y, z]), 2), "translation": short(m[:3, 3], 2), "scale": [round(scale, 3)] * 3}


def put(at, grip=(0, 0, 0), scale=1.0, turns=()):
    out = matrix(moved=np.negative(grip))
    out = np.diag([scale, scale, scale, 1]) @ out
    for axis, degrees in turns:
        out = matrix(turn(axis, degrees)) @ out
    return matrix(moved=at) @ out


def eyes(at, grip, scale, turns=()):
    """The same for first person: ``at`` is from the eyes, in pixels."""
    m = put(np.subtract(at, (8.96, -8.32, -11.52)), grip, scale, turns)
    r = m[:3, :3] / scale
    y = math.asin(max(-1, min(1, r[0, 2])))
    x, z = math.atan2(-r[1, 2], r[2, 2]), math.atan2(-r[0, 1], r[0, 0])
    return {"rotation": short(np.degrees([x, y, z]), 2), "translation": short(m[:3, 3], 2), "scale": [scale] * 3}


PALM = (6, 12.4, -3.2)
STAFF = (put(PALM, (0, 10, 0), 0.9, [("x", -40)]), eyes((9.5, -8, -13.5), (0, 10, 0), 0.5, [("x", -22), ("z", 10)]))
# In first person, the first numbers of the big ones are the fist of HeldArm.
HELD = {
    # item: (where it is on the player, where it is from the eyes)
    "trench_anchor": (put(PALM, (0, 23.5, 0), 0.53, [("y", 90), ("x", 6)]), eyes((12.9, -1.8, -22.7), (0, 23.5, 0), 0.46, [("y", 28)])),
    "salamander_staff": STAFF,
    "salamander_staff_soul": STAFF,
    "crystal_ray": (put(PALM, (0, 2, 15), 0.6, [("x", 35)]), eyes((11, -9, -20), (0, 2, 15), 0.6, [("x", 62), ("z", 8)])),
    "giant_shield": (put((7.2, 6.5, -5.4), scale=0.95), eyes((13, -9, -18), (0, 11, 3.2), 0.85, [("y", 8), ("z", 4)])),
    "tusk_shield": (put((7.2, 2.5, -5.6), scale=0.95), eyes((13, -9, -18), (0, 11, 3.2), 0.85, [("y", 8), ("z", 4)])),
}
CLUB = eyes((11, -9, -18), (0, -1, 0), 0.72, [("x", -22), ("z", 8)])
# Raised in front of who blocks.
BLOCKING = {
    name: (put((2.5, low, -9), scale=0.95, turns=[("y", 8)]), eyes((6, -6, -17), (0, 11, 3.2), 0.85, [("y", 6)]))
    for name, low in (("giant_shield", 7), ("tusk_shield", 5))
}
# Flat ones that are not held as a sword.
FLAT_HELD = {
    "poison_dagger": (((0, -90, 55), (0, 4, 0.5), 0.85), ((0, -90, 25), (1.13, 3.2, 1.13), 0.68)),
    "snake_spear": (((0, -90, 10), (0, 5.16, 5.98), 1.6), ((0, -90, 25), (0.2, 3.3, -2.2), 0.85)),
    "ghost_scythe": (((0, -90, 55), (0, 3.04, -1.27), 1.35), ((0, -90, 25), (1.13, 2.37, -0.45), 0.85)),
    "watcher_sword": None,
}


def same_grip(grip, turned, scale, sword_turn, sword_move, sword_scale):
    """Where to move an icon so that its pixel ``grip`` is in the hand where the grip of a sword is."""
    def point(at, turns, size):
        x, y, z = turns
        return turn("x", x) @ turn("y", y) @ turn("z", z) @ ((np.array(at) - 8) * size)
    fist = point((3.5, 3.5, 8), sword_turn, sword_scale) + sword_move
    return turned, short(fist - point((grip[0] + 0.5, 15.5 - grip[1], 8), turned, scale), 2), scale


def gripped(grip, third, third_scale, first, first_scale):
    return (same_grip(grip, third, third_scale, (0, -90, 55), (0, 4, 0.5), 0.85), same_grip(grip, first, first_scale, (0, -90, 25), (1.13, 3.2, 1.13), 0.68))


FLAT_HELD["queen_scepter"] = gripped((3, 12), (0, -90, 30), 1.1, (0, -90, 25), 0.72)
# A little farther, or its big head leaves the screen.
_third, (_turns, _at, _scale) = FLAT_HELD["queen_scepter"]
FLAT_HELD["queen_scepter"] = (_third, (_turns, short(np.add(_at, (-0.9, 0, -2.6)), 2), _scale))
FLAT_HELD["rat_slingshot"] = gripped((4, 11), (0, -90, 45), 0.95, (0, -90, 25), 0.68)

# ------------------------------------------------------------------ what is written


def find(name, end=".bbmodel"):
    return next(path for folder in (DRAWINGS, TRIANGLE) for path in folder.rglob(name + end))


def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def sides(pose):
    third, first = pose
    return {"thirdperson_righthand": third, "firstperson_righthand": first}


def icon(images, name):
    image = Image.open(images / name / f"{name}.png").convert("RGBA")
    if image.size != (16, 16):
        raise SystemExit(f"{name} is not of 16x16")
    image.save(ASSETS / "textures/item" / f"{name}.png", optimize=True)


def flat(name, parent="generated", held=None):
    model = {"parent": f"minecraft:item/{parent}", "textures": {"layer0": f"magi:item/{name}"}}
    if held:
        model["display"] = sides([{"rotation": list(r), "translation": list(t), "scale": [s] * 3} for r, t, s in held])
    write(ASSETS / "models/item" / f"{name}.json", model)


def solid(name, held=None, blocking=None, thrown=False, icon=None):
    """Flat in the inventory. In the hand, the piece in 3D, or nothing if it is drawn on the arm."""
    picture = {"parent": "minecraft:item/generated", "textures": {"layer0": f"magi:item/{icon or name}"}}
    nothing = {"parent": "minecraft:block/block", "textures": {"particle": f"magi:item/{icon or name}"}}

    def model(base):
        return {"loader": "forge:separate_transforms", "gui_light": "front", "base": base,
                "perspectives": {where: picture for where in ("gui", "ground", "fixed")}}

    def in_hand(pose):
        return {"parent": "minecraft:builtin/entity", "textures": nothing["textures"], "display": sides(pose)}

    out = model(in_hand(held) if held else nothing)
    if blocking:
        out["overrides"] = [{"predicate": {"minecraft:blocking": 1}, "model": f"magi:item/{name}_blocking"}]
        write(ASSETS / "models/item" / f"{name}_blocking.json", model(in_hand(blocking)))
    if thrown:
        out["overrides"] = [{"predicate": {"magi:thrown": 1}, "model": f"magi:item/{name}_thrown"}]
        write(ASSETS / "models/item" / f"{name}_thrown.json", model(nothing))
    write(ASSETS / "models/item" / f"{name}.json", out)


def piece(images, drawing, name, only=None, image=None, on=None):
    """A piece in 3D. ``only`` is the part of a larger drawing, which goes to the middle; ``on``, where all of it hangs: its name and its pivot."""
    path = find(drawing) if only is None else next((DRAWINGS.parent / "criaturas").rglob(drawing + ".bbmodel"))
    out = shape(parse_bbmodel(json.loads(path.read_text()))[0], path)
    if only is not None:
        part = next(part for part in out["parts"] if part["name"] == only)
        middle = part["pivot"] * 2
        # It lies on the hand there, and stands on its end here.
        out["parts"] = [{"name": only, "pivot": [0, 0, 0], "turn": [90, 0, 0],
                         "boxes": [short(np.subtract(box[:6], middle)) + box[6:] for box in part["boxes"]]}]
    if on is not None:
        out["parts"] = [{"name": on[0], "pivot": on[1]}] + [part if "parent" in part else part | {"parent": on[0]} for part in out["parts"]]
    picture = Image.open(images / drawing / f"{drawing}.png").convert("RGBA")
    if any(0 < alpha < 255 for alpha in picture.getchannel("A").tobytes()):
        out["see_through"] = True
    target = ASSETS / "pieces" / f"{name}.json"
    target.parent.mkdir(exist_ok=True)
    text = json.dumps(out, separators=(",", ":")).replace('{"name"', '\n{"name"') + "\n"
    if image is None:
        target.write_text(text)
    elif target.read_text() != text:
        raise SystemExit(f"{drawing} has another shape than {name}")
    folder = ASSETS / "textures/piece"
    folder.mkdir(exist_ok=True)
    picture.save(folder / f"{image or name}.png", optimize=True)
    shine = images / drawing / f"{drawing}_emissive.png"
    if shine.is_file():
        Image.open(shine).save(folder / f"{image or name}_emissive.png", optimize=True)


def arrow(name, colors):
    """The arrow in the air: its side, 16 pixels long, and its end."""
    side = ["fff...........t.", ".fFf.........tT.", "..sssssssssssTTt", ".fFf.........tT.", "fff...........t."]
    end = ["f...f", ".f.f.", "..s..", ".f.f.", "f...f"]
    image = Image.new("RGBA", (32, 32))
    for top, rows in ((0, side), (5, end)):
        for y, row in enumerate(rows):
            for x, letter in enumerate(row):
                if letter != ".":
                    image.putpixel((x, top + y), colors[letter])
    folder = ASSETS / "textures/entity/arrow"
    folder.mkdir(parents=True, exist_ok=True)
    image.save(folder / f"{name}.png", optimize=True)


def main():
    images = Path(sys.argv[1])
    for kit, (armors, tools, relief) in KITS.items():
        tools = tools or armors
        for armor, tool in zip(armors, tools, strict=True):
            for name in [f"{armor}_{one}" for one in ARMOR]:
                icon(images, name)
                flat(name)
            for name in [f"{tool}_{one}" for one in TOOLS]:
                icon(images, name)
                flat(name, "handheld")
            for layer in ("layer_1", "layer_2"):
                target = ASSETS / "textures/models/armor" / f"{armor}_{layer}.png"
                target.parent.mkdir(parents=True, exist_ok=True)
                Image.open(images / f"{armor}_{layer}" / f"{armor}_{layer}.png").convert("RGBA").save(target, optimize=True)
            piece(images, f"{armor}_{relief}", kit, image=None if armor == armors[0] else armor)
    for name in FLAT:
        icon(images, name)
        flat(name)
    icon(images, "broken_ogre_club")
    for name, held in FLAT_HELD.items():
        icon(images, name)
        flat(name, "handheld", held)
    for name in WORN:
        piece(images, name, name.removesuffix("_worn"))
    for name in ("spider_gloves", "golem_gauntlet"):
        icon(images, name)
        solid(name)
    club = json.loads((images / "ogre_club/mod/assets/modid/models/item/ogre_club_in_hand.json").read_text())["display"]
    for name, drawing in SOLID.items():
        icon(images, name)
        if drawing is None:
            # The one of the ogre.
            piece(images, "ogre", name, only="club")
            held = [dict(club["thirdperson_righthand"]), CLUB]
        else:
            piece(images, drawing, name)
            held = [display(HELD[name][0]), HELD[name][1]]
        blocking = [display(BLOCKING[name][0], 54, 30), BLOCKING[name][1]] if name in BLOCKING else None
        solid(name, held, blocking, thrown=name in ("trench_anchor", "crystal_ray"))
    piece(images, "chain_link_model", "chain_link")
    for name in [f"abyssal_{one}" for one in (*ARMOR, "helmet_visor", "visor")]:
        icon(images, name)
        flat(name)
    for name in [f"abyssal_{one}" for one in TOOLS]:
        icon(images, name)
        flat(name, "handheld")
    for layer in ("layer_1", "layer_2"):
        # As the image of a player: the left is not the right in a mirror.
        Image.open(images / f"abyssal_{layer}" / f"abyssal_{layer}.png").convert("RGBA").save(
            ASSETS / "textures/models/armor" / f"abyssal_{layer}.png", optimize=True)
    piece(images, "abyssal_visor_worn", "abyssal_visor", on=("head", [0, 24, 0]))
    piece(images, "abyssal_visor_worn_up", "abyssal_visor_up", on=("head", [0, 24, 0]))
    for name, letters in (("griffin_arrow", {"f": (74, 130, 180, 255), "F": (214, 158, 46, 255), "s": (122, 78, 46, 255), "t": (120, 120, 124, 255), "T": (226, 226, 230, 255)}),
                          ("ghost_arrow", {"f": (110, 200, 176, 200), "F": (70, 168, 146, 220), "s": (62, 160, 136, 255), "t": (88, 196, 166, 255), "T": (220, 255, 242, 255)})):
        arrow(name, letters)
    print(len(list((ASSETS / "pieces").glob("*.json"))), "pieces")


if __name__ == "__main__":
    main()

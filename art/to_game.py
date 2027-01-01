"""Turns the drawings (.bbmodel) and the movements (.anim.json) of the creatures into what the game reads.

For each creature it writes assets/magi/creatures/<creature>.json, with its shapes and its moves, and the images of each
color in textures/entity/<creature>/. Run it again after a drawing or a movement changes:

    python art/to_game.py <drawings> <images>

<drawings> has the .bbmodel and .anim.json files, in any folder inside it. <images> has one folder for each drawing, as
texture-gen leaves them, with <name>.png and, if some of it shines, <name>_emissive.png. It needs anima3d and Pillow.
"""

import json
import sys
from pathlib import Path

import numpy as np
from PIL import Image

from anima3d.core.bbmodel.link import link_bones
from anima3d.core.bbmodel.read import parse_bbmodel
from anima3d.core.geometry import apply, bone_corners
from anima3d.core.motion.motion import Motion
from anima3d.core.motion.tracks import sample
from anima3d.domain.animation import AnimationSet

ASSETS = Path(__file__).parent.parent / "src/main/resources/assets/magi"
FACES = ("north", "east", "south", "west", "up", "down")
SAME_IN_ALL = ("_piglet",)
TOLERANCE = {"rotation": 0.3, "position": 0.04, "scale": 0.005}
CREATURES = {
    # creature: (its other shapes, its other colors)
    "elixir_slime": ((), ()),
    "star_owl": ((), ("barn", "gray", "snow")),
    "bluebell_duck": ((), ("brown", "mandarin", "white")),
    "orchid_fairy": (("angry",), ("blue", "gold", "rose")),
    "grove_elf": (("archer",), ()),
    "pearl_unicorn": ((), ("aqua", "night", "sunset")),
    "field_goblin": ((), ()),
    "plains_centaur": ((), ()),
    "farmer_giant": (("can",), ()),
    "marsh_cobra": ((), ("sand", "black", "teal")),
    "witch_rat": ((), ("brown", "caramel", "white")),
    "moss_boar": (("saddled", "piglet"), ("gray", "red", "snow")),
    "storm_griffin": (("saddled",), ()),
    "lost_ghost": ((), ("blue", "rose", "white")),
    "ancient_ghost": ((), ("abyss", "moss", "wine")),
    "night_werewolf": ((), ("brown", "red", "sand", "moon")),
    "crown_spider": ((), ()),
    "crown_spiderling": ((), ()),
    "dark_sorcerer": ((), ("forest", "midnight", "violet")),
    "island_skeleton": ((), ("coral", "drowned", "sand")),
    "reef_mermaid": (("angry",), ("abyss", "coral", "golden")),
    "coral_flamingo": (("flying",), ("orange", "scarlet", "white")),
    "glow_seahorse": ((), ("amber", "forest", "violet")),
    "tide_crab": ((), ("sand", "teal", "violet")),
    "storm_eel": (("charged",), ("violet", "red", "abyss")),
    "mother_of_tides": ((), ()),
    "salamander": (("angry",), ("soul", "crimson", "warped")),
    "salamander_mother": (("attack",), ()),
    "magma_egg": ((), ()),
    "soul_wraith": ((), ("fire", "green", "violet")),
    "fire_dragon": (("breathing",), ()),
    "ice_dragon": (("breathing",), ()),
    "lightning_dragon": (("breathing",), ()),
    "water_dragon": (("breathing",), ()),
    "ogre": ((), ()),
    "basilisk": ((), ()),
    "lake_monster": ((), ()),
    "trench_leviathan": ((), ()),
}


def short(values, digits=3):
    """Numbers without the digits nobody sees."""
    out = []
    for value in values:
        value = round(float(value), digits)
        out.append(int(value) if value == int(value) else value)
    return out


def boxes(path):
    """The boxes of each part as the file has them: the corners and the paint of each face."""
    data = json.loads(path.read_text())
    elements = {element["uuid"]: element for element in data["elements"]}
    out = {}

    def walk(node):
        mine = out.setdefault(node["name"], [])
        for child in node["children"]:
            if not isinstance(child, str):
                walk(child)
                continue
            box = elements[child]
            if any(box.get("rotation") or ()):
                raise SystemExit(f"{path.name}: the box {box['name']} is turned by itself")
            grow = box.get("inflate", 0)
            corners = [v - grow for v in box["from"]] + [v + grow for v in box["to"]]
            paint = [box["faces"][face]["uv"] if box["faces"][face].get("texture") is not None else [0] * 4 for face in FACES]
            mine.append(short(corners) + [n for face in paint for n in short(face)])

    for node in data["outliner"]:
        walk(node)
    return out, [data["resolution"]["width"], data["resolution"]["height"]]


def shape(model, path):
    """Parents before children; the boxes and the children are counted from the pivot of the part."""
    painted, size = boxes(path)
    parts = []
    for bone in model.bones:
        part = {"name": bone.name, "pivot": short(bone.origin)}
        if bone.parent is not None:
            part["parent"] = bone.parent
        if any(bone.rotation):
            part["turn"] = short(bone.rotation)
        if painted.get(bone.name):
            part["boxes"] = painted[bone.name]
        parts.append(part)
    return {"image": size, "parts": parts}


def straight(track, length, channel, loop):
    """The same movement with straight lines between its moments."""
    keys = track.keyframes
    if all(key.ease == "linear" for key in keys[:-1]):
        return [(key.time, key.value) for key in keys]
    count = max(1, round(length * 60))
    even = {length * i / count for i in range(count + 1)}
    moments = {key.time for key in keys} | {key.time - 0.001 for key in keys if key.time > 0.001}
    times = sorted(t for t in even | moments if t <= keys[-1].time)
    values = np.array([keys[-1].value if t >= keys[-1].time else sample(track, t, loop=loop) for t in times], float)
    at = np.array(times)
    keep, stack = {0, len(times) - 1}, [(0, len(times) - 1)]
    while stack:
        a, b = stack.pop()
        if b - a < 2:
            continue
        part = ((at[a + 1 : b] - at[a]) / (at[b] - at[a]))[:, None]
        far = np.abs(values[a] + (values[b] - values[a]) * part - values[a + 1 : b]).max(axis=1)
        worst = int(far.argmax())
        if far[worst] > TOLERANCE[channel]:
            stack += [(a, a + 1 + worst), (a + 1 + worst, b)]
            keep.add(a + 1 + worst)
    return [(times[i], tuple(values[i])) for i in sorted(keep)]


def pace(motion, model, length):
    """How many blocks a second it must go so that its feet do not slide, if they touch the ground."""
    count = max(8, round(length * 40))
    corners = {bone.name: bone_corners(bone) for bone in model.bones if bone.cubes}
    frames = []
    for i in range(count):
        where = motion.at(length * i / count)
        frames.append(np.concatenate([apply(where[name], points) for name, points in corners.items()]))
    back = []
    for now, then in zip(frames, frames[1:] + frames[:1]):
        on_ground = (now[:, 1] < 0.6) & (then[:, 1] < 0.6)
        moved = (then[:, 2] - now[:, 2])[on_ground]
        back += list(moved[moved > 0.02])
    return float(np.median(back)) * count / length / 16 if len(back) > 20 else 0


def main():
    drawings, images = Path(sys.argv[1]), Path(sys.argv[2])
    found = {path.stem: path for path in drawings.rglob("*.bbmodel")}
    moves = {path.name.removesuffix(".anim.json"): path for path in drawings.rglob("*.anim.json")}
    for creature, (others, colors) in CREATURES.items():
        out = {"shapes": {}, "moves": {}}
        names = [creature, *(f"{creature}_{other}" for other in others)]
        for name in names:
            body = name.removeprefix(creature).removeprefix("_") or "main"
            raw = parse_bbmodel(json.loads(found[name].read_text()))[0]
            written = AnimationSet.model_validate_json(moves[name].read_text())
            model = link_bones(raw, written.parents, written.groups)
            out["shapes"][body] = shape(model, found[name])
            image = Image.open(images / name / f"{name}.png").convert("RGBA")
            if any(0 < alpha < 255 for alpha in image.getchannel("A").tobytes()):
                out["shapes"][body]["see_through"] = True
            for spec in written.animations:
                motion = Motion(model, spec)
                move = {"length": short([spec.length])[0]}
                if body != "main":
                    move["shape"] = body
                if spec.loop == "loop":
                    move["loop"] = True
                    if spec.name in ("walk", "run", "gallop", "flee", "sneak", "scuttle", "piglet_trot", "ridden", "spiderling_walk", "charge"):
                        speed = pace(motion, model, spec.length)
                        if speed:
                            move["pace"] = round(speed, 2)
                move["parts"] = {}
                for track in motion.tracks:
                    keys = straight(track, spec.length, track.channel, spec.loop == "loop")
                    digits = 3 if track.channel == "scale" else 2
                    move["parts"].setdefault(track.bone, {})[track.channel] = [
                        n for time, value in keys for n in short([time]) + short(value, digits)]
                out["moves"][spec.name] = move
        for color in colors:
            path = found[f"{creature}_{color}"]
            same = boxes(path)[0] == boxes(found[creature])[0]
            if not same:
                written = AnimationSet.model_validate_json(moves[creature].read_text())
                raw = parse_bbmodel(json.loads(path.read_text()))[0]
                out["shapes"][color] = shape(link_bones(raw, written.parents, written.groups), path)
        folder = ASSETS / "textures/entity" / creature
        folder.mkdir(parents=True, exist_ok=True)
        for name in names:
            body = name.removeprefix(creature)
            for color in ("", *colors):
                full = f"{creature}{'_' if color else ''}{color}{body}"
                if not (images / full / f"{full}.png").is_file():
                    if body not in SAME_IN_ALL:
                        raise SystemExit(f"{full} has no drawing: it would be seen in the first color")
                    continue
                target = (color or "main") + body
                Image.open(images / full / f"{full}.png").save(folder / f"{target}.png", optimize=True)
                shine = images / full / f"{full}_emissive.png"
                if shine.is_file():
                    Image.open(shine).save(folder / f"{target}_emissive.png", optimize=True)
        path = ASSETS / "creatures" / f"{creature}.json"
        path.parent.mkdir(exist_ok=True)
        text = json.dumps(out, separators=(",", ":"))
        path.write_text(text.replace('{"name"', '\n{"name"').replace('"length"', '\n"length"').replace('"moves"', '\n"moves"') + "\n")
        print(creature, len(text) // 1024, "KB", {name: move["pace"] for name, move in out["moves"].items() if "pace" in move})


if __name__ == "__main__":
    main()

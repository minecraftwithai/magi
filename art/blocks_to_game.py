"""Takes the ores, crystals, woods, plants and craft items of art/bosque, art/assombrada, art/recife and art/triangulo to the game.

    python art/blocks_to_game.py <images>

<images> has one folder for each drawing, as texture-gen leaves them: <name>.png and, if it is in 3D, the model beside it
(<name>.block.json or <name>.item.json). It writes the textures, the models and the blockstates. It needs Pillow.
"""

import json
import sys
from colorsys import hsv_to_rgb, rgb_to_hsv
from itertools import combinations
from math import cos, radians, sin
from pathlib import Path

from PIL import Image

ASSETS = Path(__file__).parent.parent / "src/main/resources/assets/magi"
VEINS = ("sap", "ember", "frost", "storm", "tide", "veil")
WOODS = ("fairy", "ancient", "blood_willow", "gloom", "coconut", "shipwreck")
# From a ship, and not from a tree.
WITHOUT_TREE = ("shipwreck",)
BUDS = ("small_abyssal_bud", "medium_abyssal_bud", "large_abyssal_bud", "abyssal_cluster")
DRAGONS = ("fire", "ice", "lightning", "water")
# The egg, as that of the game: from the bottom, where each piece begins and how far it is from the side of the block.
EGG = ((0, 3), (1, 2), (3, 1), (8, 2), (11, 3), (13, 5), (15, 6), (16, 0))
FIRES = ("white", "blue", "red", "black", "green", "yellow")
THREADS = ("moon_thread", "web_ball", "unicorn_lock", "royal_silk")
ARMOR = ("helmet", "chestplate", "leggings", "boots")
GRAVESTONES = ("arch", "cross", "broken", "witch")
# As the moon of the game counts them.
MOONS = ("full", "waning_gibbous", "third_quarter", "waning_crescent", "new", "waxing_crescent", "first_quarter", "waxing_gibbous")
CUTOUT = "minecraft:cutout"
# The pieces of a leaf of the coconut palm, and how much each one climbs: of those to a side and of those to a corner.
FRONDS = ("coconut_frond_base", "coconut_frond", "coconut_frond_tip")
TO_SIDE = (9, 6, (28, -6, -52))
TO_CORNER = (8, 7, (48, 10, -38))
SIDES = ("north", "east", "south", "west")
TURNS = {"north": 0, "east": 90, "south": 180, "west": 270}

images = Path()


def write(path, data):
    target = ASSETS / f"{path}.json"
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text(json.dumps(data, indent=2) + "\n")


def picture(name, to, file=None, animation=None):
    """``to`` is the path under textures."""
    target = ASSETS / "textures" / f"{to}.png"
    target.parent.mkdir(parents=True, exist_ok=True)
    Image.open(images / name / f"{file or name}.png").convert("RGBA").save(target, optimize=True)
    if animation:
        target.with_suffix(".png.mcmeta").write_text(json.dumps({"animation": animation}, indent=2) + "\n")


def block_model(name, parent, textures, render=None, **more):
    model = {"parent": parent}
    if render:
        model["render_type"] = render
    write(f"models/block/{name}", model | {"textures": textures} | more)


def states(name, variants):
    write(f"blockstates/{name}", {"variants": variants})


def one(name, model=None):
    states(name, {"": {"model": f"magi:block/{model or name}"}})


def of_block(name, model=None):
    write(f"models/item/{name}", {"parent": f"magi:block/{model or name}"})


def flat(name, texture=None, parent="minecraft:item/generated"):
    write(f"models/item/{name}", {"parent": parent, "textures": {"layer0": f"magi:{texture or 'item/' + name}"}})


def icon(name, drawing=None, parent="minecraft:item/generated"):
    picture(drawing or name, f"item/{name}")
    flat(name, parent=parent)


def solid(name, drawing=None, kind="block"):
    """A piece in 3D, from the model that texture-gen made."""
    drawing = drawing or name
    model = json.loads((images / drawing / f"{drawing}.{kind}.json").read_text())
    for key, texture in model["textures"].items():
        if texture.startswith("modid:"):
            model["textures"][key] = texture.replace(f"modid:{kind}/{drawing}", f"magi:{kind}/{name}")
    picture(drawing, f"{kind}/{name}")
    if (images / drawing / f"{drawing}_particle.png").is_file():
        picture(drawing, f"{kind}/{name}_particle", f"{drawing}_particle")
    write(f"models/{kind}/{name}", model)


def cube(name, drawing=None):
    picture(drawing or name, f"block/{name}")
    block_model(name, "minecraft:block/cube_all", {"all": f"magi:block/{name}"})
    one(name)
    of_block(name)


def cross(name, drawing=None, file=None):
    picture(drawing or name, f"block/{name}", file)
    block_model(name, "minecraft:block/cross", {"cross": f"magi:block/{name}"}, CUTOUT)


def in_hand(name, overrides=None):
    """Flat in the inventory and on the ground, in 3D in the hand."""
    picture(name, f"item/{name}")
    solid(f"{name}_in_hand", kind="item")
    flat_one = {"parent": "minecraft:item/generated", "textures": {"layer0": f"magi:item/{name}"}}
    model = {"loader": "forge:separate_transforms", "gui_light": "front", "base": {"parent": f"magi:item/{name}_in_hand"},
             "perspectives": {where: flat_one for where in ("gui", "ground", "fixed")}}
    write(f"models/item/{name}", model | (overrides or {}))


# ------------------------------------------------------------------ the veins

def ore(name, drawing, side, top=None):
    """The crystal over the stone of the game itself."""
    def box(texture, ends):
        return {"from": [0, 0, 0], "to": [16, 16, 16],
                "faces": {face: {"uv": [0, 0, 16, 16], "texture": ends if face in ("up", "down") else texture, "cullface": face}
                          for face in (*SIDES, "up", "down")}}
    block_model(name, "minecraft:block/block", {"side": side, "end": top or side, "ore": f"magi:block/{drawing}", "particle": side}, CUTOUT,
                elements=[box("#side", "#end"), box("#ore", "#ore")])
    one(name)
    of_block(name)


def veins():
    for vein in VEINS:
        drawing = f"crystal_ore_{vein}"
        picture(drawing, f"block/{drawing}")
        if vein == "ember":
            ore(drawing, drawing, "minecraft:block/basalt_side", "minecraft:block/basalt_top")
        else:
            ore(drawing, drawing, "minecraft:block/stone")
            ore(f"deepslate_{drawing}", drawing, "minecraft:block/deepslate", "minecraft:block/deepslate_top")
        cube(f"crystal_lamp_{vein}")
        for name in (f"crystal_raw_{vein}", f"crystal_{vein}"):
            icon(name)
        icon(f"{vein}_dust", "ember_dust_novo" if vein == "ember" else None)
        in_hand(f"crystal_staff_{vein}")
        for piece in ARMOR:
            icon(f"crystal_{vein}_{piece}")
        for layer in ("layer_1", "layer_2"):
            picture(f"crystal_{vein}_{layer}", f"models/armor/crystal_{vein}_{layer}")
    picture("jet_ore", "block/jet_ore")
    ore("jet_ore", "jet_ore", "minecraft:block/stone")
    ore("deepslate_jet_ore", "jet_ore", "minecraft:block/deepslate", "minecraft:block/deepslate_top")
    for name in ("jet", "reinforced_handle"):
        icon(name)
    for name in ("ember_bricks", "frost_bricks"):
        cube(name)
    icon("sap_lantern")
    solid("sap_lantern", "sap_lantern_block")
    solid("sap_lantern_hanging")
    states("sap_lantern", {"hanging=false": {"model": "magi:block/sap_lantern"}, "hanging=true": {"model": "magi:block/sap_lantern_hanging"}})


# ------------------------------------------------------------------ the woods

def pillar(name, side, end):
    textures = {"side": f"magi:block/{side}", "end": f"magi:block/{end}"}
    block_model(name, "minecraft:block/cube_column", textures)
    block_model(f"{name}_horizontal", "minecraft:block/cube_column_horizontal", textures)
    states(name, {"axis=x": {"model": f"magi:block/{name}_horizontal", "x": 90, "y": 90}, "axis=y": {"model": f"magi:block/{name}"},
                  "axis=z": {"model": f"magi:block/{name}_horizontal", "x": 90}})
    of_block(name)


def stairs(name, texture):
    textures = {key: f"magi:block/{texture}" for key in ("bottom", "top", "side")}
    for end, parent in (("", "stairs"), ("_inner", "inner_stairs"), ("_outer", "outer_stairs")):
        block_model(name + end, f"minecraft:block/{parent}", textures)
    variants = {}
    for facing, turn in (("east", 0), ("north", 270), ("south", 90), ("west", 180)):
        for half in ("bottom", "top"):
            for shape in ("inner_left", "inner_right", "outer_left", "outer_right", "straight"):
                y = turn
                if shape.endswith("_left") and half == "bottom":
                    y -= 90
                elif shape.endswith("_right") and half == "top":
                    y += 90
                variant = {"model": f"magi:block/{name}{'' if shape == 'straight' else '_' + shape.split('_')[0]}"}
                if half == "top":
                    variant["x"] = 180
                if y % 360:
                    variant["y"] = y % 360
                if len(variant) > 1:
                    variant["uvlock"] = True
                variants[f"facing={facing},half={half},shape={shape}"] = variant
    states(name, variants)
    of_block(name)


def slab(name, texture):
    textures = {key: f"magi:block/{texture}" for key in ("bottom", "top", "side")}
    block_model(name, "minecraft:block/slab", textures)
    block_model(f"{name}_top", "minecraft:block/slab_top", textures)
    states(name, {"type=bottom": {"model": f"magi:block/{name}"}, "type=double": {"model": f"magi:block/{texture}"},
                  "type=top": {"model": f"magi:block/{name}_top"}})
    of_block(name)


def fence(name, texture):
    textures = {"texture": f"magi:block/{texture}"}
    for end in ("post", "side", "inventory"):
        block_model(f"{name}_{end}", f"minecraft:block/fence_{end}", textures)
    parts = [{"apply": {"model": f"magi:block/{name}_post"}}]
    for side in SIDES:
        apply = {"model": f"magi:block/{name}_side", "uvlock": True}
        if TURNS[side]:
            apply["y"] = TURNS[side]
        parts.append({"when": {side: "true"}, "apply": apply})
    write(f"blockstates/{name}", {"multipart": parts})
    of_block(name, f"{name}_inventory")


def fence_gate(name, texture):
    for end, parent in (("", ""), ("_open", "_open"), ("_wall", "_wall"), ("_wall_open", "_wall_open")):
        block_model(name + end, f"minecraft:block/template_fence_gate{parent}", {"texture": f"magi:block/{texture}"})
    variants = {}
    for facing, turn in (("east", 270), ("north", 180), ("south", 0), ("west", 90)):
        for wall in (False, True):
            for opened in (False, True):
                variant = {"model": f"magi:block/{name}{'_wall' * wall}{'_open' * opened}", "uvlock": True}
                if turn:
                    variant["y"] = turn
                variants[f"facing={facing},in_wall={str(wall).lower()},open={str(opened).lower()}"] = variant
    states(name, variants)
    of_block(name)


def button(name, texture):
    textures = {"texture": f"magi:block/{texture}"}
    for end, parent in (("", "button"), ("_pressed", "button_pressed"), ("_inventory", "button_inventory")):
        block_model(name + end, f"minecraft:block/{parent}", textures)
    variants = {}
    for face in ("ceiling", "floor", "wall"):
        for facing, turn in TURNS.items():
            for powered in (False, True):
                variant = {"model": f"magi:block/{name}{'_pressed' * powered}"}
                y = (turn + 180) % 360 if face == "ceiling" else turn
                if face == "wall":
                    variant |= {"uvlock": True, "x": 90}
                elif face == "ceiling":
                    variant["x"] = 180
                if y:
                    variant["y"] = y
                variants[f"face={face},facing={facing},powered={str(powered).lower()}"] = variant
    states(name, variants)
    of_block(name, f"{name}_inventory")


def pressure_plate(name, texture):
    for end, parent in (("", "pressure_plate_up"), ("_down", "pressure_plate_down")):
        block_model(name + end, f"minecraft:block/{parent}", {"texture": f"magi:block/{texture}"})
    states(name, {"powered=false": {"model": f"magi:block/{name}"}, "powered=true": {"model": f"magi:block/{name}_down"}})
    of_block(name)


def door(name):
    picture(f"{name}_top", f"block/{name}_top")
    picture(f"{name}_bottom", f"block/{name}_bottom")
    textures = {"bottom": f"magi:block/{name}_bottom", "top": f"magi:block/{name}_top"}
    for half in ("bottom", "top"):
        for hinge in ("left", "right"):
            for opened in ("", "_open"):
                block_model(f"{name}_{half}_{hinge}{opened}", f"minecraft:block/door_{half}_{hinge}{opened}", textures, CUTOUT)
    variants = {}
    for facing, turn in (("east", 0), ("north", 270), ("south", 90), ("west", 180)):
        for half in ("lower", "upper"):
            for hinge in ("left", "right"):
                for opened in (False, True):
                    y = (turn + (90 if hinge == "left" else 270) * opened) % 360
                    variant = {"model": f"magi:block/{name}_{'bottom' if half == 'lower' else 'top'}_{hinge}{'_open' * opened}"}
                    if y:
                        variant["y"] = y
                    variants[f"facing={facing},half={half},hinge={hinge},open={str(opened).lower()}"] = variant
    states(name, variants)
    icon(name, f"{name}_icon")


def trapdoor(name):
    picture(name, f"block/{name}")
    for end in ("bottom", "top", "open"):
        block_model(f"{name}_{end}", f"minecraft:block/template_orientable_trapdoor_{end}", {"texture": f"magi:block/{name}"}, CUTOUT)
    variants = {}
    for facing, turn in TURNS.items():
        for half in ("bottom", "top"):
            for opened in (False, True):
                variant = {"model": f"magi:block/{name}_{'open' if opened else half}"}
                y = turn
                if opened and half == "top":
                    variant["x"] = 180
                    y = (turn + 180) % 360
                if y:
                    variant["y"] = y
                variants[f"facing={facing},half={half},open={str(opened).lower()}"] = variant
    states(name, variants)
    of_block(name, f"{name}_bottom")


def branch(name, bark):
    """A thin piece with an end to each side that has another one, and a point if it only has one. The veins of the bark go along it."""
    def box(start, end, faces):
        return {"from": start, "to": end, "faces": {face: {"texture": "#bark"} | more for face, more in faces.items()}}
    textures = {"bark": f"magi:block/{bark}", "particle": f"magi:block/{bark}"}
    around = {"east": {}, "west": {}, "north": {}, "south": {}}
    block_model(f"{name}_core", "minecraft:block/block", textures, elements=[box([6, 6, 6], [10, 10, 10], around | {"up": {}, "down": {}})])
    along = {"uv": [6, 0, 10, 6], "rotation": 90}
    block_model(f"{name}_end", "minecraft:block/block", textures,
                elements=[box([6, 6, 0], [10, 10, 6], {"east": along, "west": along, "up": {"uv": [6, 0, 10, 6]}, "down": {"uv": [6, 0, 10, 6]}})])
    thin = {"uv": [7, 6, 9, 13], "rotation": 90}
    block_model(f"{name}_tip", "minecraft:block/block", textures, elements=[
        box([6, 6, 0], [10, 10, 6], {"east": along, "west": along, "up": {"uv": [6, 0, 10, 6]}, "down": {"uv": [6, 0, 10, 6]}, "south": {}}),
        box([7, 7, 6], [9, 9, 13], {"east": thin, "west": thin, "up": {"uv": [7, 6, 9, 13]}, "down": {"uv": [7, 6, 9, 13]}, "south": {}})])
    block_model(f"{name}_inventory", "minecraft:block/block", textures, elements=[
        box([6, 0, 6], [10, 16, 10], around | {"up": {}, "down": {}}), box([10, 5, 6], [15, 9, 10], around | {"up": {}, "down": {}}),
        box([11, 9, 6], [15, 14, 10], around | {"up": {}}), box([1, 9, 6], [6, 13, 10], around | {"up": {}, "down": {}})])
    turns = {side: {"y": turn} if turn else {} for side, turn in TURNS.items()} | {"up": {"x": 270}, "down": {"x": 90}}
    alone = {side: "false" for side in turns}
    parts = [{"when": {"OR": [alone] + [{a: "true", b: "true"} for a, b in combinations(turns, 2)]}, "apply": {"model": f"magi:block/{name}_core"}}]
    for side, turn in turns.items():
        parts.append({"when": {"OR": [{side: "true", other: "true"} for other in turns if other != side]}, "apply": {"model": f"magi:block/{name}_end"} | turn})
        parts.append({"when": alone | {side: "true"}, "apply": {"model": f"magi:block/{name}_tip"} | turn})
    write(f"blockstates/{name}", {"multipart": parts})
    of_block(name, f"{name}_inventory")


def tree(wood):
    leaves = f"{wood}_leaves"
    picture(leaves, f"block/{leaves}")
    block_model(leaves, "minecraft:block/leaves", {"all": f"magi:block/{leaves}"}, "minecraft:cutout_mipped")
    one(leaves)
    of_block(leaves)
    cross(f"{wood}_sapling")
    one(f"{wood}_sapling")
    if wood != "coconut":
        flat(f"{wood}_sapling", f"block/{wood}_sapling")


def woods():
    for wood in WOODS:
        for drawing, name in ((f"{wood}_log", f"{wood}_log"), (f"{wood}_log_top", f"{wood}_log_top"),
                              (f"{wood}_stripped_log", f"stripped_{wood}_log"), (f"{wood}_stripped_log_top", f"stripped_{wood}_log_top")):
            picture(drawing if (images / drawing).is_dir() else name, f"block/{name}")
        for name in (f"{wood}_log", f"stripped_{wood}_log"):
            pillar(name, name, f"{name}_top")
            pillar(name.replace("_log", "_wood"), name, name)
        planks = f"{wood}_planks"
        cube(planks)
        stairs(f"{wood}_stairs", planks)
        slab(f"{wood}_slab", planks)
        fence(f"{wood}_fence", planks)
        fence_gate(f"{wood}_fence_gate", planks)
        pressure_plate(f"{wood}_pressure_plate", planks)
        button(f"{wood}_button", planks)
        door(f"{wood}_door")
        trapdoor(f"{wood}_trapdoor")
        if wood not in WITHOUT_TREE:
            tree(wood)
        in_hand(f"{wood}_wand", {"overrides": [{"predicate": {"magi:thread": (i + 1) / 4}, "model": f"magi:item/wand/{wood}_{thread}"}
                                                for i, thread in enumerate(THREADS)]})
        for thread in THREADS:
            text = (ASSETS / f"models/item/wand/oak_{thread}.json").read_text()
            (ASSETS / f"models/item/wand/{wood}_{thread}.json").write_text(text.replace("oak_wand", f"{wood}_wand"))
    branch("gloom_branch", "gloom_log")
    for name, end in (("mossy_ancient_log", "ancient_log_top"), ("blood_willow_log_sap", "blood_willow_log_top")):
        picture(name, f"block/{name}")
        pillar(name, name, end)


# ------------------------------------------------------------------ the plants

def plants():
    for name, drawing in (("bluebell", None), ("elixir_mushroom", None), ("fairy_orchid", "fairy_orchid_3d"), ("frost_flower", None),
                          ("ogre_root", None), ("veil_lily", None), ("salt_cactus", None), ("clover_patch", None)):
        solid(name, drawing)
        one(name)
        if name != "clover_patch":
            icon(name, f"{name}_icon")
    icon("four_leaf_clover")
    for name in ("thunder_herb", "inverted_nettle", "soul_ember", "acid_fungus"):
        cross(name)
        one(name)
        flat(name, f"block/{name}")
    for age in range(3):
        solid(f"forest_fruit_{age}")
    states("forest_fruit", {f"age={age}": {"model": f"magi:block/forest_fruit_{age}"} for age in range(3)})
    icon("forest_fruit")
    for name, tip in (("mist_vine", "mist_vine_tip"), ("blood_willow_curtain", "blood_willow_curtain_tip")):
        cross(name)
        cross(tip)
        states(name, {"tip=false": {"model": f"magi:block/{name}"}, "tip=true": {"model": f"magi:block/{tip}"}})
        flat(name, f"block/{tip}")
    cross("foxglove_bottom", "foxglove", "foxglove")
    cross("foxglove_top", "foxglove", "foxglove_upper")
    states("foxglove", {"half=lower": {"model": "magi:block/foxglove_bottom"}, "half=upper": {"model": "magi:block/foxglove_top"}})
    icon("foxglove", "foxglove_icon")
    cross("mail_reed")
    cross("mail_reed_top")
    states("mail_reed", {"tip=false": {"model": "magi:block/mail_reed"}, "tip=true": {"model": "magi:block/mail_reed_top"}})
    icon("mail_reed", "mail_reed_icon")
    solid("abyss_lotus")
    solid("abyss_lotus_closed")
    states("abyss_lotus", {"open=true": {"model": "magi:block/abyss_lotus"}, "open=false": {"model": "magi:block/abyss_lotus_closed"}})
    icon("abyss_lotus", "abyss_lotus_icon")
    icon("bloody_sap")


# ------------------------------------------------------------------ craft

def craft():
    for name in ("precious_shard", "mortar", "capture_jar", "elixir_flask", "tide_flask", "horn_flask", "gold_dust", "horn_dust", "fairy_pigment"):
        icon(name)
    solid("owl_post")
    solid("owl_post_mail")
    states("owl_post", {f"facing={side},mail={mail}": {"model": f"magi:block/owl_post{'_mail' if mail == 'true' else ''}"} | ({"y": turn} if turn else {})
                        for side, turn in TURNS.items() for mail in ("false", "true")})
    icon("owl_post", "owl_post_icon")
    for color in FIRES:
        name = f"{color}_campfire"
        icon(name)
        picture(f"{name}_fire", f"block/{name}_fire", animation={"frametime": 2})
        picture(f"{name}_log_lit", f"block/{name}_log_lit", animation={"interpolate": True, "frametime": 20})
        block_model(name, "minecraft:block/template_campfire",
                    {"fire": f"magi:block/{name}_fire", "lit_log": f"magi:block/{name}_log_lit"}, CUTOUT)
        variants = {}
        for side, turn in (("south", 0), ("west", 90), ("north", 180), ("east", 270)):
            for lit in ("false", "true"):
                variants[f"facing={side},lit={lit}"] = {"model": f"magi:block/{name}" if lit == "true" else "minecraft:block/campfire_off"} \
                    | ({"y": turn} if turn else {})
        states(name, variants)


# ------------------------------------------------------------------ the haunted forest

def turned(name):
    states(name, {f"facing={side}": {"model": f"magi:block/{name}"} | ({"y": turn} if turn else {}) for side, turn in TURNS.items()})


def haunted():
    for kind in GRAVESTONES:
        name = f"gravestone_{kind}"
        solid(name)
        turned(name)
        of_block(name)
    cube("veil_heart")
    solid("rune_pillar")
    turned("rune_pillar")
    of_block("rune_pillar")
    # The bell swings: what hangs is apart from the posts and the bar.
    solid("cracked_bell", "cracked_bell_block")
    path = ASSETS / "models/block/cracked_bell.json"
    model = json.loads(path.read_text())
    hangs = [one for one in model["elements"] if one["from"][0] in (4, 5)]
    write("models/block/cracked_bell_body", model | {"elements": hangs})
    write("models/block/cracked_bell", model | {"elements": [one for one in model["elements"] if one not in hangs]})
    turned("cracked_bell")
    icon("cracked_bell")
    for i, moon in enumerate(MOONS):
        icon(f"lunar_clock_{moon}")
    write("models/item/lunar_clock", {"parent": "minecraft:item/generated", "textures": {"layer0": "magi:item/lunar_clock_full"}, "overrides": [
        {"predicate": {"magi:moon": i / len(MOONS)}, "model": f"magi:item/lunar_clock_{moon}"} for i, moon in enumerate(MOONS) if i]})
    icon("sorcerer_barrel")


# ------------------------------------------------------------------ the reef

def frond(pieces, turn, lean, cell=(0, 0)):
    """Pieces of a leaf, each one from where the one before ends, with any slant: the game alone only has five of them.

    ``cell`` is where the block is, from the one the leaf comes out of."""
    y, z, climbs = lean
    turned_x, turned_z = cos(radians(turn)), sin(radians(turn))
    children = {}
    for i, climb in enumerate(climbs):
        up, out = sin(radians(climb)), cos(radians(climb))
        if i in pieces:
            # Of a flat piece that ends at z = 16: slanted, put in its place, and turned around the middle of the block.
            rows = []
            for across, along in ((turned_x, turned_z), (-turned_z, turned_x)):
                rows.append([across, along * up, along * out, 8 - 8 * across + along * (z - 8 - 16 * out)])
            rows.insert(1, [0, out, -up, y + 16 * up])
            rows[0][3] -= 16 * cell[0]
            rows[2][3] -= 16 * cell[1]
            matrix = [[round(n, 5) for n in row[:3]] + [round(row[3] / 16, 5)] for row in rows]
            texture = f"magi:block/{FRONDS[i]}"
            children[f"{FRONDS[i]}_{turn}"] = {
                "loader": "forge:elements", "ambientocclusion": False, "render_type": CUTOUT, "textures": {"frond": texture, "particle": texture},
                "transform": {"matrix": matrix}, "elements": [{"from": [0, 0, 0], "to": [16, 0, 16], "shade": False, "faces": {
                    "up": {"uv": [0, 0, 16, 16], "texture": "#frond"}, "down": {"uv": [0, 16, 16, 0], "texture": "#frond"}}}]}
        y += 16 * up
        z -= 16 * out
    return children


def palm():
    for name in FRONDS:
        picture(name, f"block/{name}")
    picture("coconut_husk", "block/coconut_husk")
    young = Image.open(images / "coconut_husk/coconut_husk.png").convert("RGBA")
    for x in range(young.width):
        for y in range(young.height):
            *color, alpha = young.getpixel((x, y))
            _, strong, light = rgb_to_hsv(*(one / 255 for one in color))
            young.putpixel((x, y), (*(round(one * 255) for one in hsv_to_rgb(0.24, min(1, strong * 1.05), min(1, light * 1.15))), alpha))
    young.save(ASSETS / "textures/block/young_coconut_husk.png", optimize=True)

    bark = {"bark": "magi:block/coconut_log", "end": "magi:block/coconut_log_top", "particle": "magi:block/coconut_log"}

    def piece(start, end, sides, ends):
        return {"from": start, "to": end, "faces": {side: {"uv": sides, "texture": "#bark"} for side in SIDES}
                | {side: {"uv": ends, "texture": "#end"} for side in ("up", "down")}}

    # Each piece of the trunk is some pixels to a side of the one below.
    parts = [{"when": {"foot": "true"}, "apply": {"model": "magi:block/coconut_trunk_foot"}}]
    block_model("coconut_trunk_foot", "minecraft:block/block", bark, elements=[
        piece([1, 0, 1], [15, 12, 15], [1, 4, 15, 16], [1, 1, 15, 15]), piece([3, 12, 3], [13, 16, 13], [3, 0, 13, 4], [3, 3, 13, 13])])
    for shift in range(16):
        x = shift - 5
        block_model(f"coconut_trunk_{shift}", "minecraft:block/block", bark, elements=[piece([x, 0, 3], [x + 10, 16, 13], [3, 0, 13, 16], [3, 3, 13, 13])])
        for side, turn in TURNS.items():
            turn = (turn - 90) % 360
            parts.append({"when": {"foot": "false", "shift": str(shift), "facing": side},
                          "apply": {"model": f"magi:block/coconut_trunk_{shift}"} | ({"y": turn} if turn else {})})
    write("blockstates/coconut_trunk", {"multipart": parts})

    crown = {"heart": {"loader": "forge:elements", "ambientocclusion": False, "render_type": CUTOUT, "textures": bark,
                       "elements": [piece([4, 0, 4], [12, 8, 12], [4, 0, 12, 8], [4, 4, 12, 12])]}}
    for turn in range(0, 360, 45):
        crown |= frond((0,), turn, TO_CORNER if turn % 90 else TO_SIDE)

    def leaves(name, children):
        write(f"models/block/{name}", {"loader": "forge:composite", "parent": "minecraft:block/block", "ambientocclusion": False,
                                       "textures": {"particle": "magi:block/coconut_frond"}, "children": children})
    leaves("coconut_crown", crown)
    one("coconut_crown")
    leaves("coconut_frond_side", frond((1, 2), 0, TO_SIDE, (0, -1)))
    leaves("coconut_frond_corner", frond((1, 2), 45, TO_CORNER, (-1, -1)))
    states("coconut_frond", {f"turn={turn}": {"model": f"magi:block/coconut_frond_{'corner' if turn % 2 else 'side'}"}
                             | ({"y": 360 - turn // 2 * 90} if turn > 1 else {}) for turn in range(8)})

    for age, size in enumerate((4, 6, 8)):
        husk = "coconut_husk" if age == 2 else "young_coconut_husk"
        start = [8 - size / 2, 17 - size, -3]
        faces = {side: {"uv": [0, 0, 8, 8] if side in ("north", "south") else [8, 0, 16, 8], "texture": "#husk"} for side in SIDES}
        faces |= {"up": {"uv": [0, 8, 8, 16], "texture": "#husk"}, "down": {"uv": [8, 8, 16, 16], "texture": "#husk"}}
        block_model(f"hanging_coconut_{age}", "minecraft:block/block", {"husk": f"magi:block/{husk}", "particle": f"magi:block/{husk}"}, CUTOUT,
                    elements=[{"from": start, "to": [at + size for at in start], "faces": faces}])
    states("hanging_coconut", {f"age={age},facing={side}": {"model": f"magi:block/hanging_coconut_{age}"} | ({"y": turn} if turn else {})
                               for age in range(3) for side, turn in TURNS.items()})
    icon("coconut")
    icon("open_coconut")


def reef():
    palm()
    for name in ("sanctuary_stone", "sanctuary_bricks", "sanctuary_wave_bricks", "worn_sanctuary_bricks"):
        cube(name)
    stairs("sanctuary_brick_stairs", "sanctuary_bricks")
    slab("sanctuary_brick_slab", "sanctuary_bricks")
    for name in ("sanctuary_coral", "dead_sanctuary_coral"):
        cross(name)
        one(name)
        flat(name, f"block/{name}")
    for name in ("coral_altar", "coral_altar_lit"):
        solid(name)
        # It is taller than a block, and the soft shadows of the game turn what is over it black.
        path = ASSETS / f"models/block/{name}.json"
        model = {"parent": "minecraft:block/block", "ambientocclusion": False} | json.loads(path.read_text())
        write(f"models/block/{name}", model)
    # The flame does not need the light of the place.
    for part in model["elements"]:
        if any(part["from"][i] == part["to"][i] for i in range(3)) and part["to"][1] > 29:
            part["shade"] = False
            part["forge_data"] = {"block_light": 15, "sky_light": 15, "ambient_occlusion": False}
    write("models/block/coral_altar_lit", model)
    states("coral_altar", {f"facing={side},lit={lit}": {"model": f"magi:block/coral_altar{'_lit' if lit == 'true' else ''}"} | ({"y": turn} if turn else {})
                           for side, turn in TURNS.items() for lit in ("false", "true")})
    of_block("coral_altar")
    for name in ("sea_tear", "shell_flask", "fishing_net", "glow_seahorse_bucket"):
        icon(name)
    picture("net_mesh", "entity/net_mesh")


# ------------------------------------------------------------------ the triangle

def flat_light(name):
    """For a model that leaves its block: the soft shadows of the game would turn it black."""
    path = ASSETS / f"models/block/{name}.json"
    write(f"models/block/{name}", {"parent": "minecraft:block/block", "ambientocclusion": False} | json.loads(path.read_text()))


def shine(name):
    """What shines of a piece is painted again just over it, and does not need the light of the place."""
    picture(name, f"block/{name}_glow", f"{name}_emissive")
    path = ASSETS / f"models/block/{name}.json"
    model = json.loads(path.read_text())
    over = [part | {"from": [round(n - 0.02, 2) for n in part["from"]], "to": [round(n + 0.02, 2) for n in part["to"]], "shade": False,
                    "faces": {face: {key: value for key, value in paint.items() if key != "cullface"} | {"texture": "#glow"} for face, paint in part["faces"].items()},
                    "forge_data": {"block_light": 15, "sky_light": 15, "ambient_occlusion": False}} for part in model["elements"]]
    write(f"models/block/{name}", model | {"render_type": CUTOUT, "textures": model["textures"] | {"glow": f"magi:block/{name}_glow"},
                                           "elements": model["elements"] + over})


def triangle():
    for name in ("abyssal_crystal_block", "budding_abyssal_crystal"):
        cube(name)
    ways = {"down": {"x": 180}, "east": {"x": 90, "y": 90}, "north": {"x": 90}, "south": {"x": 90, "y": 180}, "up": {}, "west": {"x": 90, "y": 270}}
    for name in BUDS:
        cross(name)
        states(name, {f"facing={side}": {"model": f"magi:block/{name}"} | way for side, way in ways.items()})
        flat(name, f"block/{name}", "minecraft:item/amethyst_bud" if name != BUDS[-1] else "minecraft:item/generated")
    for name in ("abyssal_shard", "abyssal_gem", "useless_map", "marked_mail_reed", "long_breath_flask"):
        icon(name)
    for name in ("offering_stone", "offering_stone_lit"):
        solid(name)
        if (images / name / f"{name}_emissive.png").is_file():
            shine(name)
    states("offering_stone", {f"facing={side},lit={lit}": {"model": f"magi:block/offering_stone{'_lit' if lit == 'true' else ''}"} | ({"y": turn} if turn else {})
                              for side, turn in TURNS.items() for lit in ("false", "true")})
    of_block("offering_stone")
    for dragon in DRAGONS:
        name = f"{dragon}_dragon_egg"
        picture(name, f"block/{name}")
        picture(f"{name}_top", f"block/{name}_top")
        boxes = [([side, low, side], [16 - side, high, 16 - side], side) for (low, side), (high, _) in zip(EGG, EGG[1:])]
        block_model(name, "minecraft:block/block", {"side": f"magi:block/{name}", "end": f"magi:block/{name}_top", "particle": f"magi:block/{name}"}, elements=[
            {"from": start, "to": end, "faces": {face: {"uv": [side, 16 - end[1], 16 - side, 16 - start[1]], "texture": "#side"} for face in SIDES}
             | {face: {"uv": [side, side, 16 - side, 16 - side], "texture": "#end"} for face in ("up", "down")}} for start, end, side in boxes])
        turned(name)
        of_block(name)
    for name in ("ship_cannon", "ship_globe", "hammock"):
        solid(name)
        flat_light(name)
        turned(name)
        of_block(name)


def main():
    global images
    images = Path(sys.argv[1])
    veins()
    woods()
    plants()
    craft()
    haunted()
    reef()
    triangle()


if __name__ == "__main__":
    main()

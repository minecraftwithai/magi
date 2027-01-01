package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.ClientSelfTest.*;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.client.body.Body;
import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Mount;
import io.github.minecraftwithai.magi.creature.core.Moving;
import io.github.minecraftwithai.magi.creature.field.WitchRat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.client.CameraType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Cow;
import net.minecraftforge.registries.ForgeRegistries;

/** All the creatures that have a file: how they look in each color, in the middle of what they do, and with someone they do not like. */
final class CreatureSteps {
    private static final double FLOOR = 151;
    private static final double MIDDLE = 14.5;
    private static final double EYES = 1.62;

    private CreatureSteps() {
    }

    /** @param ticks the moment of the move that is worth seeing */
    private record Seen(String name, double wide, double high, String move, int ticks, String... colors) {
    }

    static void grove() {
        place("grass_block");
        List.of(new Seen("elixir_slime", 1.8, 1.4, "attack", 16),
                new Seen("star_owl", 1, 1.3, "deliver", 14, "barn", "gray", "snow"),
                new Seen("bluebell_duck", 0.9, 1.1, "spread_seeds", 20, "brown", "mandarin", "white"),
                new Seen("orchid_fairy", 1.5, 1.5, "give_dust", 25, "blue", "gold", "rose"),
                new Seen("grove_elf", 1.3, 2.3, "aim", 38),
                new Seen("pearl_unicorn", 1.8, 2.2, "attack_rear", 16, "aqua", "night", "sunset")).forEach(CreatureSteps::show);
        leave();
    }

    static void field() {
        place("grass_block");
        List.of(new Seen("field_goblin", 1.1, 1.4, "attack", 9),
                new Seen("plains_centaur", 2, 3.1, "thrust", 14),
                new Seen("farmer_giant", 4, 5.3, "attack_slam", 14),
                new Seen("marsh_cobra", 1.3, 1.1, "attack", 9, "sand", "black", "teal"),
                new Seen("witch_rat", 1, 0.8, "attack", 6, "brown", "caramel", "white"),
                new Seen("moss_boar", 1.6, 2, "charge", 28, "gray", "red", "snow"),
                new Seen("storm_griffin", 2.4, 2.6, "guard_nest", 20)).forEach(CreatureSteps::show);
        mounts();
        leave();
    }

    static void haunted() {
        place("grass_block");
        List.of(new Seen("lost_ghost", 1.5, 2.2, "grab", 16, "blue", "rose", "white"),
                new Seen("ancient_ghost", 2, 3, "wail", 25, "abyss", "moss", "wine"),
                new Seen("night_werewolf", 2, 2.7, "howl", 30, "brown", "red", "sand", "moon"),
                new Seen("crown_spider", 5, 2.2, "attack_bite", 12),
                new Seen("crown_spiderling", 1.4, 0.6, "spiderling_leap", 11),
                new Seen("dark_sorcerer", 1.4, 2.4, "cast_fire", 11, "forest", "midnight", "violet"),
                new Seen("island_skeleton", 1.3, 2.2, "aim", 18, "coral", "drowned", "sand")).forEach(CreatureSteps::show);
        leave();
    }

    static void sea() {
        place("sandstone");
        List.of(new Seen("reef_mermaid", 1.7, 2.6, "attack_water", 14, "abyss", "coral", "golden"),
                new Seen("coral_flamingo", 1, 1.6, "fly", 6, "orange", "scarlet", "white"),
                new Seen("glow_seahorse", 1, 1.3, "happy", 12, "amber", "forest", "violet"),
                new Seen("tide_crab", 1.5, 0.9, "threat", 18, "sand", "teal", "violet"),
                new Seen("storm_eel", 1.9, 1.2, "discharge", 18, "violet", "red", "abyss"),
                new Seen("mother_of_tides", 8, 3.6, "attack_wave", 18),
                new Seen("lake_monster", 5, 5.6, "attack_bite", 15),
                new Seen("trench_leviathan", 10, 8.5, "attack_lure", 50)).forEach(CreatureSteps::show);
        swimming();
        leave();
    }

    static void fire() {
        place("netherrack");
        List.of(new Seen("salamander", 1.9, 1, "attack_fire", 13, "soul", "crimson", "warped"),
                new Seen("salamander_mother", 4, 3.7, "attack_magma", 22),
                new Seen("soul_wraith", 1.5, 2.2, "scream", 15, "fire", "green", "violet"),
                new Seen("fire_dragon", 7, 4, "breath", 35),
                new Seen("ice_dragon", 7, 4, "takeoff", 26),
                new Seen("lightning_dragon", 7, 4, "attack_slam", 14),
                new Seen("water_dragon", 7, 4, "roar", 30),
                new Seen("ogre", 3, 2.9, "attack_slam", 16),
                new Seen("basilisk", 6, 4.5, "gaze", 36)).forEach(CreatureSteps::show);
        leave();
    }

    private static void place(String floor) {
        step("a place for them", () -> {
            GAME.options.hideGui = true;
            commands("gamemode spectator @a", "fill -8 151 -4 8 153 24 air", "fill -24 150 -12 24 150 40 " + floor, "time set 6000",
                    "difficulty easy").run();
        }, after(20, () -> true));
        step("all that have a file are known", () -> { }, () -> Body.creatures().size() == 38);
    }

    private static void leave() {
        step("no creature is left", () -> {
            GAME.options.hideGui = false;
            alone().run();
        }, () -> true);
    }

    private static EntityType<?> type(String name) {
        return ForgeRegistries.ENTITY_TYPES.getValue(Magi.id(name));
    }

    private static List<Mob> all(String name) {
        return GAME.level.getEntitiesOfClass(Mob.class, GAME.player.getBoundingBox().inflate(60), one -> one.getType() == type(name) && one.isAlive());
    }

    private static Runnable eachOne(String name, Consumer<Mob> what) {
        return server(player -> player.serverLevel().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(60),
                one -> one.getType() == type(name)).forEach(what));
    }

    /** So that a width and a height fit in the picture, from a little above the middle. */
    private static String camera(double wide, double high, double deep) {
        double far = Math.max(wide / 2.2, high / 1.15) + deep / 2;
        double eyes = high * 0.75;
        double down = Math.toDegrees(Math.atan2(eyes - high / 2, far));
        return String.format(Locale.ROOT, "tp @a 0.5 %.2f %.2f 0 %.1f", FLOOR + eyes - EYES, MIDDLE - far, down);
    }

    /** Without the time that they take to fall. */
    private static Runnable alone() {
        return server(player -> player.serverLevel().getEntities(player, player.getBoundingBox().inflate(80)).forEach(Entity::discard));
    }

    private static void show(Seen one) {
        List<String> colors = new ArrayList<>(List.of(""));
        colors.addAll(List.of(one.colors));
        double row = one.wide * colors.size();
        step(one.name, () -> {
            alone().run();
            for (int i = 0; i < colors.size(); i++) {
                double x = 0.5 + row / 2 - one.wide * (i + 0.5);
                commands(String.format(Locale.ROOT, "summon magi:%s %.2f %.1f %.1f {NoAI:1b,Silent:1b,OnGround:1b,Color:\"%s\",Rotation:[%df,0f]}",
                        one.name, x, FLOOR, MIDDLE, colors.get(i), 205)).run();
            }
            commands(camera(row, one.high, one.wide)).run();
        }, after(12, () -> all(one.name).size() == colors.size()));
        picture("creature_" + one.name);
        step(one.name + ": " + one.move, eachOne(one.name, mob -> ((Moving) mob).mover().begin(Act.of(one.move, 80, 0), () -> { })),
                () -> all(one.name).stream().anyMatch(mob -> ((Moving) mob).mover().ticks() >= one.ticks && ((Moving) mob).mover().isBusy()));
        picture("creature_" + one.name + "_" + one.move);
        // What it does by itself: nothing that it chooses may be missing in its file.
        step(one.name + " and someone", () -> {
            alone().run();
            commands("summon cow 2.5 151 19 {NoAI:1b,Silent:1b,Health:10f}",
                    "summon magi:" + one.name + " 0.5 151 14 {Silent:1b,PersistenceRequired:1b}").run();
            eachOne(one.name, mob -> mob.level().getEntitiesOfClass(Cow.class, mob.getBoundingBox().inflate(30)).forEach(mob::setTarget)).run();
        }, after(50, () -> all(one.name).size() == 1));
        picture("creature_" + one.name + "_lives");
        step(one.name + " dies", eachOne(one.name, LivingEntity::kill), () -> all(one.name).isEmpty());
        step("the end of " + one.name, () -> { }, after(8, () -> true));
        picture("creature_" + one.name + "_dies");
    }

    /** Where they live, each one going after someone. */
    private static void swimming() {
        step("a sea for them", () -> {
            alone().run();
            commands("fill -14 151 0 14 161 34 water", "effect give @a night_vision 600 0 true").run();
        }, after(20, () -> true));
        List.of("reef_mermaid", "glow_seahorse", "storm_eel", "water_dragon", "mother_of_tides", "lake_monster", "trench_leviathan").forEach(name -> {
            step(name + " in the sea", () -> {
                alone().run();
                commands("tp @a -9 154.5 12 -75 8", "summon cow 8 155 22 {NoAI:1b,Silent:1b,Health:10f}",
                        "summon magi:" + name + " 2 154 14 {Silent:1b,PersistenceRequired:1b}").run();
                eachOne(name, mob -> mob.level().getEntitiesOfClass(Cow.class, mob.getBoundingBox().inflate(30)).forEach(mob::setTarget)).run();
            }, after(26, () -> all(name).size() == 1));
            picture("creature_" + name + "_swims");
        });
    }

    /** With the saddle, the young one, and who rides. */
    private static void mounts() {
        step("with a saddle", () -> {
            alone().run();
            commands("summon magi:moss_boar 3 151 14 {NoAI:1b,Silent:1b,OnGround:1b,Rotation:[215f,0f]}",
                    "summon magi:moss_boar 0.8 151 13 {NoAI:1b,Silent:1b,OnGround:1b,Age:-24000,Rotation:[200f,0f]}",
                    "summon magi:storm_griffin -2 151 14 {NoAI:1b,Silent:1b,OnGround:1b,Rotation:[150f,0f]}", camera(7, 2.6, 2)).run();
            server(player -> player.serverLevel().getEntitiesOfClass(Mount.class, player.getBoundingBox().inflate(40), one -> !one.isBaby())
                    .forEach(one -> one.equipSaddle(SoundSource.NEUTRAL))).run();
        }, after(20, () -> all("storm_griffin").size() == 1));
        picture("creature_saddles");
        ride("moss_boar");
        ride("storm_griffin");
        step("they stop", commands("ride @p dismount"), () -> !GAME.player.isPassenger());
        step("on the shoulder", () -> {
            alone().run();
            commands("gamemode survival @a", "tp @a 0.5 151 14.5 0 0",
                    "summon magi:witch_rat 1.5 151 14.5 {Silent:1b,OnGround:1b,Color:\"white\"}").run();
            server(CreatureSteps::shoulder).run();
            GAME.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        }, after(30, () -> !GAME.player.getPassengers().isEmpty()));
        picture("creature_shoulder");
        step("as before", () -> {
            GAME.options.setCameraType(CameraType.FIRST_PERSON);
            commands("gamemode spectator @a").run();
        }, () -> GAME.player.getPassengers().isEmpty());
    }

    private static void shoulder(ServerPlayer player) {
        player.serverLevel().getEntitiesOfClass(WitchRat.class, player.getBoundingBox().inflate(4)).forEach(rat -> {
            rat.tame(player);
            rat.climb(player);
        });
    }

    private static void ride(String name) {
        step("riding " + name, () -> {
            GAME.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            commands("gamemode survival @a").run();
            eachOne(name, mob -> {
                if (mob instanceof Mount mount && !mount.isBaby()) {
                    ServerPlayer player = mob.getServer().getPlayerList().getPlayers().get(0);
                    mount.setNoAi(false);
                    mount.tame(player);
                    player.startRiding(mount, true);
                }
            }).run();
        }, after(15, () -> GAME.player.getVehicle() instanceof Mount mount && mount.getType() == type(name)));
        step(name + " goes ahead", () -> {
            GAME.player.setYRot(0);
            GAME.player.setXRot(-15);
            GAME.options.keyUp.setDown(true);
            GAME.options.keyJump.setDown(true);
        }, after(12, () -> true));
        step(name + " does what it knows", () -> GAME.options.keyJump.setDown(false), after(25, () -> true));
        picture("creature_ride_" + name);
        if (name.equals("storm_griffin")) {
            step("it is in the air", () -> { }, () -> GAME.player.getY() > FLOOR + 4);
        }
        step(name + " stops", () -> GAME.options.keyUp.setDown(false), () -> true);
    }
}

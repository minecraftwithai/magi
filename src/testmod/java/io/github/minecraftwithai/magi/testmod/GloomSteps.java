package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.ClientSelfTest.*;
import static io.github.minecraftwithai.magi.testmod.NatureSteps.scene;
import static io.github.minecraftwithai.magi.testmod.NatureSteps.set;

import io.github.minecraftwithai.japi.api.Nodes;
import io.github.minecraftwithai.japi.api.Powers;
import io.github.minecraftwithai.japi.api.Progression;
import io.github.minecraftwithai.japi.api.Reserves;
import io.github.minecraftwithai.magi.MagiHaunted;
import io.github.minecraftwithai.magi.haunted.CrackedBellEntity;
import io.github.minecraftwithai.magi.spell.Spells;
import io.github.minecraftwithai.magi.wizard.Wizard;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;

/** The gloom wood and what is of the cemetery and of the castle, before there is a forest for them. */
final class GloomSteps {
    private static final List<String> STONES = List.of("gravestone_arch", "gravestone_cross", "gravestone_broken", "gravestone_witch");

    private GloomSteps() {
    }

    static void gloom() {
        step("free as a spectator", commands("gamemode spectator @a", "clear @a", "time set 6000", "weather clear"), after(5, () -> true));
        for (String shape : List.of("gloom_tree", "dead_gloom_tree_small", "dead_gloom_tree_medium", "dead_gloom_tree_large")) {
            boolean small = shape.endsWith("small");
            for (int i = 0; i < 2; i++) {
                scene(shape + i, small ? "0.5 153 3.5 0 4" : "0.5 154.5 -6.5 0 -4", shape + "_" + i, "place feature magi:" + shape + " 0 151 9");
            }
        }
        scene("the four of them, from far", "0.5 160 -12 0 14", "gloom_trees", "place feature magi:gloom_tree -8 151 4", "place feature magi:dead_gloom_tree_small 0 151 2",
                "place feature magi:dead_gloom_tree_large 7 151 6", "place feature magi:dead_gloom_tree_medium -1 151 14");

        String[] stones = {set(-4, 151, 5, STONES.get(0) + "[facing=north]"), set(-2, 151, 5, STONES.get(1) + "[facing=north]"), set(0, 151, 5, STONES.get(2) + "[facing=north]"),
                set(2, 151, 5, STONES.get(3) + "[facing=north]"), set(4, 151, 5, "cracked_bell[facing=north]"), set(-4, 151, 8, STONES.get(0) + "[facing=east]"),
                set(-2, 151, 8, STONES.get(1) + "[facing=west]"), set(0, 151, 8, STONES.get(2) + "[facing=south]"), set(2, 151, 8, STONES.get(3) + "[facing=east]"),
                set(4, 151, 8, "cracked_bell[facing=east]")};
        scene("the cemetery", "0.5 151.6 0.5 0 14", "cemetery", stones);
        step("its night", commands("time set 18000"), after(25, () -> true));
        picture("nature_cemetery_night");
        scene("branches by hand", "0.5 152 1 0 12", "branches", "time set 6000", set(-3, 151, 5, "gloom_log"), set(-3, 152, 5, "gloom_log"),
                set(-2, 152, 5, "gloom_branch[west=true,east=true]"), set(-1, 152, 5, "gloom_branch[west=true,up=true]"), set(-1, 153, 5, "gloom_branch[down=true,north=true]"),
                set(-1, 153, 4, "gloom_branch[south=true,up=true]"), set(1, 151, 5, "gloom_branch[down=true,up=true]"), set(1, 152, 5, "gloom_branch[down=true,east=true]"),
                set(2, 152, 5, "gloom_branch[west=true,south=true]"), set(4, 151, 5, "gloom_branch"));

        BlockPos bell = new BlockPos(0, 152, 3);
        scene("the bell alone", "0.5 151 0.5 0 0", "bell", set(0, 151, 3, "gloom_planks"), set(0, 152, 3, "cracked_bell[facing=north]"));
        step("a hand on it", () -> {
            commands("gamemode survival @a").run();
            GAME.player.setXRot(0);
        }, after(10, () -> GAME.hitResult instanceof BlockHitResult hit && hit.getBlockPos().equals(bell)));
        step("it swings", () -> click(GAME.options.keyUse), () -> GAME.level.getBlockEntity(bell) instanceof CrackedBellEntity one && one.isSwinging() && one.swung(0) >= 4);
        picture("bell_swings");

        for (int day = 0; day < 8; day++) {
            int phase = day;
            step("the moon of the day " + day, () -> {
                GAME.options.hideGui = false;
                commands("gamemode survival @a", "time set " + (phase * 24000 + 18000), "tp @a 0.5 151 0.5 0 -10").run();
                server(player -> {
                    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MagiHaunted.LUNAR_CLOCK.get()));
                    player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(MagiHaunted.SORCERER_BARREL.get()));
                }).run();
            }, after(15, () -> GAME.level.getMoonPhase() == phase && shown() == phase / 8f));
            if (day % 2 == 0) {
                picture("moon_" + day);
            }
        }
        step("who is hit", () -> {
            GAME.options.hideGui = true;
            commands("time set 18000", "kill @e[type=!player]", "fill -12 151 1 12 166 24 air", "effect clear @a", "tp @a 0.5 151 0.5 0 0",
                    "summon husk 0.5 151 4.5 {NoAI:1b,Silent:1b}").run();
            server(player -> {
                Progression.enter(player, Wizard.PATH);
                Progression.setLevel(player, Wizard.MAGIC, 10);
                Nodes.give(player, Spells.REPULSE);
                Nodes.prepare(player, Spells.REPULSE);
                Reserves.set(player, Wizard.MANA, Wizard.MANA, 100);
                player.setItemInHand(InteractionHand.MAIN_HAND, GearSteps.stack("gloom_wand"));
                player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            }).run();
        }, after(20, () -> husk() != null));
        step("glows", server(player -> Powers.use(player, Spells.REPULSE)), after(10, () -> husk() != null && husk().isCurrentlyGlowing()));
        step("behind a wall too", commands("fill -2 151 3 2 153 3 stone_bricks"), after(10, () -> true));
        picture("gloom_glow");
        step("the day again", () -> {
            GAME.options.setCameraType(CameraType.FIRST_PERSON);
            commands("time set 6000", "kill @e[type=!player]").run();
        }, after(5, () -> true));
    }

    private static Husk husk() {
        return GAME.level.getEntitiesOfClass(Husk.class, GAME.player.getBoundingBox().inflate(20)).stream().findFirst().orElse(null);
    }

    /** What the clock in the hand says. */
    private static float shown() {
        ItemStack clock = GAME.player.getMainHandItem();
        var face = ItemProperties.getProperty(clock.getItem(), ResourceLocation.fromNamespaceAndPath("magi", "moon"));
        return face == null ? -1 : face.call(clock, GAME.level, GAME.player, 0);
    }
}

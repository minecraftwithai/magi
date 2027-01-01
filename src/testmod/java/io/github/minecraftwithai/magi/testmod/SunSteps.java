package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.ClientSelfTest.*;

import io.github.minecraftwithai.magi.MagiGear;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.creature.SunCow;
import java.util.List;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;

/** The sun cow: how it looks by day, sheared and by night, and the real click that shears it. */
final class SunSteps {
    private SunSteps() {
    }

    private static List<SunCow> cows() {
        return GAME.level.getEntitiesOfClass(SunCow.class, GAME.player.getBoundingBox().inflate(20));
    }

    private static String cow(double east, double south, float turn, String more) {
        return "summon magi:sun_cow " + east + " 151 " + south + " {NoAI:1b,Silent:1b,Rotation:[" + turn + "f,0f]" + more + "}";
    }

    static void sun() {
        step("sun cows", () -> {
            GAME.options.hideGui = true;
            commands("gamemode creative @a", "weather clear", "time set 6000", "fill -8 151 2 8 156 12 air", "fill -8 150 2 8 150 12 grass_block",
                    "kill @e[type=!player]", cow(-2.3, 4.6, 215, ""), cow(0.5, 5.6, 90, ""), cow(3.3, 4.6, 145, ",Sheared:1b"),
                    "summon cow 0.5 151 8.2 {NoAI:1b,Silent:1b,Rotation:[90f,0f]}", "tp @a 0.5 151.5 0.2 0 16").run();
        }, after(20, () -> cows().size() == 3));
        picture("sun_cow");
        step("their backs", commands("tp @a 0.5 153 10.5 180 32"), after(10, () -> GAME.player.getZ() > 10));
        picture("sun_cow_back");
        step("their night", commands("tp @a 0.5 151.5 0.2 0 16", "time set 18000"), after(20, () -> GAME.level.getDayTime() % 24000 >= 18000));
        picture("sun_cow_night");
        step("the sun goes down", commands("time set 12300"), after(10, () -> GAME.level.getDayTime() % 24000 < 13000));
        picture("sun_cow_dusk");
        step("one alone, and the shears", () -> {
            GAME.options.hideGui = false;
            commands("gamemode survival @a", "time set 6000", "kill @e[type=!player]", cow(0.5, 2.6, 205, ""),
                    "setblock -2 151 4 magi:reinforced_gold_block", "setblock -3 151 4 magi:reinforced_gold_block",
                    "setblock -2 152 4 magi:reinforced_gold_block", "setblock -3 152 4 gold_block", "tp @a 0.5 151 0.5 0 22").run();
            server(player -> player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MagiGear.REINFORCED_GOLD_SHEARS.get()))).run();
        }, after(30, () -> cows().size() == 1 && GAME.player.getMainHandItem().is(MagiGear.REINFORCED_GOLD_SHEARS.get())
                && GAME.hitResult instanceof EntityHitResult));
        picture("sun_cow_shears");
        step("a click shears it", () -> click(GAME.options.keyUse), () -> cows().size() == 1 && cows().get(0).isSheared());
        step("two rare leathers", () -> { }, () -> GAME.level.getEntitiesOfClass(ItemEntity.class, GAME.player.getBoundingBox().inflate(8)).stream()
                .filter(one -> one.getItem().is(MagiItems.RARE_LEATHER.get())).mapToInt(one -> one.getItem().getCount()).sum() == SunCow.HIDES
                || GAME.player.getInventory().countItem(MagiItems.RARE_LEATHER.get()) == SunCow.HIDES);
        picture("sun_cow_sheared");
        step("the second click says why not", () -> click(GAME.options.keyUse), after(5, () -> true));
        picture("sun_cow_wait");
        step("the leather and the block in the hand", server(player -> {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MagiItems.RARE_LEATHER.get()));
            player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(MagiGear.REINFORCED_GOLD_BLOCK.get()));
        }), after(20, () -> GAME.player.getMainHandItem().is(MagiItems.RARE_LEATHER.get())));
        picture("sun_items");
        step("the cow goes", () -> {
            commands("kill @e[type=!player]", "fill -8 151 2 8 156 12 air", "clear @a").run();
        }, after(5, () -> cows().isEmpty()));
    }
}

package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.ClientSelfTest.*;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiBlocks;
import io.github.minecraftwithai.magi.MagiGear;
import io.github.minecraftwithai.magi.arms.FlyingAnchor;
import io.github.minecraftwithai.magi.arms.FlyingRay;
import io.github.minecraftwithai.magi.arms.StaffFlame;
import io.github.minecraftwithai.magi.arms.WatcherBlade;
import io.github.minecraftwithai.magi.client.body.Piece;
import io.github.minecraftwithai.magi.creature.haunted.CrownSpiderling;
import io.github.minecraftwithai.magi.gear.Kit;
import io.github.minecraftwithai.magi.tower.Boulder;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Rotations;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.registries.ForgeRegistries;

/** What is worn and held, as the players see it. */
final class GearSteps {
    private GearSteps() {
    }

    private static ItemStack stack(String name) {
        Item item = ForgeRegistries.ITEMS.getValue(Magi.id(name));
        if (item == null || item == Items.AIR) {
            throw new IllegalStateException("there is no " + name);
        }
        return new ItemStack(item);
    }

    private static void place() {
        step("a place for the gear", () -> {
            GAME.options.hideGui = true;
            commands("gamemode survival @a", "fill -8 151 -4 8 158 24 air", "fill -12 150 -12 12 150 24 grass_block", "time set 6000", "difficulty easy",
                    "tp @a 0.5 151 0.5 0 0").run();
        }, after(20, () -> Piece.names().size() == 20));
    }

    private static void leave() {
        step("no gear is left", () -> {
            GAME.options.hideGui = false;
            GAME.options.setCameraType(CameraType.FIRST_PERSON);
            clear().run();
            commands("clear @a").run();
        }, () -> true);
    }

    private static Runnable clear() {
        return server(player -> player.serverLevel().getEntities(player, player.getBoundingBox().inflate(60)).forEach(Entity::discard));
    }

    static void gear() {
        place();
        // What the tabs show.
        for (int page = 0; page < 3; page++) {
            int first = page * 77;
            step("the icons " + page, () -> {
                List<ItemStack> all = MagiGear.all().stream().map(ItemStack::new).toList();
                List<ItemStack> some = all.subList(first, Math.min(all.size(), first + 77));
                GAME.setScreen(new ShowcaseScreen(some, List.of(some.get(some.size() - 1), some.get(some.size() - 9))));
            }, after(5, () -> GAME.screen != null));
            picture("gear_icons_" + page);
        }
        step("no screen", () -> GAME.setScreen(null), () -> GAME.screen == null);
        for (Kit kit : Kit.values()) {
            for (boolean back : new boolean[] {false, true}) {
                stands(kit, back);
                picture("kit_" + kit.id() + (back ? "_back" : ""));
            }
        }
        // On who moves, and with everything else that is worn.
        for (String armor : List.of("salamander", "fire_dragon", "wolf", "cloak")) {
            step("wearing " + armor, server(player -> {
                clear().run();
                player.setGameMode(GameType.SURVIVAL);
                player.teleportTo(0.5, 151, 0.5);
                boolean kit = !armor.equals("wolf") && !armor.equals("cloak");
                player.setItemSlot(EquipmentSlot.HEAD, kit ? stack(armor + "_helmet") : armor.equals("wolf") ? stack("wolf_hood") : ItemStack.EMPTY);
                player.setItemSlot(EquipmentSlot.CHEST, kit ? stack(armor + "_chestplate") : armor.equals("cloak") ? stack("invisibility_cloak") : ItemStack.EMPTY);
                player.setItemSlot(EquipmentSlot.LEGS, kit ? stack(armor + "_leggings") : ItemStack.EMPTY);
                player.setItemSlot(EquipmentSlot.FEET, kit ? stack(armor + "_boots") : ItemStack.EMPTY);
                player.setItemInHand(InteractionHand.MAIN_HAND, kit ? stack(armor + "_sword") : ItemStack.EMPTY);
            }), after(15, () -> true));
            for (CameraType camera : new CameraType[] {CameraType.THIRD_PERSON_FRONT, CameraType.THIRD_PERSON_BACK}) {
                step(armor + " " + camera, () -> {
                    GAME.options.setCameraType(camera);
                    GAME.player.setXRot(5);
                }, after(6, () -> true));
                picture("worn_" + armor + (camera == CameraType.THIRD_PERSON_BACK ? "_back" : ""));
            }
        }
        step("in the lava", () -> {
            GAME.options.setCameraType(CameraType.FIRST_PERSON);
            server(player -> List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET).forEach(slot ->
                    player.setItemSlot(slot, stack("salamander_" + switch (slot) {
                        case HEAD -> "helmet";
                        case CHEST -> "chestplate";
                        case LEGS -> "leggings";
                        default -> "boots";
                    })))).run();
            commands("fill -6 150 2 6 150 20 stone", "fill -5 151 -3 5 156 18 lava", "setblock 2 152 9 gold_block", "setblock -2 153 12 diamond_block", "tp @a 0.5 152.5 2.5 0 5").run();
        }, after(40, () -> GAME.player.isInLava() && !GAME.player.isSpectator() && !GAME.player.isCreative() && GAME.player.getHealth() == GAME.player.getMaxHealth()));
        picture("lava_seen");
        double[] from = {0};
        step("swimming in it", () -> {
            from[0] = GAME.player.getZ();
            GAME.options.keyUp.setDown(true);
        }, after(40, () -> true));
        step("it got somewhere", () -> GAME.options.keyUp.setDown(false), () -> GAME.player.getZ() - from[0] > 2.5 && GAME.player.getHealth() == GAME.player.getMaxHealth());
        step("no more lava", commands("fill -6 150 -4 6 157 20 air", "fill -12 150 -12 12 150 24 grass_block", "tp @a 0.5 151 0.5 0 0"), after(10, () -> true));
        leave();
    }

    /** One of each color, from the front or from behind. */
    private static void stands(Kit kit, boolean back) {
        List<String> colors = kit.colors();
        step(kit + (back ? " from behind" : ""), () -> {
            GAME.options.setCameraType(CameraType.FIRST_PERSON);
            clear().run();
            commands("clear @a", "gamemode spectator @a").run();
            server(player -> {
                for (int i = 0; i < colors.size(); i++) {
                    ArmorStand stand = new ArmorStand(player.level(), 0.5 + (colors.size() / 2.0 - i - 0.5) * 1.5, 151, 5);
                    stand.setYRot(back ? 20 : 205);
                    stand.setShowArms(true);
                    for (String piece : List.of("helmet", "chestplate", "leggings", "boots")) {
                        stand.setItemSlot(LivingEntity.getEquipmentSlotForItem(stack(kit.id() + colors.get(i) + "_" + piece)),
                                stack(kit.id() + colors.get(i) + "_" + piece));
                    }
                    stand.setItemInHand(InteractionHand.MAIN_HAND, stack(kit.toolId() + colors.get(i) + (i % 2 == 0 ? "_sword" : "_pickaxe")));
                    player.level().addFreshEntity(stand);
                }
            }).run();
            commands(String.format(Locale.ROOT, "tp @a 0.5 151 %.1f 0 12", colors.size() == 1 ? 2.3 : 0.9)).run();
        }, after(10, () -> GAME.level.getEntitiesOfClass(ArmorStand.class, GAME.player.getBoundingBox().inflate(20)).size() == colors.size()));
    }

    // ------------------------------------------------------------------ what is held

    private static void hold(String name, String off) {
        step("holding " + name, () -> {
            GAME.options.keyUse.setDown(false);
            GAME.options.hideGui = false;
            clear().run();
            commands("gamemode survival @a", "clear @a", "tp @a 0.5 151 0.5 0 0").run();
            server(player -> {
                player.getCooldowns().removeCooldown(stack(name).getItem());
                player.setItemInHand(InteractionHand.MAIN_HAND, stack(name));
                player.setItemInHand(InteractionHand.OFF_HAND, off.isEmpty() ? ItemStack.EMPTY : stack(off));
            }).run();
        }, after(28, () -> GAME.player.getMainHandItem().is(stack(name).getItem())));
    }

    private static void views(String name) {
        for (CameraType camera : CameraType.values()) {
            step(name + " " + camera, () -> {
                // The hand goes away with the bar.
                GAME.options.hideGui = camera != CameraType.FIRST_PERSON;
                GAME.options.setCameraType(camera);
            }, after(3, () -> true));
            picture(name + (camera == CameraType.FIRST_PERSON ? "_first" : camera == CameraType.THIRD_PERSON_BACK ? "_back" : "_front"));
        }
    }

    private static void use(String name, int ticks) {
        step("using " + name, () -> {
            GAME.options.setCameraType(CameraType.FIRST_PERSON);
            GAME.options.keyUse.setDown(true);
            click(GAME.options.keyUse);
        }, after(ticks, () -> true));
    }

    private static <T extends Entity> BooleanSupplier flies(Class<T> type, int ticks) {
        return () -> GAME.level.getEntitiesOfClass(type, GAME.player.getBoundingBox().inflate(40)).stream().anyMatch(one -> one.tickCount >= ticks);
    }

    static void arms() {
        place();
        for (String name : List.of("ogre_club", "snake_spear", "spider_gloves", "rat_slingshot", "tusk_shield", "giant_shield", "trench_anchor", "salamander_staff",
                "salamander_staff_soul", "crystal_ray", "golem_gauntlet", "ghost_scythe", "queen_scepter", "poison_dagger")) {
            hold(name, "");
            views("held_" + name);
        }
        hold("golem_gauntlet", "giant_shield");
        views("held_both");
        hold("golem_gauntlet", "ogre_club");
        views("held_left");
        for (String name : List.of("ogre_club", "tusk_shield", "giant_shield", "golem_gauntlet", "rat_slingshot")) {
            hold(name, "");
            use(name, 12);
            views("used_" + name);
        }
        step("letting the stone go", () -> {
            GAME.options.setCameraType(CameraType.FIRST_PERSON);
            GAME.options.keyUse.setDown(false);
        }, () -> true);

        hold("golem_gauntlet", "");
        use("golem_gauntlet", 18);
        step("a stone", () -> GAME.options.keyUse.setDown(false), flies(Boulder.class, 4));
        picture("thrown_boulder");

        hold("trench_anchor", "");
        step("someone to pull", commands("summon husk 0.5 151 14.5 {NoAI:1b,Silent:1b}"), after(10, () -> true));
        step("the anchor", () -> {
            click(GAME.options.keyUse);
            GAME.options.setCameraType(CameraType.FIRST_PERSON);
        }, flies(FlyingAnchor.class, 5));
        picture("thrown_anchor_first");
        step("the chain from the side", () -> GAME.options.setCameraType(CameraType.THIRD_PERSON_BACK), () -> true);
        picture("thrown_anchor_back");
        step("it comes back", () -> { }, () -> GAME.level.getEntitiesOfClass(FlyingAnchor.class, GAME.player.getBoundingBox().inflate(40)).isEmpty());

        hold("crystal_ray", "");
        step("the ray", () -> {
            GAME.options.setCameraType(CameraType.FIRST_PERSON);
            click(GAME.options.keyUse);
        }, flies(FlyingRay.class, 3));
        picture("thrown_ray");

        for (String staff : List.of("salamander_staff", "salamander_staff_soul")) {
            hold(staff, "");
            step("the flames of " + staff, () -> {
                GAME.options.setCameraType(CameraType.FIRST_PERSON);
                GAME.options.keyUse.setDown(true);
                click(GAME.options.keyUse);
            }, flies(StaffFlame.class, 4));
            picture("thrown_" + staff);
            step("from behind: " + staff, () -> GAME.options.setCameraType(CameraType.THIRD_PERSON_BACK), () -> true);
            picture("thrown_" + staff + "_back");
        }

        for (boolean soul : new boolean[] {false, true}) {
            hold(soul ? "salamander_staff_soul" : "salamander_staff", "");
            step("looking at the ground", commands("tp @a 0.5 151 0.5 0 35"), after(10, () -> true));
            step("the ground burns", () -> {
                GAME.options.setCameraType(CameraType.FIRST_PERSON);
                GAME.options.keyUse.setDown(true);
                click(GAME.options.keyUse);
            }, () -> BlockPos.betweenClosedStream(-3, 151, 0, 4, 151, 8)
                    .anyMatch(pos -> GAME.level.getBlockState(pos).is(soul ? MagiBlocks.SOUL_FLAME.get() : Blocks.FIRE)));
            step("no more flames", () -> GAME.options.keyUse.setDown(false), after(24, () -> true));
            picture("burning_ground" + (soul ? "_soul" : ""));
            step("no more fire", commands("fill -8 151 -4 8 153 24 air"), after(20, () -> true));
        }

        // The shields from every side, on the arm as it rests.
        step("nobody", clear(), after(5, () -> true));
        step("the shields", server(player -> {
            player.setGameMode(GameType.SPECTATOR);
            player.teleportTo(player.serverLevel(), 0.5, 151, 0.2, 0, 12);
            for (int i = 0; i < 8; i++) {
                ArmorStand stand = new ArmorStand(player.level(), 0.5 + (i % 4 - 1.5) * 1.6, 151, i < 4 ? 3.5 : 5.5);
                stand.setYRot(180 + i % 4 * 90);
                stand.setShowArms(true);
                stand.setRightArmPose(new Rotations(-18, 0, 0));
                stand.setItemInHand(InteractionHand.MAIN_HAND, stack(i < 4 ? "giant_shield" : "tusk_shield"));
                player.level().addFreshEntity(stand);
            }
        }), after(20, () -> true));
        picture("the_shields");

        hold("queen_scepter", "");
        step("the brood", () -> {
            GAME.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            click(GAME.options.keyUse);
        }, flies(CrownSpiderling.class, 10));
        picture("the_brood");

        step("the watcher", () -> {
            clear().run();
            commands("clear @a", "item replace entity @a hotbar.4 with magi:watcher_sword", "summon husk 0.5 151 3.5 {NoAI:1b,Silent:1b}").run();
            GAME.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        }, flies(WatcherBlade.class, 30));
        picture("the_watcher");
        step("it turns", () -> { }, flies(WatcherBlade.class, 44));
        picture("the_watcher_2");
        step("no blade", clear(), () -> true);

        double[] from = {0};
        step("a wall", () -> {
            GAME.options.setCameraType(CameraType.FIRST_PERSON);
            commands("clear @a", "fill -2 151 3 2 158 3 stone", "tp @a 0.5 151 2.5 0 0", "item replace entity @a weapon.mainhand with magi:spider_gloves").run();
        }, after(20, () -> GAME.player.getMainHandItem().is(MagiGear.SPIDER_GLOVES.get())));
        step("climbing it", () -> {
            from[0] = GAME.player.getY();
            GAME.options.keyUp.setDown(true);
        }, () -> GAME.player.getY() - from[0] > 3);
        step("staying there", () -> {
            GAME.options.keyUp.setDown(false);
            GAME.options.keyShift.setDown(true);
            GAME.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        }, after(20, () -> GAME.player.getY() - from[0] > 2.5));
        picture("on_the_wall");
        step("down again", () -> {
            GAME.options.keyShift.setDown(false);
            commands("fill -2 151 3 2 158 3 air").run();
        }, after(20, () -> true));
        leave();
    }
}

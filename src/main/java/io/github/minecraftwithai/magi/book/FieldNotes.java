package io.github.minecraftwithai.magi.book;

import io.github.minecraftwithai.japi.api.NodeView;
import io.github.minecraftwithai.japi.api.Nodes;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiNetwork;
import io.github.minecraftwithai.magi.creature.haunted.DarkSorcerer;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** What each player has in the {@link FieldBook}s. It stays with the player after death. */
@Mod.EventBusSubscriber(modid = Magi.ID)
public final class FieldNotes {
    private static final String NOTES = "magi_notes";
    /** The page written last, where the book opens. */
    private static final String LAST = "last";
    private static final int EVERY = 10;
    /** How far a plant and a creature are seen well. */
    private static final double NEAR = 8;
    private static final double SIGHT = 16;
    private static final Set<String> TREES = Set.of("blood_willow", "gloom_tree", "coconut_palm");

    private FieldNotes() {
    }

    public static Set<String> of(Player player, FieldBook book) {
        Set<String> known = new LinkedHashSet<>();
        notes(player).getList(book.id(), Tag.TAG_STRING).forEach(one -> known.add(one.getAsString()));
        return known;
    }

    public static boolean knows(Player player, FieldBook book, String page) {
        return of(player, book).contains(page);
    }

    /** Only who carries the book writes in it. @return false if there was nothing to write */
    public static boolean see(ServerPlayer player, FieldBook book, String page) {
        return carries(player, book) && write(player, book, page);
    }

    public static boolean write(ServerPlayer player, FieldBook book, String id) {
        FieldPage page = book.page(id).orElse(null);
        if (page == null || knows(player, book, id)) {
            return false;
        }
        CompoundTag notes = notes(player);
        ListTag known = notes.getList(book.id(), Tag.TAG_STRING);
        known.add(StringTag.valueOf(id));
        notes.put(book.id(), known);
        notes.putString(LAST + "_" + book.id(), id);
        CompoundTag kept = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        kept.put(NOTES, notes);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, kept);
        player.displayClientMessage(Component.translatable("magi.field.written", Component.translatable("item.magi." + book.itemName()),
                page.title(book)).withStyle(ChatFormatting.GOLD), true);
        player.playNotifySound(SoundEvents.VILLAGER_WORK_LIBRARIAN, SoundSource.PLAYERS, 0.7f, 1.2f);
        return true;
    }

    private static CompoundTag notes(Player player) {
        return player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getCompound(NOTES);
    }

    public static void open(ServerPlayer player, FieldBook book) {
        if (book == FieldBook.SPELLS) {
            // Who learned it at the altar has seen it.
            book.pages().stream().filter(page -> Nodes.get(player, Magi.id(page.id())).map(NodeView::learned).orElse(false))
                    .forEach(page -> write(player, book, page.id()));
        }
        MagiNetwork.open(player, book, of(player, book), notes(player).getString(LAST + "_" + book.id()));
    }

    private static boolean carries(Player player, FieldBook book) {
        return player.getInventory().hasAnyMatching(stack -> stack.getItem() instanceof FieldBookItem one && one.book() == book);
    }

    @SubscribeEvent
    static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player && player.tickCount % EVERY == 0 && !player.isSpectator()) {
            look(player);
        }
    }

    /** Writes what is in front of the player. */
    public static void look(ServerPlayer player) {
        if (carries(player, FieldBook.PLANTS)) {
            HitResult hit = sight(player, NEAR, ClipContext.Block.OUTLINE);
            if (hit instanceof BlockHitResult found && hit.getType() == HitResult.Type.BLOCK) {
                FieldPage plant = plant(player.level().getBlockState(found.getBlockPos()).getBlock());
                if (plant != null) {
                    write(player, FieldBook.PLANTS, plant.id());
                }
            }
        }
        boolean spells = carries(player, FieldBook.SPELLS);
        if (spells || carries(player, FieldBook.CREATURES)) {
            Entity seen = creature(player);
            if (seen != null) {
                FieldBook.CREATURES.pages().stream().filter(page -> page instanceof FieldPage.Creature one && one.type().get() == seen.getType())
                        .forEach(page -> see(player, FieldBook.CREATURES, page.id()));
                if (spells && seen instanceof DarkSorcerer sorcerer && sorcerer.castsFire()) {
                    write(player, FieldBook.SPELLS, Page.FIRE.id());
                }
            }
        }
        if (carries(player, FieldBook.POTIONS)) {
            for (FieldPage page : FieldBook.POTIONS.pages()) {
                if (player.getInventory().hasAnyMatching(stack -> stack.is(((FieldPage.Brew) page).made().get().asItem()))) {
                    write(player, FieldBook.POTIONS, page.id());
                }
            }
        }
    }

    private static HitResult sight(Player player, double far, ClipContext.Block what) {
        Vec3 eye = player.getEyePosition();
        return player.level().clip(new ClipContext(eye, eye.add(player.getLookAngle().scale(far)), what, ClipContext.Fluid.NONE, player));
    }

    /** The grass does not hide a creature, and a wall does. */
    private static Entity creature(Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 end = sight(player, SIGHT, ClipContext.Block.COLLIDER).getLocation();
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, eye, end, player.getBoundingBox().inflate(SIGHT),
                one -> !one.isSpectator() && !one.isInvisibleTo(player) && one.isPickable(), SIGHT * SIGHT);
        return hit == null ? null : hit.getEntity();
    }

    private static FieldPage plant(Block block) {
        return FieldBook.PLANTS.pages().stream().filter(page -> ((FieldPage.Plant) page).isOf(block)).findFirst().orElse(null);
    }

    /** A plant only takes root for who knows it. The trees are not that hard to please. */
    @SubscribeEvent
    static void onPlant(BlockEvent.EntityPlaceEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !player.getAbilities().instabuild) {
            FieldPage plant = plant(event.getPlacedBlock().getBlock());
            if (plant != null && !TREES.contains(plant.id()) && !knows(player, FieldBook.PLANTS, plant.id())) {
                event.setCanceled(true);
                player.displayClientMessage(Component.translatable("magi.field.unknown_plant"), true);
                // The client already took one from the hand.
                player.server.tell(new TickTask(player.server.getTickCount() + 1, player.inventoryMenu::sendAllDataToRemote));
            }
        }
    }

    /** The first volume teaches the brew. */
    static void read(ServerPlayer player, Volume volume) {
        if (volume == Volume.I) {
            see(player, FieldBook.POTIONS, "witch_brew");
        }
    }

    static void read(ServerPlayer player, Page page) {
        see(player, FieldBook.SPELLS, page.id());
    }
}

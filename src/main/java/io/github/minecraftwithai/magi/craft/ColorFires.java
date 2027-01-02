package io.github.minecraftwithai.magi.craft;

import io.github.minecraftwithai.japi.api.Modifier;
import io.github.minecraftwithai.japi.api.Stat;
import io.github.minecraftwithai.japi.api.event.GatherModifiersEvent;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiCraft;
import io.github.minecraftwithai.magi.wizard.Wizard;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

/** The dyed campfires that are in the loaded world, and whose light reaches whom. */
@Mod.EventBusSubscriber(modid = Magi.ID)
public final class ColorFires {
    public static final int RANGE = 8;
    /** Of a white one. */
    public static final double MANA = 1;

    /** Only in the server. */
    private static final Map<Level, Set<ColorCampfireEntity>> FIRES = new WeakHashMap<>();

    private ColorFires() {
    }

    static void add(Level level, ColorCampfireEntity fire) {
        if (!level.isClientSide) {
            FIRES.computeIfAbsent(level, key -> Collections.newSetFromMap(new WeakHashMap<>())).add(fire);
        }
    }

    static void remove(@Nullable Level level, ColorCampfireEntity fire) {
        if (level != null && !level.isClientSide) {
            FIRES.getOrDefault(level, new HashSet<>()).remove(fire);
        }
    }

    static AABB around(BlockPos fire) {
        return new AABB(fire).inflate(RANGE);
    }

    static boolean reaches(BlockPos fire, Vec3 who) {
        return fire.getCenter().closerThan(who, RANGE + 0.5);
    }

    /** Whether this place is in the light of a lit one of this color. */
    public static boolean isLit(Level level, Vec3 place, FireColor color) {
        return FIRES.getOrDefault(level, Set.of()).stream().anyMatch(fire -> !fire.isRemoved() && fire.getBlockState().getValue(CampfireBlock.LIT)
                && fire.color() == color && reaches(fire.getBlockPos(), place));
    }

    @SubscribeEvent
    static void onModifiers(GatherModifiersEvent event) {
        if (isLit(event.getEntity().level(), event.getEntity().position(), FireColor.WHITE)) {
            event.add(Modifier.percent(Magi.id("white_campfire"), Stat.RESERVE_RECOVERY, MANA).onlyFor(Wizard.MANA));
        }
    }

    /** A dye changes the color of the fire, and orange gives back that of the game. */
    @SubscribeEvent
    static void onClick(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockState state = level.getBlockState(event.getPos());
        ItemStack held = event.getItemStack();
        Player player = event.getEntity();
        DyeColor dye = DyeColor.getColor(held);
        if (dye == null || !(state.is(Blocks.CAMPFIRE) || state.getBlock() instanceof ColorCampfireBlock) || !state.getValue(CampfireBlock.LIT)
                || !player.mayBuild() || !level.mayInteract(player, event.getPos())) {
            return;
        }
        Block dyed = dye == DyeColor.ORANGE ? Blocks.CAMPFIRE : MagiCraft.CAMPFIRES.entrySet().stream()
                .filter(one -> one.getKey().dye() == dye).map(one -> (Block) one.getValue().get()).findFirst().orElse(null);
        if (dyed == null || state.is(dyed)) {
            return;
        }
        if (!level.isClientSide) {
            level.setBlockAndUpdate(event.getPos(), dyed.withPropertiesOf(state));
            level.playSound(null, event.getPos(), SoundEvents.DYE_USE, SoundSource.BLOCKS, 1, 1);
            if (!player.getAbilities().instabuild) {
                held.shrink(1);
            }
        }
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        event.setCanceled(true);
    }
}

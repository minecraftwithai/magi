package io.github.minecraftwithai.magi.crystal;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiCrystals;
import io.github.minecraftwithai.japi.api.Effects;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemHandlerHelper;

/** What the mended altar does to a crystal: a raw one is polished. A polished one is broken, but only by who crouches. */
public final class Polishing {
    public static final int SHARDS = 2;

    private Polishing() {
    }

    /** One at a time. False if it is not a crystal. */
    public static boolean use(ServerPlayer player, BlockPos altar, ItemStack held) {
        Optional<ItemStack> made = made(held, player.isShiftKeyDown());
        if (made.isEmpty()) {
            return false;
        }
        boolean broke = made.get().is(MagiCrystals.PRECIOUS_SHARD.get());
        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }
        ItemHandlerHelper.giveItemToPlayer(player, made.get());
        player.level().playSound(null, altar, broke ? SoundEvents.AMETHYST_CLUSTER_BREAK : SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.8f, 1.5f);
        Effects.play(player.serverLevel(), Magi.id("grove_sparkle"), altar.getCenter().add(0, 0.8, 0), 12);
        return true;
    }

    private static Optional<ItemStack> made(ItemStack held, boolean breaks) {
        for (Vein vein : Vein.values()) {
            if (held.is(MagiCrystals.RAW.get(vein).get())) {
                return Optional.of(new ItemStack(MagiCrystals.POLISHED.get(vein).get()));
            }
            if (breaks && held.is(MagiCrystals.POLISHED.get(vein).get())) {
                return Optional.of(new ItemStack(MagiCrystals.PRECIOUS_SHARD.get(), SHARDS));
            }
        }
        return Optional.empty();
    }
}

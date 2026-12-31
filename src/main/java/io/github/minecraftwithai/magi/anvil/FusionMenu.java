package io.github.minecraftwithai.magi.anvil;

import io.github.minecraftwithai.japi.api.Effects;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiBlocks;
import io.github.minecraftwithai.magi.MagiMenus;
import io.github.minecraftwithai.magi.wand.WandItem;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** The wand that stays, the one that goes, and what comes out. Nothing is spent until the result is taken. */
public final class FusionMenu extends ItemCombinerMenu {
    public static final int STAYS = 0;
    public static final int GOES = 1;
    public static final int RESULT = 2;
    /** Out of the screen: the screen draws the result twice as large, in its own place. */
    public static final int RESULT_X = -10_000;

    public FusionMenu(int id, Inventory inventory) {
        this(id, inventory, ContainerLevelAccess.NULL);
    }

    public FusionMenu(int id, Inventory inventory, ContainerLevelAccess access) {
        super(MagiMenus.FUSION.get(), id, inventory, access);
    }

    /** Measured from where the game puts the inventory, which the screen knows. */
    @Override
    protected ItemCombinerMenuSlotDefinition createInputSlotDefinitions() {
        return ItemCombinerMenuSlotDefinition.create()
                .withSlot(STAYS, 17, 10, stack -> stack.getItem() instanceof WandItem)
                .withSlot(GOES, 62, 10, stack -> stack.getItem() instanceof WandItem)
                .withResultSlot(RESULT, RESULT_X, 0).build();
    }

    private Optional<Fusion> fusion() {
        return Fusion.of(inputSlots.getItem(STAYS), inputSlots.getItem(GOES));
    }

    @Override
    public void createResult() {
        resultSlots.setItem(0, fusion().map(Fusion::wand).orElse(ItemStack.EMPTY));
    }

    @Override
    protected boolean mayPickup(Player player, boolean hasStack) {
        return hasStack;
    }

    @Override
    protected void onTake(Player player, ItemStack taken) {
        Optional<Fusion> fusion = fusion();
        inputSlots.setItem(STAYS, ItemStack.EMPTY);
        inputSlots.setItem(GOES, ItemStack.EMPTY);
        access.execute((level, pos) -> {
            fusion.ifPresent(done -> done.leftovers().forEach(player.getInventory()::placeItemBackInInventory));
            level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.6f, 1.4f);
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.5f, 0.8f);
            Effects.play((ServerLevel) level, Magi.id("grove_sparkle"), pos.getCenter().add(0, 0.8, 0), 30);
        });
    }

    @Override
    protected boolean isValidBlock(BlockState state) {
        return state.is(MagiBlocks.MARBLE_ANVIL.get());
    }

    @Override
    protected boolean canMoveIntoInputSlots(ItemStack stack) {
        return stack.getItem() instanceof WandItem;
    }
}

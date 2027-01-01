package io.github.minecraftwithai.magi.gear;

import io.github.minecraftwithai.magi.MagiGear;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraftforge.registries.ForgeRegistries;

/** They do all that the ones of the game do, for longer, and take one more wool from a sheep. */
public final class ReinforcedShears extends ShearsItem {
    public ReinforcedShears(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity who, InteractionHand hand) {
        boolean woolly = !who.level().isClientSide && who instanceof Sheep sheep && sheep.isShearable(stack, who.level(), who.blockPosition());
        InteractionResult result = super.interactLivingEntity(stack, player, who, hand);
        if (woolly) {
            ResourceLocation wool = ResourceLocation.tryParse(((Sheep) who).getColor().getName() + "_wool");
            who.spawnAtLocation(ForgeRegistries.ITEMS.getValue(wool), 1);
        }
        return result;
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack with) {
        return with.is(MagiGear.REINFORCED_GOLD_INGOT.get());
    }
}

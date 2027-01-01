package io.github.minecraftwithai.magi.gear;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.items.ItemHandlerHelper;

/**
 * What a tool of salamander breaks comes out as the furnace would leave it, and so does the meat of what it kills. Who crouches
 * gets it as it is.
 */
public final class SmeltModifier extends LootModifier {
    public static final Codec<SmeltModifier> CODEC = RecordCodecBuilder.create(instance -> codecStart(instance).apply(instance, SmeltModifier::new));

    public SmeltModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> drops, LootContext context) {
        boolean block = context.hasParam(LootContextParams.BLOCK_STATE);
        Entity who = context.getParamOrNull(block ? LootContextParams.THIS_ENTITY : LootContextParams.KILLER_ENTITY);
        ItemStack tool = block ? context.getParamOrNull(LootContextParams.TOOL)
                : who instanceof LivingEntity killer && context.hasParam(LootContextParams.DAMAGE_SOURCE)
                && context.getParam(LootContextParams.DAMAGE_SOURCE).getDirectEntity() == killer ? killer.getMainHandItem() : null;
        if (tool == null || Kit.ofTool(tool).filter(Kit.SALAMANDER::equals).isEmpty() || who != null && who.isCrouching()) {
            return drops;
        }
        ObjectArrayList<ItemStack> out = new ObjectArrayList<>();
        for (ItemStack drop : drops) {
            ItemStack done = smelted(context.getLevel(), drop);
            // Of a mob, only the food: nobody wants the sword of a zombie as a nugget.
            out.add(done.isEmpty() || !block && !done.isEdible() ? drop : done);
        }
        return out;
    }

    private static ItemStack smelted(ServerLevel level, ItemStack drop) {
        return level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SimpleContainer(drop.copyWithCount(1)), level)
                .map(recipe -> recipe.getResultItem(level.registryAccess()))
                .filter(result -> !result.isEmpty())
                .map(result -> ItemHandlerHelper.copyStackWithSize(result, result.getCount() * drop.getCount())).orElse(ItemStack.EMPTY);
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}

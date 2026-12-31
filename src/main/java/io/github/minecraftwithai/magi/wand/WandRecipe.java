package io.github.minecraftwithai.magi.wand;

import com.google.gson.JsonObject;
import io.github.minecraftwithai.magi.MagiRecipes;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;

/** A shaped recipe, with the same file, whose wand keeps the core and the thread that were used. */
public final class WandRecipe extends ShapedRecipe {
    private WandRecipe(ShapedRecipe shaped) {
        super(shaped.getId(), shaped.getGroup(), shaped.category(), shaped.getWidth(), shaped.getHeight(), shaped.getIngredients(),
                shaped.getResultItem(RegistryAccess.EMPTY), shaped.showNotification());
    }

    @Override
    public ItemStack assemble(CraftingContainer grid, RegistryAccess registries) {
        Core core = items(grid).map(Core::of).flatMap(Optional::stream).findFirst().orElse(Core.GROVE_BRANCH);
        WandThread thread = items(grid).map(WandThread::of).flatMap(Optional::stream).findFirst().orElse(WandThread.STRING);
        return Wand.of(core, thread).putIn(super.assemble(grid, registries));
    }

    private static Stream<ItemStack> items(CraftingContainer grid) {
        return IntStream.range(0, grid.getContainerSize()).mapToObj(grid::getItem);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return MagiRecipes.WAND_SERIALIZER.get();
    }

    public static final class Serializer implements RecipeSerializer<WandRecipe> {
        @Override
        public WandRecipe fromJson(ResourceLocation id, JsonObject json) {
            return new WandRecipe(SHAPED_RECIPE.fromJson(id, json));
        }

        @Override
        public WandRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            return new WandRecipe(SHAPED_RECIPE.fromNetwork(id, buffer));
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, WandRecipe recipe) {
            SHAPED_RECIPE.toNetwork(buffer, recipe);
        }
    }
}

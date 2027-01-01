package io.github.minecraftwithai.magi.gear;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import io.github.minecraftwithai.magi.MagiRecipes;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * A shaped recipe, with the same file and two things more. {@code colors} says what comes out if all the hides are of one color;
 * mixed, it is the {@code result}. {@code keep} is what gives its enchantments and its damage to what comes out.
 */
public final class GearRecipe extends ShapedRecipe {
    private final Map<Item, Item> colors;
    private final Ingredient keep;

    private GearRecipe(ShapedRecipe shaped, Map<Item, Item> colors, Ingredient keep) {
        super(shaped.getId(), shaped.getGroup(), shaped.category(), shaped.getWidth(), shaped.getHeight(), shaped.getIngredients(),
                shaped.getResultItem(RegistryAccess.EMPTY), shaped.showNotification());
        this.colors = colors;
        this.keep = keep;
    }

    @Override
    public ItemStack assemble(CraftingContainer grid, RegistryAccess registries) {
        ItemStack out = super.assemble(grid, registries);
        Set<Item> used = IntStream.range(0, grid.getContainerSize()).mapToObj(grid::getItem).map(stack -> colors.get(stack.getItem()))
                .filter(Objects::nonNull).collect(Collectors.toSet());
        if (used.size() == 1) {
            out = new ItemStack(used.iterator().next(), out.getCount());
        }
        for (int i = 0; i < grid.getContainerSize(); i++) {
            CompoundTag tag = grid.getItem(i).getTag();
            if (tag != null && !grid.getItem(i).isEmpty() && keep.test(grid.getItem(i))) {
                out.setTag(tag.copy());
            }
        }
        return out;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return MagiRecipes.GEAR_SERIALIZER.get();
    }

    public static final class Serializer implements RecipeSerializer<GearRecipe> {
        @Override
        public GearRecipe fromJson(ResourceLocation id, JsonObject json) {
            Map<Item, Item> colors = new LinkedHashMap<>();
            if (json.has("colors")) {
                GsonHelper.getAsJsonObject(json, "colors").entrySet().forEach(color ->
                        colors.put(item(color.getKey()), item(color.getValue().getAsString())));
            }
            return new GearRecipe(SHAPED_RECIPE.fromJson(id, json), colors, json.has("keep") ? Ingredient.fromJson(json.get("keep")) : Ingredient.EMPTY);
        }

        private static Item item(String name) {
            ResourceLocation id = ResourceLocation.tryParse(name);
            if (id == null || !ForgeRegistries.ITEMS.containsKey(id)) {
                throw new JsonSyntaxException("there is no item " + name);
            }
            return ForgeRegistries.ITEMS.getValue(id);
        }

        @Override
        public GearRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            ShapedRecipe shaped = SHAPED_RECIPE.fromNetwork(id, buffer);
            Map<Item, Item> colors = buffer.readMap(LinkedHashMap::new, in -> in.readRegistryIdUnsafe(ForgeRegistries.ITEMS),
                    in -> in.readRegistryIdUnsafe(ForgeRegistries.ITEMS));
            return new GearRecipe(shaped, colors, Ingredient.fromNetwork(buffer));
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, GearRecipe recipe) {
            SHAPED_RECIPE.toNetwork(buffer, recipe);
            buffer.writeMap(recipe.colors, (out, item) -> out.writeRegistryIdUnsafe(ForgeRegistries.ITEMS, item),
                    (out, item) -> out.writeRegistryIdUnsafe(ForgeRegistries.ITEMS, item));
            recipe.keep.toNetwork(buffer);
        }
    }
}

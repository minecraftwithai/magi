package io.github.minecraftwithai.magi.brew;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import io.github.minecraftwithai.magi.MagiRecipes;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.StreamSupport;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;

/**
 * What is thrown into the cauldron, one of each and in any order, and what comes out of it in bottles. A trait is written in
 * the brew, as {@code true}, when something of a better kind was used.
 */
public final class CauldronRecipe implements Recipe<Container> {
    private final ResourceLocation id;
    private final List<Ingredient> ingredients;
    private final Map<String, Ingredient> traits;
    private final ItemStack result;

    private CauldronRecipe(ResourceLocation id, List<Ingredient> ingredients, Map<String, Ingredient> traits, ItemStack result) {
        this.id = id;
        this.ingredients = List.copyOf(ingredients);
        this.traits = traits;
        this.result = result;
    }

    static List<CauldronRecipe> all(Level level) {
        return level.getRecipeManager().getAllRecipesFor(MagiRecipes.CAULDRON.get());
    }

    /** Each one has a place of its own in the recipe. */
    boolean fits(List<ItemStack> used) {
        return used.size() <= ingredients.size() && fits(used, 0, new boolean[ingredients.size()]);
    }

    private boolean fits(List<ItemStack> used, int next, boolean[] taken) {
        if (next == used.size()) {
            return true;
        }
        for (int i = 0; i < taken.length; i++) {
            if (!taken[i] && ingredients.get(i).test(used.get(next))) {
                taken[i] = true;
                if (fits(used, next + 1, taken)) {
                    return true;
                }
                taken[i] = false;
            }
        }
        return false;
    }

    int size() {
        return ingredients.size();
    }

    ItemStack brew(List<ItemStack> used) {
        ItemStack brew = result.copy();
        traits.forEach((name, better) -> {
            if (used.stream().anyMatch(better)) {
                brew.getOrCreateTag().putBoolean(name, true);
            }
        });
        return brew;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, ingredients.toArray(Ingredient[]::new));
    }

    @Override
    public boolean matches(Container container, Level level) {
        List<ItemStack> all = new ArrayList<>();
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            if (!container.getItem(slot).isEmpty()) {
                all.add(container.getItem(slot));
            }
        }
        return all.size() == size() && fits(all);
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess registries) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registries) {
        return result;
    }

    /** Not in the book of the crafting table. */
    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return MagiRecipes.CAULDRON_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return MagiRecipes.CAULDRON.get();
    }

    public static final class Serializer implements RecipeSerializer<CauldronRecipe> {
        @Override
        public CauldronRecipe fromJson(ResourceLocation id, JsonObject json) {
            List<Ingredient> ingredients = StreamSupport.stream(GsonHelper.getAsJsonArray(json, "ingredients").spliterator(), false)
                    .map(Ingredient::fromJson).toList();
            if (ingredients.isEmpty()) {
                throw new JsonSyntaxException("a cauldron recipe needs ingredients");
            }
            Map<String, Ingredient> traits = new LinkedHashMap<>();
            GsonHelper.getAsJsonObject(json, "traits", new JsonObject()).entrySet()
                    .forEach(trait -> traits.put(trait.getKey(), Ingredient.fromJson(trait.getValue())));
            return new CauldronRecipe(id, ingredients, traits, ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result")));
        }

        @Override
        public CauldronRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            return new CauldronRecipe(id, buffer.readList(Ingredient::fromNetwork),
                    buffer.readMap(LinkedHashMap::new, FriendlyByteBuf::readUtf, Ingredient::fromNetwork), buffer.readItem());
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, CauldronRecipe recipe) {
            buffer.writeCollection(recipe.ingredients, (to, one) -> one.toNetwork(to));
            buffer.writeMap(recipe.traits, FriendlyByteBuf::writeUtf, (to, one) -> one.toNetwork(to));
            buffer.writeItem(recipe.result);
        }
    }
}

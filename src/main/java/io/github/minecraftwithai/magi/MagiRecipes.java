package io.github.minecraftwithai.magi;

import io.github.minecraftwithai.magi.brew.CauldronRecipe;
import io.github.minecraftwithai.magi.gear.GearRecipe;
import io.github.minecraftwithai.magi.wand.WandRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class MagiRecipes {
    static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, Magi.ID);
    static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, Magi.ID);

    public static final RegistryObject<RecipeType<CauldronRecipe>> CAULDRON = TYPES.register("cauldron", () ->
            RecipeType.simple(Magi.id("cauldron")));
    public static final RegistryObject<CauldronRecipe.Serializer> CAULDRON_SERIALIZER = SERIALIZERS.register("cauldron",
            CauldronRecipe.Serializer::new);

    public static final RegistryObject<WandRecipe.Serializer> WAND_SERIALIZER = SERIALIZERS.register("wand", WandRecipe.Serializer::new);
    public static final RegistryObject<GearRecipe.Serializer> GEAR_SERIALIZER = SERIALIZERS.register("gear", GearRecipe.Serializer::new);

    private MagiRecipes() {
    }
}

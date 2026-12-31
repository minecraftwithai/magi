package io.github.minecraftwithai.magi;

import io.github.minecraftwithai.magi.anvil.FusionMenu;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class MagiMenus {
    static final DeferredRegister<MenuType<?>> TYPES = DeferredRegister.create(ForgeRegistries.MENU_TYPES, Magi.ID);

    public static final RegistryObject<MenuType<FusionMenu>> FUSION = TYPES.register("fusion", () ->
            new MenuType<>(FusionMenu::new, FeatureFlags.DEFAULT_FLAGS));

    private MagiMenus() {
    }
}

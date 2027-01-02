package io.github.minecraftwithai.magi.triangle;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.client.gear.GearLooks;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;

/**
 * Protects as diamond and lasts as netherite. Who wears all of it breaks what is under the water as if it were not. One of its
 * helmets has a visor: what the two do is in {@link AbyssalEffects}.
 */
public final class AbyssalArmor extends ArmorItem {
    private static final List<EquipmentSlot> SLOTS = List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);
    private static final String VISOR_UP = "VisorUp";

    private final boolean visor;

    public AbyssalArmor(Type type, boolean visor, Supplier<? extends ItemLike> mends, Item.Properties properties) {
        super(new Material(mends), type, properties);
        this.visor = visor;
    }

    public static boolean isWhole(LivingEntity who) {
        return SLOTS.stream().allMatch(slot -> who.getItemBySlot(slot).getItem() instanceof AbyssalArmor);
    }

    public static boolean hasVisor(ItemStack helmet) {
        return helmet.getItem() instanceof AbyssalArmor armor && armor.visor;
    }

    public static boolean isVisorUp(ItemStack helmet) {
        return helmet.getTag() != null && helmet.getTag().getBoolean(VISOR_UP);
    }

    /** If they look through it now. */
    public static boolean seesThroughVisor(LivingEntity who) {
        ItemStack helmet = who.getItemBySlot(EquipmentSlot.HEAD);
        return hasVisor(helmet) && !isVisorUp(helmet);
    }

    static void setVisorUp(ItemStack helmet, boolean up) {
        if (up) {
            helmet.getOrCreateTag().putBoolean(VISOR_UP, true);
        } else {
            helmet.removeTagKey(VISOR_UP);
        }
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(GearLooks.twoSided());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("magi.abyssal_armor.whole").withStyle(ChatFormatting.BLUE));
        if (visor) {
            lines.add(Component.translatable("magi.abyssal_armor.visor").withStyle(ChatFormatting.BLUE));
            lines.add(Component.translatable("magi.abyssal_armor.visor.key", Component.keybind("key.magi.visor")).withStyle(ChatFormatting.GRAY));
        }
    }

    private record Material(Supplier<? extends ItemLike> mends) implements ArmorMaterial {
        @Override
        public int getDurabilityForType(Type type) {
            return ArmorMaterials.NETHERITE.getDurabilityForType(type);
        }

        @Override
        public int getDefenseForType(Type type) {
            return ArmorMaterials.DIAMOND.getDefenseForType(type);
        }

        @Override
        public int getEnchantmentValue() {
            return 15;
        }

        @Override
        public SoundEvent getEquipSound() {
            return SoundEvents.AMETHYST_BLOCK_CHIME;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(mends.get());
        }

        @Override
        public String getName() {
            return Magi.id("abyssal").toString();
        }

        @Override
        public float getToughness() {
            return ArmorMaterials.DIAMOND.getToughness();
        }

        @Override
        public float getKnockbackResistance() {
            return 0;
        }
    }
}

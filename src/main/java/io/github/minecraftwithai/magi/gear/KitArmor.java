package io.github.minecraftwithai.magi.gear;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeMod;

/** What a whole set does is in {@link KitEffects}. */
public final class KitArmor extends ArmorItem {
    /** Of each piece of eel. */
    private static final double SWIM = 0.1;
    private static final Map<EquipmentSlot, UUID> SWIM_IDS = new EnumMap<>(Map.of(
            EquipmentSlot.HEAD, UUID.fromString("5b5f0d2e-6c0f-4f5c-9a51-1f5a0c6a7e01"),
            EquipmentSlot.CHEST, UUID.fromString("5b5f0d2e-6c0f-4f5c-9a51-1f5a0c6a7e02"),
            EquipmentSlot.LEGS, UUID.fromString("5b5f0d2e-6c0f-4f5c-9a51-1f5a0c6a7e03"),
            EquipmentSlot.FEET, UUID.fromString("5b5f0d2e-6c0f-4f5c-9a51-1f5a0c6a7e04")));

    private final Kit kit;
    private final String look;

    public KitArmor(Kit kit, String color, Type type, Item.Properties properties) {
        super(kit.material(color), type, properties);
        this.kit = kit;
        look = kit.id() + color;
    }

    public Kit kit() {
        return kit;
    }

    /** The name of the images of its color. */
    public String look() {
        return look;
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        Multimap<Attribute, AttributeModifier> common = super.getAttributeModifiers(slot, stack);
        if (kit != Kit.EEL || slot != getEquipmentSlot()) {
            return common;
        }
        Multimap<Attribute, AttributeModifier> all = HashMultimap.create(common);
        all.put(ForgeMod.SWIM_SPEED.get(), new AttributeModifier(SWIM_IDS.get(slot), "Eel skin", SWIM, AttributeModifier.Operation.MULTIPLY_BASE));
        return all;
    }
}

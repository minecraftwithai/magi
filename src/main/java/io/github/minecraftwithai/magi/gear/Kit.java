package io.github.minecraftwithai.magi.gear;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiGear;
import io.github.minecraftwithai.magi.MagiItems;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.common.ForgeTier;

/** An armor and the tools that go with it. The color is only how they look: the numbers are the same. */
public enum Kit {
    SNAKE("snake_skin", "snake_fang", List.of("", "_sand", "_black", "_teal"), Strength.BETWEEN, 22, 1, 2, 500, 7, 2.5f, 12,
            any("snake_skins"), MagiItems.SNAKE_FANG),
    EEL("eel_skin", "eel_skin", List.of("", "_violet", "_red", "_abyss"), Strength.BETWEEN, 22, 1, 2, 500, 7, 2.5f, 12,
            any("eel_skins"), MagiItems.EEL_TOOTH),
    SALAMANDER("salamander", "salamander", List.of("", "_soul", "_crimson", "_warped"), Strength.DIAMOND, 33, 2, 2, 500, 7, 2.5f, 18,
            any("salamander_hides"), () -> MagiGear.REINFORCED_GOLD_INGOT.get()),
    BASILISK("basilisk", "basilisk", List.of(""), Strength.DIAMOND, 33, 2, 3, 1200, 8, 3, 12,
            one(MagiItems.BASILISK_SKIN), MagiItems.BASILISK_FANG),
    FIRE_DRAGON("fire_dragon", "fire_dragon", List.of(""), Strength.DIAMOND, 37, 3, 3, 1800, 8, 3.5f, 15,
            one(() -> MagiGear.FIRE_DRAGON_HIDE.get()), MagiItems.FIRE_DRAGON_SCALE),
    ICE_DRAGON("ice_dragon", "ice_dragon", List.of(""), Strength.DIAMOND, 37, 3, 3, 1800, 8, 3.5f, 15,
            one(() -> MagiGear.ICE_DRAGON_HIDE.get()), MagiItems.ICE_DRAGON_SCALE),
    LIGHTNING_DRAGON("lightning_dragon", "lightning_dragon", List.of(""), Strength.DIAMOND, 37, 3, 3, 1800, 8, 3.5f, 15,
            one(() -> MagiGear.LIGHTNING_DRAGON_HIDE.get()), MagiItems.LIGHTNING_DRAGON_SCALE),
    WATER_DRAGON("water_dragon", "water_dragon", List.of(""), Strength.DIAMOND, 37, 3, 3, 1800, 8, 3.5f, 15,
            one(() -> MagiGear.WATER_DRAGON_HIDE.get()), MagiItems.WATER_DRAGON_SCALE);

    public static final List<EquipmentSlot> WORN = List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);

    /** What the boots, the leggings, the chestplate and the helmet stop. */
    private enum Strength {
        BETWEEN(2, 6, 7, 2), DIAMOND(3, 6, 8, 3);

        private final int[] defense;

        Strength(int... defense) {
            this.defense = defense;
        }
    }

    /** How many hits each part of the body takes, times the number of the kit. */
    private static final int[] PARTS = {13, 15, 16, 11};

    private final String armor;
    private final String tool;
    private final List<String> colors;
    private final Strength strength;
    private final int durability;
    private final float toughness;
    private final int enchantment;
    private final Supplier<Ingredient> hide;
    private final Tier tier;

    Kit(String armor, String tool, List<String> colors, Strength strength, int durability, float toughness, int level, int uses, float speed,
        float damage, int enchantment, Supplier<Ingredient> hide, Supplier<? extends ItemLike> blade) {
        this.armor = armor;
        this.tool = tool;
        this.colors = colors;
        this.strength = strength;
        this.durability = durability;
        this.toughness = toughness;
        this.enchantment = enchantment;
        this.hide = hide;
        tier = new ForgeTier(level, uses, speed, damage, enchantment, level > 2 ? BlockTags.NEEDS_DIAMOND_TOOL : BlockTags.NEEDS_IRON_TOOL,
                () -> Ingredient.of(blade.get()));
    }

    private static Supplier<Ingredient> any(String tag) {
        return () -> Ingredient.of(ItemTags.create(Magi.id(tag)));
    }

    private static Supplier<Ingredient> one(Supplier<? extends ItemLike> item) {
        return () -> Ingredient.of(item.get());
    }

    /** As in the name of its armor, without the color. */
    public String id() {
        return armor;
    }

    public String toolId() {
        return tool;
    }

    /** The ends of the names; the first one is of the common color. */
    public List<String> colors() {
        return colors;
    }

    public Tier tier() {
        return tier;
    }

    public boolean isOfDragon() {
        return ordinal() >= FIRE_DRAGON.ordinal();
    }

    /** As good as diamond. */
    public boolean isBest() {
        return this == BASILISK || isOfDragon();
    }

    public boolean survivesFire() {
        return this == SALAMANDER || this == FIRE_DRAGON;
    }

    public static Optional<Kit> ofTool(ItemStack stack) {
        if (stack.getItem() instanceof TieredItem item) {
            for (Kit kit : values()) {
                if (kit.tier == item.getTier()) {
                    return Optional.of(kit);
                }
            }
        }
        return Optional.empty();
    }

    /** How many of its four pieces someone wears, of any color. */
    public int pieces(LivingEntity who) {
        int count = 0;
        for (EquipmentSlot slot : WORN) {
            if (who.getItemBySlot(slot).getItem() instanceof KitArmor armor && armor.kit() == this) {
                count++;
            }
        }
        return count;
    }

    public boolean isWhole(LivingEntity who) {
        return pieces(who) == WORN.size();
    }

    ArmorMaterial material(String color) {
        return new Material(this, Magi.ID + ":" + armor + color);
    }

    /** The name is where the game finds its images. */
    private record Material(Kit kit, String name) implements ArmorMaterial {
        @Override
        public int getDurabilityForType(ArmorItem.Type type) {
            return PARTS[type.getSlot().getIndex()] * kit.durability;
        }

        @Override
        public int getDefenseForType(ArmorItem.Type type) {
            return kit.strength.defense[type.getSlot().getIndex()];
        }

        @Override
        public int getEnchantmentValue() {
            return kit.enchantment;
        }

        @Override
        public SoundEvent getEquipSound() {
            return kit.isOfDragon() ? SoundEvents.ARMOR_EQUIP_NETHERITE : SoundEvents.ARMOR_EQUIP_LEATHER;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return kit.hide.get();
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public float getToughness() {
            return kit.toughness;
        }

        @Override
        public float getKnockbackResistance() {
            return 0;
        }
    }
}

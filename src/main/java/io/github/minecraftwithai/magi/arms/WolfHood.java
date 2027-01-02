package io.github.minecraftwithai.magi.arms;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.client.gear.GearLooks;
import io.github.minecraftwithai.magi.world.Nights;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** By night it makes its wearer run more, and under the full moon also hit harder. */
@Mod.EventBusSubscriber(modid = Magi.ID)
public final class WolfHood extends ArmorItem {
    private static final AttributeModifier RUN = new AttributeModifier(UUID.fromString("b7f4d2b6-5d6d-4c9c-8d0a-54d1f8a1c501"),
            "Wolf hood", 0.15, AttributeModifier.Operation.MULTIPLY_BASE);
    private static final AttributeModifier HIT = new AttributeModifier(UUID.fromString("b7f4d2b6-5d6d-4c9c-8d0a-54d1f8a1c502"),
            "Wolf hood", 3, AttributeModifier.Operation.ADDITION);

    public WolfHood(Supplier<? extends ItemLike> mends, Properties properties) {
        super(new Fur(mends), Type.HELMET, properties);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(GearLooks.onlyPiece());
    }

    /** Nothing is painted with it, but the game wants one that exists. */
    @Override
    public String getArmorTexture(ItemStack stack, Entity who, EquipmentSlot slot, String type) {
        return Magi.ID + ":textures/piece/wolf_hood.png";
    }

    @SubscribeEvent
    static void onTick(LivingEvent.LivingTickEvent event) {
        LivingEntity who = event.getEntity();
        Level level = who.level();
        if (level.isClientSide || who.tickCount % 5 != 0) {
            return;
        }
        boolean wild = Nights.isNight(who) && who.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof WolfHood;
        put(who, Attributes.MOVEMENT_SPEED, RUN, wild);
        put(who, Attributes.ATTACK_DAMAGE, HIT, wild && level.getMoonPhase() == 0);
    }

    private static void put(LivingEntity who, Attribute attribute, AttributeModifier modifier, boolean on) {
        AttributeInstance instance = who.getAttribute(attribute);
        if (instance == null || instance.hasModifier(modifier) == on) {
            return;
        }
        if (on) {
            instance.addTransientModifier(modifier);
        } else {
            instance.removeModifier(modifier);
        }
    }

    /** As leather. */
    private record Fur(Supplier<? extends ItemLike> mends) implements ArmorMaterial {
        @Override
        public int getDurabilityForType(Type type) {
            return 110;
        }

        @Override
        public int getDefenseForType(Type type) {
            return 1;
        }

        @Override
        public int getEnchantmentValue() {
            return 15;
        }

        @Override
        public SoundEvent getEquipSound() {
            return SoundEvents.ARMOR_EQUIP_LEATHER;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(mends.get());
        }

        @Override
        public String getName() {
            return Magi.ID + ":wolf_hood";
        }

        @Override
        public float getToughness() {
            return 0;
        }

        @Override
        public float getKnockbackResistance() {
            return 0;
        }
    }
}

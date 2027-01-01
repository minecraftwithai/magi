package io.github.minecraftwithai.magi.arms;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;

/** It takes the enchantments of a sword, but hits only who is in front of it. */
public class Weapon extends SwordItem {
    /** Of a player with an empty hand, in blows a second. */
    private static final float HAND_SPEED = 4;
    private static final UUID MORE = UUID.fromString("f0a8c0c4-3b1f-4a59-9f5b-2f6c1d3a9b20");

    private final Map<Supplier<Attribute>, Double> more;
    private final BiConsumer<LivingEntity, LivingEntity> touch;

    public Weapon(Make make) {
        super(new ForgeTier(2, make.uses, 1, 0, 14, BlockTags.NEEDS_IRON_TOOL, () -> Ingredient.of(make.mends.get())), make.damage - 1,
                make.speed - HAND_SPEED, make.properties);
        more = Map.copyOf(make.more);
        touch = make.touch;
    }

    /** What the player reads: the whole damage, and how many blows a second. */
    public static final class Make {
        private final int damage;
        private final float speed;
        private final int uses;
        private final Supplier<? extends ItemLike> mends;
        private final Map<Supplier<Attribute>, Double> more = new LinkedHashMap<>();
        private Properties properties = new Properties();
        private BiConsumer<LivingEntity, LivingEntity> touch = (who, hitter) -> { };

        public Make(int damage, float speed, int uses, Supplier<? extends ItemLike> mends) {
            this.damage = damage;
            this.speed = speed;
            this.uses = uses;
            this.mends = mends;
        }

        public Make with(Properties properties) {
            this.properties = properties;
            return this;
        }

        public Make more(Supplier<Attribute> attribute, double amount) {
            more.put(attribute, amount);
            return this;
        }

        /** To who is hit, and then who hits. */
        public Make then(BiConsumer<LivingEntity, LivingEntity> touch) {
            this.touch = touch;
            return this;
        }
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity who, LivingEntity hitter) {
        touch.accept(who, hitter);
        return super.hurtEnemy(stack, who, hitter);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        Multimap<Attribute, AttributeModifier> common = super.getAttributeModifiers(slot, stack);
        if (slot != EquipmentSlot.MAINHAND || more.isEmpty()) {
            return common;
        }
        ImmutableMultimap.Builder<Attribute, AttributeModifier> all = ImmutableMultimap.builder();
        all.putAll(common);
        more.forEach((attribute, amount) -> all.put(attribute.get(), new AttributeModifier(MORE, "Weapon modifier", amount, AttributeModifier.Operation.ADDITION)));
        return all.build();
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ToolAction action) {
        return action != ToolActions.SWORD_SWEEP && super.canPerformAction(stack, action);
    }
}

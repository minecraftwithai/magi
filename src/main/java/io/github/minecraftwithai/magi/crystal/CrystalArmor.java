package io.github.minecraftwithai.magi.crystal;

import io.github.minecraftwithai.japi.api.Combat;
import io.github.minecraftwithai.japi.api.Modifier;
import io.github.minecraftwithai.japi.api.Stat;
import io.github.minecraftwithai.japi.api.event.GatherModifiersEvent;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.wizard.Wizard;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

/** Protects as iron. Each piece helps a wizard with the school of its crystal. */
@Mod.EventBusSubscriber(modid = Magi.ID)
public final class CrystalArmor extends ArmorItem {
    /** What each piece gives. */
    public static final double HELP = 0.05;

    private final Vein vein;

    public CrystalArmor(Vein vein, Supplier<? extends ItemLike> mends, Type type, Item.Properties properties) {
        super(new Material(vein, mends), type, properties);
        this.vein = vein;
    }

    public static int worn(Player player, Vein vein) {
        int pieces = 0;
        for (ItemStack one : player.getArmorSlots()) {
            if (one.getItem() instanceof CrystalArmor armor && armor.vein == vein) {
                pieces++;
            }
        }
        return pieces;
    }

    @SubscribeEvent
    static void onModifiers(GatherModifiersEvent event) {
        for (Vein vein : Vein.values()) {
            int pieces = worn(event.getEntity(), vein);
            if (pieces == 0) {
                continue;
            }
            double help = HELP * pieces;
            ResourceLocation origin = Magi.id("crystal_" + vein.id() + "_armor");
            switch (vein) {
                case SAP -> {
                    if (!Combat.isFighting(event.getEntity())) {
                        event.add(Modifier.percent(origin, Stat.RESERVE_RECOVERY, help).onlyFor(Wizard.MANA));
                    }
                }
                case STORM -> event.add(Modifier.percent(origin, Stat.RANGE, help).onlyFor(vein.school()));
                default -> event.add(Modifier.percent(origin, Stat.COST, -help).onlyFor(vein.school()));
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("magi.crystal_armor." + vein.id()).withStyle(ChatFormatting.BLUE));
    }

    private record Material(Vein vein, Supplier<? extends ItemLike> mends) implements ArmorMaterial {
        @Override
        public int getDurabilityForType(Type type) {
            return ArmorMaterials.IRON.getDurabilityForType(type);
        }

        @Override
        public int getDefenseForType(Type type) {
            return ArmorMaterials.IRON.getDefenseForType(type);
        }

        @Override
        public int getEnchantmentValue() {
            return 20;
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
            return Magi.id("crystal_" + vein.id()).toString();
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

package io.github.minecraftwithai.magi.crystal;

import io.github.minecraftwithai.japi.api.Modifier;
import io.github.minecraftwithai.japi.api.Modifiers;
import io.github.minecraftwithai.japi.api.Reserves;
import io.github.minecraftwithai.japi.api.Stat;
import io.github.minecraftwithai.magi.wizard.Wizard;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/** Shoots the element of its crystal, for mana. Only a wizard can use it, and nothing of a wand changes it. */
public final class CrystalStaff extends Item {
    public static final double COST = 8;
    public static final int WAIT = 20;

    private final Vein vein;
    private final Supplier<? extends ItemLike> mends;

    public CrystalStaff(Vein vein, Supplier<? extends ItemLike> mends, Properties properties) {
        super(properties);
        this.vein = vein;
        this.mends = mends;
    }

    public Vein vein() {
        return vein;
    }

    /** Only what is for its school: the wand in the other hand does not count. */
    public double cost(ServerPlayer player) {
        return ofSchool(player).apply(Stat.COST, COST, vein.school());
    }

    private static Modifiers ofSchool(ServerPlayer player) {
        return new Modifiers(Modifiers.of(player).all().stream().filter(one -> one.target().isPresent()).toList());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player who, InteractionHand hand) {
        ItemStack staff = who.getItemInHand(hand);
        if (!Wizard.is(who)) {
            return refused(who, staff, "magi.staff.not_a_wizard");
        }
        if (who instanceof ServerPlayer player) {
            if (!player.getAbilities().instabuild && !Reserves.use(player, Wizard.MANA, cost(player))) {
                return refused(who, staff, "magi.staff.no_mana");
            }
            Modifiers modifiers = ofSchool(player);
            CrystalBolt.from(player, vein, (float) modifiers.apply(Stat.STRENGTH, vein.damage(), vein.school()),
                    modifiers.apply(Stat.RANGE, vein.range(), vein.school()));
            level.playSound(null, player.blockPosition(), vein.sound(), SoundSource.PLAYERS, 0.7f, 1.3f);
            player.getCooldowns().addCooldown(this, WAIT);
            staff.hurtAndBreak(1, player, one -> one.broadcastBreakEvent(hand));
        }
        return InteractionResultHolder.sidedSuccess(staff, level.isClientSide);
    }

    private static InteractionResultHolder<ItemStack> refused(Player who, ItemStack staff, String why) {
        if (!who.level().isClientSide) {
            who.displayClientMessage(Component.translatable(why), true);
        }
        return InteractionResultHolder.fail(staff);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable(getDescriptionId() + ".effect").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("magi.staff.cost", (int) COST).withStyle(ChatFormatting.BLUE));
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack with) {
        return with.is(mends.get().asItem());
    }

    @Override
    public int getEnchantmentValue(ItemStack stack) {
        return 1;
    }
}

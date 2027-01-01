package io.github.minecraftwithai.magi.creature.grove;

import io.github.minecraftwithai.magi.MagiCraft;
import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Attack;
import io.github.minecraftwithai.magi.creature.core.Beast;
import io.github.minecraftwithai.magi.creature.core.Blows;
import io.github.minecraftwithai.magi.creature.core.Daily;
import io.github.minecraftwithai.magi.creature.core.FightGoal;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.Voice;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Goes from hop to hop, and only moves ahead while it is in the air. Peaceful until it is hit. */
public final class ElixirSlime extends Beast {
    private static final Act LEAP = Act.of("attack", 26, 16);
    private static final String HOP = "hop";
    private static final int HOP_TICKS = 28;
    private static final int LEAVES = 6;
    private static final int LANDS = 20;

    private final Daily sipped = new Daily("Sipped");
    private int hopping;

    public ElixirSlime(EntityType<? extends ElixirSlime> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0.34).add(Attributes.ATTACK_DAMAGE, 3);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new FightGoal<>(this, 1.2, 0, 10, List.of(Attack.near(LEAP, 1.6, 10, Blows.bite(1, 1.6)))));
        goalSelector.addGoal(5, new RandomStrollGoal(this, 1, 80));
        targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
    }

    @Override
    protected void live(ServerLevel level) {
        if (hopping > 0) {
            hopping = (hopping + 1) % HOP_TICKS;
            if (hopping == LANDS) {
                playSound(SoundEvents.SLIME_SQUISH_SMALL, 0.6f, getVoicePitch());
            }
            if (hopping == 0 && !getNavigation().isDone()) {
                hopping = 1;
            } else if (hopping == 0) {
                mover().habit("");
            }
        } else if (!getNavigation().isDone()) {
            hopping = 1;
            mover().habit(HOP);
        }
    }

    /** With a hoe in the other hand, an empty bottle takes an elixir. Once a day, and it does not mind. */
    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        InteractionHand other = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack hoe = player.getItemInHand(other);
        if (!held.is(Items.GLASS_BOTTLE)) {
            return InteractionResult.PASS;
        }
        if (!level().isClientSide) {
            if (!hoe.is(ItemTags.HOES)) {
                player.displayClientMessage(Component.translatable("magi.slime.needs_hoe"), true);
            } else if (!sipped.isReady(level())) {
                player.displayClientMessage(Component.translatable("magi.slime.sipped"), true);
            } else {
                sipped.use(level());
                setPersistenceRequired();
                hoe.hurtAndBreak(1, player, who -> who.broadcastBreakEvent(other));
                player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, new ItemStack(MagiCraft.ELIXIR_FLASK.get())));
                playSound(SoundEvents.BOTTLE_FILL, 1, 1.2f);
            }
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag saved) {
        super.addAdditionalSaveData(saved);
        sipped.save(saved);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag saved) {
        super.readAdditionalSaveData(saved);
        sipped.load(saved);
    }

    @Override
    public void travel(Vec3 to) {
        super.travel(level().isClientSide || hopping >= LEAVES && hopping < LANDS ? to : Vec3.ZERO);
    }

    @Override
    public Stance stance() {
        return mover().has(HOP) ? Stance.still(HOP) : Stance.still("idle");
    }

    @Override
    protected Voice voice() {
        return Voice.of(null, SoundEvents.SLIME_HURT, SoundEvents.SLIME_DEATH, 1.3f);
    }

    @Override
    protected int deathTicks() {
        return 32;
    }
}

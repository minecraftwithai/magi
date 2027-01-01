package io.github.minecraftwithai.magi.creature.grove;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Arrows;
import io.github.minecraftwithai.magi.creature.core.Attack;
import io.github.minecraftwithai.magi.creature.core.Beast;
import io.github.minecraftwithai.magi.creature.core.Daily;
import io.github.minecraftwithai.magi.creature.core.FightGoal;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.Voice;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Turns its side and pulls the string when it is angry. Once a day it gives an ancient seed for some fruits. */
public final class GroveElf extends Beast {
    public static final TagKey<Item> FRUITS = ItemTags.create(Magi.id("elf_fruits"));
    public static final int PRICE = 8;
    private static final Act AIM = Act.of("aim", 40, 40);
    /** It begins as the other one ends. */
    private static final Act SHOOT = Act.of("shoot", 30, 4);
    private static final Act TRADE = Act.of("trade", 48, 32);
    private static final float RUNS = 0.17f;

    private final Daily traded = new Daily("Traded");

    public GroveElf(EntityType<? extends GroveElf> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 24).add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.ATTACK_DAMAGE, 5)
                .add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new FightGoal<>(this, 1.3, 12, 40, List.of(Attack.near(AIM, 20, 0, (me, target) ->
                mover().begin(SHOOT, target, () -> Arrows.shoot(this, target, 2.2f))))));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.is(FRUITS)) {
            return InteractionResult.PASS;
        }
        if (!level().isClientSide && getTarget() == null && !mover().isBusy()) {
            if (held.getCount() < PRICE) {
                player.displayClientMessage(Component.translatable("magi.elf.price", PRICE), true);
            } else if (!traded.isReady(level())) {
                player.displayClientMessage(Component.translatable("magi.trade.tomorrow"), true);
            } else {
                traded.use(level());
                setPersistenceRequired();
                if (!player.getAbilities().instabuild) {
                    held.shrink(PRICE);
                }
                mover().begin(TRADE, player, () -> {
                    BehaviorUtils.throwItem(this, new ItemStack(MagiItems.LIVING_SEED.get()), player.position());
                    playSound(SoundEvents.VILLAGER_YES, 1, getVoicePitch());
                });
            }
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!level().isClientSide) {
            Grove.mourn(this, source);
        }
    }

    @Override
    public Stance stance() {
        return Stance.of(!mover().isMoving() ? "idle" : mover().speed() > RUNS ? "run" : "walk");
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        traded.save(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        traded.load(tag);
    }

    @Override
    protected Voice voice() {
        return Voice.of(null, SoundEvents.PLAYER_HURT, SoundEvents.PLAYER_DEATH, 1.25f);
    }

    @Override
    protected int deathTicks() {
        return 32;
    }
}

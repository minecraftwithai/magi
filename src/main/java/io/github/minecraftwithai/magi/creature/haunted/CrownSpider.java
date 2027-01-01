package io.github.minecraftwithai.magi.creature.haunted;

import io.github.minecraftwithai.magi.MagiEntities;
import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Attack;
import io.github.minecraftwithai.magi.creature.core.Blows;
import io.github.minecraftwithai.magi.creature.core.FightGoal;
import io.github.minecraftwithai.magi.creature.core.Guardian;
import io.github.minecraftwithai.magi.creature.core.Hunter;
import io.github.minecraftwithai.magi.creature.core.Spit;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.Voice;
import java.util.List;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** The one of the den: throws its web, and calls its brood. */
public final class CrownSpider extends Guardian implements Enemy {
    private static final Act THREAT = Act.of("threat", 48, 10);
    private static final Act BITE = Act.of("attack_bite", 24, 15);
    private static final Act WEB = Act.during("web", 36, 14, 22, 4);
    private static final Act CALL = Act.of("call_brood", 40, 25);
    private static final int BROOD = 3;
    private static final int MOST = 6;
    private static final float RUNS = 0.16f;

    public CrownSpider(EntityType<? extends CrownSpider> type, Level level) {
        super(type, level, BossBarColor.YELLOW);
        setMaxUpStep(1);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 200).add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.ATTACK_DAMAGE, 10)
                .add(Attributes.ARMOR, 4).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).add(Attributes.FOLLOW_RANGE, 28);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new FightGoal<>(this, 1.3, 0, 12, List.of(
                Attack.near(BITE, 2, 6, Blows.bite(1, 2, Blows.effect(MobEffects.POISON, 100, 0))),
                Attack.far(WEB, 4, 18, 100, Blows.spit(Spit.Kind.WEB, 0.3, 1)),
                Attack.far(CALL, 0, 24, 300, (me, target) -> callBrood(target)).when(target -> brood().size() < MOST))));
        goalSelector.addGoal(3, new GoHomeGoal(12));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.6));
        Hunter.watches(this, 6);
        Hunter.hunts(this);
    }

    private List<CrownSpiderling> brood() {
        return level().getEntitiesOfClass(CrownSpiderling.class, getBoundingBox().inflate(24));
    }

    private void callBrood(LivingEntity target) {
        playSound(SoundEvents.SPIDER_AMBIENT, 2, 1.6f);
        for (int i = 0; i < BROOD; i++) {
            CrownSpiderling one = MagiEntities.CROWN_SPIDERLING.get().create(level());
            one.moveTo(getX() + random.nextDouble() * 2 - 1, getY() + 0.5, getZ() + random.nextDouble() * 2 - 1, random.nextFloat() * 360, 0);
            one.setDeltaMovement(random.nextGaussian() * 0.2, 0.3, random.nextGaussian() * 0.2);
            one.setTarget(target);
            level().addFreshEntity(one);
        }
    }

    @Override
    protected void angered(LivingEntity target) {
        mover().begin(THREAT, target, () -> playSound(SoundEvents.SPIDER_AMBIENT, 2, 0.5f));
    }

    @Override
    public void makeStuckInBlock(BlockState state, Vec3 slower) {
        if (!state.is(Blocks.COBWEB)) {
            super.makeStuckInBlock(state, slower);
        }
    }

    @Override
    public MobType getMobType() {
        return MobType.ARTHROPOD;
    }

    @Override
    public Stance stance() {
        return Stance.of(!mover().isMoving() ? "idle" : mover().speed() > RUNS ? "run" : "walk");
    }

    @Override
    protected double drawnBeyond() {
        return 2.5;
    }

    @Override
    protected Voice voice() {
        return Voice.of(SoundEvents.SPIDER_AMBIENT, SoundEvents.SPIDER_HURT, SoundEvents.SPIDER_DEATH, 0.6f);
    }

    @Override
    protected int deathTicks() {
        return 44;
    }
}

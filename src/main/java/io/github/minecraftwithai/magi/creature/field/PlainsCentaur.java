package io.github.minecraftwithai.magi.creature.field;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.creature.core.Act;
import io.github.minecraftwithai.magi.creature.core.Attack;
import io.github.minecraftwithai.magi.creature.core.Beast;
import io.github.minecraftwithai.magi.creature.core.Blows;
import io.github.minecraftwithai.magi.creature.core.FightGoal;
import io.github.minecraftwithai.magi.creature.core.Hunter;
import io.github.minecraftwithai.magi.creature.core.Stance;
import io.github.minecraftwithai.magi.creature.core.Voice;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

/** Gives a map to a tower for some coins of the goblins. */
public final class PlainsCentaur extends Beast {
    public static final int PRICE = 5;
    private static final TagKey<Structure> KNOWS = TagKey.create(Registries.STRUCTURE, Magi.id("on_centaur_maps"));
    private static final int SEARCH = 50;
    private static final byte ZOOM = 2;
    private static final Act THRUST = Act.of("thrust", 22, 14);
    private static final Act REAR = Act.of("attack_rear", 32, 23);
    private static final Act TRADE = Act.of("trade", 52, 28);
    private static final float GALLOPS = 0.17f;

    public PlainsCentaur(EntityType<? extends PlainsCentaur> type, Level level) {
        super(type, level);
        setMaxUpStep(1);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 50).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.ATTACK_DAMAGE, 8);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new FightGoal<>(this, 1.5, 0, 8, List.of(
                Attack.near(THRUST, 2.5, 8, Blows.bite(1, 2.5)),
                Attack.near(REAR, 1.5, 40, Blows.bite(1.3, 1.5)))));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        Hunter.watches(this, 6);
        Hunter.answers(this);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.is(MagiItems.GOBLIN_COIN.get())) {
            return InteractionResult.PASS;
        }
        if (level() instanceof ServerLevel level && getTarget() == null && !mover().isBusy()) {
            if (held.getCount() < PRICE) {
                player.displayClientMessage(Component.translatable("magi.centaur.price", PRICE), true);
                return InteractionResult.CONSUME;
            }
            BlockPos tower = level.findNearestMapStructure(KNOWS, blockPosition(), SEARCH, true);
            if (tower == null) {
                player.displayClientMessage(Component.translatable("magi.centaur.nothing"), true);
                return InteractionResult.CONSUME;
            }
            if (!player.getAbilities().instabuild) {
                held.shrink(PRICE);
            }
            setPersistenceRequired();
            mover().begin(TRADE, player, () -> {
                BehaviorUtils.throwItem(this, map(level, tower), player.position());
                playSound(SoundEvents.VILLAGER_YES, 1, getVoicePitch());
            });
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    private static ItemStack map(ServerLevel level, BlockPos tower) {
        ItemStack map = MapItem.create(level, tower.getX(), tower.getZ(), ZOOM, true, true);
        MapItem.renderBiomePreviewMap(level, map);
        MapItemSavedData.addTargetDecoration(map, tower, "+", MapDecoration.Type.RED_X);
        map.setHoverName(Component.translatable("magi.centaur.map"));
        return map;
    }

    @Override
    public Stance stance() {
        return Stance.of(!mover().isMoving() ? "idle" : mover().speed() > GALLOPS ? "gallop" : "walk");
    }

    @Override
    protected Voice voice() {
        return Voice.of(null, SoundEvents.HORSE_HURT, SoundEvents.HORSE_DEATH, 0.8f);
    }

    @Override
    protected int deathTicks() {
        return 40;
    }
}

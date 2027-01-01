package io.github.minecraftwithai.magi.tree;

import io.github.minecraftwithai.magi.MagiWoodcraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Puts a boat where the player looks, as those of the game. */
public final class TimberBoatItem extends Item {
    private static final double REACH = 5;

    private final Timber timber;
    private final boolean chest;

    public TimberBoatItem(Timber timber, boolean chest, Properties properties) {
        super(properties);
        this.timber = timber;
        this.chest = chest;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
        Vec3 eye = player.getEyePosition();
        boolean someoneThere = level.getEntities(player, player.getBoundingBox().expandTowards(player.getViewVector(1).scale(REACH)).inflate(1),
                EntitySelector.NO_SPECTATORS.and(Entity::isPickable)).stream().anyMatch(one -> one.getBoundingBox().inflate(one.getPickRadius()).contains(eye));
        if (hit.getType() != HitResult.Type.BLOCK || someoneThere) {
            return InteractionResultHolder.pass(held);
        }
        Vec3 place = hit.getLocation();
        Boat boat = boat(level, place, player.getYRot());
        if (!level.noCollision(boat, boat.getBoundingBox())) {
            return InteractionResultHolder.fail(held);
        }
        if (!level.isClientSide) {
            level.addFreshEntity(boat);
            level.gameEvent(player, GameEvent.ENTITY_PLACE, place);
            if (!player.getAbilities().instabuild) {
                held.shrink(1);
            }
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.sidedSuccess(held, level.isClientSide);
    }

    private Boat boat(Level level, Vec3 place, float turn) {
        Boat boat = chest ? MagiWoodcraft.CHEST_BOAT.get().create(level) : MagiWoodcraft.BOAT.get().create(level);
        ((TimberVessel) boat).setTimber(timber);
        boat.moveTo(place.x, place.y, place.z, turn, 0);
        return boat;
    }

    /** A dispenser also puts it in the water. */
    public void onSetup() {
        DispenserBlock.registerBehavior(this, new DefaultDispenseItemBehavior() {
            @Override
            protected ItemStack execute(BlockSource from, ItemStack stack) {
                Level level = from.getLevel();
                Direction side = from.getBlockState().getValue(DispenserBlock.FACING);
                BlockPos ahead = from.getPos().relative(side);
                boolean over = level.getFluidState(ahead).is(FluidTags.WATER);
                if (!over && !(level.getBlockState(ahead).isAir() && level.getFluidState(ahead.below()).is(FluidTags.WATER))) {
                    return super.execute(from, stack);
                }
                Vec3 place = Vec3.atBottomCenterOf(ahead).add(side.getStepX() * 0.4, over ? 1 : 0, side.getStepZ() * 0.4);
                level.addFreshEntity(boat(level, place, side.toYRot()));
                stack.shrink(1);
                return stack;
            }
        });
    }
}

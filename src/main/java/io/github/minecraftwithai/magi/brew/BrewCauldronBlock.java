package io.github.minecraftwithai.magi.brew;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiBlocks;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.MagiReef;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The cauldron of the game with a brew in it. The first ingredient, thrown into boiling water, makes it; when the brew is out,
 * it is an empty cauldron again.
 */
@Mod.EventBusSubscriber(modid = Magi.ID)
public final class BrewCauldronBlock extends AbstractCauldronBlock implements EntityBlock {
    public static final EnumProperty<BrewStage> STAGE = EnumProperty.create("stage", BrewStage.class);
    /** Under the cauldron, and lit if it can be. */
    public static final TagKey<Block> HEAT = BlockTags.create(Magi.id("heats_cauldrons"));
    /** What goes into a brew, even if no recipe asks for it: it ruins them. */
    public static final TagKey<Item> INGREDIENTS = ItemTags.create(Magi.id("cauldron_ingredients"));
    private static final String IN_SHELL = "in_shell";
    private static final int BETWEEN_STIRS = 12;
    private static final double SURFACE = 0.94;

    public BrewCauldronBlock(BlockBehaviour.Properties properties) {
        super(properties, Map.of());
        registerDefaultState(defaultBlockState().setValue(STAGE, BrewStage.MIX));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STAGE);
    }

    static boolean isHeated(BlockGetter level, BlockPos cauldron) {
        BlockState under = level.getBlockState(cauldron.below());
        return under.is(HEAT) && under.getOptionalValue(BlockStateProperties.LIT).orElse(true);
    }

    /** The first ingredient, in the water of a common cauldron. */
    @SubscribeEvent
    static void onClick(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        Player player = event.getEntity();
        ItemStack held = event.getItemStack();
        BlockState state = level.getBlockState(pos);
        if (!state.is(Blocks.WATER_CAULDRON) || held.isEmpty() || player.isSecondaryUseActive() || !player.mayBuild()
                || CauldronRecipe.all(level).stream().noneMatch(recipe -> recipe.fits(List.of(held)))) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        if (level.isClientSide) {
            return;
        }
        if (!isHeated(level, pos)) {
            tell(player, "cold");
        } else if (state.getValue(LayeredCauldronBlock.LEVEL) < LayeredCauldronBlock.MAX_FILL_LEVEL) {
            tell(player, "not_full");
        } else {
            level.setBlockAndUpdate(pos, MagiBlocks.BREW_CAULDRON.get().defaultBlockState());
            if (level.getBlockEntity(pos) instanceof BrewCauldronEntity cauldron) {
                add((ServerLevel) level, cauldron, player, held);
            }
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        boolean ingredient = isIngredient(level, held);
        boolean spoon = held.is(MagiItems.WOODEN_SPOON.get());
        boolean shell = held.is(MagiReef.SHELL_FLASK.get());
        boolean bottle = shell || held.is(Items.GLASS_BOTTLE);
        if (!player.mayBuild() || !(ingredient || spoon || bottle || held.isEmpty() && player.getOffhandItem().isEmpty())) {
            return InteractionResult.PASS;
        }
        if (spoon && player.getCooldowns().isOnCooldown(held.getItem())) {
            return InteractionResult.CONSUME;
        }
        if (level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof BrewCauldronEntity cauldron) {
            BrewStage stage = state.getValue(STAGE);
            if (held.isEmpty()) {
                look(player, cauldron, stage);
            } else if (spoon) {
                stir(server, cauldron, player, stage);
            } else if (bottle && stage == BrewStage.READY) {
                fill(server, cauldron, player, hand);
            } else if (bottle && stage == BrewStage.RUINED) {
                dip(server, pos, player, held, shell);
            } else if (ingredient && stage == BrewStage.MIX) {
                if (isHeated(level, pos)) {
                    add(server, cauldron, player, held);
                } else {
                    tell(player, "cold");
                }
            } else {
                tell(player, stage.getSerializedName());
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static boolean isIngredient(Level level, ItemStack stack) {
        return !stack.isEmpty() && (stack.is(INGREDIENTS)
                || CauldronRecipe.all(level).stream().anyMatch(recipe -> recipe.fits(List.of(stack))));
    }

    private static void add(ServerLevel level, BrewCauldronEntity cauldron, Player player, ItemStack held) {
        ItemStack one = held.copyWithCount(1);
        player.awardStat(Stats.ITEM_USED.get(held.getItem()));
        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }
        boolean good = cauldron.add(one);
        BlockPos pos = cauldron.getBlockPos();
        level.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + SURFACE, pos.getZ() + 0.5, 12, 0.2, 0, 0.2, 0.1);
        sound(level, pos, SoundEvents.GENERIC_SPLASH, 0.4f, 1.4f);
        if (!good) {
            sound(level, pos, SoundEvents.FIRE_EXTINGUISH, 0.6f, 0.7f);
            tell(player, "ruined");
        }
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
    }

    private static void stir(ServerLevel level, BrewCauldronEntity cauldron, Player player, BrewStage stage) {
        BlockPos pos = cauldron.getBlockPos();
        if (stage == BrewStage.READY) {
            tell(player, "ready");
            return;
        }
        if (stage == BrewStage.MIX && !isHeated(level, pos)) {
            tell(player, "cold");
            return;
        }
        player.getCooldowns().addCooldown(MagiItems.WOODEN_SPOON.get(), BETWEEN_STIRS);
        sound(level, pos, SoundEvents.PLAYER_SWIM, 0.5f, 1.2f);
        level.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + SURFACE, pos.getZ() + 0.5, 8, 0.25, 0, 0.25, 0.1);
        if (stage == BrewStage.RUINED) {
            empty(level, pos, player);
            sound(level, pos, SoundEvents.BUCKET_EMPTY, 0.8f, 0.8f);
        } else if (cauldron.stir()) {
            sound(level, pos, SoundEvents.BREWING_STAND_BREW, 1, 0.8f);
            sound(level, pos, SoundEvents.AMETHYST_BLOCK_CHIME, 1, 0.8f);
            tell(player, "ready");
        } else if (cauldron.missing() > 0) {
            player.displayClientMessage(Component.translatable("magi.cauldron.missing", cauldron.missing()), true);
        }
    }

    private static void fill(ServerLevel level, BrewCauldronEntity cauldron, Player player, InteractionHand hand) {
        player.awardStat(Stats.USE_CAULDRON);
        ItemStack flask = player.getItemInHand(hand);
        ItemStack brew = cauldron.bottle();
        if (flask.is(MagiReef.SHELL_FLASK.get())) {
            brew.getOrCreateTag().putBoolean(IN_SHELL, true);
        }
        player.setItemInHand(hand, ItemUtils.createFilledResult(flask, player, brew, false));
        sound(level, cauldron.getBlockPos(), SoundEvents.BOTTLE_FILL, 1, 1);
        if (cauldron.isEmpty()) {
            empty(level, cauldron.getBlockPos(), player);
        }
    }

    /** What is left of a wrong recipe breaks the glass. One with a shell takes it all out, and is as it was. */
    private static void dip(ServerLevel level, BlockPos pos, Player player, ItemStack flask, boolean shell) {
        if (shell) {
            empty(level, pos, player);
            sound(level, pos, SoundEvents.BOTTLE_EMPTY, 0.8f, 0.8f);
            tell(player, "shell");
            return;
        }
        if (!player.getAbilities().instabuild) {
            flask.shrink(1);
        }
        sound(level, pos, SoundEvents.GLASS_BREAK, 0.7f, 1.2f);
        tell(player, "broken");
    }

    /** What is left in the hand of who drank a brew. */
    static ItemStack flaskOf(ItemStack brew) {
        boolean shell = brew.hasTag() && brew.getTag().getBoolean(IN_SHELL);
        return new ItemStack(shell ? MagiReef.SHELL_FLASK.get() : Items.GLASS_BOTTLE);
    }

    private static void empty(ServerLevel level, BlockPos pos, Player player) {
        level.setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
    }

    /** With the hand empty: what is already in there. */
    private static void look(Player player, BrewCauldronEntity cauldron, BrewStage stage) {
        if (stage == BrewStage.MIX) {
            player.displayClientMessage(Component.translatable("magi.cauldron.inside", ComponentUtils.formatList(cauldron.used(),
                    Component.literal(", ").withStyle(ChatFormatting.GRAY), ItemStack::getHoverName)), true);
        } else {
            tell(player, stage.getSerializedName());
        }
    }

    private static void tell(Player player, String what) {
        if (player instanceof ServerPlayer) {
            player.displayClientMessage(Component.translatable("magi.cauldron." + what), true);
        }
    }

    private static void sound(ServerLevel level, BlockPos pos, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, pos, sound, SoundSource.BLOCKS, volume, pitch);
    }

    @Override
    public boolean isFull(BlockState state) {
        return true;
    }

    @Override
    protected double getContentHeight(BlockState state) {
        return SURFACE;
    }

    /** One more for each ingredient, and all of it when it is ready. */
    @Override
    @SuppressWarnings("deprecation")
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return switch (state.getValue(STAGE)) {
            case MIX -> level.getBlockEntity(pos) instanceof BrewCauldronEntity cauldron ? Math.min(cauldron.used().size(), 14) : 0;
            case READY -> 15;
            case RUINED -> 0;
        };
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, BlockGetter level, BlockPos pos, Player player) {
        return new ItemStack(Items.CAULDRON);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BrewCauldronEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : (where, pos, now, entity) -> ((BrewCauldronEntity) entity).tick((ServerLevel) where);
    }
}

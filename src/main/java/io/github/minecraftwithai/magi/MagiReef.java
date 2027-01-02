package io.github.minecraftwithai.magi;

import io.github.minecraftwithai.magi.reef.CoralAltarBlock;
import io.github.minecraftwithai.magi.reef.NetItem;
import io.github.minecraftwithai.magi.reef.ThrownNet;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.BaseCoralPlantBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CoralPlantBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.RegistryObject;

/** What the reef has in its sanctuary, and what is used in its water. Its palms are in {@link MagiWoods}. */
public final class MagiReef {
    private static final int CORAL_LIGHT = 7;
    private static final int FLAME_LIGHT = 14;

    public static final RegistryObject<Block> SANCTUARY_STONE = MagiNature.block("sanctuary_stone", () -> new Block(stone()));
    public static final RegistryObject<Block> SANCTUARY_BRICKS = MagiNature.block("sanctuary_bricks", () -> new Block(stone()));
    public static final RegistryObject<StairBlock> SANCTUARY_BRICK_STAIRS = MagiNature.block("sanctuary_brick_stairs", () ->
            new StairBlock(() -> SANCTUARY_BRICKS.get().defaultBlockState(), stone()));
    public static final RegistryObject<SlabBlock> SANCTUARY_BRICK_SLAB = MagiNature.block("sanctuary_brick_slab", () -> new SlabBlock(stone()));
    public static final RegistryObject<Block> SANCTUARY_WAVE_BRICKS = MagiNature.block("sanctuary_wave_bricks", () -> new Block(stone()));
    public static final RegistryObject<Block> WORN_SANCTUARY_BRICKS = MagiNature.block("worn_sanctuary_bricks", () -> new Block(stone()));

    public static final RegistryObject<BaseCoralPlantBlock> DEAD_SANCTUARY_CORAL = MagiNature.block("dead_sanctuary_coral", () ->
            new BaseCoralPlantBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).forceSolidOn().instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops().noCollission().instabreak()));
    /** The mermaids keep it. Its points glow, and out of the water it dies. */
    public static final RegistryObject<CoralPlantBlock> SANCTUARY_CORAL = MagiNature.block("sanctuary_coral", () ->
            new CoralPlantBlock(DEAD_SANCTUARY_CORAL.get(), BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).noCollission().instabreak()
                    .sound(SoundType.WET_GRASS).lightLevel(state -> CORAL_LIGHT).pushReaction(PushReaction.DESTROY)));
    public static final RegistryObject<CoralAltarBlock> CORAL_ALTAR = MagiNature.block("coral_altar", () -> new CoralAltarBlock(stone().strength(3, 6)
            .mapColor(MapColor.COLOR_PINK).noOcclusion().lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? FLAME_LIGHT : 0)));

    /** What a mermaid pays a favor with. */
    public static final RegistryObject<Item> SEA_TEAR = MagiNature.item("sea_tear", Rarity.RARE);
    public static final RegistryObject<Item> SHELL_FLASK = MagiNature.ITEMS.register("shell_flask", () ->
            new Item(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<NetItem> FISHING_NET = MagiNature.ITEMS.register("fishing_net", () -> new NetItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<MobBucketItem> GLOW_SEAHORSE_BUCKET = MagiNature.ITEMS.register("glow_seahorse_bucket", () ->
            new MobBucketItem(MagiEntities.GLOW_SEAHORSE, () -> Fluids.WATER, () -> SoundEvents.BUCKET_EMPTY_FISH,
                    new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)));

    public static final RegistryObject<EntityType<ThrownNet>> NET = MagiEntities.ENTITIES.register("fishing_net", () ->
            EntityType.Builder.<ThrownNet>of(ThrownNet::new, MobCategory.MISC).sized(0.5f, 0.5f).clientTrackingRange(6).updateInterval(2)
                    .noSummon().noSave().build("fishing_net"));

    private MagiReef() {
    }

    static void load() {
    }

    private static BlockBehaviour.Properties stone() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6);
    }
}

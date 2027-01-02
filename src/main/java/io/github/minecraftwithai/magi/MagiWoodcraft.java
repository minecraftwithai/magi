package io.github.minecraftwithai.magi;

import io.github.minecraftwithai.magi.tree.Timber;
import io.github.minecraftwithai.magi.tree.TimberBoat;
import io.github.minecraftwithai.magi.tree.TimberBoatItem;
import io.github.minecraftwithai.magi.tree.TimberChestBoat;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SignItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.registries.RegistryObject;

/** The signs and the boats of the woods of the mod. */
public final class MagiWoodcraft {
    public static final Map<Timber, Signs> SIGNS = new EnumMap<>(Timber.class);
    public static final Map<Timber, RegistryObject<TimberBoatItem>> BOATS = new EnumMap<>(Timber.class);
    public static final Map<Timber, RegistryObject<TimberBoatItem>> CHEST_BOATS = new EnumMap<>(Timber.class);
    public static final RegistryObject<EntityType<TimberBoat>> BOAT = MagiEntities.ENTITIES.register("boat", () ->
            EntityType.Builder.<TimberBoat>of(TimberBoat::new, MobCategory.MISC).sized(1.375f, 0.5625f).clientTrackingRange(10).build("magi:boat"));
    public static final RegistryObject<EntityType<TimberChestBoat>> CHEST_BOAT = MagiEntities.ENTITIES.register("chest_boat", () ->
            EntityType.Builder.<TimberChestBoat>of(TimberChestBoat::new, MobCategory.MISC).sized(1.375f, 0.5625f).clientTrackingRange(10).build("magi:chest_boat"));

    /** The field {@code validBlocks}, by the name it has in the game of the players. */
    private static final String VALID_BLOCKS = "f_58915_";

    /** On the ground and on a wall, and hanging from above and from a wall. */
    public record Signs(RegistryObject<StandingSignBlock> standing, RegistryObject<WallSignBlock> wall, RegistryObject<CeilingHangingSignBlock> hanging,
                        RegistryObject<WallHangingSignBlock> wallHanging) {
    }

    static {
        for (Timber timber : Timber.values()) {
            String id = timber.id();
            Signs signs = new Signs(
                    MagiBlocks.BLOCKS.register(id + "_sign", () -> new StandingSignBlock(sign(timber), timber.type())),
                    MagiBlocks.BLOCKS.register(id + "_wall_sign", () -> new WallSignBlock(sign(timber).lootFrom(SIGNS.get(timber).standing()), timber.type())),
                    MagiBlocks.BLOCKS.register(id + "_hanging_sign", () -> new CeilingHangingSignBlock(sign(timber), timber.type())),
                    MagiBlocks.BLOCKS.register(id + "_wall_hanging_sign", () ->
                            new WallHangingSignBlock(sign(timber).lootFrom(SIGNS.get(timber).hanging()), timber.type())));
            SIGNS.put(timber, signs);
            MagiNature.ITEMS.register(id + "_sign", () -> new SignItem(new Item.Properties().stacksTo(16), signs.standing().get(), signs.wall().get()));
            MagiNature.ITEMS.register(id + "_hanging_sign", () -> new HangingSignItem(signs.hanging().get(), signs.wallHanging().get(), new Item.Properties().stacksTo(16)));
            BOATS.put(timber, MagiNature.ITEMS.register(id + "_boat", () -> new TimberBoatItem(timber, false, new Item.Properties().stacksTo(1))));
            CHEST_BOATS.put(timber, MagiNature.ITEMS.register(id + "_chest_boat", () -> new TimberBoatItem(timber, true, new Item.Properties().stacksTo(1))));
        }
    }

    private MagiWoodcraft() {
    }

    static void load() {
    }

    private static BlockBehaviour.Properties sign(Timber timber) {
        return BlockBehaviour.Properties.of().mapColor(timber.inside()).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollission().strength(1)
                .sound(SoundType.WOOD).ignitedByLava();
    }

    /** What is written is kept by the signs of the game, which only know their own blocks. */
    static void onSetup() {
        knows(BlockEntityType.SIGN, SIGNS.values().stream().flatMap(one -> Stream.of(one.standing().get(), one.wall().get())));
        knows(BlockEntityType.HANGING_SIGN, SIGNS.values().stream().flatMap(one -> Stream.of(one.hanging().get(), one.wallHanging().get())));
        Stream.of(BOATS, CHEST_BOATS).flatMap(all -> all.values().stream()).forEach(one -> one.get().onSetup());
    }

    private static void knows(BlockEntityType<?> type, Stream<Block> blocks) {
        Set<Block> all = new HashSet<>(ObfuscationReflectionHelper.<Set<Block>, BlockEntityType<?>>getPrivateValue(BlockEntityType.class, type, VALID_BLOCKS));
        blocks.forEach(all::add);
        ObfuscationReflectionHelper.setPrivateValue(BlockEntityType.class, type, Set.copyOf(all), VALID_BLOCKS);
    }
}

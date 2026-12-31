package io.github.minecraftwithai.magi.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * One item more in what something of the game already drops. {@code from_blocks} and {@code in_biomes} are tags, which the
 * conditions of this version cannot ask for.
 */
public final class AddItemModifier extends LootModifier {
    public static final Codec<AddItemModifier> CODEC = RecordCodecBuilder.create(instance -> codecStart(instance).and(instance.group(
            ForgeRegistries.ITEMS.getCodec().fieldOf("item").forGetter(modifier -> modifier.item),
            TagKey.codec(Registries.BLOCK).optionalFieldOf("from_blocks").forGetter(modifier -> modifier.blocks),
            TagKey.codec(Registries.BIOME).optionalFieldOf("in_biomes").forGetter(modifier -> modifier.biomes)
    )).apply(instance, AddItemModifier::new));

    private final Item item;
    private final Optional<TagKey<Block>> blocks;
    private final Optional<TagKey<Biome>> biomes;

    private AddItemModifier(LootItemCondition[] conditions, Item item, Optional<TagKey<Block>> blocks, Optional<TagKey<Biome>> biomes) {
        super(conditions);
        this.item = item;
        this.blocks = blocks;
        this.biomes = biomes;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> drops, LootContext context) {
        if (fromBlock(drops, context) && inBiome(context)) {
            drops.add(new ItemStack(item));
        }
        return drops;
    }

    /** Not when the block itself is taken, with shears or silk touch. */
    private boolean fromBlock(ObjectArrayList<ItemStack> drops, LootContext context) {
        if (blocks.isEmpty()) {
            return true;
        }
        BlockState state = context.getParamOrNull(LootContextParams.BLOCK_STATE);
        return state != null && state.is(blocks.get()) && drops.stream().noneMatch(drop -> drop.is(state.getBlock().asItem()));
    }

    private boolean inBiome(LootContext context) {
        if (biomes.isEmpty()) {
            return true;
        }
        Vec3 origin = context.getParamOrNull(LootContextParams.ORIGIN);
        return origin != null && context.getLevel().getBiome(BlockPos.containing(origin)).is(biomes.get());
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}

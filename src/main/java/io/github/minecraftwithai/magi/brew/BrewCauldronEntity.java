package io.github.minecraftwithai.magi.brew;

import io.github.minecraftwithai.japi.api.Effects;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiBlocks;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** What was thrown into the cauldron, how much it was stirred, and the brew that is left in it. */
public final class BrewCauldronEntity extends BlockEntity {
    /** How many times it is stirred, after the last ingredient. */
    public static final int STIRS = 3;
    private static final ResourceLocation BUBBLE = Magi.id("brew_bubble");
    private static final ResourceLocation GOLD_BUBBLE = Magi.id("brew_gold_bubble");
    private static final ResourceLocation STEAM = Magi.id("brew_steam");
    private static final ResourceLocation SMOKE = Magi.id("brew_smoke");
    private static final int BOILING = 40;

    private final List<ItemStack> used = new ArrayList<>();
    private int stirs;
    private ItemStack brew = ItemStack.EMPTY;

    public BrewCauldronEntity(BlockPos pos, BlockState state) {
        super(MagiBlocks.BREW_CAULDRON_ENTITY.get(), pos, state);
    }

    List<ItemStack> used() {
        return used;
    }

    /** False if it ruined the brew. */
    boolean add(ItemStack one) {
        used.add(one);
        // Stirred before the last ingredient does not count.
        stirs = 0;
        setChanged();
        if (CauldronRecipe.all(level).stream().anyMatch(recipe -> recipe.fits(used))) {
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            return true;
        }
        become(BrewStage.RUINED);
        return false;
    }

    /** How many ingredients are missing for the nearest brew. */
    int missing() {
        return CauldronRecipe.all(level).stream().filter(recipe -> recipe.fits(used)).mapToInt(recipe -> recipe.size() - used.size()).min().orElse(0);
    }

    /** True if that was the last time. */
    boolean stir() {
        Optional<CauldronRecipe> recipe = CauldronRecipe.all(level).stream().filter(one -> one.size() == used.size() && one.fits(used)).findFirst();
        if (recipe.isEmpty() || ++stirs < STIRS) {
            setChanged();
            return false;
        }
        brew = recipe.get().brew(used);
        become(BrewStage.READY);
        return true;
    }

    private void become(BrewStage stage) {
        setChanged();
        level.setBlockAndUpdate(worldPosition, getBlockState().setValue(BrewCauldronBlock.STAGE, stage));
        bubble((ServerLevel) level, stage);
    }

    ItemStack bottle() {
        ItemStack one = brew.split(1);
        setChanged();
        return one;
    }

    boolean isEmpty() {
        return brew.isEmpty();
    }

    void tick(ServerLevel level) {
        if (Math.floorMod(level.getGameTime() + worldPosition.hashCode(), BOILING) == 0 && BrewCauldronBlock.isHeated(level, worldPosition)) {
            bubble(level, getBlockState().getValue(BrewCauldronBlock.STAGE));
            level.playSound(null, worldPosition, SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.BLOCKS, 0.3f, 0.9f);
        }
    }

    private void bubble(ServerLevel level, BrewStage stage) {
        switch (stage) {
            case MIX -> play(level, BUBBLE);
            case READY -> {
                play(level, GOLD_BUBBLE);
                play(level, STEAM);
            }
            case RUINED -> play(level, SMOKE);
        }
    }

    private void play(ServerLevel level, ResourceLocation effect) {
        Effects.play(level, effect, Vec3.atBottomCenterOf(worldPosition).add(0, 0.97, 0), BOILING);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ListTag all = new ListTag();
        used.forEach(one -> all.add(one.save(new CompoundTag())));
        tag.put("Used", all);
        tag.putInt("Stirs", stirs);
        tag.put("Brew", brew.save(new CompoundTag()));
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        used.clear();
        tag.getList("Used", Tag.TAG_COMPOUND).forEach(one -> used.add(ItemStack.of((CompoundTag) one)));
        stirs = tag.getInt("Stirs");
        brew = ItemStack.of(tag.getCompound("Brew"));
    }
}

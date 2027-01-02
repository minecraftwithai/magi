package io.github.minecraftwithai.magi.creature.core;

import io.github.minecraftwithai.magi.Magi;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/** The ones that come back to their nests, seven days after they died. */
@Mod.EventBusSubscriber(modid = Magi.ID)
public final class Homecomings extends SavedData {
    public static final long AFTER = 7 * 24000;
    private static final String FILE = "magi_homecomings";
    private static final int OFTEN = 100;

    private record Homecoming(ResourceLocation who, BlockPos home, long when) {
    }

    private final List<Homecoming> all = new ArrayList<>();

    public static Homecomings of(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(Homecomings::load, Homecomings::new, FILE);
    }

    void expect(EntityType<?> who, BlockPos home, long when) {
        all.add(new Homecoming(EntityType.getKey(who), home, when));
        setDirty();
    }

    public boolean isExpected(BlockPos home) {
        return all.stream().anyMatch(one -> one.home.equals(home));
    }

    @SubscribeEvent
    static void onTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel level && level.getGameTime() % OFTEN == 0) {
            of(level).bringBack(level, level.getGameTime());
        }
    }

    /** Who is due by {@code now}, and only where somebody can find them. */
    public void bringBack(ServerLevel level, long now) {
        for (Iterator<Homecoming> left = all.iterator(); left.hasNext();) {
            Homecoming one = left.next();
            if (one.when > now || !level.isPositionEntityTicking(one.home)) {
                continue;
            }
            EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(one.who);
            if (type != null && type.create(level) instanceof Guardian guardian) {
                guardian.moveTo(one.home, level.random.nextFloat() * 360, 0);
                guardian.finalizeSpawn(level, level.getCurrentDifficultyAt(one.home), MobSpawnType.STRUCTURE, null, null);
                guardian.nestsAt(one.home);
                level.addFreshEntity(guardian);
            }
            left.remove();
            setDirty();
        }
    }

    private static Homecomings load(CompoundTag saved) {
        Homecomings out = new Homecomings();
        for (Tag tag : saved.getList("All", Tag.TAG_COMPOUND)) {
            CompoundTag one = (CompoundTag) tag;
            out.all.add(new Homecoming(ResourceLocation.parse(one.getString("Who")), BlockPos.of(one.getLong("Home")), one.getLong("When")));
        }
        return out;
    }

    @Override
    public CompoundTag save(CompoundTag saved) {
        ListTag list = new ListTag();
        for (Homecoming one : all) {
            CompoundTag tag = new CompoundTag();
            tag.putString("Who", one.who.toString());
            tag.putLong("Home", one.home.asLong());
            tag.putLong("When", one.when);
            list.add(tag);
        }
        saved.put("All", list);
        return saved;
    }
}

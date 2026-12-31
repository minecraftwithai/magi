package io.github.minecraftwithai.magi.wizard;

import io.github.minecraftwithai.japi.api.Progression;
import io.github.minecraftwithai.japi.api.event.PowerEvent;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.wand.WandItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** The names of the path, and what gives experience in Magic. The numbers are in {@code data/magi/japi}. */
@Mod.EventBusSubscriber(modid = Magi.ID)
public final class Wizard {
    public static final ResourceLocation PATH = Magi.id("wizard");
    public static final ResourceLocation MAGIC = Magi.id("magic");
    public static final ResourceLocation MANA = Magi.id("mana");

    public static final ResourceLocation MEND_ALTAR = Magi.id("mend_altar");
    public static final ResourceLocation FIRST_WAND = Magi.id("first_wand");

    private Wizard() {
    }

    public static boolean is(Player player) {
        return Progression.isIn(player, PATH);
    }

    /** With the three masteries in the order of the file, until there is a screen to choose it. */
    public static boolean become(ServerPlayer player) {
        return Progression.enter(player, PATH).done();
    }

    /** Experience in Magic for something that only counts once for each wizard. */
    public static void first(ServerPlayer player, ResourceLocation source) {
        if (!is(player)) {
            return;
        }
        CompoundTag kept = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if (!kept.getBoolean(source.toString())) {
            kept.putBoolean(source.toString(), true);
            player.getPersistentData().put(Player.PERSISTED_NBT_TAG, kept);
            Progression.giveExperience(player, MAGIC, source);
        }
    }

    @SubscribeEvent
    static void onCraft(PlayerEvent.ItemCraftedEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getCrafting().getItem() instanceof WandItem) {
            first(player, FIRST_WAND);
        }
    }

    /** Each spell is a source of its own: repeating one makes only that one worth less. */
    @SubscribeEvent
    static void onCast(PowerEvent.Used event) {
        if (event.use().node().getNamespace().equals(Magi.ID)) {
            Progression.giveExperience(event.getEntity(), MAGIC, event.use().node());
        }
    }
}

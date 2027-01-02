package io.github.minecraftwithai.magi.world;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiNetwork;
import io.github.minecraftwithai.magi.world.trench.WreckPiece;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

/** In the Triangle the sea takes the boats to the lost ship. Who rows gets away from it. */
@Mod.EventBusSubscriber(modid = Magi.ID)
public final class Currents {
    private static final int OFTEN = 10;
    /** The ship does not move: it is looked for again only from time to time. */
    private static final int SELDOM = 400;
    /** In steps of where a ship can be. */
    private static final int REACH = 1;
    private static final double FARTHEST = 400;
    private static final double THERE = 10;
    /** For each tick. Rowing is about three times this. */
    private static final double FORCE = 0.013;

    private record Pull(@Nullable Vec3 to, int until) {
    }

    private static final Map<UUID, Pull> PULLED = new HashMap<>();

    private Currents() {
    }

    @SubscribeEvent
    static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.tickCount % OFTEN != 0 || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        ServerLevel level = player.serverLevel();
        if (!(player.getVehicle() instanceof Boat boat) || !Storms.isEndless(level, boat.blockPosition())) {
            if (PULLED.remove(player.getUUID()) != null) {
                MagiNetwork.pushBoat(player, 0, 0);
            }
            return;
        }
        Pull pull = PULLED.get(player.getUUID());
        if (pull == null || pull.until <= player.tickCount || pull.until > player.tickCount + SELDOM) {
            pull = new Pull(ship(level, boat.blockPosition()), player.tickCount + SELDOM);
            PULLED.put(player.getUUID(), pull);
        }
        Vec3 push = pull.to == null ? Vec3.ZERO : towards(boat.position(), pull.to);
        MagiNetwork.pushBoat(player, (float) push.x, (float) push.z);
    }

    @SubscribeEvent
    static void onLeave(PlayerEvent.PlayerLoggedOutEvent event) {
        PULLED.remove(event.getEntity().getUUID());
    }

    public static Vec3 towards(Vec3 boat, Vec3 ship) {
        Vec3 way = new Vec3(ship.x - boat.x, 0, ship.z - boat.z);
        double far = way.length();
        return far < THERE || far > FARTHEST ? Vec3.ZERO : way.scale(FORCE / far);
    }

    @Nullable
    private static Vec3 ship(ServerLevel level, BlockPos near) {
        var place = level.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolder(Lands.LOST_SHIP);
        var found = place.isEmpty() ? null : level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(place.get()), near, REACH, false);
        if (found == null) {
            return null;
        }
        BlockPos at = found.getFirst();
        var start = level.getChunk(at.getX() >> 4, at.getZ() >> 4, ChunkStatus.STRUCTURE_STARTS).getStartForStructure(place.get().value());
        return start == null ? at.getCenter() : start.getPieces().stream().filter(WreckPiece.class::isInstance).findFirst()
                .map(piece -> piece.getBoundingBox().getCenter().getCenter()).orElse(at.getCenter());
    }
}

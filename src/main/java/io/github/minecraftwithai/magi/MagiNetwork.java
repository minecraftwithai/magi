package io.github.minecraftwithai.magi;

import io.github.minecraftwithai.magi.book.FieldBook;
import io.github.minecraftwithai.magi.client.ReadingScreens;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/** What only the server knows, and a screen has to show. */
public final class MagiNetwork {
    /** Add one when a message changes. */
    private static final String PROTOCOL = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(Magi.id("main"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    /** @param last the page where it opens, or nothing */
    private record FieldBookMessage(FieldBook book, List<String> known, String last) {
        void write(FriendlyByteBuf buffer) {
            buffer.writeEnum(book);
            buffer.writeCollection(known, FriendlyByteBuf::writeUtf);
            buffer.writeUtf(last);
        }

        static FieldBookMessage read(FriendlyByteBuf buffer) {
            return new FieldBookMessage(buffer.readEnum(FieldBook.class), buffer.readList(FriendlyByteBuf::readUtf), buffer.readUtf());
        }
    }

    private MagiNetwork() {
    }

    static void register() {
        CHANNEL.messageBuilder(FieldBookMessage.class, 0, NetworkDirection.PLAY_TO_CLIENT).encoder(FieldBookMessage::write).decoder(FieldBookMessage::read)
                .consumerMainThread((message, context) -> open(message)).add();
    }

    private static void open(FieldBookMessage message) {
        Set<String> known = new LinkedHashSet<>(message.known());
        ReadingScreens.open(message.book(), known, message.last());
    }

    public static void open(ServerPlayer player, FieldBook book, Collection<String> known, String last) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new FieldBookMessage(book, List.copyOf(known), last));
    }
}

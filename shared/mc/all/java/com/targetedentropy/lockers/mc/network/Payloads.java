package com.targetedentropy.lockers.mc.network;

import com.targetedentropy.lockers.mc.client.ClientPayloadHandler;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/**
 * Every Lockers payload, its direction and its handler. Each loader only
 * loops over {@link #SERVERBOUND} and {@link #CLIENTBOUND} to register them
 * (see its {@code LockersNetwork} / {@code FabricNetwork}); adding a payload
 * is one entry here. Sending needs no loader API: both loaders carry a
 * custom payload in vanilla's custom-payload packet.
 */
public final class Payloads {

    /** Bumped whenever a payload's wire format changes. */
    public static final String PROTOCOL_VERSION = "3";

    /** A client-to-server payload, handled on the server thread. */
    public record Serverbound<T extends CustomPacketPayload>(
            CustomPacketPayload.Type<T> type,
            StreamCodec<RegistryFriendlyByteBuf, T> codec,
            BiConsumer<T, ServerPlayer> handler) {}

    /** A server-to-client payload, handled on the client thread. */
    public record Clientbound<T extends CustomPacketPayload>(
            CustomPacketPayload.Type<T> type,
            StreamCodec<RegistryFriendlyByteBuf, T> codec,
            Consumer<T> handler) {}

    public static final List<Serverbound<?>> SERVERBOUND = List.of(
            new Serverbound<>(LoadoutActionPacket.TYPE, LoadoutActionPacket.STREAM_CODEC,
                    LockerPayloadHandler::handleLoadoutAction),
            new Serverbound<>(ChangeAccessPacket.TYPE, ChangeAccessPacket.STREAM_CODEC,
                    LockerPayloadHandler::handleChangeAccess));

    // Handlers are lambdas, not method references: a lambda's body only loads
    // ClientPayloadHandler (and the client classes it uses) when it runs, so
    // a dedicated server can build this list.
    public static final List<Clientbound<?>> CLIENTBOUND = List.of(
            new Clientbound<>(SyncLockerPacket.TYPE, SyncLockerPacket.STREAM_CODEC,
                    pkt -> ClientPayloadHandler.handleSync(pkt)));

    private Payloads() {}

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        player.connection.send(new ClientboundCustomPayloadPacket(payload));
    }

    /** An enum by ordinal. */
    public static <E extends Enum<E>> StreamCodec<ByteBuf, E> enumCodec(Class<E> type) {
        E[] values = type.getEnumConstants();
        return ByteBufCodecs.VAR_INT.map(i -> values[i], Enum::ordinal);
    }
}

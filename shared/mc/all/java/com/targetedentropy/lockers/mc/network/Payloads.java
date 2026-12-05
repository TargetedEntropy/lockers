package com.targetedentropy.lockers.mc.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/**
 * Sending Lockers payloads, and codec helpers. Both loaders send a custom
 * payload by wrapping it in vanilla's custom-payload packet, which is what
 * this does, so no loader API is needed; each loader only registers the
 * payload types (see its {@code LockersNetwork}).
 */
public final class Payloads {

    /** Bumped whenever a payload's wire format changes. */
    public static final String PROTOCOL_VERSION = "2";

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

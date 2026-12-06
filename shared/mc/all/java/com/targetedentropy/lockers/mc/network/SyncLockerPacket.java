package com.targetedentropy.lockers.mc.network;

import com.targetedentropy.lockers.common.model.LockerData;
import com.targetedentropy.lockers.mc.version.Ids;
import com.targetedentropy.lockers.mc.nbt.LockerDataNbt;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * S2C: full {@link LockerData} snapshot for the Locker menu {@code containerId}.
 * Sent when the menu opens and, to everyone viewing the Locker, after every
 * server-side mutation.
 */
public record SyncLockerPacket(int containerId, LockerData data) implements CustomPacketPayload {

    public static final Type<SyncLockerPacket> TYPE = new Type<>(Ids.id("sync_locker"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncLockerPacket> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, SyncLockerPacket::containerId,
                    ByteBufCodecs.COMPOUND_TAG.map(LockerDataNbt::decode, LockerDataNbt::encode),
                    SyncLockerPacket::data,
                    SyncLockerPacket::new);

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}

package com.targetedentropy.lockers.neoforge.network;

import com.targetedentropy.lockers.common.model.LockerData;
import com.targetedentropy.lockers.neoforge.McCompat;
import com.targetedentropy.lockers.neoforge.nbt.LockerDataNbt;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * S2C: full {@link LockerData} snapshot for the Locker at {@code pos}.
 * Sent when the menu opens and after every server-side mutation.
 */
public record SyncLockerPacket(BlockPos pos, LockerData data) implements CustomPacketPayload {

    public static final Type<SyncLockerPacket> TYPE = new Type<>(McCompat.id("sync_locker"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncLockerPacket> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, SyncLockerPacket::pos,
                    ByteBufCodecs.COMPOUND_TAG.map(LockerDataNbt::decode, LockerDataNbt::encode),
                    SyncLockerPacket::data,
                    SyncLockerPacket::new);

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}

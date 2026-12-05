package com.targetedentropy.lockers.neoforge.network;

import com.targetedentropy.lockers.common.model.AccessControl;
import com.targetedentropy.lockers.neoforge.McCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

/** C2S: the owner switching the Locker between OWNER_ONLY and PUBLIC. */
public record ChangeAccessPacket(BlockPos pos, AccessControl access) implements CustomPacketPayload {

    public static final Type<ChangeAccessPacket> TYPE = new Type<>(McCompat.id("change_access"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ChangeAccessPacket> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, ChangeAccessPacket::pos,
                    NeoForgeStreamCodecs.enumCodec(AccessControl.class), ChangeAccessPacket::access,
                    ChangeAccessPacket::new);

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}

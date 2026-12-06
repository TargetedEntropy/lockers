package com.targetedentropy.lockers.mc.network;

import com.targetedentropy.lockers.common.model.AccessControl;
import com.targetedentropy.lockers.mc.version.Ids;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** C2S: the owner switching the Locker whose menu {@code containerId} is open between OWNER_ONLY and PUBLIC. */
public record ChangeAccessPacket(int containerId, AccessControl access) implements CustomPacketPayload {

    public static final Type<ChangeAccessPacket> TYPE = new Type<>(Ids.id("change_access"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ChangeAccessPacket> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, ChangeAccessPacket::containerId,
                    Payloads.enumCodec(AccessControl.class), ChangeAccessPacket::access,
                    ChangeAccessPacket::new);

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}

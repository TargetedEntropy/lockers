package com.targetedentropy.lockers.mc.network;

import com.targetedentropy.lockers.common.loadout.LoadoutAction;
import com.targetedentropy.lockers.mc.version.Ids;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * C2S: run a {@link LoadoutAction} on {@code slot} of the Locker whose menu
 * {@code containerId} the sender has open. {@code name} is only read by SAVE
 * and RENAME; send {@code ""} otherwise.
 */
public record LoadoutActionPacket(int containerId, LoadoutAction action, int slot, String name)
        implements CustomPacketPayload {

    public static final Type<LoadoutActionPacket> TYPE = new Type<>(Ids.id("loadout_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, LoadoutActionPacket> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, LoadoutActionPacket::containerId,
                    Payloads.enumCodec(LoadoutAction.class), LoadoutActionPacket::action,
                    ByteBufCodecs.VAR_INT, LoadoutActionPacket::slot,
                    ByteBufCodecs.STRING_UTF8, LoadoutActionPacket::name,
                    LoadoutActionPacket::new);

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}

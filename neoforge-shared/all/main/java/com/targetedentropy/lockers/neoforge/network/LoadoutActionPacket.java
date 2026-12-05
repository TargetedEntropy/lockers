package com.targetedentropy.lockers.neoforge.network;

import com.targetedentropy.lockers.common.loadout.LoadoutAction;
import com.targetedentropy.lockers.neoforge.McCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

/**
 * C2S: run a {@link LoadoutAction} on {@code slot} of the Locker at
 * {@code pos}. {@code name} is only read by SAVE and RENAME; send {@code ""}
 * otherwise.
 */
public record LoadoutActionPacket(BlockPos pos, LoadoutAction action, int slot, String name)
        implements CustomPacketPayload {

    public static final Type<LoadoutActionPacket> TYPE = new Type<>(McCompat.id("loadout_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, LoadoutActionPacket> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, LoadoutActionPacket::pos,
                    NeoForgeStreamCodecs.enumCodec(LoadoutAction.class), LoadoutActionPacket::action,
                    ByteBufCodecs.VAR_INT, LoadoutActionPacket::slot,
                    ByteBufCodecs.STRING_UTF8, LoadoutActionPacket::name,
                    LoadoutActionPacket::new);

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}

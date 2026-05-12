package com.adonis.spinningtomahawk.network.packet;

import com.adonis.spinningtomahawk.SpinningTomahawkMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record EnderRecallC2SPacket() implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<EnderRecallC2SPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(SpinningTomahawkMod.MOD_ID, "ender_recall"));

    public static final StreamCodec<ByteBuf, EnderRecallC2SPacket> STREAM_CODEC =
            StreamCodec.unit(new EnderRecallC2SPacket());

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

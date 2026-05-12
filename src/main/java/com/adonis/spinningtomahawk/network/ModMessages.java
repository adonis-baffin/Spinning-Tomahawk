package com.adonis.spinningtomahawk.network;

import com.adonis.spinningtomahawk.SpinningTomahawkMod;
import com.adonis.spinningtomahawk.network.packet.EnderRecallC2SPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class ModMessages {

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(
                EnderRecallC2SPacket.TYPE,
                EnderRecallC2SPacket.STREAM_CODEC,
                ModMessages::handleEnderRecall
        );
    }

    private static void handleEnderRecall(EnderRecallC2SPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                SpinningTomahawkMod.tryEnderRecall(player);
            }
        });
    }

    public static void sendToServer(CustomPacketPayload message) {
        PacketDistributor.sendToServer(message);
    }
}

package com.hanz.hza.network;

import com.hanz.hza.client.BloodMoonVisuals;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class HzaNetwork {

    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation("hza", "net"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    public static void init() {
        CHANNEL.messageBuilder(BloodMoonSyncMessage.class, 1, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(BloodMoonSyncMessage::encode)
                .decoder(BloodMoonSyncMessage::decode)
                .consumerNetworkThread((message, contextSupplier) -> {
                    var context = contextSupplier.get();
                    context.enqueueWork(() -> BloodMoonVisuals.setActive(message.active));
                    context.setPacketHandled(true);
                })
                .add();
    }

    public static class BloodMoonSyncMessage {
        private final boolean active;

        public BloodMoonSyncMessage(boolean active) {
            this.active = active;
        }

        public void encode(FriendlyByteBuf buffer) {
            buffer.writeBoolean(active);
        }

        public static BloodMoonSyncMessage decode(FriendlyByteBuf buffer) {
            return new BloodMoonSyncMessage(buffer.readBoolean());
        }
    }
}
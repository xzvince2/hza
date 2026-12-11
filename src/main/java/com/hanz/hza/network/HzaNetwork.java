package com.hanz.hza.network;

import com.hanz.hza.HZA;
import com.hanz.hza.client.BloodMoonVisuals;
import com.hanz.hza.client.ClientNoiseState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

public class HzaNetwork {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(HZA.MODID, "net"), () -> PROTOCOL_VERSION, PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals);

    public static void init() {
        int id = 0;
        CHANNEL.registerMessage(id++, BloodMoonSyncMessage.class, BloodMoonSyncMessage::toBytes, BloodMoonSyncMessage::new, BloodMoonSyncMessage::handle);
        CHANNEL.registerMessage(id++, NoiseSyncMessage.class, NoiseSyncMessage::toBytes, NoiseSyncMessage::new, NoiseSyncMessage::handle);
    }

    public static class BloodMoonSyncMessage {
        private final boolean active;
        public BloodMoonSyncMessage(boolean active) { this.active = active; }
        public BloodMoonSyncMessage(FriendlyByteBuf buf) { this.active = buf.readBoolean(); }
        public void toBytes(FriendlyByteBuf buf) { buf.writeBoolean(this.active); }
        public static void handle(BloodMoonSyncMessage msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> BloodMoonVisuals.setActive(msg.active));
            ctx.get().setPacketHandled(true);
        }
    }

    public static class NoiseSyncMessage {
        private final float noise;
        public NoiseSyncMessage(float noise) { this.noise = noise; }
        public NoiseSyncMessage(FriendlyByteBuf buf) { this.noise = buf.readFloat(); }
        public void toBytes(FriendlyByteBuf buf) { buf.writeFloat(this.noise); }
        public static void handle(NoiseSyncMessage msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> ClientNoiseState.currentNoise = msg.noise);
            ctx.get().setPacketHandled(true);
        }
    }
}
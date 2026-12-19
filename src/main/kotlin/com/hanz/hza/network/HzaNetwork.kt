package com.hanz.hza.network

import com.hanz.hza.HZA
import com.hanz.hza.client.BloodMoonVisuals
import com.hanz.hza.client.ClientNoiseState
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.resources.ResourceLocation
import net.minecraftforge.network.NetworkEvent
import net.minecraftforge.network.NetworkRegistry
import net.minecraftforge.network.simple.SimpleChannel
import java.util.function.Supplier

object HzaNetwork {
    private const val PROTOCOL_VERSION = "1"

    @JvmField
    val CHANNEL: SimpleChannel = NetworkRegistry.newSimpleChannel(
        ResourceLocation(HZA.MODID, "net"), { PROTOCOL_VERSION }, { it == PROTOCOL_VERSION }, { it == PROTOCOL_VERSION })

    fun init() {
        var id = 0
        CHANNEL.registerMessage(id++, BloodMoonSyncMessage::class.java,
            { msg, buf -> msg.toBytes(buf) },
            { buf -> BloodMoonSyncMessage(buf) },
            { msg, ctx -> BloodMoonSyncMessage.handle(msg, ctx) })
        CHANNEL.registerMessage(id++, NoiseSyncMessage::class.java,
            { msg, buf -> msg.toBytes(buf) },
            { buf -> NoiseSyncMessage(buf) },
            { msg, ctx -> NoiseSyncMessage.handle(msg, ctx) })
    }

    class BloodMoonSyncMessage(private val active: Boolean) {
        constructor(buf: FriendlyByteBuf) : this(buf.readBoolean())

        fun toBytes(buf: FriendlyByteBuf) {
            buf.writeBoolean(this.active)
        }

        companion object {
            fun handle(msg: BloodMoonSyncMessage, ctx: Supplier<NetworkEvent.Context>) {
                ctx.get().enqueueWork { BloodMoonVisuals.setActive(msg.active) }
                ctx.get().packetHandled = true
            }
        }
    }

    class NoiseSyncMessage(private val noise: Float) {
        constructor(buf: FriendlyByteBuf) : this(buf.readFloat())

        fun toBytes(buf: FriendlyByteBuf) {
            buf.writeFloat(this.noise)
        }

        companion object {
            fun handle(msg: NoiseSyncMessage, ctx: Supplier<NetworkEvent.Context>) {
                ctx.get().enqueueWork { ClientNoiseState.currentNoise = msg.noise }
                ctx.get().packetHandled = true
            }
        }
    }
}

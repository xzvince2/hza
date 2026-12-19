package com.hanz.hza.network

import com.hanz.hza.HZA
import com.hanz.hza.client.SurvivorDialogueScreen
import com.hanz.hza.config.HZAModConfig
import com.hanz.hza.dialogue.SurvivorDialogues
import com.hanz.hza.entity.SurvivorEntity
import net.minecraft.client.Minecraft
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraftforge.network.NetworkEvent
import net.minecraftforge.network.NetworkRegistry
import net.minecraftforge.network.PacketDistributor
import net.minecraftforge.network.simple.SimpleChannel
import java.util.function.Supplier

object HzaDialogueNetwork {

    private const val PROTOCOL = "1"

    @JvmField
    val CHANNEL: SimpleChannel = NetworkRegistry.newSimpleChannel(
        ResourceLocation(HZA.MODID, "dialogue"), { PROTOCOL }, { it == PROTOCOL }, { it == PROTOCOL })

    fun init() {
        var id = 0
        CHANNEL.registerMessage(id++, OpenDialoguePacket::class.java,
            { msg, buf -> OpenDialoguePacket.encode(msg, buf) },
            { buf -> OpenDialoguePacket.decode(buf) },
            { msg, ctx -> OpenDialoguePacket.handle(msg, ctx) })
        CHANNEL.registerMessage(id++, ActionPacket::class.java,
            { msg, buf -> ActionPacket.encode(msg, buf) },
            { buf -> ActionPacket.decode(buf) },
            { msg, ctx -> ActionPacket.handle(msg, ctx) })
        CHANNEL.registerMessage(id++, ReplyPacket::class.java,
            { msg, buf -> ReplyPacket.encode(msg, buf) },
            { buf -> ReplyPacket.decode(buf) },
            { msg, ctx -> ReplyPacket.handle(msg, ctx) })
    }

    /** Shows a survivor reply inside the open dialogue panel (not in chat). */
    fun reply(player: ServerPlayer, text: String) {
        CHANNEL.send(PacketDistributor.PLAYER.with { player }, ReplyPacket(text))
    }

    fun openDialogue(player: ServerPlayer, survivor: SurvivorEntity) {
        val nodes = SurvivorDialogues.all(player.server)
        if (nodes.isEmpty()) {
            player.displayClientMessage(Component.literal("Survivor: ...I've got nothing to say right now."), true)
            return
        }
        val last = survivor.persistentData.getString("hza_last_dialogue")
        val node = SurvivorDialogues.pick(survivor.random, survivor.isRecruited(), last) ?: return
        survivor.persistentData.putString("hza_last_dialogue", node.id)
        CHANNEL.send(PacketDistributor.PLAYER.with { player },
            OpenDialoguePacket(survivor.id, node.opening, node.options))
    }

    class OpenDialoguePacket(
        val entityId: Int,
        val opening: String,
        val options: List<Array<String>>,
        @Suppress("UNUSED_PARAMETER") raw: Boolean
    ) {
        constructor(entityId: Int, opening: String, options: List<SurvivorDialogues.Option>) :
                this(entityId, opening, options.map { arrayOf(it.label, it.response) }, true)

        companion object {
            fun encode(msg: OpenDialoguePacket, buf: FriendlyByteBuf) {
                buf.writeVarInt(msg.entityId)
                buf.writeUtf(msg.opening)
                buf.writeVarInt(msg.options.size)
                for (o in msg.options) {
                    buf.writeUtf(o[0])
                    buf.writeUtf(o[1])
                }
            }

            fun decode(buf: FriendlyByteBuf): OpenDialoguePacket {
                val entityId = buf.readVarInt()
                val opening = buf.readUtf()
                val n = buf.readVarInt()
                val options: MutableList<Array<String>> = ArrayList()
                for (i in 0 until n) options.add(arrayOf(buf.readUtf(), buf.readUtf()))
                return OpenDialoguePacket(entityId, opening, options, true)
            }

            fun handle(msg: OpenDialoguePacket, ctx: Supplier<NetworkEvent.Context>) {
                ctx.get().enqueueWork {
                    val mc = Minecraft.getInstance()
                    val level = mc.level
                    if (level != null && level.getEntity(msg.entityId) is SurvivorEntity) {
                        mc.setScreen(SurvivorDialogueScreen(msg.entityId, msg.opening, msg.options))
                    }
                }
                ctx.get().setPacketHandled(true)
            }
        }
    }

    class ReplyPacket(val text: String) {

        companion object {
            fun encode(msg: ReplyPacket, buf: FriendlyByteBuf) {
                buf.writeUtf(msg.text)
            }

            fun decode(buf: FriendlyByteBuf): ReplyPacket {
                return ReplyPacket(buf.readUtf())
            }

            fun handle(msg: ReplyPacket, ctx: Supplier<NetworkEvent.Context>) {
                ctx.get().enqueueWork {
                    val screen = Minecraft.getInstance().screen
                    if (screen is SurvivorDialogueScreen) screen.showReply(msg.text)
                }
                ctx.get().setPacketHandled(true)
            }
        }
    }

    class ActionPacket(val entityId: Int, val action: Int) {

        companion object {
            fun encode(msg: ActionPacket, buf: FriendlyByteBuf) {
                buf.writeVarInt(msg.entityId)
                buf.writeVarInt(msg.action)
            }

            fun decode(buf: FriendlyByteBuf): ActionPacket {
                return ActionPacket(buf.readVarInt(), buf.readVarInt())
            }

            fun handle(msg: ActionPacket, ctx: Supplier<NetworkEvent.Context>) {
                ctx.get().enqueueWork {
                    val player = ctx.get().sender ?: return@enqueueWork
                    val s = player.level().getEntity(msg.entityId)
                    if (s !is SurvivorEntity) return@enqueueWork
                    if (player.distanceToSqr(s) > 64.0) return@enqueueWork
                    when (msg.action) {
                        0 -> {
                            if ("bandit" == s.getFaction()) {
                                reply(player, "They eye you hostilely.")
                                return@enqueueWork
                            }
                            if (!s.isRecruited() && HZAModConfig.enableSurvivorRecruitment.get()
                                && s.random.nextFloat() >= HZAModConfig.survivorRecruitChance.get()) {
                                reply(player, "No way, I'm not going with you.")
                                return@enqueueWork
                            }
                            s.setRecruited(true)
                            s.setOwnerUUID(player.uuid.toString())
                            s.setStaying(false)
                            s.setGuard(false)
                            s.setGuardHome(null)
                            s.setGroupId(0)
                            s.setTarget(null)
                            reply(player, "Alright, I've got your back.")
                        }
                        1 -> {
                            s.setStaying(true)
                            s.navigation.stop()
                            reply(player, "I'll hold this spot.")
                        }
                        2 -> {
                            s.setGuard(true)
                            s.setGuardHome(s.blockPosition())
                            s.setStaying(true)
                            reply(player, "This is home now. I'll keep it safe.")
                        }
                        3 -> {
                            val held = player.mainHandItem
                            if (held.isEmpty) {
                                reply(player, "You've got nothing in your hand.")
                                return@enqueueWork
                            }
                            s.stashOrDrop(held.copy())
                            if (!player.isCreative) held.shrink(held.count)
                            reply(player, "Thanks. I'll put this to use.")
                        }
                        4 -> HzaDialogueNetwork.openDialogue(player, s)
                        else -> {
                        }
                    }
                }
                ctx.get().setPacketHandled(true)
            }
        }
    }
}

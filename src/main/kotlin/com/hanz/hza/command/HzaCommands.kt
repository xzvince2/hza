package com.hanz.hza.command

import com.hanz.hza.HZA
import com.hanz.hza.data.ApocalypseSavedData
import com.hanz.hza.events.HordeManager
import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.Commands
import net.minecraft.commands.CommandSourceStack
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraftforge.event.RegisterCommandsEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod

@Mod.EventBusSubscriber(modid = HZA.MODID)
object HzaCommands {

    @JvmStatic
    @SubscribeEvent
    fun onRegisterCommands(event: RegisterCommandsEvent) {
        event.dispatcher.register(Commands.literal("hza")
            .requires { source -> source.hasPermission(2) }
            .then(Commands.literal("bloodmoon")
                .executes { ctx -> toggleBloodMoon(ctx) }
                .then(Commands.literal("start").executes { ctx -> setBloodMoon(ctx, true) })
                .then(Commands.literal("stop").executes { ctx -> setBloodMoon(ctx, false) }))
            .then(Commands.literal("horde")
                .then(Commands.literal("start").executes { ctx -> startHorde(ctx) })
                .then(Commands.literal("stop").executes { ctx -> stopHorde(ctx) })))
    }

    private fun toggleBloodMoon(ctx: CommandContext<CommandSourceStack>): Int {
        val data = ApocalypseSavedData.get(ctx.source.level)
        return setBloodMoon(ctx, !data.bloodMoonActive)
    }

    private fun setBloodMoon(ctx: CommandContext<CommandSourceStack>, on: Boolean): Int {
        val level: ServerLevel = ctx.source.level
        val data = ApocalypseSavedData.get(level)
        if (on) {
            data.forcedBloodMoon = 1
        } else {
            data.forcedBloodMoon = -1
            data.suppressedDay = (level.dayTime / 24000L).toInt()
        }
        data.setDirty()
        ctx.source.sendSuccess({ Component.literal(if (on) "[HZA] The blood moon rises." else "[HZA] The blood moon recedes.") }, false)
        return 1
    }

    private fun startHorde(ctx: CommandContext<CommandSourceStack>): Int {
        val level: ServerLevel = ctx.source.level
        val player: ServerPlayer
        val sender: ServerPlayer? = ctx.source.player
        if (sender == null) {
            val players = level.players()
            if (players.isEmpty()) {
                ctx.source.sendFailure(Component.literal("[HZA] No players in this level."))
                return 0
            }
            player = players[level.random.nextInt(players.size)]
        } else {
            player = sender
        }
        HordeManager.start(level, player)
        ctx.source.sendSuccess({ Component.literal("[HZA] The horde is coming.") }, false)
        return 1
    }

    private fun stopHorde(ctx: CommandContext<CommandSourceStack>): Int {
        HordeManager.stop()
        ctx.source.sendSuccess({ Component.literal("[HZA] The horde disperses.") }, false)
        return 1
    }
}

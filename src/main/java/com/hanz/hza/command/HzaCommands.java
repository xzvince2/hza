package com.hanz.hza.command;

import com.hanz.hza.HZA;
import com.hanz.hza.data.ApocalypseSavedData;
import com.hanz.hza.events.HordeManager;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = HZA.MODID)
public class HzaCommands {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("hza")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("bloodmoon")
                        .executes(HzaCommands::toggleBloodMoon)
                        .then(Commands.literal("start").executes(ctx -> setBloodMoon(ctx, true)))
                        .then(Commands.literal("stop").executes(ctx -> setBloodMoon(ctx, false))))
                .then(Commands.literal("horde")
                        .then(Commands.literal("start").executes(HzaCommands::startHorde))
                        .then(Commands.literal("stop").executes(HzaCommands::stopHorde))));
    }

    private static int toggleBloodMoon(CommandContext<CommandSourceStack> ctx) {
        ApocalypseSavedData data = ApocalypseSavedData.get(ctx.getSource().getLevel());
        return setBloodMoon(ctx, !data.bloodMoonActive);
    }

    private static int setBloodMoon(CommandContext<CommandSourceStack> ctx, boolean on) {
        ServerLevel level = ctx.getSource().getLevel();
        ApocalypseSavedData data = ApocalypseSavedData.get(level);
        if (on) {
            data.forcedBloodMoon = 1;
        } else {
            data.forcedBloodMoon = -1;
            data.suppressedDay = (int) (level.getDayTime() / 24000L);
        }
        data.setDirty();
        ctx.getSource().sendSuccess(() -> Component.literal(on ? "[HZA] The blood moon rises." : "[HZA] The blood moon recedes."), false);
        return 1;
    }

    private static int startHorde(CommandContext<CommandSourceStack> ctx) {
        ServerLevel level = ctx.getSource().getLevel();
        ServerPlayer player = ctx.getSource().getPlayer();
        if (player == null) {
            List<ServerPlayer> players = level.players();
            if (players.isEmpty()) {
                ctx.getSource().sendFailure(Component.literal("[HZA] No players in this level."));
                return 0;
            }
            player = players.get(level.random.nextInt(players.size()));
        }
        HordeManager.start(level, player);
        ctx.getSource().sendSuccess(() -> Component.literal("[HZA] The horde is coming."), false);
        return 1;
    }

    private static int stopHorde(CommandContext<CommandSourceStack> ctx) {
        HordeManager.stop();
        ctx.getSource().sendSuccess(() -> Component.literal("[HZA] The horde disperses."), false);
        return 1;
    }
}
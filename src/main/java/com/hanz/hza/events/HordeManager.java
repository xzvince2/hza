package com.hanz.hza.events;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.UUID;

public final class HordeManager {

    private static final double CHANCE_PER_NIGHT = 0.03;
    private static final int HORDE_SIZE = 40;
    private static final int SPAWNS_PER_TICK = 4;
    private static final int MIN_DIST = 22;
    private static final int MAX_DIST = 30;
    private static final long NIGHT_START = 13000L;
    private static final long NIGHT_END = 23000L;

    private static int lastRollDay = -1;
    private static int remaining = 0;
    private static UUID targetId = null;

    private HordeManager() {}

    public static void tick(ServerLevel level, boolean bloodMoonActive, int currentDay) {
        long timeOfDay = level.getDayTime() % 24000L;
        boolean night = timeOfDay >= NIGHT_START && timeOfDay < NIGHT_END;
        if (remaining <= 0 && night && currentDay != lastRollDay) {
            lastRollDay = currentDay;
            if (!bloodMoonActive && !level.players().isEmpty() && level.random.nextDouble() < CHANCE_PER_NIGHT) {
                ServerPlayer player = level.players().get(level.random.nextInt(level.players().size()));
                start(level, player);
            }
        }
        spawnPending(level);
    }

    public static void start(ServerLevel level, ServerPlayer player) {
        targetId = player.getUUID();
        remaining = HORDE_SIZE;
        announce(level);
    }

    public static void stop() {
        remaining = 0;
        targetId = null;
    }

    private static void spawnPending(ServerLevel level) {
        if (remaining <= 0) return;
        Player found = targetId == null ? null : level.getPlayerByUUID(targetId);
        if (!(found instanceof ServerPlayer player)) {
            stop();
            return;
        }
        int batch = Math.min(SPAWNS_PER_TICK, remaining);
        for (int i = 0; i < batch; i++) {
            spawnOne(level, player);
        }
        remaining -= batch;
        if (remaining <= 0) targetId = null;
    }

    private static void spawnOne(ServerLevel level, ServerPlayer player) {
        double angle = level.random.nextDouble() * 2 * Math.PI;
        double distance = MIN_DIST + level.random.nextDouble() * (MAX_DIST - MIN_DIST);
        int x = (int) (player.getX() + Math.cos(angle) * distance);
        int z = (int) (player.getZ() + Math.sin(angle) * distance);
        if (!level.hasChunk(x >> 4, z >> 4)) return;
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);

        Zombie zombie = new Zombie(EntityType.ZOMBIE, level);
        zombie.moveTo(x + 0.5, y, z + 0.5, level.random.nextFloat() * 360F, 0);
        zombie.getPersistentData().putBoolean("hza_horde", true);
        level.addFreshEntity(zombie);
        zombie.setTarget(player);
    }

    private static void announce(ServerLevel level) {
        Component chat = Component.literal("You hear the howls of a nearby horde").withStyle(ChatFormatting.RED);
        for (ServerPlayer player : level.players()) {
            player.sendSystemMessage(chat);
            player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 60, 20));
            player.connection.send(new ClientboundSetTitleTextPacket(Component.literal("HORDE").withStyle(ChatFormatting.DARK_RED)));
            player.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal("Hold out until dawn.").withStyle(ChatFormatting.GRAY)));
        }
    }
}
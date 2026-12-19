package com.hanz.hza.events

import com.hanz.hza.config.HZAModConfig
import com.hanz.hza.init.HzaSounds
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.monster.Zombie
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.levelgen.Heightmap
import java.util.UUID

object HordeManager {

    private const val CHANCE_PER_NIGHT = 0.03
    private const val HORDE_SIZE = 40
    private const val SPAWNS_PER_TICK = 4
    private const val MIN_DIST = 22
    private const val MAX_DIST = 30
    private const val NIGHT_START = 13000L
    private const val NIGHT_END = 23000L

    private var lastRollDay = -1
    private var remaining = 0
    private var targetId: UUID? = null

    fun tick(level: ServerLevel, bloodMoonActive: Boolean, currentDay: Int) {
        val timeOfDay = level.dayTime % 24000L
        val night = timeOfDay >= NIGHT_START && timeOfDay < NIGHT_END
        if (remaining <= 0 && night && currentDay != lastRollDay) {
            lastRollDay = currentDay
            if (!bloodMoonActive && level.players().isNotEmpty() && level.random.nextDouble() < CHANCE_PER_NIGHT) {
                val player = level.players()[level.random.nextInt(level.players().size)]
                start(level, player)
            }
        }
        spawnPending(level)
    }

    fun start(level: ServerLevel, player: ServerPlayer) {
        targetId = player.uuid
        remaining = HORDE_SIZE
        announce(level)
    }

    fun stop() {
        remaining = 0
        targetId = null
    }

    private fun spawnPending(level: ServerLevel) {
        if (remaining <= 0) return
        val id = targetId
        val found: Player? = if (id == null) null else level.getPlayerByUUID(id)
        if (found !is ServerPlayer) {
            stop()
            return
        }
        val batch = Math.min(SPAWNS_PER_TICK, remaining)
        for (i in 0 until batch) {
            spawnOne(level, found)
        }
        remaining -= batch
        if (remaining <= 0) targetId = null
    }

    private fun spawnOne(level: ServerLevel, player: ServerPlayer) {
        val angle = level.random.nextDouble() * 2 * Math.PI
        val distance = MIN_DIST + level.random.nextDouble() * (MAX_DIST - MIN_DIST)
        val x = (player.x + Math.cos(angle) * distance).toInt()
        val z = (player.z + Math.sin(angle) * distance).toInt()
        if (!level.hasChunk(x shr 4, z shr 4)) return
        val y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z)

        if (HZAModConfig.requireHiddenSpawns.get()) {
            val spawnPos = BlockPos(x, y, z)
            if (SpawnVisibility.isOnPlayerMadeSurface(level, spawnPos)
                || !SpawnVisibility.isHidden(level, player, spawnPos, HZAModConfig.hiddenSpawnMinDistance.get().toDouble())) return
        }

        val zombie = Zombie(EntityType.ZOMBIE, level)
        zombie.moveTo(x + 0.5, y.toDouble(), z + 0.5, level.random.nextFloat() * 360f, 0f)
        zombie.persistentData.putBoolean("hza_horde", true)
        level.addFreshEntity(zombie)
        zombie.setTarget(player)
    }

    private fun announce(level: ServerLevel) {
        val chat: Component = Component.literal("You hear the howls of a nearby horde").withStyle(ChatFormatting.RED)
        val asTitle = HZAModConfig.hordeAnnounceAsTitle.get()
        val volume = HZAModConfig.eventSoundVolume.get().toFloat()
        for (player in level.players()) {
            player.sendSystemMessage(chat)
            if (asTitle) {
                player.connection.send(ClientboundSetTitlesAnimationPacket(10, 60, 20))
                player.connection.send(ClientboundSetTitleTextPacket(Component.literal("HORDE").withStyle(ChatFormatting.DARK_RED)))
                player.connection.send(ClientboundSetSubtitleTextPacket(Component.literal("Hold out until dawn.").withStyle(ChatFormatting.GRAY)))
            }
            if (volume > 0.0f) {
                level.playSound(null, player.x, player.y, player.z, HzaSounds.HORDE_HOWL.get(), SoundSource.HOSTILE, volume, 1.0f)
            }
        }
    }
}

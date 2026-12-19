package com.hanz.hza.events

import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.tags.BlockTags
import net.minecraft.world.level.ClipContext
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import kotlin.math.sqrt

/**
 * Decides whether a zombie spawn spot is "hidden" from a player, so zombies never pop into
 * existence in plain sight. A spot is hidden when it is far enough away AND either
 *  - it lies outside the player's field of view (behind / beside them), or
 *  - it is inside the field of view but blocked from sight (behind trees, hills, buildings).
 */
object SpawnVisibility {
    /** cos(65 degrees): horizontal half field of view used for the "in view" test. */
    private const val VIEW_COS = 0.42

    fun isHidden(level: ServerLevel, player: ServerPlayer, pos: BlockPos, minDistance: Double): Boolean {
        val dx = pos.x + 0.5 - player.x
        val dz = pos.z + 0.5 - player.z
        val dist = sqrt(dx * dx + dz * dz)
        if (dist < minDistance) return false

        val look = player.lookAngle
        val lookLen = sqrt(look.x * look.x + look.z * look.z)
        val inView = if (lookLen < 1.0E-4 || dist < 1.0E-4) {
            true // looking straight up/down: treat everything as potentially visible
        } else {
            (dx * look.x + dz * look.z) / (dist * lookLen) > VIEW_COS
        }
        if (!inView) return true

        // In view: only OK if both the head and the feet of a zombie standing here are blocked from the player's eyes.
        val eye = player.eyePosition
        val head = Vec3(pos.x + 0.5, pos.y + 1.7, pos.z + 0.5)
        val feet = Vec3(pos.x + 0.5, pos.y + 0.2, pos.z + 0.5)
        return blocked(level, player, eye, head) && blocked(level, player, eye, feet)
    }

    private fun blocked(level: ServerLevel, player: ServerPlayer, from: Vec3, to: Vec3): Boolean {
        val hit = level.clip(ClipContext(from, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player))
        return hit.type != HitResult.Type.MISS
    }

    /** True if the ground under [pos] looks player-built (roofs etc.), so zombies don't appear on top of houses. */
    fun isOnPlayerMadeSurface(level: ServerLevel, pos: BlockPos): Boolean {
        val state = level.getBlockState(pos.below())
        return state.`is`(BlockTags.PLANKS) || state.`is`(BlockTags.WOODEN_SLABS) || state.`is`(BlockTags.WOODEN_STAIRS)
                || state.`is`(BlockTags.SLABS) || state.`is`(BlockTags.STAIRS) || state.`is`(BlockTags.WOOL)
                || state.`is`(BlockTags.STONE_BRICKS)
    }
}

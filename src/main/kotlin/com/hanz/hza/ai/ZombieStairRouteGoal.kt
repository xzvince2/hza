package com.hanz.hza.ai

import com.hanz.hza.config.HZAModConfig
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.BlockTags
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import java.util.EnumSet
import kotlin.math.abs
import kotlin.math.min

/**
 * Vanilla zombies chase an elevated player by walking to the nearest point underneath. This goal notices that
 * the target cannot be reached normally, searches a wider walkable graph (stairs, steps, drops, ladders, doors)
 * for a real route to the target's level and walks it. When the route ends, the normal attack goal takes over.
 */
class ZombieStairRouteGoal(private val mob: Mob) : Goal() {

    private var route: List<BlockPos>? = null
    private var index = 0
    private var cooldown = 0
    private var planTick = 0
    private var lastAdvanceTick = 0
    private var failed = false
    private var goalCell: BlockPos? = null

    init {
        this.setFlags(EnumSet.of(Goal.Flag.MOVE))
    }

    override fun canUse(): Boolean {
        if (!HZAModConfig.smartAiMode.get() || !HZAModConfig.enableStairRouting.get()) return false
        val level = mob.level() as? ServerLevel ?: return false
        val target = mob.target ?: return false
        if (!target.isAlive) return false
        if (cooldown > 0) {
            cooldown--
            return false
        }

        // Only bother when the target is clearly above us and close horizontally.
        if (target.y - mob.y < 2.5) {
            cooldown = 10
            return false
        }
        val dx = target.x - mob.x
        val dz = target.z - mob.z
        val maxDist = HZAModConfig.stairRouteMaxDistance.get().toDouble()
        if (dx * dx + dz * dz > maxDist * maxDist) {
            cooldown = 20
            return false
        }

        // If vanilla pathfinding can already get there, leave it alone.
        val vanilla = mob.navigation.createPath(target.blockPosition(), 1)
        if (vanilla != null && vanilla.canReach()) {
            cooldown = 20
            return false
        }

        if (!takeBudget(level)) {
            cooldown = 5
            return false
        }

        val goal = groundCellOf(level, target.blockPosition())
        val found = findRoute(level, mob.blockPosition(), goal, HZAModConfig.stairRouteMaxNodes.get(), maxDist.toInt() + 8)
        if (found == null || found.size < 2) {
            cooldown = 100
            return false
        }
        route = found
        goalCell = goal
        return true
    }

    override fun canContinueToUse(): Boolean {
        val r = route ?: return false
        val target = mob.target ?: return false
        if (!target.isAlive || failed) return false
        if (index >= r.size - 1 && isNear(r[r.size - 1])) return false
        return mob.distanceToSqr(target) > 4.0
    }

    override fun start() {
        index = 0
        failed = false
        planTick = mob.tickCount
        lastAdvanceTick = mob.tickCount
    }

    override fun stop() {
        mob.navigation.stop()
        route = null
        goalCell = null
        cooldown = 20
    }

    override fun requiresUpdateEveryTick(): Boolean {
        return true
    }

    override fun tick() {
        val level = mob.level() as? ServerLevel ?: return
        val r = route ?: return
        val target = mob.target ?: return

        // Mark progress along the route: jump ahead to the furthest nearby cell we are standing at.
        var best = index
        for (j in index until min(index + 8, r.size)) {
            if (isNear(r[j])) best = min(j + 1, r.size - 1)
        }
        if (best > index) {
            index = best
            lastAdvanceTick = mob.tickCount
        }
        if (mob.tickCount - lastAdvanceTick > 80) {
            failed = true
            return
        }

        // The target walked away from where we planned: re-plan now and then.
        val g = goalCell
        if (g != null && mob.tickCount - planTick > 60 && target.blockPosition().distSqr(g) > 9.0) {
            planTick = mob.tickCount
            if (takeBudget(level)) {
                val goal = groundCellOf(level, target.blockPosition())
                val maxDist = HZAModConfig.stairRouteMaxDistance.get()
                val again = findRoute(level, mob.blockPosition(), goal, HZAModConfig.stairRouteMaxNodes.get(), maxDist + 8)
                if (again != null && again.size >= 2) {
                    route = again
                    goalCell = goal
                    index = 0
                    lastAdvanceTick = mob.tickCount
                    return
                }
            }
        }

        val cur = r[min(index, r.size - 1)]
        val next = r[min(index + 1, r.size - 1)]
        if (isClimbable(level, cur) || isClimbable(level, next)) {
            // Ladders are not part of vanilla pathfinding: push straight at the next cell (ObstacleHandler climbs).
            mob.moveControl.setWantedPosition(next.x + 0.5, next.y.toDouble(), next.z + 0.5, 1.0)
            return
        }

        // Walk to a waypoint a few cells ahead (stopping before any ladder) with vanilla pathing.
        var waypoint = cur
        for (j in index until min(index + 5, r.size)) {
            if (isClimbable(level, r[j])) break
            waypoint = r[j]
        }
        if (mob.navigation.isDone || mob.tickCount % 10 == 0) {
            mob.navigation.moveTo(waypoint.x + 0.5, waypoint.y.toDouble(), waypoint.z + 0.5, 1.0)
        }
    }

    private fun isNear(cell: BlockPos): Boolean {
        val dx = mob.x - (cell.x + 0.5)
        val dz = mob.z - (cell.z + 0.5)
        return dx * dx + dz * dz < 1.0 && abs(mob.y - cell.y) < 1.3
    }

    companion object {
        private const val MAX_SEARCHES_PER_TICK = 2
        private var budgetTick = -1L
        private var budgetUsed = 0

        private fun takeBudget(level: ServerLevel): Boolean {
            val t = level.gameTime
            if (t != budgetTick) {
                budgetTick = t
                budgetUsed = 0
            }
            if (budgetUsed >= MAX_SEARCHES_PER_TICK) return false
            budgetUsed++
            return true
        }

        private val HORIZONTAL = arrayOf(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)

        private fun isClimbable(level: ServerLevel, pos: BlockPos): Boolean {
            return level.getBlockState(pos).`is`(BlockTags.CLIMBABLE)
        }

        /** Empty enough for a zombie to occupy: air, plants, ladders, open doors, wooden doors (zombies break them). */
        private fun passable(level: ServerLevel, pos: BlockPos): Boolean {
            val state: BlockState = level.getBlockState(pos)
            if (!state.fluidState.isEmpty) return false
            if (state.`is`(Blocks.COBWEB) || state.`is`(Blocks.SWEET_BERRY_BUSH) || state.`is`(Blocks.POWDER_SNOW)
                || state.`is`(BlockTags.FIRE)) return false
            if (state.`is`(BlockTags.CLIMBABLE) || state.`is`(BlockTags.WOODEN_DOORS)) return true
            return state.getCollisionShape(level, pos).isEmpty
        }

        private fun canStand(level: ServerLevel, pos: BlockPos): Boolean {
            if (!level.hasChunkAt(pos)) return false
            if (!passable(level, pos) || !passable(level, pos.above())) return false
            if (isClimbable(level, pos)) return true
            val floorPos = pos.below()
            val floor = level.getBlockState(floorPos)
            val shape = floor.getCollisionShape(level, floorPos)
            if (shape.isEmpty) return false
            if (shape.max(Direction.Axis.Y) > 1.0) return false
            if (floor.`is`(Blocks.MAGMA_BLOCK) || floor.`is`(Blocks.CACTUS) || floor.`is`(Blocks.CAMPFIRE)
                || floor.`is`(Blocks.SOUL_CAMPFIRE)) return false
            return true
        }

        /** A standable cell at or just below the given position (targets may be mid-jump). */
        private fun groundCellOf(level: ServerLevel, pos: BlockPos): BlockPos {
            if (canStand(level, pos)) return pos
            for (dy in 1..3) {
                val p = pos.below(dy)
                if (canStand(level, p)) return p
            }
            return pos
        }

        private fun neighbors(level: ServerLevel, p: BlockPos): List<BlockPos> {
            val out = ArrayList<BlockPos>(8)
            for (d in HORIZONTAL) {
                val cx = p.x + d.stepX
                val cz = p.z + d.stepZ

                val same = BlockPos(cx, p.y, cz)
                if (canStand(level, same)) {
                    out.add(same)
                    continue
                }

                // Step up one block (stairs, ledges).
                val up = BlockPos(cx, p.y + 1, cz)
                if (canStand(level, up) && passable(level, p.above(2))) {
                    out.add(up)
                    continue
                }

                // Walk off a drop of up to 3 blocks.
                if (passable(level, same) && passable(level, same.above())) {
                    for (dy in 1..3) {
                        val cell = BlockPos(cx, p.y - dy, cz)
                        if (canStand(level, cell)) {
                            out.add(cell)
                            break
                        }
                        if (!passable(level, cell)) break
                    }
                }
            }

            // Ladders and vines.
            if (isClimbable(level, p)) {
                val above = p.above()
                if (canStand(level, above)) out.add(above)
                val below = p.below()
                if (canStand(level, below)) out.add(below)
            }
            return out
        }

        fun findRoute(level: ServerLevel, start: BlockPos, goal: BlockPos, maxNodes: Int, radius: Int): List<BlockPos>? {
            val parent = HashMap<Long, Long>()
            val queue = ArrayDeque<Long>()
            val s = start.asLong()
            parent[s] = s
            queue.addLast(s)
            var visited = 0
            val r2 = radius.toLong() * radius

            while (queue.isNotEmpty() && visited < maxNodes) {
                val curL = queue.removeFirst()
                visited++
                val cur = BlockPos.of(curL)

                if (abs(cur.x - goal.x) <= 1 && abs(cur.z - goal.z) <= 1 && abs(cur.y - goal.y) <= 1) {
                    val path = ArrayList<BlockPos>()
                    var c = curL
                    while (true) {
                        path.add(BlockPos.of(c))
                        val pl = parent[c]!!
                        if (pl == c) break
                        c = pl
                    }
                    path.reverse()
                    return path
                }

                for (n in neighbors(level, cur)) {
                    val nl = n.asLong()
                    if (parent.containsKey(nl)) continue
                    val dx = (n.x - start.x).toLong()
                    val dz = (n.z - start.z).toLong()
                    if (dx * dx + dz * dz > r2) continue
                    parent[nl] = curL
                    queue.addLast(nl)
                }
            }
            return null
        }
    }
}

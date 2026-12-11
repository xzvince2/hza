package com.hanz.hza.entity;

import com.hanz.hza.config.HZAModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;

public class SurvivorRaidGoal extends Goal {

    private final SurvivorEntity survivor;
    private BlockPos target;
    private boolean pickup;
    private int nextCheck;
    private int repathTimer;
    private int actionTicks;

    public SurvivorRaidGoal(SurvivorEntity survivor) {
        this.survivor = survivor;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!HZAModConfig.enableBanditRaiding.get()) return false;
        if (!"bandit".equals(survivor.getFaction())) return false;
        if (survivor.isDowned() || survivor.getTarget() != null) return false;
        if (survivor.tickCount < nextCheck) return false;
        nextCheck = survivor.tickCount + HZAModConfig.banditRaidCooldown.get();
        if (!(survivor.level() instanceof ServerLevel level)) return false;

        BlockPos item = findItem(level);
        if (item != null) {
            target = item;
            pickup = true;
            return true;
        }
        BlockPos chest = findContainer(level);
        if (chest != null) {
            target = chest;
            pickup = false;
            return true;
        }
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        if (survivor.isDowned() || survivor.getTarget() != null) return false;
        if (target == null || !(survivor.level() instanceof ServerLevel level)) return false;
        if (actionTicks > 200) return false;
        if (pickup) return true;
        BlockEntity be = level.getBlockEntity(target);
        return be instanceof Container c && !c.isEmpty();
    }

    @Override
    public void start() {
        actionTicks = 0;
        repathTimer = 0;
        move();
    }

    @Override
    public void stop() {
        target = null;
        survivor.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (target == null || !(survivor.level() instanceof ServerLevel level)) return;
        actionTicks++;
        survivor.getLookControl().setLookAt(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5);

        if (survivor.blockPosition().distSqr(target) <= 4.0) {
            survivor.getNavigation().stop();
            if (pickup) doPickup(level);
            else doRaid(level);
            target = null;
        } else if (--repathTimer <= 0 || survivor.getNavigation().isDone()) {
            repathTimer = 20 + survivor.getRandom().nextInt(20);
            move();
        }
    }

    private void move() {
        if (target == null) return;
        survivor.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 1.0D);
    }

    private void doRaid(ServerLevel level) {
        if (!(level.getBlockEntity(target) instanceof Container c)) return;
        for (int i = 0; i < c.getContainerSize(); i++) {
            ItemStack stack = c.getItem(i);
            if (stack.isEmpty()) continue;
            ItemStack remainder = survivor.getStash().addItem(stack.copy());
            c.setItem(i, remainder);
        }
        c.setChanged();
    }

    private void doPickup(ServerLevel level) {
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, new AABB(target).inflate(1.5))) {
            survivor.getStash().addItem(item.getItem().copy());
            item.discard();
        }
    }

    private BlockPos findContainer(ServerLevel level) {
        int cx = survivor.getBlockX() >> 4;
        int cz = survivor.getBlockZ() >> 4;
        BlockPos best = null;
        double bestDist = 576.0;
        for (int x = cx - 1; x <= cx + 1; x++) {
            for (int z = cz - 1; z <= cz + 1; z++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;
                for (Map.Entry<BlockPos, BlockEntity> entry : chunk.getBlockEntities().entrySet()) {
                    if (!(entry.getValue() instanceof Container c) || c.isEmpty()) continue;
                    double dist = survivor.blockPosition().distSqr(entry.getKey());
                    if (dist < bestDist) {
                        bestDist = dist;
                        best = entry.getKey();
                    }
                }
            }
        }
        return best;
    }

    private BlockPos findItem(ServerLevel level) {
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, survivor.getBoundingBox().inflate(16.0));
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (ItemEntity item : items) {
            double dist = survivor.distanceToSqr(item);
            if (dist < bestDist) {
                bestDist = dist;
                best = item.blockPosition();
            }
        }
        return best;
    }
}
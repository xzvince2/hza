package com.hanz.hza.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;

public class SurvivorDoorGoal extends Goal {

    private final SurvivorEntity survivor;
    private BlockPos doorPos;
    private int openTicks;

    public SurvivorDoorGoal(SurvivorEntity survivor) {
        this.survivor = survivor;
    }

    @Override
    public boolean canUse() {
        if (survivor.isDowned() || survivor.isSleeping()) return false;
        if (survivor.getNavigation().isDone()) return false;
        if (!(survivor.level() instanceof ServerLevel level)) return false;

        BlockPos base = survivor.blockPosition();
        BlockPos[] around = {base, base.north(), base.south(), base.east(), base.west()};
        for (BlockPos p : around) {
            for (int y = 0; y <= 1; y++) {
                BlockPos check = p.above(y);
                BlockState state = level.getBlockState(check);
                if (state.getBlock() instanceof DoorBlock && !state.getValue(DoorBlock.OPEN)) {
                    doorPos = check;
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        return doorPos != null && openTicks < 100
                && survivor.blockPosition().distSqr(doorPos) <= 9.0D;
    }

    @Override
    public void start() {
        openTicks = 0;
        setOpen(true);
    }

    @Override
    public void stop() {
        setOpen(false);
        doorPos = null;
    }

    @Override
    public void tick() {
        openTicks++;
    }

    private void setOpen(boolean open) {
        if (doorPos == null || !(survivor.level() instanceof ServerLevel level)) return;
        BlockState state = level.getBlockState(doorPos);
        if (state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.OPEN) != open) {
            level.setBlock(doorPos, state.setValue(DoorBlock.OPEN, open), 10);
        }
    }
}
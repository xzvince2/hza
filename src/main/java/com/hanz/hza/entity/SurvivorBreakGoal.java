package com.hanz.hza.entity;

import com.hanz.hza.config.HZAModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.InteractionHand;

import java.util.EnumSet;

public class SurvivorBreakGoal extends Goal {

    private final SurvivorEntity survivor;
    private BlockPos target;
    private BlockPos lastPos;
    private int stuckTicks;
    private int breakTicks;
    private int lastStage = -1;

    public SurvivorBreakGoal(SurvivorEntity survivor) {
        this.survivor = survivor;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!HZAModConfig.enableSurvivorBreaking.get()) return false;
        if (survivor.isDowned() || survivor.getTarget() == null) return false;
        if (!(survivor.level() instanceof ServerLevel)) return false;

        BlockPos now = survivor.blockPosition();
        boolean trying = !survivor.getNavigation().isDone();
        if (trying && lastPos != null && now.distSqr(lastPos) <= 2.0D) {
            stuckTicks++;
        } else {
            stuckTicks = 0;
            lastPos = now;
        }
        if (stuckTicks < HZAModConfig.survivorBreakStuckTicks.get()) return false;

        target = findBreakable((ServerLevel) survivor.level());
        return target != null;
    }

    @Override
    public boolean canContinueToUse() {
        if (survivor.isDowned() || survivor.getTarget() == null) return false;
        if (target == null || !(survivor.level() instanceof ServerLevel level)) return false;
        return isBreakable(level, target);
    }

    @Override
    public void start() {
        breakTicks = 0;
        lastStage = -1;
        swapTool();
        survivor.getNavigation().stop();
    }

    @Override
    public void stop() {
        if (survivor.level() instanceof ServerLevel level && target != null) {
            level.destroyBlockProgress(survivor.getId(), target, -1);
        }
        target = null;
        stuckTicks = 0;
        lastPos = null;
    }

    @Override
    public void tick() {
        if (target == null || !(survivor.level() instanceof ServerLevel level)) return;
        survivor.getLookControl().setLookAt(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5);

        if (survivor.blockPosition().distSqr(target) > 9.0D) {
            survivor.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 1.1D);
            return;
        }

        survivor.getNavigation().stop();
        breakTicks++;
        if (breakTicks % 6 == 0) survivor.swing(InteractionHand.MAIN_HAND);
        int stage = Math.min(9, breakTicks * 10 / Math.max(1, HZAModConfig.survivorBreakTicks.get()));
        if (stage != lastStage) {
            level.destroyBlockProgress(survivor.getId(), target, stage);
            lastStage = stage;
        }
        if (breakTicks >= HZAModConfig.survivorBreakTicks.get()) {
            level.destroyBlockProgress(survivor.getId(), target, -1);
            level.destroyBlock(target, true);
            target = null;
        }
    }

    private void swapTool() {
        if (!(survivor.level() instanceof ServerLevel level) || target == null) return;
        BlockState state = level.getBlockState(target);

        float bestSpeed = survivor.getMainHandItem().getDestroySpeed(state);
        int bestSlot = -1;

        for (int i = 0; i < survivor.getStash().getContainerSize(); i++) {
            ItemStack stack = survivor.getStash().getItem(i);
            if (stack.isEmpty()) continue;
            float speed = stack.getDestroySpeed(state);
            if (speed > bestSpeed) {
                bestSpeed = speed;
                bestSlot = i;
            }
        }

        if (bestSlot < 0) return;

        ItemStack old = survivor.getMainHandItem();
        ItemStack tool = survivor.getStash().getItem(bestSlot);
        survivor.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, tool.copy());
        survivor.getStash().setItem(bestSlot, old.isEmpty() ? ItemStack.EMPTY : old.copy());
    }

    private BlockPos findBreakable(ServerLevel level) {
        LivingEntity t = survivor.getTarget();
        double dx = t.getX() - survivor.getX();
        double dz = t.getZ() - survivor.getZ();
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < 1.0E-4D) return null;
        int sx = (int) Math.signum(dx);
        int sz = (int) Math.signum(dz);
        BlockPos base = survivor.blockPosition();
        for (int y = 0; y <= 1; y++) {
            BlockPos ahead = base.offset(sx, y, sz);
            if (isBreakable(level, ahead)) return ahead;
            if (sx != 0 && isBreakable(level, base.offset(sx, y, 0))) return base.offset(sx, y, 0);
            if (sz != 0 && isBreakable(level, base.offset(0, y, sz))) return base.offset(0, y, sz);
        }
        return null;
    }

    private boolean isBreakable(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || state.getDestroySpeed(level, pos) < 0.0F) return false;
        if (!state.getFluidState().isEmpty()) return false;
        return state.is(BlockTags.MINEABLE_WITH_PICKAXE)
                || state.is(BlockTags.MINEABLE_WITH_AXE)
                || state.is(BlockTags.MINEABLE_WITH_SHOVEL)
                || state.is(BlockTags.DOORS)
                || state.is(BlockTags.FENCE_GATES)
                || state.getBlock().getName().getString().toLowerCase().contains("glass");
    }
}
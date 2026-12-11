package com.hanz.hza.entity;

import com.hanz.hza.config.HZAModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumSet;

public class SurvivorTreeGoal extends Goal {

    private final SurvivorEntity survivor;
    private BlockPos target;
    private int nextCheck;
    private int breakTicks;
    private int lastStage = -1;
    private ItemStack heldBefore;

    public SurvivorTreeGoal(SurvivorEntity survivor) {
        this.survivor = survivor;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!HZAModConfig.enableSurvivorTreeChopping.get()) return false;
        if (survivor.isDowned() || survivor.getTarget() != null) return false;
        if (survivor.tickCount < nextCheck) return false;
        nextCheck = survivor.tickCount + 200 + survivor.getRandom().nextInt(200);
        if (!(survivor.level() instanceof ServerLevel level)) return false;
        target = findLog(level);
        return target != null;
    }

    @Override
    public boolean canContinueToUse() {
        if (survivor.isDowned() || survivor.getTarget() != null) return false;
        if (target == null || !(survivor.level() instanceof ServerLevel level)) return false;
        return level.getBlockState(target).is(BlockTags.LOGS);
    }

    @Override
    public void start() {
        breakTicks = 0;
        lastStage = -1;
        swapToAxe();
        move();
    }

    @Override
    public void stop() {
        if (survivor.level() instanceof ServerLevel level && target != null) {
            level.destroyBlockProgress(survivor.getId(), target, -1);
        }
        restoreHand();
        target = null;
        survivor.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (target == null || !(survivor.level() instanceof ServerLevel level)) return;
        survivor.getLookControl().setLookAt(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5);

        if (survivor.blockPosition().distSqr(target) <= 6.25D) {
            survivor.getNavigation().stop();
            breakTicks++;
            if (breakTicks % 6 == 0) survivor.swing(InteractionHand.MAIN_HAND);
            int stage = Math.min(9, breakTicks * 10 / 60);
            if (stage != lastStage) {
                level.destroyBlockProgress(survivor.getId(), target, stage);
                lastStage = stage;
            }
            if (breakTicks >= 60) {
                level.destroyBlockProgress(survivor.getId(), target, -1);
                level.destroyBlock(target, true);
                target = null;
            }
        } else {
            move();
        }
    }

    private void swapToAxe() {
        if (survivor.getMainHandItem().getItem() instanceof AxeItem) return;
        for (int i = 0; i < survivor.getStash().getContainerSize(); i++) {
            ItemStack stack = survivor.getStash().getItem(i);
            if (stack.getItem() instanceof AxeItem) {
                heldBefore = survivor.getMainHandItem().copy();
                survivor.setItemSlot(EquipmentSlot.MAINHAND, stack.copy());
                survivor.getStash().setItem(i, ItemStack.EMPTY);
                survivor.setDropChance(EquipmentSlot.MAINHAND, 1.0F);
                return;
            }
        }
    }

    private void restoreHand() {
        if (heldBefore == null) return;
        ItemStack axe = survivor.getMainHandItem();
        survivor.setItemSlot(EquipmentSlot.MAINHAND, heldBefore);
        heldBefore = null;
        if (!axe.isEmpty()) survivor.stashOrDrop(axe);
    }

    private void move() {
        if (target != null) {
            survivor.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 1.0D);
        }
    }

    private BlockPos findLog(ServerLevel level) {
        BlockPos origin = survivor.blockPosition();
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
                for (int y = -1; y <= 4; y++) {
                    BlockPos pos = origin.offset(x, y, z);
                    if (!level.getBlockState(pos).is(BlockTags.LOGS)) continue;
                    double dist = origin.distSqr(pos);
                    if (dist < bestDist) {
                        bestDist = dist;
                        best = pos;
                    }
                }
            }
        }
        return best;
    }
}
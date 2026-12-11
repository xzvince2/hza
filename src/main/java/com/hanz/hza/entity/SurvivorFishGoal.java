package com.hanz.hza.entity;

import com.hanz.hza.config.HZAModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.EnumSet;

public class SurvivorFishGoal extends Goal {

    private final SurvivorEntity survivor;
    private BlockPos spot;
    private int nextCheck;
    private int catchTimer;

    public SurvivorFishGoal(SurvivorEntity survivor) {
        this.survivor = survivor;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!HZAModConfig.enableSurvivorFishing.get()) return false;
        if (survivor.isDowned() || survivor.isSleeping() || survivor.getTarget() != null) return false;
        if (survivor.tickCount < nextCheck) return false;
        if (!(survivor.level() instanceof ServerLevel level)) return false;
        spot = findWater(level);
        return spot != null;
    }

    @Override
    public boolean canContinueToUse() {
        if (survivor.isDowned() || survivor.getTarget() != null) return false;
        if (!(survivor.level() instanceof ServerLevel level)) return false;
        return !threatNear(level);
    }

    @Override
    public void start() {
        catchTimer = 0;
        survivor.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.FISHING_ROD));
        if (spot != null) {
            survivor.getNavigation().moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 1.0D);
        }
    }

    @Override
    public void stop() {
        ItemStack held = survivor.getMainHandItem();
        if (held.is(Items.FISHING_ROD)) {
            survivor.getStash().addItem(held.copy());
            survivor.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        }
        spot = null;
        survivor.getNavigation().stop();
        nextCheck = survivor.tickCount + 300;
    }

    @Override
    public void tick() {
        if (spot == null || !(survivor.level() instanceof ServerLevel level)) return;
        if (threatNear(level)) {
            spot = null;
            return;
        }
        if (survivor.blockPosition().distSqr(spot) <= 4.0D) {
            survivor.getNavigation().stop();
            survivor.getLookControl().setLookAt(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5);
            if (++catchTimer >= HZAModConfig.survivorFishCatchTicks.get()) {
                catchTimer = 0;
                survivor.getStash().addItem(new ItemStack(Items.COD));
            }
        } else if (survivor.getNavigation().isDone()) {
            survivor.getNavigation().moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 1.0D);
        }
    }

    private boolean threatNear(ServerLevel level) {
        return !level.getEntitiesOfClass(Zombie.class, survivor.getBoundingBox().inflate(8.0)).isEmpty();
    }

    private BlockPos findWater(ServerLevel level) {
        int r = HZAModConfig.survivorFishRadius.get();
        BlockPos base = survivor.blockPosition();
        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                for (int y = -1; y <= 1; y++) {
                    BlockPos p = base.offset(x, y, z);
                    if (level.getFluidState(p).is(FluidTags.WATER)
                            && level.getBlockState(p.above()).isAir()) {
                        return p;
                    }
                }
            }
        }
        return null;
    }
}
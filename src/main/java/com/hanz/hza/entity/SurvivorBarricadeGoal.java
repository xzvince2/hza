package com.hanz.hza.entity;

import com.hanz.hza.config.HZAModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumSet;

public class SurvivorBarricadeGoal extends Goal {

    private final SurvivorEntity survivor;
    private int cooldown;

    public SurvivorBarricadeGoal(SurvivorEntity survivor) {
        this.survivor = survivor;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!HZAModConfig.enableSurvivorBarricade.get()) return false;
        if (survivor.isDowned() || survivor.getTarget() == null) return false;
        if (survivor.tickCount < cooldown) return false;
        if (!(survivor.level() instanceof ServerLevel level)) return false;
        if (findBlockSlot() < 0) return false;

        LivingEntity t = survivor.getTarget();
        double dx = survivor.getX() - t.getX();
        double dz = survivor.getZ() - t.getZ();
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < 1.0E-4D) return false;

        BlockPos behind = survivor.blockPosition().offset(
                (int) Math.round(dx / len), 0, (int) Math.round(dz / len));
        return level.getBlockState(behind).isAir()
                && level.getBlockState(behind.below()).isSolidRender(level, behind.below());
    }

    @Override
    public void tick() {
        if (!(survivor.level() instanceof ServerLevel level)) return;
        LivingEntity t = survivor.getTarget();
        if (t == null) return;

        double dx = survivor.getX() - t.getX();
        double dz = survivor.getZ() - t.getZ();
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < 1.0E-4D) return;

        BlockPos behind = survivor.blockPosition().offset(
                (int) Math.round(dx / len), 0, (int) Math.round(dz / len));
        int slot = findBlockSlot();
        if (slot < 0 || !level.getBlockState(behind).isAir()) return;

        ItemStack stack = survivor.getStash().getItem(slot);
        BlockState place = ((BlockItem) stack.getItem()).getBlock().defaultBlockState();
        level.setBlock(behind, place, 3);
        stack.shrink(1);
        cooldown = survivor.tickCount + HZAModConfig.survivorBarricadeCooldown.get();
    }

    private int findBlockSlot() {
        for (int i = 0; i < survivor.getStash().getContainerSize(); i++) {
            ItemStack stack = survivor.getStash().getItem(i);
            if (stack.getItem() instanceof BlockItem blockItem
                    && blockItem.getBlock().defaultBlockState().isSolidRender(survivor.level(), survivor.blockPosition())) {
                return i;
            }
        }
        return -1;
    }
}
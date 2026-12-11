package com.hanz.hza.events;

import com.hanz.hza.HZA;
import com.hanz.hza.config.HZAModConfig;
import com.hanz.hza.entity.SurvivorEntity;
import com.hanz.hza.entity.SurvivorFactions;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HZA.MODID)
public class SurvivorSenseHandler {

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!HZAModConfig.enableSurvivorSenses.get()) return;
        if (!(event.level instanceof ServerLevel level)) return;
        if (level.getGameTime() % HZAModConfig.survivorSenseInterval.get() != 0) return;

        for (Entity e : level.getAllEntities()) {
            if (!(e instanceof SurvivorEntity s)) continue;
            if (s.isDowned() || s.isSleeping()) continue;
            LivingEntity threat = findThreat(level, s);
            if (threat != null) {
                if (s.getTarget() == null) s.setTarget(threat);
                s.getPersistentData().putDouble("hza_sk_x", threat.getX());
                s.getPersistentData().putDouble("hza_sk_y", threat.getY());
                s.getPersistentData().putDouble("hza_sk_z", threat.getZ());
                s.getPersistentData().putLong("hza_sk_time", level.getGameTime());
            }
        }
    }

    private static LivingEntity findThreat(ServerLevel level, SurvivorEntity s) {
        double range = HZAModConfig.survivorSightRange.get();
        LivingEntity best = null;
        double bestDist = range * range;

        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, s.getBoundingBox().inflate(range))) {
            if (e == s || !e.isAlive()) continue;
            if (!isThreat(s, e)) continue;
            double d = s.distanceToSqr(e);
            if (d < bestDist && inCone(s, e) && hasSight(level, s, e)) {
                bestDist = d;
                best = e;
            }
        }
        return best;
    }

    private static boolean isThreat(SurvivorEntity s, LivingEntity e) {
        if (e instanceof Zombie) return true;
        if (e instanceof SurvivorEntity other) {
            return SurvivorFactions.hostileTo(s.getFaction(), other.getFaction());
        }
        return false;
    }

    private static boolean inCone(SurvivorEntity s, LivingEntity e) {
        Vec3 look = s.getViewVector(1.0F);
        double lx = look.x, lz = look.z;
        double ll = Math.sqrt(lx * lx + lz * lz);
        if (ll < 1.0E-4) return true;
        double tx = e.getX() - s.getX(), tz = e.getZ() - s.getZ();
        double tl = Math.sqrt(tx * tx + tz * tz);
        if (tl < 1.0E-4) return true;
        double halfCos = Math.cos(Math.toRadians(HZAModConfig.survivorFovDegrees.get() * 0.5));
        return (lx * tx + lz * tz) / (ll * tl) >= halfCos;
    }

    private static boolean hasSight(ServerLevel level, LivingEntity from, LivingEntity to) {
        Vec3 start = new Vec3(from.getX(), from.getEyeY(), from.getZ());
        Vec3 end = new Vec3(to.getX(), to.getEyeY(), to.getZ());
        Vec3 delta = end.subtract(start);
        double len = delta.length();
        if (len < 0.5) return true;
        int steps = (int) Math.ceil(len / 0.5);
        Vec3 step = delta.scale(0.5 / len);
        BlockPos last = null;
        for (int i = 1; i < steps; i++) {
            Vec3 p = start.add(step.scale(i));
            BlockPos pos = BlockPos.containing(p.x, p.y, p.z);
            if (pos.equals(last)) continue;
            last = pos;
            BlockState state = level.getBlockState(pos);
            if (state.isAir()) continue;
            if (state.isSolidRender(level, pos)) return false;
        }
        return true;
    }
}
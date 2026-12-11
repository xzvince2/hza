package com.hanz.hza.events;

import com.hanz.hza.HZA;
import com.hanz.hza.config.HZAModConfig;
import com.hanz.hza.data.ApocalypseSavedData;
import net.minecraft.world.level.LightLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HZA.MODID)
public class FovHandler {

    private static final double TRACK_RADIUS = 48.0;

    @SubscribeEvent
    public static void onChangeTarget(LivingChangeTargetEvent event) {
        if (!HZAModConfig.enableFovVision.get()) return;
        if (!(event.getEntity() instanceof Zombie zombie)) return;
        LivingEntity newTarget = event.getNewTarget();
        if (!(newTarget instanceof Player player)) return;

        if (player.isCreative() || player.isSpectator()) {
            event.setNewTarget(null);
            return;
        }

        if (!(zombie.level() instanceof ServerLevel level)) return;

        if (zombie.getPersistentData().contains("hza_horde")) return;
        if (zombie.getLastHurtByMob() == player) return;
        if (event.getOriginalTarget() == player) return;

        long now = level.getGameTime();
        if (now < zombie.getPersistentData().getLong("hza_seen_until")) {
            return;
        }

        if (canSee(level, zombie, player)) {
            recordSighting(zombie, player);
            alertNearby(level, zombie, player);
            return;
        }
        event.setNewTarget(null);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer player)) return;
        if (!(player.level() instanceof ServerLevel level)) return;
        if (player.tickCount % 5 != 0) return;

        boolean ignored = player.isCreative() || player.isSpectator();
        long now = level.getGameTime();

        for (Zombie zombie : level.getEntitiesOfClass(Zombie.class, player.getBoundingBox().inflate(TRACK_RADIUS))) {
            if (ignored) {
                if (zombie.getTarget() == player) {
                    zombie.setTarget(null);
                }
                continue;
            }

            if (zombie.getTarget() == player) {
                if (canSee(level, zombie, player)) {
                    recordSighting(zombie, player);
                } else if (!zombie.getPersistentData().contains("hza_horde")
                        && zombie.getLastHurtByMob() != player
                        && now > zombie.getPersistentData().getLong("hza_seen_until")) {
                    zombie.setTarget(null);
                }
                continue;
            }

            if (!HZAModConfig.enableFovVision.get()) continue;
            if (zombie.getTarget() != null) continue;
            if (zombie.getPersistentData().contains("hza_horde")) continue;
            if (!canSee(level, zombie, player)) continue;

            zombie.setTarget(player);
            recordSighting(zombie, player);
            alertNearby(level, zombie, player);
        }
    }

    private static void alertNearby(ServerLevel level, Zombie spotter, Player player) {
        if (!HZAModConfig.enableAlertPropagation.get()) return;
        double radius = HZAModConfig.alertRadius.get();
        for (Zombie other : level.getEntitiesOfClass(Zombie.class, spotter.getBoundingBox().inflate(radius))) {
            if (other == spotter) continue;
            if (other.getTarget() != null) continue;
            recordSighting(other, player);
            other.setTarget(player);
        }
    }

    private static boolean isDarkNight(ServerLevel level) {
        if (!HZAModConfig.enableWeatherEffects.get()) return false;
        if (level.isDay()) return false;
        return !ApocalypseSavedData.get(level).bloodMoonActive;
    }

    private static void recordSighting(Zombie zombie, Player player) {
        CompoundTag tag = zombie.getPersistentData();
        long now = zombie.level().getGameTime();

        int memory = HZAModConfig.fovMemoryTicks.get();
        if (zombie.level() instanceof ServerLevel level && isDarkNight(level)) {
            memory = HZAModConfig.nightLoseSightTicks.get();
        }

        tag.putString("hza_seen_uuid", player.getUUID().toString());
        tag.putLong("hza_seen_until", now + memory);
        tag.putDouble("hza_lkp_x", player.getX());
        tag.putDouble("hza_lkp_y", player.getY());
        tag.putDouble("hza_lkp_z", player.getZ());
        tag.putLong("hza_lkp_time", now);
    }

    private static boolean canSee(ServerLevel level, Zombie zombie, Player player) {
        double close = HZAModConfig.fovCloseRange.get();
        double distSqr = zombie.distanceToSqr(player);

        if (isDarkNight(level)) {
            int blockLight = level.getBrightness(LightLayer.BLOCK, player.blockPosition());
            if (blockLight <= HZAModConfig.nightLightThreshold.get()) {
                return distSqr <= close * close;
            }
        }

        double range = HZAModConfig.fovSeeRange.get();
        if (player.isShiftKeyDown()) range *= HZAModConfig.fovSneakRangeMultiplier.get();
        if (HZAModConfig.enableWeatherEffects.get() && level.isRaining()) {
            range *= HZAModConfig.rainVisionMultiplier.get();
        }
        if (distSqr > range * range) return false;
        if (distSqr <= close * close) return true;
        if (!inCone(zombie, player)) return false;
        return hasSight(level, zombie, player);
    }

    private static boolean inCone(Zombie zombie, Player player) {
        Vec3 look = zombie.getViewVector(1.0F);
        double lx = look.x, lz = look.z;
        double ll = Math.sqrt(lx * lx + lz * lz);
        if (ll < 1.0E-4) return true;
        double tx = player.getX() - zombie.getX();
        double tz = player.getZ() - zombie.getZ();
        double tl = Math.sqrt(tx * tx + tz * tz);
        if (tl < 1.0E-4) return true;
        double dot = (lx * tx + lz * tz) / (ll * tl);
        return dot >= Math.cos(Math.toRadians(HZAModConfig.zombieFovDegrees.get() * 0.5));
    }

    private static boolean hasSight(ServerLevel level, LivingEntity from, LivingEntity to) {
        Vec3 start = new Vec3(from.getX(), from.getEyeY(), from.getZ());
        Vec3 end = new Vec3(to.getX(), to.getEyeY(), to.getZ());
        Vec3 delta = end.subtract(start);
        double length = delta.length();
        if (length < 0.5) return true;

        int steps = (int) Math.ceil(length / 0.5);
        Vec3 step = delta.scale(0.5 / length);
        BlockPos last = null;
        for (int i = 1; i < steps; i++) {
            Vec3 p = start.add(step.scale(i));
            BlockPos pos = BlockPos.containing(p.x, p.y, p.z);
            if (pos.equals(last)) continue;
            last = pos;
            BlockState state = level.getBlockState(pos);
            if (state.isAir()) continue;
            if (isSeeThrough(state)) continue;
            if (state.isSolidRender(level, pos)) return false;
        }
        return true;
    }

    private static boolean isSeeThrough(BlockState state) {
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        String id = key.toString();
        for (String rule : HZAModConfig.seeThroughBlocks.get()) {
            if (rule == null || rule.isEmpty()) continue;
            if (rule.endsWith("*")) {
                if (id.startsWith(rule.substring(0, rule.length() - 1))) return true;
            } else if (rule.startsWith("*")) {
                if (id.endsWith(rule.substring(1))) return true;
            } else if (rule.equals(id)) {
                return true;
            }
        }
        return false;
    }
}
package com.hanz.hza.ai;

import com.hanz.hza.HZA;
import com.hanz.hza.config.HZAModConfig;
import com.hanz.hza.network.HzaNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.VanillaGameEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = HZA.MODID)
public class NoiseManager {

    public static final class HordeHit {
        public final BlockPos destination;
        public final int hops;

        public HordeHit(BlockPos destination, int hops) {
            this.destination = destination;
            this.hops = hops;
        }
    }

    private static final class HordeSignal {
        final BlockPos destination;
        final long expiry;
        final int hops;

        HordeSignal(BlockPos destination, long expiry, int hops) {
            this.destination = destination;
            this.expiry = expiry;
            this.hops = hops;
        }
    }

    private static final Map<ResourceKey<Level>, Map<BlockPos, Long>> PINGS = new HashMap<>();
    private static final Map<ResourceKey<Level>, Map<BlockPos, HordeSignal>> HORDE = new HashMap<>();
    private static final Map<UUID, Float> METERS = new HashMap<>();
    private static final Map<UUID, Integer> LAST_TIER = new HashMap<>();
    private static final Map<UUID, Long> LAST_SEND = new HashMap<>();
    private static final Map<UUID, Float> LAST_SYNCED_NOISE = new HashMap<>();

    @SubscribeEvent
    public static void onGameEvent(VanillaGameEvent event) {
        if (!HZAModConfig.enableHearing.get()) return;
        if (!(event.getLevel() instanceof ServerLevel level)) return;

        GameEvent ge = event.getVanillaEvent();
        Vec3 pos = event.getEventPosition();

        if (ge == GameEvent.LIGHTNING_STRIKE) {
            addNoise(level, BlockPos.containing(pos.x, pos.y, pos.z), null, HZAModConfig.thunderNoiseWeight.get().floatValue());
            return;
        }

        if (!(event.getCause() instanceof ServerPlayer player)) return;
        double weight = getStrictPlayerWeight(ge, player);
        if (weight <= 0) return;

        if (HZAModConfig.enableWeatherEffects.get() && level.isRaining()) {
            weight *= HZAModConfig.rainNoiseMuffle.get();
            if (player.isInWaterOrRain()) weight *= 0.5;
        }

        addNoise(level, BlockPos.containing(pos.x, pos.y, pos.z), player, (float) weight);
    }

    @SubscribeEvent
    public static void onItemUse(PlayerInteractEvent.RightClickItem event) {
        if (!HZAModConfig.enableHearing.get()) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!(player.level() instanceof ServerLevel level)) return;
        List<? extends String> ids = HZAModConfig.loudItemIds.get();
        if (ids.isEmpty()) return;
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem());
        if (!ids.contains(key.toString())) return;
        addNoise(level, player.blockPosition(), player, HZAModConfig.loudItemWeight.get().floatValue());
    }

    private static double getStrictPlayerWeight(GameEvent ge, ServerPlayer player) {
        if (ge == GameEvent.STEP) {
            if (player.isShiftKeyDown()) return 0;
            return player.isSprinting() ? 5.0 : 1.5;
        }
        if (ge == GameEvent.SWIM || ge == GameEvent.SPLASH) return 4.0;
        if (ge == GameEvent.HIT_GROUND) return player.fallDistance > 3.0 ? 8.0 : 0;
        if (ge == GameEvent.BLOCK_OPEN || ge == GameEvent.BLOCK_CLOSE) return 6.0;
        if (ge == GameEvent.BLOCK_ACTIVATE || ge == GameEvent.BLOCK_DEACTIVATE) return 5.0;
        if (ge == GameEvent.BLOCK_PLACE) return 4.0;
        if (ge == GameEvent.BLOCK_DESTROY) return 8.0;
        if (ge == GameEvent.PROJECTILE_SHOOT) return 15.0;
        if (ge == GameEvent.EAT || ge == GameEvent.DRINK) return 2.0;
        if (ge == GameEvent.INSTRUMENT_PLAY) return 20.0;
        if (ge == GameEvent.NOTE_BLOCK_PLAY) return 10.0;
        if (ge == GameEvent.EXPLODE) return 25.0;
        return 0;
    }

    private static void addNoise(ServerLevel level, BlockPos pos, ServerPlayer player, float weight) {
        long now = level.getGameTime();
        boolean loud = HZAModConfig.enableHordeAttraction.get()
                && weight >= HZAModConfig.hordeNoiseThreshold.get();
        int linger = loud ? HZAModConfig.hordeLingerTicks.get() : HZAModConfig.noiseLingerTicks.get();

        PINGS.computeIfAbsent(level.dimension(), k -> new HashMap<>())
                .put(pos.immutable(), now + linger);

        if (loud) {
            HORDE.computeIfAbsent(level.dimension(), k -> new HashMap<>())
                    .put(pos.immutable(), new HordeSignal(pos.immutable(),
                            now + HZAModConfig.hordeLingerTicks.get(),
                            HZAModConfig.hordeMaxHops.get()));
        }

        if (player != null) {
            UUID id = player.getUUID();
            float newMeter = Math.min(100.0F, METERS.getOrDefault(id, 0.0F) + weight);
            METERS.put(id, newMeter);
            syncToClient(player, id, newMeter);
        }

        angerNearby(level, pos, weight);
    }

    private static void angerNearby(ServerLevel level, BlockPos pos, float weight) {
        if (!HZAModConfig.enableAngryZombies.get()) return;
        if (weight < HZAModConfig.angerNoiseThreshold.get()) return;

        int radius = HZAModConfig.angerRadius.get();
        for (Zombie zombie : level.getEntitiesOfClass(Zombie.class, new AABB(pos).inflate(radius))) {
            if (!VariantManager.isAngryVariant(zombie)) continue;
            CompoundTag tag = zombie.getPersistentData();
            if (tag.contains("hza_enraged")) continue;
            int anger = tag.getInt("hza_anger") + 1;
            tag.putInt("hza_anger", anger);
            if (anger >= HZAModConfig.angerNoisesToEnrage.get()) {
                VariantManager.enrage(zombie);
            }
        }
    }

    public static void relayHorde(ServerLevel level, BlockPos origin, BlockPos destination, int hops) {
        if (!HZAModConfig.enableHordeAttraction.get() || hops < 0) return;
        HORDE.computeIfAbsent(level.dimension(), k -> new HashMap<>())
                .put(origin.immutable(), new HordeSignal(destination.immutable(),
                        level.getGameTime() + HZAModConfig.hordeLingerTicks.get(), hops));
    }

    public static HordeHit nearestHorde(ServerLevel level, BlockPos from) {
        if (!HZAModConfig.enableHordeAttraction.get()) return null;
        Map<BlockPos, HordeSignal> signals = HORDE.get(level.dimension());
        if (signals == null || signals.isEmpty()) return null;

        long now = level.getGameTime();
        signals.values().removeIf(signal -> signal.expiry <= now);

        int maxHops = HZAModConfig.hordeMaxHops.get();
        double sourceRadius = HZAModConfig.hordeHearRadius.get();
        double relayRadius = HZAModConfig.hordeRelayRadius.get();

        HordeHit best = null;
        double bestDist = Double.MAX_VALUE;
        for (Map.Entry<BlockPos, HordeSignal> entry : signals.entrySet()) {
            HordeSignal signal = entry.getValue();
            double radius = signal.hops >= maxHops ? sourceRadius : relayRadius;
            double dist = from.distSqr(entry.getKey());
            if (dist <= radius * radius && dist < bestDist) {
                bestDist = dist;
                best = new HordeHit(signal.destination, signal.hops);
            }
        }
        return best;
    }

    private static void syncToClient(ServerPlayer player, UUID id, float newMeter) {
        float lastSynced = LAST_SYNCED_NOISE.getOrDefault(id, -1.0F);
        if (Math.abs(newMeter - lastSynced) >= 0.2F || (newMeter == 0.0F && lastSynced > 0.0F)) {
            HzaNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new HzaNetwork.NoiseSyncMessage(newMeter));
            LAST_SYNCED_NOISE.put(id, newMeter);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer player)) return;
        if (!(player.level() instanceof ServerLevel level)) return;

        UUID id = player.getUUID();
        float decay = (float) (HZAModConfig.noiseDecayPerSecond.get() / 20.0);
        float current = METERS.getOrDefault(id, 0.0F);
        float newMeter = Math.max(0.0F, current - decay);

        if (newMeter != current) {
            METERS.put(id, newMeter);
            syncToClient(player, id, newMeter);
        }

        if (!HZAModConfig.enableHearing.get() || !HZAModConfig.enableNoiseWarnings.get()) {
            if (LAST_TIER.getOrDefault(id, 0) != 0) {
                player.displayClientMessage(Component.empty(), true);
                LAST_TIER.put(id, 0);
            }
            return;
        }
        updateActionBar(player, level, newMeter);
    }

    private static void updateActionBar(ServerPlayer player, ServerLevel level, float meter) {
        UUID id = player.getUUID();
        long now = level.getGameTime();
        int lastTier = LAST_TIER.getOrDefault(id, 0);
        long lastSend = LAST_SEND.getOrDefault(id, 0L);

        int tier = 0;
        String text = null;
        int color = 0xFF5555;
        for (String line : HZAModConfig.noiseWarnings.get()) {
            String[] parts = line.split("\\|", 3);
            if (parts.length < 2) continue;
            int threshold;
            try {
                threshold = Integer.parseInt(parts[0].trim());
            } catch (NumberFormatException e) {
                continue;
            }
            if (meter >= threshold) {
                tier++;
                text = parts[1];
                color = parts.length >= 3 ? parseColor(parts[2].trim(), 0xFF5555) : 0xFF5555;
            }
        }

        if (tier == 0) {
            if (lastTier != 0) {
                player.displayClientMessage(Component.empty(), true);
                LAST_TIER.put(id, 0);
                LAST_SEND.put(id, now);
            }
            return;
        }

        if (now - lastSend < 60) return;
        if (tier == lastTier && now - lastSend < 100) return;

        player.displayClientMessage(Component.literal(text).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(color))), true);
        LAST_TIER.put(id, tier);
        LAST_SEND.put(id, now);
    }

    private static int parseColor(String value, int fallback) {
        ChatFormatting preset = ChatFormatting.getByName(value.toLowerCase(Locale.ROOT));
        if (preset != null && preset.getColor() != null) return preset.getColor();
        String hex = value.startsWith("#") ? value.substring(1) : value.toLowerCase(Locale.ROOT).startsWith("0x") ? value.substring(2) : value;
        try {
            return Integer.parseUnsignedInt(hex, 16) & 0xFFFFFF;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public static BlockPos nearest(ServerLevel level, BlockPos from, int radius) {
        Map<BlockPos, Long> pings = PINGS.get(level.dimension());
        if (pings == null || pings.isEmpty()) return null;
        long now = level.getGameTime();
        pings.values().removeIf(expiry -> expiry <= now);
        BlockPos best = null;
        double bestDist = radius * (double) radius;
        for (BlockPos pos : pings.keySet()) {
            double dist = from.distSqr(pos);
            if (dist <= bestDist) {
                bestDist = dist;
                best = pos;
            }
        }
        return best;
    }

    public static boolean isValid(ServerLevel level, BlockPos pos) {
        Map<BlockPos, Long> pings = PINGS.get(level.dimension());
        if (pings == null) return false;
        Long expiry = pings.get(pos);
        return expiry != null && expiry > level.getGameTime();
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID id = event.getEntity().getUUID();
        METERS.remove(id);
        LAST_TIER.remove(id);
        LAST_SEND.remove(id);
        LAST_SYNCED_NOISE.remove(id);
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        PINGS.clear();
        HORDE.clear();
        METERS.clear();
        LAST_TIER.clear();
        LAST_SEND.clear();
        LAST_SYNCED_NOISE.clear();
    }
}
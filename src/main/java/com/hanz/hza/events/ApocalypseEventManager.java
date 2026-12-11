package com.hanz.hza.events;

import com.hanz.hza.config.HZAModConfig;
import com.hanz.hza.data.ApocalypseSavedData;
import com.hanz.hza.network.HzaNetwork;
import com.hanz.hza.ai.ZombieScentGoal;
import com.hanz.hza.ai.ZombieInvestigateGoal;
import com.hanz.hza.ai.ZombieLastKnownPositionGoal;
import com.hanz.hza.ai.ZombieMigrationGoal;
import com.hanz.hza.ai.ZombieObstacleAssistGoal;
import com.hanz.hza.ai.ZombieLightGoal;
import com.hanz.hza.ai.VariantManager;
import com.hanz.hza.entity.SurvivorEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.PacketDistributor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class ApocalypseEventManager {

    private static final Logger LOGGER = LogManager.getLogger();
    private static final double POPULATION_RADIUS = 64.0;
    private int spawnTickCounter = 0;

    // Cached lookup for suppressedEntityIds (rebuilt only when the config list changes).
    private List<String> suppressionSnapshot = null;
    private final Set<String> suppressedExactIds = new HashSet<>();
    private final List<String> suppressedPrefixes = new ArrayList<>();

    private static final UUID SPEED_MODIFIER_UUID = UUID.fromString("a1b2c3d4-1234-5678-9abc-def012345678");
    private static final UUID DAMAGE_MODIFIER_UUID = UUID.fromString("b2c3d4e5-2345-6789-abcd-ef0123456789");
    private static final UUID HEALTH_MODIFIER_UUID = UUID.fromString("c3d4e5f6-3456-789a-bcde-f01234567890");
    private static final UUID BM_SPEED_UUID = UUID.fromString("f6a7b8c9-6789-abcd-ef01-23456789abcd");
    private static final UUID BM_DAMAGE_UUID = UUID.fromString("a7b8c9d0-789a-bcde-f012-3456789abcde");
    private static final UUID BM_HEALTH_UUID = UUID.fromString("b8c9d0e1-89ab-cdef-0123-456789abcdef");

    @SubscribeEvent
    public void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.level instanceof ServerLevel level)) return;
        if (level.dimension() != Level.OVERWORLD) return;

        ApocalypseSavedData data = ApocalypseSavedData.get(level);

        long dayTime = level.getDayTime();
        int currentDay = (int) (dayTime / 24000L);

        boolean dayChanged = false;
        if (currentDay > data.lastDayTime) {
            data.daysElapsed += (currentDay - data.lastDayTime);
            data.lastDayTime = currentDay;
            data.setDirty();
            dayChanged = true;

            if (HZAModConfig.announceNewDay.get()) {
                broadcastDayTitle(level, data.daysElapsed + 1);
            }
        }

        updateBloodMoonState(level, data, currentDay);
        if (dayChanged) refreshEvolution(level, data);
        HordeManager.tick(level, data.bloodMoonActive, currentDay);

        spawnTickCounter++;
        if (spawnTickCounter >= HZAModConfig.daySpawnInterval.get()) {
            spawnTickCounter = 0;
            purgeDistantZombies(level);

            if (!HZAModConfig.enableDaySpawning.get()) return;

            if (level.random.nextDouble() < HZAModConfig.daySpawnChance.get()) {
                List<ServerPlayer> players = level.players();
                if (!players.isEmpty()) {
                    ServerPlayer targetPlayer = players.get(level.random.nextInt(players.size()));
                    spawnCustomZombies(level, targetPlayer, data);
                }
            }
        }
    }

    private void updateBloodMoonState(ServerLevel level, ApocalypseSavedData data, int currentDay) {
        long timeOfDay = level.getDayTime() % 24000L;
        boolean night = timeOfDay >= 13000L && timeOfDay < 23000L;
        int displayDay = data.daysElapsed + 1;
        boolean scheduledDay = displayDay % HZAModConfig.bloodMoonIntervalDays.get() == 0
                && currentDay != data.suppressedDay;
        boolean armed = data.forcedBloodMoon == 1 || scheduledDay;
        boolean active = armed && night;

        if (data.bloodMoonActive && !active) {
            data.forcedBloodMoon = -1;
            data.suppressedDay = currentDay;
        }

        if (active != data.bloodMoonActive) {
            data.bloodMoonActive = active;
            data.setDirty();
            HzaNetwork.CHANNEL.send(PacketDistributor.ALL.noArg(), new HzaNetwork.BloodMoonSyncMessage(active));

            if (active) {
                for (Entity e : level.getAllEntities()) {
                    if (!(e instanceof Zombie zombie)) continue;
                    if (zombie.isDeadOrDying()) continue;
                    float healthBefore = zombie.getHealth();
                    float maxBefore = zombie.getMaxHealth();
                    applyBloodMoonBuff(zombie);
                    reconcileHealth(zombie, healthBefore, maxBefore);
                }
            } else {
                stripBloodMoonBuffs(level);
            }
            if (HZAModConfig.announceBloodMoons.get()) {
                announceBloodMoon(level, active);
            }
        }
    }

    private void announceBloodMoon(ServerLevel level, boolean active) {
        if (HZAModConfig.bloodMoonAnnounceAsTitle.get()) {
            if (active) {
                broadcastTitle(level, "BLOOD MOON", "Run.", ChatFormatting.RED, ChatFormatting.DARK_GRAY);
            }
            return;
        }
        Component message = active
                ? Component.literal("The bloodmoon is rising...").withStyle(ChatFormatting.DARK_RED)
                : Component.literal("The bloodmoon recedes.").withStyle(ChatFormatting.GRAY);
        for (ServerPlayer player : level.players()) {
            player.sendSystemMessage(message);
        }
    }

    private void broadcastDayTitle(ServerLevel level, int dayNumber) {
        List<? extends String> lines = HZAModConfig.daySubtitleLines.get();
        String subtitle = lines.isEmpty() ? "You survived another day." : lines.get(level.random.nextInt(lines.size()));
        int titleColor = parseColor(HZAModConfig.dayTitleColor.get(), 0xFFFFFF);
        int subtitleColor = parseColor(HZAModConfig.daySubtitleColor.get(), 0xFFA500);
        for (ServerPlayer player : level.players()) {
            player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 60, 20));
            player.connection.send(new ClientboundSetTitleTextPacket(Component.literal("Day " + dayNumber).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(titleColor)))));
            player.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(subtitle).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(subtitleColor)))));
        }
    }

    private static int parseColor(String value, int fallback) {
        if (value == null) return fallback;
        String raw = value.trim();
        if (raw.isEmpty()) return fallback;
        ChatFormatting preset = ChatFormatting.getByName(raw.toLowerCase(Locale.ROOT));
        if (preset != null && preset.getColor() != null) return preset.getColor();
        String hex = raw.startsWith("#") ? raw.substring(1) : raw.toLowerCase(Locale.ROOT).startsWith("0x") ? raw.substring(2) : raw;
        try {
            return Integer.parseUnsignedInt(hex, 16) & 0xFFFFFF;
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }

    private void broadcastTitle(ServerLevel level, String title, String subtitle, ChatFormatting titleColor, ChatFormatting subColor) {
        for (ServerPlayer player : level.players()) {
            player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 60, 20));
            player.connection.send(new ClientboundSetTitleTextPacket(Component.literal(title).withStyle(titleColor)));
            player.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(subtitle).withStyle(subColor)));
        }
    }

    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof FakePlayer) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!(player.level() instanceof ServerLevel level)) return;
        ApocalypseSavedData data = ApocalypseSavedData.get(level);
        HzaNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new HzaNetwork.BloodMoonSyncMessage(data.bloodMoonActive));
    }

    private void spawnCustomZombies(ServerLevel level, ServerPlayer player, ApocalypseSavedData data) {
        int dayNumber = data.daysElapsed + 1;
        int growthDays = Math.max(0, dayNumber - HZAModConfig.zombieGrowthStartDay.get() + 1);

        int populationCap = HZAModConfig.maxZombiesPerPlayer.get()
                + Math.min(growthDays * HZAModConfig.populationGrowthPerDay.get(), HZAModConfig.maxPopulationGrowth.get());

        AABB checkArea = player.getBoundingBox().inflate(POPULATION_RADIUS);
        List<Zombie> nearbyZombies = level.getEntitiesOfClass(Zombie.class, checkArea);
        if (nearbyZombies.size() >= populationCap) {
            return;
        }

        int baseCount = HZAModConfig.baseZombiesPerSpawn.get();
        int extraZombies = Math.min(growthDays * HZAModConfig.zombiesAddedPerDay.get(), HZAModConfig.maxAdditionalZombies.get());
        int totalZombies = baseCount + extraZombies;

        if (data.bloodMoonActive) totalZombies *= 3;

        if (HZAModConfig.archetypeDebugLogging.get()) {
            LOGGER.info("[HZA] Spawn wave: day {} -> {} zombies (base {}, extra {}, cap {}, blood moon {})", dayNumber, totalZombies, baseCount, extraZombies, populationCap, data.bloodMoonActive);
        }

        int range = HZAModConfig.spawnRange.get();
        int minDist = HZAModConfig.minSpawnDistance.get();
        int maxLight = HZAModConfig.maxBlockLightForSpawning.get();

        for (int i = 0; i < totalZombies; i++) {
            if (nearbyZombies.size() >= populationCap) break;

            int attempts = 0;
            boolean spawned = false;
            while (attempts < 10 && !spawned) {
                double angle = level.random.nextDouble() * 2 * Math.PI;
                double distance = minDist + level.random.nextDouble() * (range - minDist);
                int x = (int) (player.getX() + Math.cos(angle) * distance);
                int z = (int) (player.getZ() + Math.sin(angle) * distance);

                BlockPos spawnPos = findSurfaceBlock(level, x, z);
                if (spawnPos != null) {
                    if (HZAModConfig.requireOpenSkyForOverworldSpawns.get() && !level.canSeeSky(spawnPos)) {
                        attempts++;
                        continue;
                    }
                    int blockLight = level.getBrightness(LightLayer.BLOCK, spawnPos);
                    if (maxLight == -1 || blockLight <= maxLight) {
                        Zombie zombie = new Zombie(EntityType.ZOMBIE, level);
                        zombie.moveTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, level.random.nextFloat() * 360F, 0);
                        level.addFreshEntity(zombie);
                        nearbyZombies.add(zombie);
                        spawned = true;
                    }
                }
                attempts++;
            }
        }
    }

    private BlockPos findSurfaceBlock(ServerLevel level, int x, int z) {
        // Same scan as before, but the column's chunk is looked up once instead of once per block.
        // Falls back to the level-wide lookup (which may load the chunk) if the chunk isn't loaded.
        LevelChunk chunk = level.getChunkSource().getChunkNow(x >> 4, z >> 4);
        if (chunk == null) return findSurfaceBlockSlow(level, x, z);

        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos(x, level.getMaxBuildHeight() - 1, z);
        while (mutable.getY() > level.getMinBuildHeight()) {
            BlockState state = chunk.getBlockState(mutable);
            if (state.isSolidRender(level, mutable)) {
                BlockPos above = mutable.above();
                if (level.getBlockState(above).isAir() && level.getBlockState(above.above()).isAir()) {
                    return above;
                }
            }
            mutable.move(0, -1, 0);
        }
        return null;
    }

    private BlockPos findSurfaceBlockSlow(ServerLevel level, int x, int z) {
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos(x, level.getMaxBuildHeight() - 1, z);
        while (mutable.getY() > level.getMinBuildHeight()) {
            BlockState state = level.getBlockState(mutable);
            if (state.isSolidRender(level, mutable)) {
                BlockPos above = mutable.above();
                if (level.getBlockState(above).isAir() && level.getBlockState(above.above()).isAir()) {
                    return above;
                }
            }
            mutable.move(0, -1, 0);
        }
        return null;
    }

    private void purgeDistantZombies(ServerLevel level) {
        List<Zombie> candidates = new ArrayList<>();
        for (Entity e : level.getAllEntities()) {
            if (e instanceof Zombie z) candidates.add(z);
        }
        for (Zombie zombie : candidates) {
            if (!zombie.getPersistentData().contains("hza_archetype")) continue;
            if (zombie.isCustomNameVisible()) zombie.setCustomNameVisible(false);
            if (zombie.getPersistentData().getLong("hza_migrate_until") > level.getGameTime()) continue;
            if (zombie.tickCount < 600) continue;
            if (level.getNearestPlayer(zombie, POPULATION_RADIUS) == null) {
                zombie.discard();
            }
        }
    }

    @SubscribeEvent
    public void onZombieJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof Zombie zombie)) return;
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) return;

        if (zombie.getPersistentData().contains("hza_archetype") && zombie.isCustomNameVisible()) {
            zombie.setCustomNameVisible(false);
        }

        VariantManager.assign(zombie, serverLevel);
        zombie.goalSelector.addGoal(4, new ZombieLastKnownPositionGoal(zombie));
        zombie.goalSelector.addGoal(5, new ZombieScentGoal(zombie));
        zombie.goalSelector.addGoal(6, new ZombieInvestigateGoal(zombie));
        zombie.goalSelector.addGoal(6, new ZombieMigrationGoal(zombie));
        zombie.goalSelector.addGoal(6, new ZombieLightGoal(zombie));
        zombie.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(zombie, SurvivorEntity.class, true,
                entity -> entity instanceof SurvivorEntity s
                        && (!s.isDowned() || !s.getPersistentData().getBoolean("hza_infected"))));
        zombie.goalSelector.addGoal(7, new ZombieObstacleAssistGoal(zombie));
        applyEvolution(zombie, serverLevel, ApocalypseSavedData.get(serverLevel));
    }

    private static int evolutionDays(ApocalypseSavedData data) {
        int displayDay = data.daysElapsed + 1;
        return Math.max(0, displayDay - HZAModConfig.phase2StartDay.get() + 1);
    }

    private void refreshEvolution(ServerLevel level, ApocalypseSavedData data) {
        for (Entity e : level.getAllEntities()) {
            if (!(e instanceof Zombie zombie)) continue;
            applyEvolution(zombie, level, data);
        }
    }

    private void applyEvolution(Zombie zombie, ServerLevel level, ApocalypseSavedData data) {
        if (zombie.isDeadOrDying()) return;

        int daysPassed = evolutionDays(data);
        if (daysPassed <= 0 && !data.bloodMoonActive) {
            stripBloodMoonBuff(zombie);
            return;
        }

        float healthBefore = zombie.getHealth();
        float maxBefore = zombie.getMaxHealth();

        applyModifier(zombie, Attributes.MOVEMENT_SPEED, SPEED_MODIFIER_UUID, "HZA Speed Evolution", daysPassed * HZAModConfig.speedBoostPerDay.get(), AttributeModifier.Operation.MULTIPLY_BASE);
        applyModifier(zombie, Attributes.ATTACK_DAMAGE, DAMAGE_MODIFIER_UUID, "HZA Damage Evolution", daysPassed * HZAModConfig.damageBoostPerDay.get(), AttributeModifier.Operation.MULTIPLY_BASE);
        applyModifier(zombie, Attributes.MAX_HEALTH, HEALTH_MODIFIER_UUID, "HZA Health Evolution", daysPassed * HZAModConfig.healthBoostPerDay.get(), AttributeModifier.Operation.ADDITION);

        if (data.bloodMoonActive) {
            applyBloodMoonBuff(zombie);
        } else {
            stripBloodMoonBuff(zombie);
        }

        reconcileHealth(zombie, healthBefore, maxBefore);

        if (daysPassed >= 1 && zombie.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()) {
            ItemStack weapon = pickConfiguredWeapon(level);
            if (!weapon.isEmpty()) {
                zombie.setItemSlot(EquipmentSlot.MAINHAND, weapon);
            }
        }
    }

    private void reconcileHealth(Zombie zombie, float healthBefore, float maxBefore) {
        float maxAfter = zombie.getMaxHealth();
        float target = healthBefore + Math.max(0.0F, maxAfter - maxBefore);
        zombie.setHealth(Math.min(target, maxAfter));
    }

    // Applies blood moon modifiers only; the caller reconciles health afterwards.
    private void applyBloodMoonBuff(Zombie zombie) {
        applyModifier(zombie, Attributes.MAX_HEALTH, BM_HEALTH_UUID, "hza_bloodmoon_health", 0, AttributeModifier.Operation.ADDITION);
        double bmHealth = zombie.getMaxHealth() * HZAModConfig.bloodMoonHealthMultiplier.get();
        applyModifier(zombie, Attributes.MOVEMENT_SPEED, BM_SPEED_UUID, "hza_bloodmoon_speed", HZAModConfig.bloodMoonSpeedMultiplier.get(), AttributeModifier.Operation.MULTIPLY_BASE);
        applyModifier(zombie, Attributes.ATTACK_DAMAGE, BM_DAMAGE_UUID, "hza_bloodmoon_damage", HZAModConfig.bloodMoonDamageMultiplier.get(), AttributeModifier.Operation.MULTIPLY_BASE);
        applyModifier(zombie, Attributes.MAX_HEALTH, BM_HEALTH_UUID, "hza_bloodmoon_health", bmHealth, AttributeModifier.Operation.ADDITION);
        zombie.getPersistentData().putBoolean("hza_bloodmoon_buff", true);
    }

    private void stripBloodMoonBuffs(ServerLevel level) {
        for (Entity e : level.getAllEntities()) {
            if (!(e instanceof Zombie zombie)) continue;
            stripBloodMoonBuff(zombie);
        }
    }

    private void stripBloodMoonBuff(Zombie zombie) {
        CompoundTag tag = zombie.getPersistentData();
        if (!tag.contains("hza_bloodmoon_buff")) return;
        Attribute[] attributes = { Attributes.MOVEMENT_SPEED, Attributes.ATTACK_DAMAGE, Attributes.MAX_HEALTH };
        for (Attribute attribute : attributes) {
            AttributeInstance instance = zombie.getAttribute(attribute);
            if (instance == null) continue;
            for (AttributeModifier modifier : List.copyOf(instance.getModifiers())) {
                if (modifier.getName().startsWith("hza_bloodmoon")) {
                    instance.removeModifier(modifier.getId());
                }
            }
        }
        tag.remove("hza_bloodmoon_buff");
        zombie.setHealth(Math.min(zombie.getHealth(), zombie.getMaxHealth()));
    }

    @SubscribeEvent
    public void onSuppressedEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        boolean suppress = HZAModConfig.suppressModZombieSpawns.get();
        boolean debug = HZAModConfig.archetypeDebugLogging.get();
        // Fast exit: this handler fires for every entity join (items, XP, projectiles...).
        if (!suppress && !debug) return;
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(event.getEntity().getType());
        if (id == null) return;
        String entityId = id.toString();
        if (debug && !id.getNamespace().equals("minecraft")) {
            LOGGER.info("[HZA] Mod entity joined: {}", entityId);
        }
        if (!suppress) return;

        refreshSuppressionRules();
        boolean match = suppressedExactIds.contains(entityId);
        if (!match) {
            for (String prefix : suppressedPrefixes) {
                if (entityId.startsWith(prefix)) {
                    match = true;
                    break;
                }
            }
        }
        if (match) {
            if (debug) LOGGER.info("[HZA] Suppressed spawn: {}", entityId);
            event.setCanceled(true);
        }
    }

    /** Rebuilds the exact/prefix lookup sets only when the config list actually changed. */
    private void refreshSuppressionRules() {
        List<? extends String> source = HZAModConfig.suppressedEntityIds.get();
        if (suppressionSnapshot != null && source.equals(suppressionSnapshot)) return;
        suppressionSnapshot = new ArrayList<>(source);
        suppressedExactIds.clear();
        suppressedPrefixes.clear();
        for (String rule : source) {
            if (rule == null || rule.isEmpty()) continue;
            if (rule.endsWith("*")) {
                suppressedPrefixes.add(rule.substring(0, rule.length() - 1));
            } else {
                suppressedExactIds.add(rule);
            }
        }
    }

    private ItemStack pickConfiguredWeapon(ServerLevel level) {
        List<? extends String> ids = HZAModConfig.evolvedZombieWeapons.get();
        if (ids.isEmpty()) return ItemStack.EMPTY;
        ResourceLocation id = ResourceLocation.tryParse(ids.get(level.random.nextInt(ids.size())));
        if (id == null) return ItemStack.EMPTY;
        return BuiltInRegistries.ITEM.getOptional(id).map(ItemStack::new).orElse(ItemStack.EMPTY);
    }

    private void applyModifier(Zombie zombie, Attribute attribute, UUID uuid, String name, double amount, AttributeModifier.Operation operation) {
        var instance = zombie.getAttribute(attribute);
        if (instance != null) {
            instance.removeModifier(uuid);
            if (amount != 0) {
                instance.addPermanentModifier(new AttributeModifier(uuid, name, amount, operation));
            }
        }
    }
}
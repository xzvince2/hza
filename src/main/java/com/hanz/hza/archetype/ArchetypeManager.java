package com.hanz.hza.archetype;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.hanz.hza.config.HZAModConfig;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.loading.FMLPaths;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import java.util.LinkedHashSet;

public class ArchetypeManager {

    private static final Logger LOGGER = LogManager.getLogger();
    private static final String MARKER = "hza_archetype";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FMLPaths.CONFIGDIR.get().resolve("hza_archetypes.json");

    private ArchetypeData data;
    private final Set<EntityType<?>> targetTypes = new HashSet<>();
    
    @SubscribeEvent
    public void onServerAboutToStart(ServerAboutToStartEvent event) {
        hzaProbe(
                "net.minecraft.world.entity.EntityType$Builder",
                "net.minecraftforge.event.entity.EntityAttributeCreationEvent",
                "net.minecraftforge.client.event.EntityRenderersEvent$RegisterRenderers",
                "net.minecraftforge.client.event.EntityRenderersEvent$RegisterLayerDefinitions",
                "net.minecraft.client.renderer.entity.HumanoidMobRenderer",
                "net.minecraft.client.model.HumanoidModel",
                "net.minecraftforge.network.NetworkHooks",
                "net.minecraft.world.SimpleMenuProvider",
                "net.minecraft.world.inventory.ChestMenu");
        load();
    }

    @SubscribeEvent
    public void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof Mob mob)) return;
        if (data == null) load();
        if (data == null || !targetTypes.contains(mob.getType())) return;

        CompoundTag persist = mob.getPersistentData();
        if (persist.contains(MARKER)) return;

        ServerLevel level = (ServerLevel) event.getLevel();
        applyVariantIdentity(mob);

        String name = "";
        if (HZAModConfig.enableArchetypeEquipment.get()) {
            name = pickArchetype(level, mob.blockPosition());
            ArchetypeData.Archetype archetype = data.archetypes.get(name);
            if (archetype != null) {
                if (HZAModConfig.archetypeDebugLogging.get()) {
                    LOGGER.info("[HZA] Archetype roll at {} -> {}", mob.blockPosition().toShortString(), name);
                }
                rollAndEquip(level, mob, archetype);
            }
        }
        persist.putString(MARKER, name);
    }

    public void load() {
        ArchetypeData loaded = null;
        if (Files.exists(CONFIG_PATH)) {
            try {
                loaded = GSON.fromJson(Files.readString(CONFIG_PATH), ArchetypeData.class);
            } catch (Exception exception) {
                LOGGER.error("[HZA] Failed to parse hza_archetypes.json, falling back to built-in defaults", exception);
            }
        } else {
            loaded = buildDefaults();
            try {
                Files.writeString(CONFIG_PATH, GSON.toJson(loaded));
            } catch (Exception exception) {
                LOGGER.error("[HZA] Could not write default hza_archetypes.json", exception);
            }
        }
        if (loaded == null || loaded.archetypes == null || loaded.archetypes.isEmpty()) {
            loaded = buildDefaults();
        }
        this.data = loaded;
        resolveTargetTypes();
        validateItems();
        validateStructureTables();
    }

    private void resolveTargetTypes() {
        targetTypes.clear();
        List<String> ids = (data.targetEntities == null || data.targetEntities.isEmpty())
                ? List.of("minecraft:zombie", "minecraft:husk")
                : data.targetEntities;
        for (String id : ids) {
            ResourceLocation loc = ResourceLocation.tryParse(id);
            if (loc == null) continue;
            BuiltInRegistries.ENTITY_TYPE.getOptional(loc).ifPresent(targetTypes::add);
        }
    }

    private void validateItems() {
        Set<String> missing = new TreeSet<>();
        for (ArchetypeData.Archetype archetype : data.archetypes.values()) {
            for (List<String> set : archetype.sets) {
                for (String id : set) if (!itemExists(id)) missing.add(id);
            }
            for (ArchetypeData.Entry entry : archetype.pieces) if (!itemExists(entry.item)) missing.add(entry.item);
            for (ArchetypeData.Entry entry : archetype.held) if (!itemExists(entry.item)) missing.add(entry.item);
            if (archetype.mainHand != null && !archetype.mainHand.isEmpty() && !itemExists(archetype.mainHand)) missing.add(archetype.mainHand);
            if (archetype.offHand != null && !archetype.offHand.isEmpty() && !itemExists(archetype.offHand)) missing.add(archetype.offHand);
        }
        if (!missing.isEmpty()) {
            LOGGER.warn("[HZA] Archetype config references {} item ids that are NOT in the live registry (mod absent or typo). They will be skipped at roll time: {}", missing.size(), missing);
        } else {
            LOGGER.info("[HZA] All archetype item ids resolved against the live registry.");
        }
    }

    private void validateStructureTables() {
        if (data.structureWeights == null || data.structureWeights.isEmpty()) return;
        Set<String> unknown = new TreeSet<>();
        for (Map<String, Double> table : data.structureWeights.values()) {
            if (table == null) continue;
            for (String kit : table.keySet()) {
                if (!data.archetypes.containsKey(kit)) unknown.add(kit);
            }
        }
        if (!unknown.isEmpty()) {
            LOGGER.warn("[HZA] Structure tables reference {} unknown kit names (skipped at roll time): {}", unknown.size(), unknown);
        }
    }

    private boolean itemExists(String id) {
        if (id == null || id.isEmpty()) return false;
        int brace = id.indexOf('{');
        String itemId = (brace >= 0 ? id.substring(0, brace) : id).trim();
        ResourceLocation loc = ResourceLocation.tryParse(itemId);
        return loc != null && BuiltInRegistries.ITEM.getOptional(loc).isPresent();
    }

    private ItemStack resolveStack(String id) {
        if (id == null || id.isEmpty()) return ItemStack.EMPTY;
        int brace = id.indexOf('{');
        String itemId = (brace >= 0 ? id.substring(0, brace) : id).trim();
        ResourceLocation loc = ResourceLocation.tryParse(itemId);
        if (loc == null) return ItemStack.EMPTY;
        ItemStack stack = BuiltInRegistries.ITEM.getOptional(loc).map(ItemStack::new).orElse(ItemStack.EMPTY);
        if (stack.isEmpty() || brace < 0) return stack;
        try {
            CompoundTag tag = TagParser.parseTag(id.substring(brace));
            stack.setTag(tag);
        } catch (CommandSyntaxException exception) {
            LOGGER.warn("[HZA] Bad NBT on item id '{}': {}", id, exception.getMessage());
        }
        return stack;
    }

    private String pickArchetype(ServerLevel level, BlockPos pos) {
        List<String> structures = structureIdsAt(level, pos);
        Map.Entry<String, Map<String, Double>> match = findStructureTable(structures);
        if (match != null) {
            String rolled = rollFromTable(level, match.getValue());
            if (rolled != null) {
                if (HZAModConfig.archetypeDebugLogging.get()) {
                    LOGGER.info("[HZA] Structure '{}' at {} -> kit {}", match.getKey(), pos.toShortString(), rolled);
                }
                return rolled;
            }
        }

        String biome = level.getBiome(pos).unwrapKey().map(key -> key.location().toString()).orElse("");
        List<String> biomeList = new ArrayList<>();
        biomeList.add(biome);

        List<String> names = new ArrayList<>();
        List<Double> weights = new ArrayList<>();
        double total = 0;
        for (Map.Entry<String, ArchetypeData.Archetype> entry : data.archetypes.entrySet()) {
            double weight = entry.getValue().weight;
            if (weight <= 0) continue;
            if (matchesAny(entry.getValue().structures, structures)) weight *= entry.getValue().structureMultiplier;
            if (matchesAny(entry.getValue().biomes, biomeList)) weight *= entry.getValue().biomeMultiplier;
            names.add(entry.getKey());
            weights.add(weight);
            total += weight;
        }
        if (names.isEmpty() || total <= 0) return "";
        double roll = level.random.nextDouble() * total;
        for (int i = 0; i < names.size(); i++) {
            roll -= weights.get(i);
            if (roll <= 0) return names.get(i);
        }
        return names.get(names.size() - 1);
    }

    private Map.Entry<String, Map<String, Double>> findStructureTable(List<String> structures) {
        if (data.structureWeights == null || data.structureWeights.isEmpty() || structures.isEmpty()) return null;
        for (Map.Entry<String, Map<String, Double>> rule : data.structureWeights.entrySet()) {
            String key = rule.getKey();
            if (key == null || rule.getValue() == null || rule.getValue().isEmpty()) continue;
            if (key.endsWith("*")) {
                String prefix = key.substring(0, key.length() - 1);
                for (String id : structures) {
                    if (id.startsWith(prefix)) return rule;
                }
            } else {
                for (String id : structures) {
                    if (id.equals(key)) return rule;
                }
            }
        }
        return null;
    }

    private String rollFromTable(ServerLevel level, Map<String, Double> table) {
        List<String> names = new ArrayList<>();
        List<Double> weights = new ArrayList<>();
        double total = 0;
        for (Map.Entry<String, Double> entry : table.entrySet()) {
            double weight = entry.getValue();
            if (weight <= 0 || !data.archetypes.containsKey(entry.getKey())) continue;
            names.add(entry.getKey());
            weights.add(weight);
            total += weight;
        }
        if (names.isEmpty() || total <= 0) return null;
        double roll = level.random.nextDouble() * total;
        for (int i = 0; i < names.size(); i++) {
            roll -= weights.get(i);
            if (roll <= 0) return names.get(i);
        }
        return names.get(names.size() - 1);
    }

    private List<String> structureIdsAt(ServerLevel level, BlockPos pos) {
        Registry<Structure> registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        Set<String> ids = new LinkedHashSet<>();
        int centerX = pos.getX() >> 4;
        int centerZ = pos.getZ() >> 4;
        for (int chunkX = centerX - 2; chunkX <= centerX + 2; chunkX++) {
            for (int chunkZ = centerZ - 2; chunkZ <= centerZ + 2; chunkZ++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
                if (chunk == null) continue;
                for (Map.Entry<Structure, StructureStart> entry : chunk.getAllStarts().entrySet()) {
                    StructureStart start = entry.getValue();
                    if (start == null || !start.isValid()) continue;
                    if (!start.getBoundingBox().isInside(pos)) continue;
                    ResourceLocation key = registry.getKey(entry.getKey());
                    if (key != null) ids.add(key.toString());
                }
            }
        }
        return new ArrayList<>(ids);
    }

    private boolean matchesAny(List<String> rules, List<String> values) {
        if (rules == null || rules.isEmpty() || values == null || values.isEmpty()) return false;
        for (String rule : rules) {
            if (rule == null || rule.isEmpty()) continue;
            for (String value : values) {
                if (rule.endsWith("*")) {
                    if (value.startsWith(rule.substring(0, rule.length() - 1))) return true;
                } else if (rule.equals(value)) {
                    return true;
                }
            }
        }
        return false;
    }

    private void rollAndEquip(ServerLevel level, Mob mob, ArchetypeData.Archetype archetype) {
        float dropChance = HZAModConfig.archetypeDropChance.get().floatValue();
        List<ItemStack> carried = new ArrayList<>();

        if (!archetype.sets.isEmpty() && level.random.nextDouble() < archetype.fullOutfitChance) {
            List<String> set = archetype.sets.get(level.random.nextInt(archetype.sets.size()));
            for (String id : set) {
                ItemStack stack = resolveStack(id);
                if (stack.isEmpty()) continue;
                EquipmentSlot slot = resolveArmorSlot(mob, stack, null);
                if (slot == null) carried.add(stack);
                else tryEquipArmor(mob, slot, stack, dropChance);
            }
        } else if (level.random.nextDouble() < archetype.outfitChance) {
            for (ArchetypeData.Entry entry : archetype.pieces) {
                if (level.random.nextDouble() < entry.chance) {
                    ItemStack stack = resolveStack(entry.item);
                    if (stack.isEmpty()) continue;
                    EquipmentSlot slot = resolveArmorSlot(mob, stack, entry.slot);
                    if (slot == null) carried.add(stack);
                    else tryEquipArmor(mob, slot, stack, dropChance);
                }
            }
        }

        placeHand(mob, EquipmentSlot.MAINHAND, archetype.mainHand, dropChance);
        placeHand(mob, EquipmentSlot.OFFHAND, archetype.offHand, dropChance);

        List<ArchetypeData.Entry> heldPool = new ArrayList<>(archetype.held);
        Collections.shuffle(heldPool, new Random(level.random.nextLong()));
        for (ArchetypeData.Entry entry : heldPool) {
            if (level.random.nextDouble() < entry.chance) {
                ItemStack stack = resolveStack(entry.item);
                if (!stack.isEmpty()) carried.add(stack);
            }
        }

        if (carried.isEmpty()) return;
        List<EquipmentSlot> freeHands = new ArrayList<>(2);
        if (mob.getItemBySlot(EquipmentSlot.OFFHAND).isEmpty()) freeHands.add(EquipmentSlot.OFFHAND);
        if (mob.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()) freeHands.add(EquipmentSlot.MAINHAND);
        if (freeHands.isEmpty()) return;

        Collections.shuffle(carried, new Random(level.random.nextLong()));
        int placed = 0;
        for (ItemStack stack : carried) {
            if (placed >= freeHands.size()) break;
            EquipmentSlot slot = freeHands.get(placed);
            mob.setItemSlot(slot, stack);
            mob.setDropChance(slot, dropChance);
            placed++;
        }
    }

    private void placeHand(Mob mob, EquipmentSlot slot, String id, float dropChance) {
        if (id == null || id.isEmpty()) return;
        if (!mob.getItemBySlot(slot).isEmpty()) return;
        ItemStack stack = resolveStack(id);
        if (stack.isEmpty()) return;
        mob.setItemSlot(slot, stack);
        mob.setDropChance(slot, dropChance);
    }

    private void tryEquipArmor(Mob mob, EquipmentSlot slot, ItemStack stack, float dropChance) {
        if (!mob.getItemBySlot(slot).isEmpty()) return;
        mob.setItemSlot(slot, stack);
        mob.setDropChance(slot, dropChance);
    }

    private EquipmentSlot resolveArmorSlot(Mob mob, ItemStack stack, String slotOverride) {
        EquipmentSlot natural = mob.getEquipmentSlotForItem(stack);
        if (natural == null || natural.getType() != EquipmentSlot.Type.ARMOR) return null;
        if (slotOverride != null && !slotOverride.isEmpty()) {
            EquipmentSlot forced = EquipmentSlot.byName(slotOverride);
            if (forced != null && forced.getType() == EquipmentSlot.Type.ARMOR) return forced;
        }
        return natural;
    }

    private void applyVariantIdentity(Mob mob) {
        String name = HZAModConfig.zombieDisplayName.get();
        if (name == null || name.isBlank()) return;
        mob.setCustomName(Component.literal(name));
        mob.setCustomNameVisible(false);
    }

    private static ArchetypeData.Entry e(String item, double chance) {
        ArchetypeData.Entry entry = new ArchetypeData.Entry();
        entry.item = item;
        entry.chance = chance;
        return entry;
    }

    private static ArchetypeData.Entry e(String item, double chance, String slot) {
        ArchetypeData.Entry entry = e(item, chance);
        entry.slot = slot;
        return entry;
    }

    private static ArchetypeData.Archetype kit(double weight, String main, String off, String head, String chest, String legs, String feet) {
        ArchetypeData.Archetype archetype = new ArchetypeData.Archetype();
        archetype.weight = weight;
        archetype.mainHand = "none".equals(main) ? "" : main;
        archetype.offHand = "none".equals(off) ? "" : off;
        List<String> full = new ArrayList<>();
        addPiece(full, archetype.pieces, head, "head", 0.65);
        addPiece(full, archetype.pieces, chest, "chest", 0.70);
        addPiece(full, archetype.pieces, legs, "legs", 0.65);
        addPiece(full, archetype.pieces, feet, "feet", 0.60);
        if (!full.isEmpty()) {
            archetype.sets = new ArrayList<>(List.of(full));
            archetype.fullOutfitChance = 0.7;
        }
        return archetype;
    }

    private static void addPiece(List<String> full, List<ArchetypeData.Entry> pieces, String id, String slot, double chance) {
        if (id == null || id.isEmpty() || "none".equals(id)) return;
        full.add(id);
        pieces.add(e(id, chance, slot));
    }
    
    private static void hzaProbe(String... names) {
        for (String name : names) {
            try {
                Class<?> c = Class.forName(name);
                StringBuilder sb = new StringBuilder();
                for (java.lang.reflect.Constructor<?> k : c.getDeclaredConstructors()) {
                    sb.append("\n  CTOR ").append(k);
                }
                for (java.lang.reflect.Method m : c.getDeclaredMethods()) {
                    sb.append("\n  ").append(m);
                }
                LOGGER.info("[HZA-PROBE] {}{}", name, sb);
            } catch (Throwable t) {
                LOGGER.info("[HZA-PROBE] MISSING: {}", name);
            }
        }
    }

    private static Map<String, Double> table(Object... pairs) {
        Map<String, Double> map = new LinkedHashMap<>();
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            map.put((String) pairs[i], ((Number) pairs[i + 1]).doubleValue());
        }
        return map;
    }

    private static ArchetypeData buildDefaults() {
        ArchetypeData root = new ArchetypeData();
        root.targetEntities = new ArrayList<>(List.of("minecraft:zombie", "minecraft:husk"));

        root.archetypes.put("civilian", kit(14, "sa_combat:baseball_bat", "sa_combat:flashlight", "none", "sa_combat:green_t_shirt", "sa_combat:blue_jeans", "none"));
        root.archetypes.put("medic", kit(12, "sa_combat:first_aid_kit", "sa_combat:blood_bag", "none", "sa_combat:green_t_shirt", "sa_combat:blue_jeans", "none"));
        root.archetypes.put("scavenger", kit(12, "sa_combat:scrap_hammer", "sa_combat:scrap_shield", "sa_combat:scrap_helmet", "sa_combat:scrap_chestplate", "sa_combat:scrap_leggings", "sa_combat:scrap_boots"));
        root.archetypes.put("firefighter", kit(8, "sa_combat:fire_axe", "none", "sa_combat:firefighter_helmet", "sa_combat:firefighter_jacket", "sa_combat:firefighter_pants", "sa_combat:firefighter_boots"));
        root.archetypes.put("police_officer", kit(8, "sa_combat:police_baton", "sa_combat:police_shield", "sa_combat:rpd_police_hat", "sa_combat:rpd_police_uniform", "sa_combat:rpd_police_pants", "sa_combat:rpd_police_boots"));
        root.archetypes.put("paramedic", kit(8, "sa_combat:morphine", "sa_combat:bandage", "none", "sa_combat:firefighter_jacket", "sa_combat:blue_jeans", "sa_combat:firefighter_boots"));
        root.archetypes.put("butcher", kit(6, "sa_combat:cleaver", "sa_combat:kitchen_knife", "none", "sa_combat:green_t_shirt", "sa_combat:blue_jeans", "sa_combat:scrap_boots"));
        root.archetypes.put("hazmat_worker", kit(6, "sa_combat:pipe_wrench", "sa_combat:flashlight", "sa_combat:improvised_hazmat_helmet", "sa_combat:improvised_hazmat_suit", "sa_combat:improvised_hazmat_pants", "sa_combat:improvised_hazmat_boots"));
        root.archetypes.put("rookie_agent", kit(5, "sa_combat:combat_knife", "sa_combat:first_aid_spray", "none", "sa_combat:leon_s_kennedy_jacket", "sa_combat:blue_jeans", "sa_combat:rpd_police_boots"));
        root.archetypes.put("boxer", kit(4, "sa_combat:boxing_gloves", "sa_combat:boxing_gloves", "none", "none", "sa_combat:blue_jeans", "none"));
        root.archetypes.put("riot_cop", kit(3, "sa_combat:stun_baton", "sa_combat:police_shield", "sa_combat:rpd_police_hat", "sa_combat:police_vest", "sa_combat:rpd_police_pants", "sa_combat:rpd_police_boots"));
        root.archetypes.put("umbrella_trooper", kit(3, "sa_combat:combat_knife", "none", "sa_combat:umbrella_corp_helmet", "sa_combat:umbrella_corp_uniform", "sa_combat:umbrella_corp_pants", "sa_combat:umbrella_corp_boots"));
        root.archetypes.put("operative", kit(3, "sa_combat:tactical_tomahawk", "none", "none", "sa_combat:umbrella_vest", "sa_combat:umbrella_corp_pants", "sa_combat:umbrella_corp_boots"));
        root.archetypes.put("rocker", kit(3, "sa_combat:electric_guitar", "none", "none", "sa_combat:leon_s_kennedy_jacket", "sa_combat:blue_jeans", "sa_combat:rpd_police_boots"));
        root.archetypes.put("arsonist", kit(3, "sa_combat:molotov", "sa_combat:fire_axe", "sa_combat:firefighter_helmet", "sa_combat:firefighter_jacket", "sa_combat:blue_jeans", "sa_combat:firefighter_boots"));
        root.archetypes.put("brute", kit(1, "sa_combat:sledgehammer", "none", "sa_combat:scrap_helmet", "sa_combat:scrap_chestplate", "sa_combat:firefighter_pants", "sa_combat:scrap_boots"));
        root.archetypes.put("soldier", kit(6, "sa_combat:combat_knife", "sa_combat:frag_grenade", "sa_combat:umbrella_corp_helmet", "sa_combat:black_tactical_vest", "sa_combat:umbrella_corp_pants", "sa_combat:umbrella_corp_boots"));
        root.archetypes.put("soldier_field", kit(10, "sa_combat:tactical_tomahawk", "sa_combat:first_aid_spray", "minecraft:chainmail_helmet", "minecraft:leather_chestplate{display:{color:4936480}}", "minecraft:leather_leggings{display:{color:4147740}}", "sa_combat:scrap_boots"));
        root.archetypes.put("officer", kit(2, "sa_core:classic_watch", "sa_core:cellphone", "sa_combat:rpd_police_hat", "sa_combat:umbrella_vest", "sa_combat:umbrella_corp_pants", "sa_combat:umbrella_corp_boots"));
        root.archetypes.put("mechanic", kit(8, "sa_core:wrench", "sa_combat:flashlight", "none", "sa_combat:green_t_shirt", "sa_combat:blue_jeans", "sa_combat:scrap_boots"));
        root.archetypes.put("road_worker", kit(8, "sa_core:crowbar", "sa_combat:stop_sign_shield", "sa_combat:firefighter_helmet", "sa_combat:firefighter_jacket", "sa_combat:blue_jeans", "sa_combat:firefighter_boots"));
        root.archetypes.put("office_worker", kit(10, "sa_core:cellphone", "sa_core:money_bundle", "none", "minecraft:leather_chestplate{display:{color:3027256}}", "minecraft:leather_leggings{display:{color:2303274}}", "minecraft:leather_boots{display:{color:1710618}}"));
        root.archetypes.put("survivor", kit(8, "sa_combat:hunting_knife", "sa_core:lunch_bag", "none", "sa_combat:leon_s_kennedy_jacket", "sa_combat:blue_jeans", "sa_combat:scrap_boots"));
        root.archetypes.put("lab_worker", kit(5, "sa_core:antiseptic", "sa_combat:blood_bag", "sa_combat:improvised_hazmat_helmet", "sa_combat:improvised_hazmat_suit", "sa_combat:improvised_hazmat_pants", "sa_combat:improvised_hazmat_boots"));

        root.archetypes.get("firefighter").held = new ArrayList<>(List.of(e("sa_combat:canned_beans", 0.10), e("sa_combat:flashlight", 0.10)));
        root.archetypes.get("umbrella_trooper").held = new ArrayList<>(List.of(e("sa_combat:armor_plate_i", 0.12), e("sa_combat:bandage", 0.12)));
        root.archetypes.get("operative").held = new ArrayList<>(List.of(e("sa_combat:flashlight", 0.12), e("sa_combat:bandage", 0.10)));
        root.archetypes.get("rocker").held = new ArrayList<>(List.of(e("sa_combat:beer", 0.15), e("sa_combat:vodka", 0.08)));
        root.archetypes.get("brute").held = new ArrayList<>(List.of(e("sa_combat:scrap_shield", 0.20)));

        // Tables are checked top to bottom — specific structures first, big city shells last.
        root.structureWeights.put("survivors_arsenal_community_structures:umbrella", table("umbrella_trooper", 25, "lab_worker", 30, "hazmat_worker", 20, "operative", 12, "medic", 8, "brute", 3));
        root.structureWeights.put("survivors_arsenal_community_structures:quarantine", table("soldier", 30, "soldier_field", 25, "hazmat_worker", 15, "lab_worker", 8, "medic", 8, "officer", 4, "brute", 2));
        root.structureWeights.put("survivors_arsenal_community_structures:watchtower", table("soldier_field", 40, "soldier", 20, "survivor", 15, "scavenger", 10, "officer", 3));
        root.structureWeights.put("survivors_arsenal_community_structures:residental_house", table("civilian", 45, "office_worker", 15, "butcher", 8, "boxer", 4, "rocker", 4, "survivor", 10, "medic", 4));
        root.structureWeights.put("the_lost_city_sa_extended:base_sa", table("soldier", 25, "soldier_field", 30, "officer", 6, "medic", 6, "paramedic", 4, "mechanic", 6, "riot_cop", 4, "hazmat_worker", 3, "brute", 2));
        root.structureWeights.put("the_lost_city_sa_extended:garage", table("mechanic", 45, "scavenger", 15, "civilian", 15, "road_worker", 10, "survivor", 8, "arsonist", 3));
        root.structureWeights.put("the_lost_city:post", table("soldier_field", 30, "soldier", 15, "police_officer", 10, "road_worker", 10, "civilian", 10, "officer", 3));
        root.structureWeights.put("the_lost_city:tower", table("soldier_field", 25, "survivor", 15, "scavenger", 15, "soldier", 10, "civilian", 8));
        root.structureWeights.put("the_lost_city:lighthouse", table("civilian", 30, "survivor", 20, "scavenger", 15, "firefighter", 8, "rookie_agent", 6));
        root.structureWeights.put("the_lost_city:survivorscamp", table("survivor", 30, "scavenger", 25, "civilian", 15, "butcher", 8, "rookie_agent", 6, "brute", 1));
        root.structureWeights.put("the_lost_city:roads", table("civilian", 25, "road_worker", 18, "mechanic", 10, "police_officer", 8, "survivor", 10, "scavenger", 8));
        root.structureWeights.put("the_lost_city:rails", table("road_worker", 30, "mechanic", 15, "civilian", 15, "scavenger", 12, "hazmat_worker", 4));
        root.structureWeights.put("the_lost_city:villages_city", table("civilian", 25, "butcher", 8, "mechanic", 6, "scavenger", 12, "survivor", 8, "rookie_agent", 4, "road_worker", 4, "firefighter", 3, "medic", 3, "boxer", 2));
        root.structureWeights.put("the_lost_city:big_city_structure", table("civilian", 18, "office_worker", 16, "medic", 6, "paramedic", 5, "police_officer", 8, "riot_cop", 3, "firefighter", 4, "butcher", 4, "rocker", 3, "boxer", 3, "soldier", 3, "scavenger", 5));
        root.structureWeights.put("the_lost_city:city", table("civilian", 20, "office_worker", 12, "medic", 6, "paramedic", 5, "police_officer", 6, "firefighter", 4, "butcher", 5, "mechanic", 4, "rocker", 2, "boxer", 3, "road_worker", 4, "rookie_agent", 3, "scavenger", 6, "soldier", 2));
        root.structureWeights.put("the_lost_city:infinity_city", table("civilian", 18, "office_worker", 14, "police_officer", 8, "riot_cop", 4, "medic", 6, "paramedic", 5, "firefighter", 5, "soldier", 4, "hazmat_worker", 3, "brute", 1, "scavenger", 6));

        return root;
    }
}
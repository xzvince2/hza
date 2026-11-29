package com.hanz.hza.archetype;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.hanz.hza.config.HZAModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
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
import net.minecraft.network.chat.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;

public class ArchetypeManager {

    private static final Logger LOGGER = LogManager.getLogger();
    private static final String MARKER = "hza_archetype";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FMLPaths.CONFIGDIR.get().resolve("hza_archetypes.json");

    private ArchetypeData data;
    private final Set<EntityType<?>> targetTypes = new HashSet<>();

    @SubscribeEvent
    public void onServerAboutToStart(ServerAboutToStartEvent event) {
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
        }
        if (!missing.isEmpty()) {
            LOGGER.warn("[HZA] Archetype config references {} item ids that are NOT in the live registry (mod absent or typo). They will be skipped at roll time: {}", missing.size(), missing);
        } else {
            LOGGER.info("[HZA] All archetype item ids resolved against the live registry.");
        }
    }

    private boolean itemExists(String id) {
        ResourceLocation loc = ResourceLocation.tryParse(id);
        return loc != null && BuiltInRegistries.ITEM.getOptional(loc).isPresent();
    }

    private ItemStack resolveStack(String id) {
        ResourceLocation loc = ResourceLocation.tryParse(id);
        if (loc == null) return ItemStack.EMPTY;
        return BuiltInRegistries.ITEM.getOptional(loc).map(ItemStack::new).orElse(ItemStack.EMPTY);
    }

    private String pickArchetype(ServerLevel level, BlockPos pos) {
        String biome = level.getBiome(pos).unwrapKey().map(key -> key.location().toString()).orElse("");
        List<String> structures = structureIdsAt(level, pos);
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

    private List<String> structureIdsAt(ServerLevel level, BlockPos pos) {
        List<String> ids = new ArrayList<>();
        Registry<Structure> registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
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
                    if (key != null && !ids.contains(key.toString())) ids.add(key.toString());
                }
            }
        }
        return ids;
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

        List<ArchetypeData.Entry> heldPool = new ArrayList<>(archetype.held);
        Collections.shuffle(heldPool, new Random(level.random.nextLong()));
        for (ArchetypeData.Entry entry : heldPool) {
            if (level.random.nextDouble() < entry.chance) {
                ItemStack stack = resolveStack(entry.item);
                if (!stack.isEmpty()) carried.add(stack);
            }
        }

        Collections.shuffle(carried, new Random(level.random.nextLong()));
        int carriedPlaced = 0;
        for (ItemStack stack : carried) {
            if (carriedPlaced >= 2) break;
            EquipmentSlot slot = carriedPlaced == 0 ? EquipmentSlot.OFFHAND : EquipmentSlot.MAINHAND;
            if (!mob.getItemBySlot(slot).isEmpty()) continue;
            mob.setItemSlot(slot, stack);
            mob.setDropChance(slot, dropChance);
            carriedPlaced++;
        }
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

    private void equipPiece(Mob mob, String id, String slotOverride, float dropChance) {
        ItemStack stack = resolveStack(id);
        if (stack.isEmpty()) return;
        EquipmentSlot slot = resolveSlot(mob, stack, slotOverride);
        if (slot == null) return;
        if (!mob.getItemBySlot(slot).isEmpty()) return;
        mob.setItemSlot(slot, stack);
        mob.setDropChance(slot, dropChance);
    }

    private EquipmentSlot resolveSlot(Mob mob, ItemStack stack, String slotOverride) {
        if (slotOverride != null && !slotOverride.isEmpty()) {
            return EquipmentSlot.byName(slotOverride);
        }
        EquipmentSlot slot = mob.getEquipmentSlotForItem(stack);
        if (slot != null && slot.getType() == EquipmentSlot.Type.ARMOR) {
            return slot;
        }
        return null;
    }

    private static ArchetypeData.Entry e(String item, double chance) {
        ArchetypeData.Entry entry = new ArchetypeData.Entry();
        entry.item = item;
        entry.chance = chance;
        return entry;
    }
    
    private void applyVariantIdentity(Mob mob) {
        String name = HZAModConfig.zombieDisplayName.get();
        if (name == null || name.isBlank()) return;
        mob.setCustomName(Component.literal(name));
        mob.setCustomNameVisible(false);
    }

    private static ArchetypeData.Entry e(String item, double chance, String slot) {
        ArchetypeData.Entry entry = e(item, chance);
        entry.slot = slot;
        return entry;
    }

    private static ArchetypeData.Archetype a(double weight) {
        ArchetypeData.Archetype archetype = new ArchetypeData.Archetype();
        archetype.weight = weight;
        return archetype;
    }

    private static ArchetypeData buildDefaults() {
        ArchetypeData root = new ArchetypeData();
        root.targetEntities = new ArrayList<>(List.of("minecraft:zombie", "minecraft:husk"));

        ArchetypeData.Archetype civilian = a(45);
        civilian.structures = new ArrayList<>(List.of("minecraft:village"));
        civilian.structureMultiplier = 3.0;
        civilian.fullOutfitChance = 0.05;
        civilian.pieces = new ArrayList<>(List.of(
                e("apocalypsenow:blackponcho", 0.07, "chest"),
                e("apocalypsenow:blueponcho", 0.07, "chest"),
                e("apocalypsenow:bandana", 0.08, "head"),
                e("apocalypsenow:baseball_cap_red_helmet", 0.06, "head"),
                e("apocalypsenow:glasses", 0.05, "head"),
                e("apocalypsenow:facemask", 0.06, "head")));
        civilian.held = new ArrayList<>(List.of(
                e("apocalypsenow:canned_food", 0.12),
                e("apocalypsenow:water", 0.10),
                e("apocalypsenow:cellphone", 0.08),
                e("apocalypsenow:id", 0.06),
                e("apocalypsenow:wallet", 0.05),
                e("apocalypsenow:bandage", 0.05),
                e("apocalypsenow:chocolate_bar", 0.06)));
        root.archetypes.put("civilian", civilian);

        ArchetypeData.Archetype worker = a(15);
        worker.sets = new ArrayList<>(List.of(List.of(
                "apocalypsenow:construction_helmet",
                "apocalypsenow:construction_chestplate",
                "apocalypsenow:construction_leggings",
                "apocalypsenow:construction_boots")));
        worker.pieces = new ArrayList<>(List.of(
                e("apocalypsenow:construction_helmet", 0.30, "head"),
                e("apocalypsenow:construction_chestplate", 0.30, "chest"),
                e("apocalypsenow:hardhat_helmet", 0.12, "head"),
                e("apocalypsenow:safety_headphones", 0.08, "head")));
        worker.held = new ArrayList<>(List.of(
                e("apocalypsenow:screwdriver", 0.10),
                e("apocalypsenow:hammer", 0.10),
                e("apocalypsenow:ducttape", 0.08),
                e("apocalypsenow:canned_beans", 0.10),
                e("apocalypsenow:water", 0.08)));
        root.archetypes.put("worker", worker);

        ArchetypeData.Archetype police = a(8);
        police.sets = new ArrayList<>(List.of(List.of(
                "apocalypsenow:police_helmet",
                "apocalypsenow:police_chestplate",
                "apocalypsenow:police_leggings",
                "apocalypsenow:police_boots")));
        police.pieces = new ArrayList<>(List.of(
                e("apocalypsenow:police_helmet", 0.60, "head"),
                e("apocalypsenow:police_chestplate", 0.65, "chest"),
                e("apocalypsenow:sheriff_helmet", 0.08, "head")));
        police.held = new ArrayList<>(List.of(
                e("apocalypsenow:badge", 0.15),
                e("apocalypsenow:radio", 0.10),
                e("apocalypsenow:bandage", 0.12),
                e("apocalypsenow:canned_food", 0.08),
                e("apocalypsenow:water", 0.08)));
        root.archetypes.put("police", police);

        ArchetypeData.Archetype soldier = a(4);
        soldier.sets = new ArrayList<>(List.of(
                List.of("apocalypsenow:us_army_helmet", "apocalypsenow:us_army_chestplate", "apocalypsenow:us_army_leggings", "apocalypsenow:us_army_boots"),
                List.of("apocalypsenow:military_urban_helmet", "apocalypsenow:military_urban_chestplate", "apocalypsenow:military_urban_leggings", "apocalypsenow:military_urban_boots")));
        soldier.pieces = new ArrayList<>(List.of(
                e("apocalypsenow:us_army_helmet", 0.75, "head"),
                e("apocalypsenow:military_bulletprooft_vest_chestplate", 0.85, "chest")));
        soldier.held = new ArrayList<>(List.of(
                e("apocalypsenow:dog_tags", 0.20),
                e("apocalypsenow:mre", 0.25),
                e("apocalypsenow:military_radio", 0.12),
                e("apocalypsenow:military_canteen", 0.15)));
        root.archetypes.put("soldier", soldier);

        ArchetypeData.Archetype medic = a(7);
        medic.pieces = new ArrayList<>(List.of(
                e("apocalypsenow:nurse_chestplate", 0.50, "chest"),
                e("apocalypsenow:nurse_leggings", 0.40, "legs"),
                e("apocalypsenow:nurse_boots", 0.35, "feet"),
                e("apocalypsenow:facemask", 0.20, "head")));
        medic.held = new ArrayList<>(List.of(
                e("apocalypsenow:medicalkit", 0.25),
                e("apocalypsenow:bandage", 0.25),
                e("apocalypsenow:antibiotics", 0.15),
                e("apocalypsenow:syringe", 0.10),
                e("apocalypsenow:saline", 0.10),
                e("apocalypsenow:firstaidbook", 0.10)));
        root.archetypes.put("medic", medic);

        ArchetypeData.Archetype firefighter = a(3);
        firefighter.sets = new ArrayList<>(List.of(List.of(
                "apocalypsenow:fire_figther_helmet",
                "apocalypsenow:fire_figther_chestplate",
                "apocalypsenow:fire_figther_leggings",
                "apocalypsenow:fire_figther_boots")));
        firefighter.pieces = new ArrayList<>(List.of(
                e("apocalypsenow:fire_figther_helmet", 0.50, "head"),
                e("apocalypsenow:fire_figther_chestplate", 0.50, "chest")));
        firefighter.held = new ArrayList<>(List.of(
                e("apocalypsenow:fire_extinguisher", 0.10),
                e("apocalypsenow:halliganbar", 0.10),
                e("apocalypsenow:fire_axe", 0.12)));
        root.archetypes.put("firefighter", firefighter);

        ArchetypeData.Archetype hiker = a(8);
        hiker.biomes = new ArrayList<>(List.of(
                "minecraft:forest", "minecraft:birch_forest", "minecraft:dark_forest", "minecraft:grove",
                "minecraft:taiga", "minecraft:snowy_taiga", "minecraft:jungle", "minecraft:sparse_jungle",
                "minecraft:old_growth_pine_taiga", "minecraft:old_growth_spruce_taiga"));
        hiker.biomeMultiplier = 3.0;
        hiker.pieces = new ArrayList<>(List.of(
                e("apocalypsenow:greenponcho", 0.10, "chest"),
                e("apocalypsenow:redponcho", 0.08, "chest"),
                e("apocalypsenow:strawhat_helmet", 0.10, "head"),
                e("apocalypsenow:cowboy_hat_helmet", 0.06, "head"),
                e("apocalypsenow:ski_goggles", 0.06, "head"),
                e("apocalypsenow:hunting_chestplate", 0.10, "chest")));
        hiker.held = new ArrayList<>(List.of(
                e("apocalypsenow:water", 0.20),
                e("apocalypsenow:granola_bar", 0.15),
                e("apocalypsenow:chocolate_bar", 0.10),
                e("apocalypsenow:matches", 0.12),
                e("apocalypsenow:camping_knife", 0.10),
                e("apocalypsenow:bandage", 0.10),
                e("apocalypsenow:climbingropewithhook", 0.05)));
        root.archetypes.put("hiker", hiker);

        ArchetypeData.Archetype hazmat = a(1);
        hazmat.sets = new ArrayList<>(List.of(
                List.of("apocalypsenow:hazmat_suit_helmet", "apocalypsenow:hazmat_suit_chestplate", "apocalypsenow:hazmat_suit_leggings", "apocalypsenow:hazmat_suit_boots"),
                List.of("apocalypsenow:advanced_hazmat_suit_helmet", "apocalypsenow:advanced_hazmat_suit_chestplate", "apocalypsenow:advanced_hazmat_suit_leggings", "apocalypsenow:advanced_hazmat_suit_boots")));
        hazmat.fullOutfitChance = 0.5;
        hazmat.pieces = new ArrayList<>(List.of(
                e("apocalypsenow:gasmask_helmet", 0.40, "head"),
                e("apocalypsenow:hazmat_suit_chestplate", 0.30, "chest")));
        hazmat.held = new ArrayList<>(List.of(
                e("apocalypsenow:purificationtablets", 0.15),
                e("apocalypsenow:antibiotics", 0.10)));
        root.archetypes.put("hazmat", hazmat);

        ArchetypeData.Archetype scavenger = a(9);
        scavenger.pieces = new ArrayList<>(List.of(
                e("apocalypsenow:urbanbalaclava", 0.12, "head"),
                e("apocalypsenow:red_bandana", 0.10, "head"),
                e("apocalypsenow:rusty_chestplate", 0.10, "chest"),
                e("apocalypsenow:rusty_leggings", 0.08, "legs"),
                e("apocalypsenow:rusty_boots", 0.08, "feet"),
                e("apocalypsenow:black_bikers_helmet", 0.06, "head"),
                e("apocalypsenow:red_motorcycle_helmet_helmet", 0.06, "head")));
        scavenger.held = new ArrayList<>(List.of(
                e("apocalypsenow:canned_food", 0.12),
                e("apocalypsenow:beer", 0.08),
                e("apocalypsenow:cigarettes", 0.08),
                e("apocalypsenow:coins", 0.10),
                e("apocalypsenow:ducttape", 0.10),
                e("apocalypsenow:scrapmetal", 0.12),
                e("apocalypsenow:crowbar", 0.06)));
        root.archetypes.put("scavenger", scavenger);

        return root;
    }
}
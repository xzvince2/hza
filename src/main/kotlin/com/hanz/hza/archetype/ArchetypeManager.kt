package com.hanz.hza.archetype

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.hanz.hza.config.HZAModConfig
import com.mojang.brigadier.exceptions.CommandSyntaxException
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.TagParser
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.Mob
import net.minecraft.world.item.ItemStack
import net.minecraftforge.event.entity.EntityJoinLevelEvent
import net.minecraftforge.event.server.ServerAboutToStartEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.loading.FMLPaths
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import java.nio.file.Files
import java.nio.file.Path
import java.util.Collections
import java.util.Random

class ArchetypeManager {

    private var data: ArchetypeData? = null
    private val targetTypes: MutableSet<EntityType<*>> = HashSet()

    @SubscribeEvent
    fun onServerAboutToStart(event: ServerAboutToStartEvent) {
        load()
    }

    @SubscribeEvent
    fun onEntityJoin(event: EntityJoinLevelEvent) {
        if (event.level.isClientSide) return
        val mob = event.entity
        if (mob !is Mob) return
        if (data == null) load()
        val d = data
        if (d == null || !targetTypes.contains(mob.type)) return

        val persist = mob.persistentData
        if (persist.contains(MARKER)) return

        val level = event.level as ServerLevel
        applyVariantIdentity(mob)

        var name = ""
        if (HZAModConfig.enableArchetypeEquipment.get()) {
            name = pickArchetype(level, mob.blockPosition())
            val archetype = d.archetypes!![name]
            if (archetype != null) {
                if (HZAModConfig.archetypeDebugLogging.get()) {
                    LOGGER.info("[HZA] Archetype roll at {} -> {}", mob.blockPosition().toShortString(), name)
                }
                rollAndEquip(level, mob, archetype)
            }
        }
        persist.putString(MARKER, name)
    }

    fun load() {
        var loaded: ArchetypeData? = null
        if (Files.exists(CONFIG_PATH)) {
            try {
                loaded = GSON.fromJson(Files.readString(CONFIG_PATH), ArchetypeData::class.java)
            } catch (exception: Exception) {
                LOGGER.error("[HZA] Failed to parse hza_archetypes.json, falling back to built-in defaults", exception)
            }
        } else {
            loaded = buildDefaults()
            try {
                Files.writeString(CONFIG_PATH, GSON.toJson(loaded))
            } catch (exception: Exception) {
                LOGGER.error("[HZA] Could not write default hza_archetypes.json", exception)
            }
        }
        if (loaded == null || loaded.archetypes == null || loaded.archetypes!!.isEmpty()) {
            loaded = buildDefaults()
        }
        this.data = loaded
        resolveTargetTypes()
        validateItems()
        validateStructureTables()
    }

    private fun resolveTargetTypes() {
        val d = data!!
        targetTypes.clear()
        val ids: List<String> = if (d.targetEntities == null || d.targetEntities!!.isEmpty())
            listOf("minecraft:zombie", "minecraft:husk")
        else
            d.targetEntities!!
        for (id in ids) {
            val loc = ResourceLocation.tryParse(id) ?: continue
            BuiltInRegistries.ENTITY_TYPE.getOptional(loc).ifPresent { targetTypes.add(it) }
        }
    }

    private fun validateItems() {
        val d = data!!
        val missing: MutableSet<String> = java.util.TreeSet()
        for (archetype in d.archetypes!!.values) {
            for (set in archetype.sets) {
                for (id in set) if (!itemExists(id)) missing.add(id)
            }
            for (entry in archetype.pieces) if (!itemExists(entry.item)) missing.add(entry.item!!)
            for (entry in archetype.held) if (!itemExists(entry.item)) missing.add(entry.item!!)
            val mainHand = archetype.mainHand
            val offHand = archetype.offHand
            if (mainHand != null && !mainHand.isEmpty() && !itemExists(mainHand)) missing.add(mainHand)
            if (offHand != null && !offHand.isEmpty() && !itemExists(offHand)) missing.add(offHand)
        }
        if (!missing.isEmpty()) {
            LOGGER.warn("[HZA] Archetype config references {} item ids that are NOT in the live registry (mod absent or typo). They will be skipped at roll time: {}", missing.size, missing)
        } else {
            LOGGER.info("[HZA] All archetype item ids resolved against the live registry.")
        }
    }

    private fun validateStructureTables() {
        val d = data!!
        if (d.structureWeights == null || d.structureWeights!!.isEmpty()) return
        val unknown: MutableSet<String> = java.util.TreeSet()
        for (table in d.structureWeights!!.values) {
            if (table == null) continue
            for (kit in table.keys) {
                if (!d.archetypes!!.containsKey(kit)) unknown.add(kit)
            }
        }
        if (!unknown.isEmpty()) {
            LOGGER.warn("[HZA] Structure tables reference {} unknown kit names (skipped at roll time): {}", unknown.size, unknown)
        }
    }

    private fun itemExists(id: String?): Boolean {
        if (id == null || id.isEmpty()) return false
        val brace = id.indexOf('{')
        val itemId = (if (brace >= 0) id.substring(0, brace) else id).trim()
        val loc = ResourceLocation.tryParse(itemId)
        return loc != null && BuiltInRegistries.ITEM.getOptional(loc).isPresent
    }

    private fun resolveStack(id: String?): ItemStack {
        if (id == null || id.isEmpty()) return ItemStack.EMPTY
        val brace = id.indexOf('{')
        val itemId = (if (brace >= 0) id.substring(0, brace) else id).trim()
        val loc = ResourceLocation.tryParse(itemId) ?: return ItemStack.EMPTY
        val stack: ItemStack = BuiltInRegistries.ITEM.getOptional(loc).map { item -> ItemStack(item) }.orElse(ItemStack.EMPTY)
        if (stack.isEmpty || brace < 0) return stack
        try {
            val tag = TagParser.parseTag(id.substring(brace))
            stack.setTag(tag)
        } catch (exception: CommandSyntaxException) {
            LOGGER.warn("[HZA] Bad NBT on item id '{}': {}", id, exception.message)
        }
        return stack
    }

    private fun pickArchetype(level: ServerLevel, pos: BlockPos): String {
        val d = data!!
        val structures = structureIdsAt(level, pos)
        val match = findStructureTable(structures)
        if (match != null) {
            val rolled = rollFromTable(level, match.value!!)
            if (rolled != null) {
                if (HZAModConfig.archetypeDebugLogging.get()) {
                    LOGGER.info("[HZA] Structure '{}' at {} -> kit {}", match.key, pos.toShortString(), rolled)
                }
                return rolled
            }
        }

        val biome = level.getBiome(pos).unwrapKey().map { key -> key.location().toString() }.orElse("")
        val biomeList: MutableList<String> = ArrayList()
        biomeList.add(biome)

        val names: MutableList<String> = ArrayList()
        val weights: MutableList<Double> = ArrayList()
        var total = 0.0
        for (entry in d.archetypes!!.entries) {
            var weight = entry.value.weight
            if (weight <= 0) continue
            if (matchesAny(entry.value.structures, structures)) weight *= entry.value.structureMultiplier
            if (matchesAny(entry.value.biomes, biomeList)) weight *= entry.value.biomeMultiplier
            names.add(entry.key)
            weights.add(weight)
            total += weight
        }
        if (names.isEmpty() || total <= 0) return ""
        var roll = level.random.nextDouble() * total
        for (i in names.indices) {
            roll -= weights[i]
            if (roll <= 0) return names[i]
        }
        return names[names.size - 1]
    }

    private fun findStructureTable(structures: List<String>): Map.Entry<String, MutableMap<String, Double>?>? {
        val d = data!!
        if (d.structureWeights == null || d.structureWeights!!.isEmpty() || structures.isEmpty()) return null
        for (rule in d.structureWeights!!.entries) {
            val key: String? = rule.key
            if (key == null || rule.value == null || rule.value!!.isEmpty()) continue
            if (key.endsWith("*")) {
                val prefix = key.substring(0, key.length - 1)
                for (id in structures) {
                    if (id.startsWith(prefix)) return rule
                }
            } else {
                for (id in structures) {
                    if (id == key) return rule
                }
            }
        }
        return null
    }

    private fun rollFromTable(level: ServerLevel, table: Map<String, Double>): String? {
        val d = data!!
        val names: MutableList<String> = ArrayList()
        val weights: MutableList<Double> = ArrayList()
        var total = 0.0
        for (entry in table.entries) {
            val weight: Double = entry.value
            if (weight <= 0 || !d.archetypes!!.containsKey(entry.key)) continue
            names.add(entry.key)
            weights.add(weight)
            total += weight
        }
        if (names.isEmpty() || total <= 0) return null
        var roll = level.random.nextDouble() * total
        for (i in names.indices) {
            roll -= weights[i]
            if (roll <= 0) return names[i]
        }
        return names[names.size - 1]
    }

    private fun structureIdsAt(level: ServerLevel, pos: BlockPos): List<String> {
        val registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE)
        val ids: MutableSet<String> = LinkedHashSet()
        val centerX = pos.x shr 4
        val centerZ = pos.z shr 4
        for (chunkX in centerX - 2..centerX + 2) {
            for (chunkZ in centerZ - 2..centerZ + 2) {
                val chunk = level.chunkSource.getChunkNow(chunkX, chunkZ) ?: continue
                for (entry in chunk.getAllStarts().entries) {
                    val start = entry.value
                    if (start == null || !start.isValid) continue
                    if (!start.boundingBox.isInside(pos)) continue
                    val key = registry.getKey(entry.key)
                    if (key != null) ids.add(key.toString())
                }
            }
        }
        return ArrayList(ids)
    }

    private fun matchesAny(rules: List<String>?, values: List<String>?): Boolean {
        if (rules == null || rules.isEmpty() || values == null || values.isEmpty()) return false
        for (rule in rules) {
            if (rule == null || rule.isEmpty()) continue
            for (value in values) {
                if (rule.endsWith("*")) {
                    if (value.startsWith(rule.substring(0, rule.length - 1))) return true
                } else if (rule == value) {
                    return true
                }
            }
        }
        return false
    }

    private fun rollAndEquip(level: ServerLevel, mob: Mob, archetype: ArchetypeData.Archetype) {
        val dropChance = HZAModConfig.archetypeDropChance.get().toFloat()
        val carried: MutableList<ItemStack> = ArrayList()

        if (!archetype.sets.isEmpty() && level.random.nextDouble() < archetype.fullOutfitChance) {
            val set = archetype.sets[level.random.nextInt(archetype.sets.size)]
            for (id in set) {
                val stack = resolveStack(id)
                if (stack.isEmpty) continue
                val slot = resolveArmorSlot(mob, stack, null)
                if (slot == null) carried.add(stack)
                else tryEquipArmor(mob, slot, stack, dropChance)
            }
        } else if (level.random.nextDouble() < archetype.outfitChance) {
            for (entry in archetype.pieces) {
                if (level.random.nextDouble() < entry.chance) {
                    val stack = resolveStack(entry.item)
                    if (stack.isEmpty) continue
                    val slot = resolveArmorSlot(mob, stack, entry.slot)
                    if (slot == null) carried.add(stack)
                    else tryEquipArmor(mob, slot, stack, dropChance)
                }
            }
        }

        placeHand(mob, EquipmentSlot.MAINHAND, archetype.mainHand, dropChance)
        placeHand(mob, EquipmentSlot.OFFHAND, archetype.offHand, dropChance)

        val heldPool: MutableList<ArchetypeData.Entry> = ArrayList(archetype.held)
        Collections.shuffle(heldPool, Random(level.random.nextLong()))
        for (entry in heldPool) {
            if (level.random.nextDouble() < entry.chance) {
                val stack = resolveStack(entry.item)
                if (!stack.isEmpty) carried.add(stack)
            }
        }

        if (carried.isEmpty()) return
        val freeHands: MutableList<EquipmentSlot> = ArrayList(2)
        if (mob.getItemBySlot(EquipmentSlot.OFFHAND).isEmpty) freeHands.add(EquipmentSlot.OFFHAND)
        if (mob.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty) freeHands.add(EquipmentSlot.MAINHAND)
        if (freeHands.isEmpty()) return

        Collections.shuffle(carried, Random(level.random.nextLong()))
        var placed = 0
        for (stack in carried) {
            if (placed >= freeHands.size) break
            val slot = freeHands[placed]
            mob.setItemSlot(slot, stack)
            mob.setDropChance(slot, dropChance)
            placed++
        }
    }

    private fun placeHand(mob: Mob, slot: EquipmentSlot, id: String?, dropChance: Float) {
        if (id == null || id.isEmpty()) return
        if (!mob.getItemBySlot(slot).isEmpty) return
        val stack = resolveStack(id)
        if (stack.isEmpty) return
        mob.setItemSlot(slot, stack)
        mob.setDropChance(slot, dropChance)
    }

    private fun tryEquipArmor(mob: Mob, slot: EquipmentSlot, stack: ItemStack, dropChance: Float) {
        if (!mob.getItemBySlot(slot).isEmpty) return
        mob.setItemSlot(slot, stack)
        mob.setDropChance(slot, dropChance)
    }

    private fun resolveArmorSlot(mob: Mob, stack: ItemStack, slotOverride: String?): EquipmentSlot? {
        val natural: EquipmentSlot? = Mob.getEquipmentSlotForItem(stack)
        if (natural == null || natural.type != EquipmentSlot.Type.ARMOR) return null
        if (slotOverride != null && !slotOverride.isEmpty()) {
            val forced: EquipmentSlot? = EquipmentSlot.byName(slotOverride)
            if (forced != null && forced.type == EquipmentSlot.Type.ARMOR) return forced
        }
        return natural
    }

    private fun applyVariantIdentity(mob: Mob) {
        val name: String? = HZAModConfig.zombieDisplayName.get()
        if (name == null || name.isBlank()) return
        mob.setCustomName(Component.literal(name))
        mob.isCustomNameVisible = false
    }

    companion object {
        private val LOGGER: Logger = LogManager.getLogger()
        private const val MARKER = "hza_archetype"
        private val GSON: Gson = GsonBuilder().setPrettyPrinting().create()
        private val CONFIG_PATH: Path = FMLPaths.CONFIGDIR.get().resolve("hza_archetypes.json")

        private fun e(item: String, chance: Double): ArchetypeData.Entry {
            val entry = ArchetypeData.Entry()
            entry.item = item
            entry.chance = chance
            return entry
        }

        private fun e(item: String, chance: Double, slot: String): ArchetypeData.Entry {
            val entry = e(item, chance)
            entry.slot = slot
            return entry
        }

        private fun kit(weight: Double, main: String, off: String, head: String, chest: String, legs: String, feet: String): ArchetypeData.Archetype {
            val archetype = ArchetypeData.Archetype()
            archetype.weight = weight
            archetype.mainHand = if ("none" == main) "" else main
            archetype.offHand = if ("none" == off) "" else off
            val full: MutableList<String> = ArrayList()
            addPiece(full, archetype.pieces, head, "head", 0.65)
            addPiece(full, archetype.pieces, chest, "chest", 0.70)
            addPiece(full, archetype.pieces, legs, "legs", 0.65)
            addPiece(full, archetype.pieces, feet, "feet", 0.60)
            if (!full.isEmpty()) {
                archetype.sets = ArrayList(listOf(full))
                archetype.fullOutfitChance = 0.7
            }
            return archetype
        }

        private fun addPiece(full: MutableList<String>, pieces: MutableList<ArchetypeData.Entry>, id: String?, slot: String, chance: Double) {
            if (id == null || id.isEmpty() || "none" == id) return
            full.add(id)
            pieces.add(e(id, chance, slot))
        }

        private fun table(vararg pairs: Any): MutableMap<String, Double> {
            val map: MutableMap<String, Double> = LinkedHashMap()
            var i = 0
            while (i + 1 < pairs.size) {
                map[pairs[i] as String] = (pairs[i + 1] as Number).toDouble()
                i += 2
            }
            return map
        }

        private fun buildDefaults(): ArchetypeData {
            val root = ArchetypeData()
            root.targetEntities = ArrayList(listOf("minecraft:zombie", "minecraft:husk"))
            val archetypes = root.archetypes!!
            val weights = root.structureWeights!!

            archetypes.put("civilian", kit(14.0, "sa_combat:baseball_bat", "sa_combat:flashlight", "none", "sa_combat:green_t_shirt", "sa_combat:blue_jeans", "none"))
            archetypes.put("medic", kit(12.0, "sa_combat:first_aid_kit", "sa_combat:blood_bag", "none", "sa_combat:green_t_shirt", "sa_combat:blue_jeans", "none"))
            archetypes.put("scavenger", kit(12.0, "sa_combat:scrap_hammer", "sa_combat:scrap_shield", "sa_combat:scrap_helmet", "sa_combat:scrap_chestplate", "sa_combat:scrap_leggings", "sa_combat:scrap_boots"))
            archetypes.put("firefighter", kit(8.0, "sa_combat:fire_axe", "none", "sa_combat:firefighter_helmet", "sa_combat:firefighter_jacket", "sa_combat:firefighter_pants", "sa_combat:firefighter_boots"))
            archetypes.put("police_officer", kit(8.0, "sa_combat:police_baton", "sa_combat:police_shield", "sa_combat:rpd_police_hat", "sa_combat:rpd_police_uniform", "sa_combat:rpd_police_pants", "sa_combat:rpd_police_boots"))
            archetypes.put("paramedic", kit(8.0, "sa_combat:morphine", "sa_combat:bandage", "none", "sa_combat:firefighter_jacket", "sa_combat:blue_jeans", "sa_combat:firefighter_boots"))
            archetypes.put("butcher", kit(6.0, "sa_combat:cleaver", "sa_combat:kitchen_knife", "none", "sa_combat:green_t_shirt", "sa_combat:blue_jeans", "sa_combat:scrap_boots"))
            archetypes.put("hazmat_worker", kit(6.0, "sa_combat:pipe_wrench", "sa_combat:flashlight", "sa_combat:improvised_hazmat_helmet", "sa_combat:improvised_hazmat_suit", "sa_combat:improvised_hazmat_pants", "sa_combat:improvised_hazmat_boots"))
            archetypes.put("rookie_agent", kit(5.0, "sa_combat:combat_knife", "sa_combat:first_aid_spray", "none", "sa_combat:leon_s_kennedy_jacket", "sa_combat:blue_jeans", "sa_combat:rpd_police_boots"))
            archetypes.put("boxer", kit(4.0, "sa_combat:boxing_gloves", "sa_combat:boxing_gloves", "none", "none", "sa_combat:blue_jeans", "none"))
            archetypes.put("riot_cop", kit(3.0, "sa_combat:stun_baton", "sa_combat:police_shield", "sa_combat:rpd_police_hat", "sa_combat:police_vest", "sa_combat:rpd_police_pants", "sa_combat:rpd_police_boots"))
            archetypes.put("umbrella_trooper", kit(3.0, "sa_combat:combat_knife", "none", "sa_combat:umbrella_corp_helmet", "sa_combat:umbrella_corp_uniform", "sa_combat:umbrella_corp_pants", "sa_combat:umbrella_corp_boots"))
            archetypes.put("operative", kit(3.0, "sa_combat:tactical_tomahawk", "none", "none", "sa_combat:umbrella_vest", "sa_combat:umbrella_corp_pants", "sa_combat:umbrella_corp_boots"))
            archetypes.put("rocker", kit(3.0, "sa_combat:electric_guitar", "none", "none", "sa_combat:leon_s_kennedy_jacket", "sa_combat:blue_jeans", "sa_combat:rpd_police_boots"))
            archetypes.put("arsonist", kit(3.0, "sa_combat:molotov", "sa_combat:fire_axe", "sa_combat:firefighter_helmet", "sa_combat:firefighter_jacket", "sa_combat:blue_jeans", "sa_combat:firefighter_boots"))
            archetypes.put("brute", kit(1.0, "sa_combat:sledgehammer", "none", "sa_combat:scrap_helmet", "sa_combat:scrap_chestplate", "sa_combat:firefighter_pants", "sa_combat:scrap_boots"))
            archetypes.put("soldier", kit(6.0, "sa_combat:combat_knife", "sa_combat:frag_grenade", "sa_combat:umbrella_corp_helmet", "sa_combat:black_tactical_vest", "sa_combat:umbrella_corp_pants", "sa_combat:umbrella_corp_boots"))
            archetypes.put("soldier_field", kit(10.0, "sa_combat:tactical_tomahawk", "sa_combat:first_aid_spray", "minecraft:chainmail_helmet", "minecraft:leather_chestplate{display:{color:4936480}}", "minecraft:leather_leggings{display:{color:4147740}}", "sa_combat:scrap_boots"))
            archetypes.put("officer", kit(2.0, "sa_core:classic_watch", "sa_core:cellphone", "sa_combat:rpd_police_hat", "sa_combat:umbrella_vest", "sa_combat:umbrella_corp_pants", "sa_combat:umbrella_corp_boots"))
            archetypes.put("mechanic", kit(8.0, "sa_core:wrench", "sa_combat:flashlight", "none", "sa_combat:green_t_shirt", "sa_combat:blue_jeans", "sa_combat:scrap_boots"))
            archetypes.put("road_worker", kit(8.0, "sa_core:crowbar", "sa_combat:stop_sign_shield", "sa_combat:firefighter_helmet", "sa_combat:firefighter_jacket", "sa_combat:blue_jeans", "sa_combat:firefighter_boots"))
            archetypes.put("office_worker", kit(10.0, "sa_core:cellphone", "sa_core:money_bundle", "none", "minecraft:leather_chestplate{display:{color:3027256}}", "minecraft:leather_leggings{display:{color:2303274}}", "minecraft:leather_boots{display:{color:1710618}}"))
            archetypes.put("survivor", kit(8.0, "sa_combat:hunting_knife", "sa_core:lunch_bag", "none", "sa_combat:leon_s_kennedy_jacket", "sa_combat:blue_jeans", "sa_combat:scrap_boots"))
            archetypes.put("lab_worker", kit(5.0, "sa_core:antiseptic", "sa_combat:blood_bag", "sa_combat:improvised_hazmat_helmet", "sa_combat:improvised_hazmat_suit", "sa_combat:improvised_hazmat_pants", "sa_combat:improvised_hazmat_boots"))
            

            archetypes["firefighter"]!!.held = arrayListOf(e("sa_combat:canned_beans", 0.10), e("sa_combat:flashlight", 0.10))
            archetypes["umbrella_trooper"]!!.held = arrayListOf(e("sa_combat:armor_plate_i", 0.12), e("sa_combat:bandage", 0.12))
            archetypes["operative"]!!.held = arrayListOf(e("sa_combat:flashlight", 0.12), e("sa_combat:bandage", 0.10))
            archetypes["rocker"]!!.held = arrayListOf(e("sa_combat:beer", 0.15), e("sa_combat:vodka", 0.08))
            archetypes["brute"]!!.held = arrayListOf(e("sa_combat:scrap_shield", 0.20))

            // Tables are checked top to bottom — specific structures first, big city shells last.
            weights.put("survivors_arsenal_community_structures:umbrella", table("umbrella_trooper", 25, "lab_worker", 30, "hazmat_worker", 20, "operative", 12, "medic", 8, "brute", 3))
            weights.put("survivors_arsenal_community_structures:quarantine", table("soldier", 30, "soldier_field", 25, "hazmat_worker", 15, "lab_worker", 8, "medic", 8, "officer", 4, "brute", 2))
            weights.put("survivors_arsenal_community_structures:watchtower", table("soldier_field", 40, "soldier", 20, "survivor", 15, "scavenger", 10, "officer", 3))
            weights.put("survivors_arsenal_community_structures:residental_house", table("civilian", 45, "office_worker", 15, "butcher", 8, "boxer", 4, "rocker", 4, "survivor", 10, "medic", 4))
            weights.put("the_lost_city_sa_extended:base_sa", table("soldier", 25, "soldier_field", 30, "officer", 6, "medic", 6, "paramedic", 4, "mechanic", 6, "riot_cop", 4, "hazmat_worker", 3, "brute", 2))
            weights.put("the_lost_city_sa_extended:garage", table("mechanic", 45, "scavenger", 15, "civilian", 15, "road_worker", 10, "survivor", 8, "arsonist", 3))
            weights.put("the_lost_city:post", table("soldier_field", 30, "soldier", 15, "police_officer", 10, "road_worker", 10, "civilian", 10, "officer", 3))
            weights.put("the_lost_city:tower", table("soldier_field", 25, "survivor", 15, "scavenger", 15, "soldier", 10, "civilian", 8))
            weights.put("the_lost_city:lighthouse", table("civilian", 30, "survivor", 20, "scavenger", 15, "firefighter", 8, "rookie_agent", 6))
            weights.put("the_lost_city:survivorscamp", table("survivor", 30, "scavenger", 25, "civilian", 15, "butcher", 8, "rookie_agent", 6, "brute", 1))
            weights.put("the_lost_city:roads", table("civilian", 25, "road_worker", 18, "mechanic", 10, "police_officer", 8, "survivor", 10, "scavenger", 8))
            weights.put("the_lost_city:rails", table("road_worker", 30, "mechanic", 15, "civilian", 15, "scavenger", 12, "hazmat_worker", 4))
            weights.put("the_lost_city:villages_city", table("civilian", 25, "butcher", 8, "mechanic", 6, "scavenger", 12, "survivor", 8, "rookie_agent", 4, "road_worker", 4, "firefighter", 3, "medic", 3, "boxer", 2))
            weights.put("the_lost_city:big_city_structure", table("civilian", 18, "office_worker", 16, "medic", 6, "paramedic", 5, "police_officer", 8, "riot_cop", 3, "firefighter", 4, "butcher", 4, "rocker", 3, "boxer", 3, "soldier", 3, "scavenger", 5))
            weights.put("the_lost_city:city", table("civilian", 20, "office_worker", 12, "medic", 6, "paramedic", 5, "police_officer", 6, "firefighter", 4, "butcher", 5, "mechanic", 4, "rocker", 2, "boxer", 3, "road_worker", 4, "rookie_agent", 3, "scavenger", 6, "soldier", 2))
            weights.put("the_lost_city:infinity_city", table("civilian", 18, "office_worker", 14, "police_officer", 8, "riot_cop", 4, "medic", 6, "paramedic", 5, "firefighter", 5, "soldier", 4, "hazmat_worker", 3, "brute", 1, "scavenger", 6))

            return root
        }
    }
}

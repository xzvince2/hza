package com.hanz.hza.archetype

class ArchetypeData {
    @JvmField
    var targetEntities: MutableList<String>? = ArrayList()
    @JvmField
    var archetypes: MutableMap<String, Archetype>? = LinkedHashMap()
    @JvmField
    var structureWeights: MutableMap<String, MutableMap<String, Double>?>? = LinkedHashMap()

    class Archetype {
        @JvmField
        var weight: Double = 1.0
        @JvmField
        var structures: MutableList<String>? = ArrayList()
        @JvmField
        var biomes: MutableList<String>? = ArrayList()
        @JvmField
        var structureMultiplier: Double = 4.0
        @JvmField
        var biomeMultiplier: Double = 2.0
        @JvmField
        var outfitChance: Double = 0.9
        @JvmField
        var fullOutfitChance: Double = 0.1
        @JvmField
        var sets: MutableList<MutableList<String>> = ArrayList()
        @JvmField
        var pieces: MutableList<Entry> = ArrayList()
        @JvmField
        var held: MutableList<Entry> = ArrayList()
        @JvmField
        var mainHand: String? = ""
        @JvmField
        var offHand: String? = ""
    }

    class Entry {
        @JvmField
        var item: String? = ""
        @JvmField
        var chance: Double = 0.1
        @JvmField
        var slot: String? = ""
    }
}

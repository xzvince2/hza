package com.hanz.hza.archetype;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ArchetypeData {
    public List<String> targetEntities = new ArrayList<>();
    public Map<String, Archetype> archetypes = new LinkedHashMap<>();
    public Map<String, Map<String, Double>> structureWeights = new LinkedHashMap<>();

    public static class Archetype {
        public double weight = 1.0;
        public List<String> structures = new ArrayList<>();
        public List<String> biomes = new ArrayList<>();
        public double structureMultiplier = 4.0;
        public double biomeMultiplier = 2.0;
        public double outfitChance = 0.9;
        public double fullOutfitChance = 0.1;
        public List<List<String>> sets = new ArrayList<>();
        public List<Entry> pieces = new ArrayList<>();
        public List<Entry> held = new ArrayList<>();
        public String mainHand = "";
        public String offHand = "";
    }

    public static class Entry {
        public String item = "";
        public double chance = 0.1;
        public String slot = "";
    }
}
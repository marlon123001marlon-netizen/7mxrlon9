package de.mxrlon;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Config {
    public static class Data {
        public Map<String, Float> dropped = new HashMap<>();
        public Map<String, Float> mainHand = new HashMap<>();
        public Map<String, Float> offHand = new HashMap<>();
        public Set<String> protectedItems = new HashSet<>();
        public Set<String> protectedGroups = new HashSet<>();
        public boolean protectAll = false;
        public boolean enabled = true;
        public boolean fast = true, fastShadows = true, fastSides = false, fast3d = true;
        public boolean invsee = true;
        public List<String> summary = new ArrayList<>(PVP);
        public List<Kit> kits = new ArrayList<>();
        public int activeKit = -1;
        public boolean snow = true;
        public int theme = 0;
        public int unlockKey = 81, unlockMods = 4;
        public List<Preset> presets = new ArrayList<>();
        public int activePreset = -1;
        public int stackKey = 81, stackMods = 6;
        public List<Macro> macros = new ArrayList<>();
        public int effect = 0;
        public Map<String, Float> sounds = new HashMap<>();
        public boolean blur = false;
        public int lootMode = 2;
        public float lootSize = 1f;
        public boolean compare = true, names = true, showZero = false, everyContainer = false;
        public float invAlpha = 0.9f, invScale = 1f;
        public float popSize = 1f, popX = 0f, popY = 0f, particleSize = 1f;
    }

    public static final List<String> GROUPS = List.of("sword", "pickaxe", "elytra", "end_crystal",
            "enchanted_golden_apple", "mace", "spear", "shulker_box");
    public static final List<String> PVP = List.of("totem_of_undying", "end_crystal", "mace", "spear",
            "wind_charge", "elytra", "firework_rocket", "obsidian", "golden_apple", "enchanted_golden_apple",
            "tnt", "flint_and_steel", "lever", "lava_bucket", "water_bucket", "ice");

    public static class Macro {
        public String text = "";
        public int key = -1, mods = 0;
    }

    public static class Preset {
        public String name;
        public List<String> items = new ArrayList<>();
        public Preset(String name) { this.name = name; }
    }

    /** Die gerade aktive InvSee-Liste: Standard (-1) oder ein eigenes Layout. */
    public static List<String> summaryList() {
        int i = data.activePreset;
        return i >= 0 && i < data.presets.size() ? data.presets.get(i).items : data.summary;
    }

    public static class Kit {
        public String name;
        public Map<String, JsonElement> slots = new HashMap<>();
        public Kit(String name) { this.name = name; }
    }

    public static Data data = new Data();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Logger LOG = LoggerFactory.getLogger("7mxrlon");
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("7mxrlon.json");

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            Data loaded = GSON.fromJson(Files.readString(FILE), Data.class);
            if (loaded != null) data = loaded;
        } catch (Exception e) {
            LOG.error("Config defekt, Sicherung wird angelegt", e);
            try {
                Files.copy(FILE, FILE.resolveSibling("7mxrlon.json.bak"), StandardCopyOption.REPLACE_EXISTING);
            } catch (Exception backup) {
                LOG.error("Sicherung fehlgeschlagen", backup);
            }
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(data));
        } catch (Exception e) {
            LOG.error("Config konnte nicht gespeichert werden", e);
        }
    }

    public static String summaryKey(String fullId) {
        String id = fullId.replace("minecraft:", "");
        if (id.endsWith("_spear")) return "spear";
        if (id.equals("packed_ice") || id.equals("blue_ice")) return "ice";
        return id;
    }

    public static String id(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    public static float scale(Map<String, Float> map, ItemStack stack) {
        if (!data.enabled || map.isEmpty() || stack.isEmpty()) return 1f;
        Float value = map.get(id(stack));
        return value == null ? 1f : Math.clamp(value, 0.1f, 5f);
    }

    public static boolean isProtected(ItemStack stack) {
        if (!data.enabled || stack.isEmpty()) return false;
        if (data.protectAll) return true;
        String id = id(stack);
        if (data.protectedItems.contains(id)) return true;
        for (String group : GROUPS) {
            if (!data.protectedGroups.contains(group)) continue;
            if (id.endsWith("_" + group) || id.endsWith(":" + group)) return true;
        }
        return false;
    }
}

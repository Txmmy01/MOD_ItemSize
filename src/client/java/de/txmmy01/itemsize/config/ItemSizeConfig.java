package de.txmmy01.itemsize.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ItemSizeConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = Path.of("config", "itemsize.json");
    private static final Map<String, Entry> ITEMS = new ConcurrentHashMap<>();
    private static volatile boolean enabled = true;

    private ItemSizeConfig() {}

    public static final class Entry {
        public float groesse;
        public boolean aktiviert;
        public Entry(float groesse, boolean aktiviert) {
            this.groesse = clamp(groesse);
            this.aktiviert = aktiviert;
        }
    }

    private static final class Data {
        boolean aktiviert = true;
        Map<String, Entry> items = new LinkedHashMap<>();
    }

    public static synchronized void load() {
        try {
            Files.createDirectories(FILE.getParent());
            if (!Files.exists(FILE)) {
                resetDefaults(false);
                save();
                return;
            }
            Data data = GSON.fromJson(Files.readString(FILE), Data.class);
            if (data == null) throw new JsonParseException("Leere Konfiguration");
            enabled = data.aktiviert;
            ITEMS.clear();
            if (data.items != null) data.items.forEach((id, entry) -> {
                if (id != null && entry != null && ResourceLocation.tryParse(id) != null)
                    ITEMS.put(id, new Entry(entry.groesse, entry.aktiviert));
            });
        } catch (IOException | JsonParseException exception) {
            System.err.println("[ItemSize] Config konnte nicht geladen werden: " + exception.getMessage());
            resetDefaults(false);
            save();
        }
    }

    public static synchronized void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Data data = new Data();
            data.aktiviert = enabled;
            data.items = new java.util.TreeMap<>(ITEMS);
            Files.writeString(FILE, GSON.toJson(data));
        } catch (IOException exception) {
            System.err.println("[ItemSize] Config konnte nicht gespeichert werden: " + exception.getMessage());
        }
    }

    public static synchronized void resetDefaults(boolean persist) {
        ITEMS.clear();
        ITEMS.put("minecraft:elytra", new Entry(5.0f, true));
        ITEMS.put("minecraft:totem_of_undying", new Entry(3.0f, true));
        ITEMS.put("minecraft:enchanted_golden_apple", new Entry(2.0f, true));
        ITEMS.put("minecraft:end_crystal", new Entry(4.0f, true));
        ITEMS.put("minecraft:netherite_ingot", new Entry(2.5f, true));
        enabled = true;
        if (persist) save();
    }

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean value) { enabled = value; save(); }

    public static float getScale(Item item) {
        if (!enabled) return 1.0f;
        Entry entry = ITEMS.get(BuiltInRegistries.ITEM.getKey(item).toString());
        return entry != null && entry.aktiviert ? clamp(entry.groesse) : 1.0f;
    }

    public static synchronized Map<String, Entry> entries() {
        return new java.util.TreeMap<>(ITEMS);
    }

    public static synchronized void put(String id, float scale) {
        if (ResourceLocation.tryParse(id) == null) return;
        ITEMS.put(id, new Entry(scale, true));
        save();
    }

    public static synchronized void setScale(String id, float scale) {
        Entry entry = ITEMS.get(id);
        if (entry != null) { entry.groesse = clamp(scale); save(); }
    }

    public static synchronized void setItemEnabled(String id, boolean value) {
        Entry entry = ITEMS.get(id);
        if (entry != null) { entry.aktiviert = value; save(); }
    }

    public static synchronized void remove(String id) { ITEMS.remove(id); save(); }

    public static String idOf(Item item) { return BuiltInRegistries.ITEM.getKey(item).toString(); }

    public static ItemStack icon(String id) {
        ResourceLocation key = ResourceLocation.tryParse(id);
        if (key == null) return ItemStack.EMPTY;
        Item item = BuiltInRegistries.ITEM.get(key);
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }

    public static float clamp(float value) {
        return Float.isFinite(value) ? Math.max(0.5f, Math.min(5.0f, value)) : 1.0f;
    }
}

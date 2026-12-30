package com.example.homeswarps;

import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class WarpManager {

    private final JavaPlugin plugin;
    private final Map<String, Location> warps = new HashMap<>();

    public WarpManager(JavaPlugin plugin) {
        this.plugin = plugin;
        load();
    }

    public void setWarp(String name, Location loc) {
        warps.put(name.toLowerCase(), loc);
        save();
    }

    public boolean delWarp(String name) {
        boolean removed = warps.remove(name.toLowerCase()) != null;
        if (removed) save();
        return removed;
    }

    public Location getWarp(String name) {
        return warps.get(name.toLowerCase());
    }

    public Set<String> listWarps() {
        return Collections.unmodifiableSet(warps.keySet());
    }

    private void load() {
        FileConfiguration cfg = plugin.getConfig();
        if (!cfg.contains("warps")) return;
        for (String name : cfg.getConfigurationSection("warps").getKeys(false)) {
            Location loc = cfg.getLocation("warps." + name);
            if (loc != null) warps.put(name, loc);
        }
    }

    public void save() {
        FileConfiguration cfg = plugin.getConfig();
        cfg.set("warps", null);
        warps.forEach((name, loc) -> cfg.set("warps." + name, loc));
        plugin.saveConfig();
    }
}

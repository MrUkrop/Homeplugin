package com.example.homeswarps;

import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public class HomeManager {

    private final JavaPlugin plugin;
    private final Map<UUID, Map<String, Location>> homes = new HashMap<>();

    public HomeManager(JavaPlugin plugin) {
        this.plugin = plugin;
        load();
    }

    /** Лимит домов для игрока. -1 = без лимита. */
    public int getLimit(Player player) {
        if (player.hasPermission("homeswarps.limit.unlimited")) return -1;
        for (int i = 6; i >= 1; i--) {
            if (player.hasPermission("homeswarps.limit." + i)) return i;
        }
        return 1;
    }

    /** Есть ли уже дом с таким именем у игрока. */
    public boolean hasHome(Player player, String name) {
        Map<String, Location> map = homes.get(player.getUniqueId());
        return map != null && map.containsKey(name.toLowerCase());
    }

    /**
     * Проверка: можно ли установить дом с этим именем.
     * true — если дом уже существует (перезапись) ИЛИ лимит не достигнут.
     */
    public boolean canSetHome(Player player, String name) {
        if (hasHome(player, name)) return true;
        int limit = getLimit(player);
        if (limit == -1) return true;
        return getHomeCount(player) < limit;
    }

    /** Сохраняет дом (без проверки лимита — проверка в команде). */
    public void setHome(Player player, String name) {
        homes.computeIfAbsent(player.getUniqueId(), k -> new HashMap<>())
             .put(name.toLowerCase(), player.getLocation());
        save();
    }

    public boolean delHome(Player player, String name) {
        Map<String, Location> map = homes.get(player.getUniqueId());
        if (map == null) return false;
        boolean removed = map.remove(name.toLowerCase()) != null;
        if (removed) save();
        return removed;
    }

    public Location getHome(Player player, String name) {
        Map<String, Location> map = homes.get(player.getUniqueId());
        return map == null ? null : map.get(name.toLowerCase());
    }

    public Set<String> listHomes(Player player) {
        Map<String, Location> map = homes.get(player.getUniqueId());
        return map == null ? Collections.emptySet() : map.keySet();
    }

    public int getHomeCount(Player player) {
        Map<String, Location> map = homes.get(player.getUniqueId());
        return map == null ? 0 : map.size();
    }

    private void load() {
        FileConfiguration cfg = plugin.getConfig();
        if (!cfg.contains("homes")) return;
        for (String uuidStr : cfg.getConfigurationSection("homes").getKeys(false)) {
            UUID uuid = UUID.fromString(uuidStr);
            Map<String, Location> map = new HashMap<>();
            for (String homeName : cfg.getConfigurationSection("homes." + uuidStr).getKeys(false)) {
                Location loc = cfg.getLocation("homes." + uuidStr + "." + homeName);
                if (loc != null) map.put(homeName, loc);
            }
            homes.put(uuid, map);
        }
    }

    public void save() {
        FileConfiguration cfg = plugin.getConfig();
        cfg.set("homes", null);
        for (Map.Entry<UUID, Map<String, Location>> e : homes.entrySet()) {
            for (Map.Entry<String, Location> h : e.getValue().entrySet()) {
                cfg.set("homes." + e.getKey() + "." + h.getKey(), h.getValue());
            }
        }
        plugin.saveConfig();
    }
}

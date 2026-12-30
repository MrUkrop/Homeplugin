package com.example.homeswarps;

import com.example.homeswarps.commands.*;
import org.bukkit.plugin.java.JavaPlugin;

public final class HomesWarps extends JavaPlugin {

    private HomeManager homeManager;
    private WarpManager warpManager;
    private TeleportManager teleportManager;

    @Override
    public void onEnable() {
        homeManager = new HomeManager(this);
        warpManager = new WarpManager(this);
        teleportManager = new TeleportManager(this);

        getCommand("sethome").setExecutor(new SetHomeCommand(homeManager));
        getCommand("delhome").setExecutor(new DelHomeCommand(homeManager));
        getCommand("home").setExecutor(new HomeCommand(homeManager, teleportManager));

        getCommand("setwarp").setExecutor(new SetWarpCommand(warpManager));
        getCommand("delwarp").setExecutor(new DelWarpCommand(warpManager));
        getCommand("warp").setExecutor(new WarpCommand(warpManager, teleportManager));

        getServer().getPluginManager().registerEvents(new TeleportListener(teleportManager), this);

        getLogger().info("HomesWarps включён!");
    }

    @Override
    public void onDisable() {
        teleportManager.cancelAll();
        homeManager.save();
        warpManager.save();
        getLogger().info("HomesWarps выключен!");
    }
}

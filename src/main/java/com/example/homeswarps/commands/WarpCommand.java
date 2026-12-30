package com.example.homeswarps.commands;

import com.example.homeswarps.TeleportManager;
import com.example.homeswarps.WarpManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class WarpCommand implements CommandExecutor {

    private final WarpManager manager;
    private final TeleportManager teleportManager;
    private static final int DELAY_SECONDS = 5;

    public WarpCommand(WarpManager manager, TeleportManager teleportManager) {
        this.manager = manager;
        this.teleportManager = teleportManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Только для игроков!");
            return true;
        }

        if (args.length == 0) {
            var names = manager.listWarps();
            if (names.isEmpty()) {
                player.sendMessage(Component.text("Варпы не установлены.")
                        .color(NamedTextColor.RED));
                return true;
            }
            player.sendMessage(Component.text("Доступные варпы: ")
                    .color(NamedTextColor.GOLD)
                    .append(Component.text(String.join(", ", names)).color(NamedTextColor.WHITE)));
            return true;
        }

        String name = args[0];
        Location loc = manager.getWarp(name);
        if (loc == null) {
            player.sendMessage(Component.text("Варп '" + name + "' не найден. ")
                    .color(NamedTextColor.RED)
                    .append(Component.text("Доступные: " + String.join(", ", manager.listWarps()))
                            .color(NamedTextColor.GRAY)));
            return true;
        }

        teleportManager.startTeleport(player, loc, "варпу '" + name + "'", DELAY_SECONDS);
        return true;
    }
}

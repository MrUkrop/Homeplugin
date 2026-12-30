package com.example.homeswarps.commands;

import com.example.homeswarps.HomeManager;
import com.example.homeswarps.TeleportManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class HomeCommand implements CommandExecutor {

    private final HomeManager manager;
    private final TeleportManager teleportManager;
    private static final int DELAY_SECONDS = 5;

    public HomeCommand(HomeManager manager, TeleportManager teleportManager) {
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
            var names = manager.listHomes(player);
            if (names.isEmpty()) {
                player.sendMessage(Component.text("У вас нет домов.").color(NamedTextColor.RED));
                return true;
            }
            int limit = manager.getLimit(player);
            String limitStr = limit == -1 ? "∞" : String.valueOf(limit);
            player.sendMessage(Component.text("Ваши дома (" + names.size() + "/" + limitStr + "): ")
                    .color(NamedTextColor.GOLD)
                    .append(Component.text(String.join(", ", names)).color(NamedTextColor.WHITE)));
            return true;
        }

        String name = args[0];
        Location loc = manager.getHome(player, name);
        if (loc == null) {
            player.sendMessage(Component.text("Дом '" + name + "' не найден.")
                    .color(NamedTextColor.RED));
            return true;
        }

        teleportManager.startTeleport(player, loc, "дому '" + name + "'", DELAY_SECONDS);
        return true;
    }
}

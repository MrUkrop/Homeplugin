package com.example.homeswarps.commands;

import com.example.homeswarps.HomeManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class DelHomeCommand implements CommandExecutor {

    private final HomeManager manager;

    public DelHomeCommand(HomeManager manager) {
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Только для игроков!");
            return true;
        }
        if (args.length == 0) {
            player.sendMessage(Component.text("Использование: /delhome <имя>")
                    .color(NamedTextColor.RED));
            return true;
        }
        if (manager.delHome(player, args[0])) {
            int limit = manager.getLimit(player);
            String limitStr = limit == -1 ? "∞" : String.valueOf(limit);
            player.sendMessage(Component.text("Дом '" + args[0] + "' удалён. ")
                    .color(NamedTextColor.GREEN)
                    .append(Component.text("(" + manager.getHomeCount(player) + "/" + limitStr + ")")
                            .color(NamedTextColor.GRAY)));
        } else {
            player.sendMessage(Component.text("Дом '" + args[0] + "' не найден.")
                    .color(NamedTextColor.RED));
        }
        return true;
    }
}

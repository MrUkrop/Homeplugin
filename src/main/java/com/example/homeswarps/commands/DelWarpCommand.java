package com.example.homeswarps.commands;

import com.example.homeswarps.WarpManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class DelWarpCommand implements CommandExecutor {

    private final WarpManager manager;

    public DelWarpCommand(WarpManager manager) {
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("homeswarps.admin")) {
            sender.sendMessage(Component.text("Только для операторов!").color(NamedTextColor.RED));
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage(Component.text("Использование: /delwarp <имя>")
                    .color(NamedTextColor.RED));
            return true;
        }
        if (manager.delWarp(args[0])) {
            sender.sendMessage(Component.text("Варп '" + args[0] + "' удалён.")
                    .color(NamedTextColor.GREEN));
        } else {
            sender.sendMessage(Component.text("Варп '" + args[0] + "' не найден.")
                    .color(NamedTextColor.RED));
        }
        return true;
    }
}

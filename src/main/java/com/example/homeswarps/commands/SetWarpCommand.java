package com.example.homeswarps.commands;

import com.example.homeswarps.WarpManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SetWarpCommand implements CommandExecutor {

    private final WarpManager manager;

    public SetWarpCommand(WarpManager manager) {
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("homeswarps.admin")) {
            sender.sendMessage(Component.text("Только для операторов!").color(NamedTextColor.RED));
            return true;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Только для игроков!");
            return true;
        }
        if (args.length == 0) {
            player.sendMessage(Component.text("Использование: /setwarp <имя>")
                    .color(NamedTextColor.RED));
            return true;
        }
        manager.setWarp(args[0], player.getLocation());
        player.sendMessage(Component.text("Варп '" + args[0] + "' установлен.")
                .color(NamedTextColor.GREEN));
        return true;
    }
}

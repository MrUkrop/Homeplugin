package com.example.homeswarps.commands;

import com.example.homeswarps.HomeManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SetHomeCommand implements CommandExecutor {

    private final HomeManager manager;

    public SetHomeCommand(HomeManager manager) {
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Только для игроков!");
            return true;
        }
        if (args.length == 0) {
            player.sendMessage(Component.text("Использование: /sethome <имя>")
                    .color(NamedTextColor.RED));
            return true;
        }

        String name = args[0];

        // ЕДИНСТВЕННАЯ проверка лимита — здесь
        if (!manager.canSetHome(player, name)) {
            int limit = manager.getLimit(player);
            player.sendMessage(Component.text("Лимит домов достигнут (" + limit + "/" + limit + "). "
                    + "Удалите дом через /delhome <имя> или улучшите ранг.")
                    .color(NamedTextColor.RED));
            return true;
        }

        boolean isRewrite = manager.hasHome(player, name);
        manager.setHome(player, name);

        int limit = manager.getLimit(player);
        int count = manager.getHomeCount(player);
        String limitStr = limit == -1 ? "∞" : String.valueOf(limit);

        if (isRewrite) {
            player.sendMessage(Component.text("Дом '" + name + "' обновлён. ")
                    .color(NamedTextColor.GREEN)
                    .append(Component.text("(" + count + "/" + limitStr + ")")
                            .color(NamedTextColor.GRAY)));
        } else {
            player.sendMessage(Component.text("Дом '" + name + "' установлен. ")
                    .color(NamedTextColor.GREEN)
                    .append(Component.text("(" + count + "/" + limitStr + ")")
                            .color(NamedTextColor.GRAY)));
        }
        return true;
    }
}

package com.example.homeswarps;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

public class TeleportListener implements Listener {

    private final TeleportManager teleportManager;

    public TeleportListener(TeleportManager teleportManager) {
        this.teleportManager = teleportManager;
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (teleportManager.isTeleporting(player.getUniqueId())) {
            teleportManager.cancel(player.getUniqueId(), player, false);
            player.sendMessage(Component.text("Телепорт отменён — вы получили урон.")
                    .color(NamedTextColor.RED));
            player.sendActionBar(Component.empty());
        }
    }
}

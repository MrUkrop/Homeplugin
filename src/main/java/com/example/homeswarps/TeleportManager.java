package com.example.homeswarps;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TeleportManager {

    private final JavaPlugin plugin;
    private final Map<UUID, BukkitTask> tasks = new HashMap<>();
    private final Map<UUID, BossBar> bars = new HashMap<>();

    public TeleportManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Запускает телепорт с задержкой.
     * Игрок МОЖЕТ двигаться во время отсчёта.
     * Отмена — только при уроне / выходе / выключении плагина.
     */
    public void startTeleport(Player player, Location target, String label, int seconds) {
        UUID uuid = player.getUniqueId();

        // Если уже идёт телепорт — отменяем предыдущий
        cancel(uuid, player, false);

        // Если игрок уже стоит в целевой точке — телепорт не нужен
        if (player.getLocation().equals(target)) {
            player.sendMessage(Component.text("Вы уже находитесь здесь.").color(NamedTextColor.YELLOW));
            return;
        }

        // BossBar — полоса сверху, которая уменьшается
        BossBar bar = Bukkit.createBossBar(
                "Телепорт к " + label + " через " + seconds + "с...",
                BarColor.GREEN,
                BarStyle.SOLID
        );
        bar.setProgress(1.0);
        bar.addPlayer(player);
        bars.put(uuid, bar);

        final int totalTicks = seconds * 20;
        final long startTime = System.currentTimeMillis();

        BukkitTask task = new BukkitRunnable() {
            @Override
            public void run() {
                if (!player.isOnline()) {
                    TeleportManager.this.cancel(uuid, player, false);
                    return;
                }

                long elapsed = System.currentTimeMillis() - startTime;
                double progress = 1.0 - ((double) elapsed / (totalTicks * 50.0));
                progress = Math.max(0.0, Math.min(1.0, progress));

                bar.setProgress(progress);

                double remaining = (totalTicks * 50.0 - elapsed) / 1000.0;
                String text = "Телепорт к " + label + " через "
                        + String.format("%.1f", Math.max(0, remaining)) + "с...";
                bar.setTitle(text);
                player.sendActionBar(Component.text(text).color(NamedTextColor.GOLD));

                if (progress <= 0.0) {
                    TeleportManager.this.cancel(uuid, player, false);
                    player.teleport(target);
                    player.sendMessage(Component.text("Телепорт к " + label + " выполнен!")
                            .color(NamedTextColor.GREEN));
                    this.cancel();
                }
            }
        }.runTaskTimer(plugin, 0L, 2L);

        tasks.put(uuid, task);
    }

    /** Отменить телепорт. notify=true — сообщить игроку причину. */
    public void cancel(UUID uuid, Player player, boolean notify) {
        BukkitTask task = tasks.remove(uuid);
        if (task != null) {
            task.cancel();
        }
        BossBar bar = bars.remove(uuid);
        if (bar != null) {
            bar.removeAll();
        }
        if (notify && player != null) {
            player.sendMessage(Component.text("Телепорт отменён.").color(NamedTextColor.RED));
            player.sendActionBar(Component.empty());
        }
    }

    /** Есть ли активный телепорт у игрока. */
    public boolean isTeleporting(UUID uuid) {
        return tasks.containsKey(uuid);
    }

    /** Отменить все телепорты (при выключении плагина). */
    public void cancelAll() {
        tasks.values().forEach(BukkitTask::cancel);
        tasks.clear();
        bars.values().forEach(BossBar::removeAll);
        bars.clear();
    }
}

package ru.themixray.voxellogs.listeners;

import org.black_ixx.playerpoints.PlayerPoints;
import org.black_ixx.playerpoints.event.PlayerPointsChangeEvent;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.voxellogs.VoxelLogs;
import ru.themixray.voxellogs.storage.log.CoinsLog;
import ru.themixray.voxellogs.storage.log.MessageLog;

import java.util.Date;

import static ru.themixray.voxellogs.listeners.PunishmentListener.getPlayer;

public class MessagesListener implements Listener {
    public MessagesListener() {
        Bukkit.getPluginManager().registerEvents(this, VoxelLogs.getInstance());
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        new BukkitRunnable() {
            public void run() {
                VoxelLogs.getInstance().getPlayerLogs(event.getPlayer().getName()).addLog(
                    new MessageLog(
                        new Date(),
                        event.getMessage()
                    ));
            }
        }.runTask(VoxelLogs.getInstance());
    }
}

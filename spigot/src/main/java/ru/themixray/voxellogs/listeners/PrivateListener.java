package ru.themixray.voxellogs.listeners;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.scheduler.BukkitRunnable;
import ru.ruscreat.cdchunkprivate.api.events.PrivateStatusEvent;
import ru.themixray.voxellogs.VoxelLogs;
import ru.themixray.voxellogs.storage.log.MessageLog;
import ru.themixray.voxellogs.storage.log.PrivatesLog;

import java.util.Date;

public class PrivateListener implements Listener {
    public PrivateListener() {
        Bukkit.getPluginManager().registerEvents(this, VoxelLogs.getInstance());
    }

    @EventHandler
    public void onPrivateStatus(PrivateStatusEvent event) {
        new BukkitRunnable() {
            public void run() {
                VoxelLogs.getInstance().getPlayerLogs(event.getPlayer().getName()).addLog(
                    new PrivatesLog(
                        new Date(),
                        switch (event.getStatus()) {
                            case CREATED -> "создание";
                            case REMOVED -> "уничтожение";
                            case SOLD -> "продажа";
                            case BOUGHT -> "приобретение";
                            case MOVED -> "перемещение";
                        },
                        event.getLocation().toVector(),
                        event.getRemaining(),
                        event.getExtra()
                    ));
            }
        }.runTask(VoxelLogs.getInstance());
    }
}

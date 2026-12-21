package ru.themixray.voxellogs.listeners;

import fr.mrtigreroux.tigerreports.events.NewReportEvent;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerCommandSendEvent;
import ru.themixray.voxellogs.VoxelLogs;
import ru.themixray.voxellogs.storage.log.PunishmentLog;
import ru.themixray.voxellogs.storage.log.ReportLog;

import java.util.*;

import static ru.themixray.voxellogs.listeners.PunishmentListener.getPlayer;

public class ReportsListener implements Listener {
    public ReportsListener() {
        Bukkit.getPluginManager().registerEvents(this, VoxelLogs.getInstance());
    }

    @EventHandler
    public void onCommand(NewReportEvent event) {
        VoxelLogs.getInstance().getPlayerLogs(getPlayer(UUID.fromString(event.getReport().getReporterUniqueId())).getName()).
                addLog(new ReportLog(new Date(), getPlayer((UUID.fromString(event.getReport().getReportedUniqueId()))).getName()));
    }
}

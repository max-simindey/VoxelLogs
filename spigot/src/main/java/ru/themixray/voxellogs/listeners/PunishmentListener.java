package ru.themixray.voxellogs.listeners;

import me.leoko.advancedban.bukkit.event.PunishmentEvent;
import me.leoko.advancedban.bukkit.event.RevokePunishmentEvent;
import me.leoko.advancedban.utils.PunishmentType;
import net.luckperms.api.LuckPermsProvider;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import ru.themixray.voxellogs.VoxelLogs;
import ru.themixray.voxellogs.storage.log.PunishmentLog;
import ru.themixray.voxellogs.storage.log.ReportLog;

import java.util.Date;
import java.util.Optional;
import java.util.UUID;

public class PunishmentListener implements Listener {
    public PunishmentListener() {
        Bukkit.getPluginManager().registerEvents(this, VoxelLogs.getInstance());
    }

    public static OfflinePlayer getPlayer(UUID uuid) {
        return Optional.ofNullable(Bukkit.getOfflinePlayer(uuid)).orElseGet(() -> Bukkit.getPlayer(uuid));
    }

    public static OfflinePlayer getPlayer(String name) {
        return Optional.ofNullable(Bukkit.getOfflinePlayer(name)).orElseGet(() -> Bukkit.getPlayer(name));
    }

    @EventHandler
    public void onPunishment(PunishmentEvent event) {
        VoxelLogs.getInstance().getPlayerLogs(event.getPunishment().getName()).addLog(
            new PunishmentLog(
                event.getPunishment().getType(),
                new Date(),
                false,
                event.getPunishment().getReason(),
                event.getPunishment().getOperator(),
                Optional.ofNullable(Bukkit.getPlayer(event.getPunishment().getOperator()))
                        .map(o -> LuckPermsProvider.get().getPlayerAdapter(Player.class).getUser(o)
                                .getCachedData().getMetaData().getPrefix()).orElse(""),
                Optional.ofNullable(Bukkit.getPlayer(event.getPunishment().getOperator()))
                        .map(o -> LuckPermsProvider.get().getPlayerAdapter(Player.class).getUser(o)
                                .getCachedData().getMetaData().getSuffix()).orElse("")
            ));
    }

    @EventHandler
    public void onRevokePunishment(RevokePunishmentEvent event) {
        VoxelLogs.getInstance().getPlayerLogs(event.getPunishment().getName()).addLog(
                new PunishmentLog(
                        event.getPunishment().getType(),
                        new Date(),
                        true,
                        event.getPunishment().getReason(),
                        event.getPunishment().getOperator(),
                        Optional.ofNullable(Bukkit.getPlayer(event.getPunishment().getOperator()))
                                .map(o -> LuckPermsProvider.get().getPlayerAdapter(Player.class).getUser(o)
                                        .getCachedData().getMetaData().getPrefix()).orElse(""),
                        Optional.ofNullable(Bukkit.getPlayer(event.getPunishment().getOperator()))
                                .map(o -> LuckPermsProvider.get().getPlayerAdapter(Player.class).getUser(o)
                                        .getCachedData().getMetaData().getSuffix()).orElse("")
                ));
    }
}

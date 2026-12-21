package ru.themixray.voxellogs.listeners;

import net.ess3.api.events.UserBalanceUpdateEvent;
import net.essentialsx.api.v2.events.TransactionEvent;
import net.milkbowl.vault.economy.Economy;
import org.apache.commons.lang3.tuple.Triple;
import org.black_ixx.playerpoints.PlayerPoints;
import org.black_ixx.playerpoints.PlayerPointsAPI;
import org.black_ixx.playerpoints.event.PlayerPointsChangeEvent;
import org.black_ixx.playerpoints.event.PlayerPointsEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.voxellogs.VoxelLogs;
import ru.themixray.voxellogs.storage.LogType;
import ru.themixray.voxellogs.storage.log.CoinsLog;
import ru.themixray.voxellogs.storage.log.PunishmentLog;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.bukkit.Bukkit.getServer;
import static ru.themixray.voxellogs.listeners.PunishmentListener.getPlayer;

public class PlayerPointsListener implements Listener {
    public Map<Integer, String> transactions;

    public PlayerPointsListener() {
        Bukkit.getPluginManager().registerEvents(this, VoxelLogs.getInstance());

        transactions = new HashMap<>();
    }

    @EventHandler
    public void onPoints(PlayerPointsChangeEvent event) {
        String name = getPlayer(event.getPlayerId()).getName();
        Integer change = event.getChange();

        String trader;

        if (change < 0) {
            trader = "?";
            transactions.put(-change, name);
            new BukkitRunnable() {
                public void run() {
                    transactions.remove(-change);
                }
            }.runTaskLater(VoxelLogs.getInstance(), 10);
        } else if (transactions.containsKey(change)) {
            trader = transactions.get(change);
            transactions.remove(change);
            VoxelLogs.getInstance().getPlayerLogs(trader).getLogs()
                    .stream()
                    .filter(o -> o.getType() == LogType.POINTS)
                    .map(o -> (CoinsLog) o)
                    .filter(o -> o.points() && o.added() < 0 && o.trader().equals("?"))
                    .findFirst()
                    .ifPresent(o -> o.trader = name);
        } else {
            trader = "CONSOLE";
        }

        VoxelLogs.getInstance().getPlayerLogs(name).addLog(
            new CoinsLog(
                new Date(),
                event.getChange(),
                PlayerPoints.getInstance().getAPI().look(event.getPlayerId())+event.getChange(),
                "?",
                trader,
                true
            ));
    }
}

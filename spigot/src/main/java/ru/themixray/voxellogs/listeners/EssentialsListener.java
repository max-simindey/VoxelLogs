package ru.themixray.voxellogs.listeners;

import net.ess3.api.events.UserBalanceUpdateEvent;
import net.essentialsx.api.v2.events.TransactionEvent;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.voxellogs.VoxelLogs;
import ru.themixray.voxellogs.storage.log.CoinsLog;

import java.util.Date;
import java.util.HashMap;
import net.milkbowl.vault.economy.Economy;

import static org.bukkit.Bukkit.getServer;
import static ru.themixray.voxellogs.listeners.PunishmentListener.getPlayer;

public class EssentialsListener implements Listener {
    private Economy economy;

    public EssentialsListener() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            return;
        }
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return;
        }
        economy = rsp.getProvider();

        Bukkit.getPluginManager().registerEvents(this, VoxelLogs.getInstance());
    }

    @EventHandler
    public void onDeposit(UserBalanceUpdateEvent event) {
        if (event.getCause() == UserBalanceUpdateEvent.Cause.COMMAND_PAY) return;
        VoxelLogs.getInstance().getPlayerLogs(event.getPlayer().getName()).addLog(
            new CoinsLog(
                new Date(),
                event.getNewBalance().add(event.getOldBalance().negate()).doubleValue(),
                event.getNewBalance().doubleValue(),
                "?",
                event.getCause().name().toLowerCase(),
                false
            )
        );
    }

    @EventHandler
    public void onDeposit(TransactionEvent event) {
        VoxelLogs.getInstance().getPlayerLogs(event.getRequester().getSender().getName()).addLog(
            new CoinsLog(
                new Date(),
                event.getAmount().negate().doubleValue(),
                economy.getBalance(event.getRequester().getPlayer()),
                event.getTarget().getName(),
                "command_pay",
                false
            )
        );
        VoxelLogs.getInstance().getPlayerLogs(event.getTarget().getName()).addLog(
            new CoinsLog(
                new Date(),
                event.getAmount().doubleValue(),
                economy.getBalance(getPlayer(event.getTarget().getName())),
                event.getRequester().getSender().getName(),
                "command_pay",
                false
            )
        );
    }
}

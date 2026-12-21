package ru.themixray.voxellogs;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.voxellogs.command.VoxelLogsCommand;
import ru.themixray.voxellogs.listeners.*;
import ru.themixray.voxellogs.storage.LogsStorage;
import ru.themixray.voxellogs.storage.PlayerLogs;
import ru.themixray.voxellogs.util.UnrealConfig;

import java.util.List;
import java.util.Optional;

@Getter
public final class VoxelLogs extends JavaPlugin {

    @Getter
    private static VoxelLogs instance;

    private UnrealConfig unrealConfig;
    private LogsStorage storage;

    @Override
    public void onEnable() {
        instance = this;

        unrealConfig = new UnrealConfig(this, "config.yml");
        storage = new LogsStorage(this, "storage.lock");

        Config.loadConfig(unrealConfig);

        new EssentialsListener();
        new LuckPermsListener();
        new MessagesListener();
        new PlayerPointsListener();
        new PunishmentListener();
        new AuthListener();
        new PrivateListener();
        new VoxelLogsCommand();
        new ReportsListener();

        new BukkitRunnable() {
            public void run() {
                storage.save();
            }
        }.runTaskTimer(this, 20, Config.SAVE_SCHEDULER * 20L);
    }

    @Override
    public void onDisable() {
        storage.save();
    }

    public boolean hasPlayerLogs(String name) {
        return storage.stream().filter(o -> o.getPlayer() != null).anyMatch(o -> o.getPlayer().equals(name));
    }

    public PlayerLogs getPlayerLogs(String name) {
        return storage.stream()
                .filter(o -> o.getPlayer() != null)
                .filter(o -> o.getPlayer().equals(name))
                .findFirst()
                .orElseGet(() -> {
            PlayerLogs logs = new PlayerLogs(name, List.of());
            storage.add(logs);
            return logs;
        });
    }
}

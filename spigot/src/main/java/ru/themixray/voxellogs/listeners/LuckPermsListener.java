package ru.themixray.voxellogs.listeners;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.event.user.UserDataRecalculateEvent;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;
import ru.themixray.voxellogs.VoxelLogs;
import ru.themixray.voxellogs.storage.LogType;
import ru.themixray.voxellogs.storage.PlayerLogs;
import ru.themixray.voxellogs.storage.log.LuckPermsLog;

import java.util.Date;
import java.util.Optional;

import static ru.themixray.voxellogs.listeners.PunishmentListener.getPlayer;

public class LuckPermsListener {
    public LuckPermsListener() {
        RegisteredServiceProvider<LuckPerms> provider = Bukkit.getServicesManager().getRegistration(LuckPerms.class);
        if (provider != null) {
            LuckPerms api = provider.getProvider();
            api.getEventBus().subscribe(UserDataRecalculateEvent.class, this::onGroupChange);
        }
    }

    public void onGroupChange(UserDataRecalculateEvent event) {
        String to_group = event.getUser().getPrimaryGroup();

        String player_name = getPlayer(event.getUser().getUniqueId()).getName();

        PlayerLogs logs = VoxelLogs.getInstance().getPlayerLogs(player_name);

        Optional<String> last_group_change = logs.getLogs().stream()
            .filter(o -> o.getType().equals(LogType.LUCKPERMS))
            .map(o -> (LuckPermsLog)o)
            .findFirst()
            .filter(o -> !o.revoke())
            .map(LuckPermsLog::group);

        if (last_group_change.isPresent()) {
            String last_group = last_group_change.get();

            if (last_group.equals(to_group)) return;
            if (!last_group.equals("default") && !logs.getLogs().stream().filter(o -> o.getType().equals(LogType.LUCKPERMS)).findFirst()
                    .map(o -> ((LuckPermsLog)o).revoke() && ((LuckPermsLog)o).group().equals(last_group)).orElse(false)) {
                logs.addLog(
                    new LuckPermsLog(
                        new Date(),
                        true,
                        last_group
                    ));
            }
        }

        if (!to_group.equals("default")) {
            logs.addLog(
                new LuckPermsLog(
                    new Date(),
                    false,
                    to_group
                ));
        }
    }
}

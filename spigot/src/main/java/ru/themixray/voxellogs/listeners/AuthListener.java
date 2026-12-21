package ru.themixray.voxellogs.listeners;

import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteStreams;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.voxellogs.VoxelLogs;
import ru.themixray.voxellogs.storage.log.CoinsLog;
import ru.themixray.voxellogs.storage.log.MessageLog;
import ru.themixray.voxellogs.storage.log.PasswordLog;
import ru.themixray.voxellogs.storage.log.VkLinkLog;
import ru.themixray.voxellogs.util.SocketMessaging;

import java.util.Date;
import java.util.List;

import static org.bukkit.Bukkit.getServer;

public class AuthListener extends SocketMessaging {
    public AuthListener() {
        super(SocketMessaging.SERVER_PORT);
    }

    @Override
    public String onRecv(List<String> msg) {
        if (!msg.get(0).equals(SocketMessaging.PASSWORD)) return "";

        String message_type = msg.get(1);
        String player = msg.get(2);

        if (message_type.equals("change_password")) {
            VoxelLogs.getInstance().getPlayerLogs(player).addLog(new PasswordLog(new Date()));
        } else if (message_type.equals("link_vk")) {
            VoxelLogs.getInstance().getPlayerLogs(player).addLog(
                new VkLinkLog(
                    new Date(),
                    msg.get(3).equals("1"),
                    msg.get(4)
                )
            );
        }
        return "ok";
    }
}

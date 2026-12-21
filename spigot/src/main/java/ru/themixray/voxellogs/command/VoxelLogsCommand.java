package ru.themixray.voxellogs.command;

import net.kyori.adventure.Adventure;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;
import ru.themixray.voxellogs.Config;
import ru.themixray.voxellogs.VoxelLogs;
import ru.themixray.voxellogs.storage.Log;
import ru.themixray.voxellogs.storage.LogType;
import ru.themixray.voxellogs.storage.PlayerLogs;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class VoxelLogsCommand implements CommandExecutor, TabCompleter {
    public VoxelLogsCommand() {
        PluginCommand command = VoxelLogs.getInstance().getCommand("voxellogs");
        command.setTabCompleter(this);
        command.setExecutor(this);
    }

    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        if (!(sender instanceof Player player)) return List.of();

        return switch (args.length) {
            case 1 -> player.getWorld().getPlayers().stream().map(HumanEntity::getName).toList();
            case 2 -> Arrays.stream(LogType.values()).map(o -> o.name().toLowerCase()).toList();
            default -> List.of();
        };
    }

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            String name = args[0];
            int page = 0;
            LogType type = null;

            if (args.length == 2) {
                try {
                    type = LogType.valueOf(args[1].toUpperCase());
                } catch (IllegalArgumentException exc) {
                    page = Integer.parseInt(args[1]);
                }
            } else if (args.length == 3) {
                type = LogType.valueOf(args[1].toUpperCase());
                page = Integer.parseInt(args[2]);
            }

            if (!VoxelLogs.getInstance().hasPlayerLogs(name)) {
                sendError(sender, "У этого игрока нет логов!");
                return true;
            }

            PlayerLogs logs = VoxelLogs.getInstance().getPlayerLogs(name);

            List<Log> logs_list = logs.getLogs();
            if (type != null) {
                LogType finalType = type;
                logs_list = logs_list.stream().filter(o -> o.getType().equals(finalType)).toList();
            }
            if (page != -1) {
                if (Config.MAX_PAGE_LOGS * page < logs_list.size()) {
                    logs_list = logs_list.subList(Config.MAX_PAGE_LOGS * page, Math.min(Config.MAX_PAGE_LOGS * (page + 1), logs_list.size()));
                } else if (!logs_list.isEmpty()) {
                    return true;
                }
            }

            if (logs_list.isEmpty()) {
                sendError(sender, "У этого игрока нет логов!");
                return true;
            }

            if (type != null) {
                sendSuccess(sender, "Логи типа \"" + type.name() + "\" игрока \"" + name + "\":");
            } else {
                sendSuccess(sender, "Все логи игрока \"" + name + "\":");
            }

            sendLogs(sender, logs_list);

            if (sender instanceof Player) {
                sendPageControl(sender, name, type, page);
            } else {
                sendSpec(sender, Component.text("Страница: "+(page+1)+"  Перемещение: /voxellogs "+
                        name+" "+(type == null ? "" : type.name().toLowerCase()+" ")+"страница-1"));
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        sendError(sender, "При выполнении команды возникла неизвестная ошибка");
        return true;
    }

    public void sendPageControl(CommandSender sender, String name, LogType type, int page) {
        sendSpec(
            sender,
            Component.text("Страница: "+(page+1))
                .color(TextColor.color(134, 199, 238))
                .appendSpace()
                .append(page > 0 ? Component.text("<")
                    .decorate(TextDecoration.BOLD)
                    .color(TextColor.color(91, 200, 188))
                    .clickEvent(ClickEvent.runCommand("/voxellogs "+name+" "+(type == null ? "" : type.name().toLowerCase()+" ")+(page-1)))
                    .hoverEvent(HoverEvent.showText(Component.text("Прошлая страница"))) : Component.text("<")
                        .decorate(TextDecoration.BOLD)
                        .color(TextColor.color(36, 99, 90))
                )
                .appendSpace()
                .append(Component.text(">")
                    .decorate(TextDecoration.BOLD)
                    .color(TextColor.color(91, 200, 188))
                    .clickEvent(ClickEvent.runCommand("/voxellogs "+name+" "+(type == null ? "" : type.name().toLowerCase()+" ")+(page+1)))
                    .hoverEvent(HoverEvent.showText(Component.text("Следующая страница")))
                )
                .appendSpace()
        );
    }

    public void sendLogs(CommandSender sender, List<Log> logs) {
        for (Log log : logs) sendPlain(sender, log.getText());
        for (int i = 0; i < Config.MAX_PAGE_LOGS - logs.size(); i++) {
            sendPlain(sender, ". . .");
        }
    }

    public void sendError(CommandSender sender, String text) {
        sender.sendMessage(Component.text("| ").color(TextColor.color(255,99,71))
                .append(LegacyComponentSerializer.legacySection().deserialize(text).color(TextColor.color(255, 183, 161))));
    }

    public void sendSuccess(CommandSender sender, String text) {
        sender.sendMessage(Component.text("| ").color(TextColor.color(71,220,99))
                .append(LegacyComponentSerializer.legacySection().deserialize(text).color(TextColor.color(160, 223, 174))));
    }

    public void sendPlain(CommandSender sender, String text) {
        sender.sendMessage(Component.text("| ").color(TextColor.color(167, 167, 167))
                .append(LegacyComponentSerializer.legacySection().deserialize(text).color(TextColor.color(239, 239, 239))));
    }

    public void sendSpec(CommandSender sender, Component text) {
        sender.sendMessage(Component.text("| ").color(TextColor.color(70, 177, 238)).append(text));
    }
}

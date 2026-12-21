package ru.themixray.voxellogs.storage.log;

import lombok.Getter;
import me.leoko.advancedban.utils.PunishmentType;
import net.md_5.bungee.api.ChatColor;
import ru.themixray.voxellogs.Config;
import ru.themixray.voxellogs.storage.Log;
import ru.themixray.voxellogs.storage.LogType;
import ru.themixray.voxellogs.util.MapBuilder;

import java.util.Date;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.bukkit.ChatColor.COLOR_CHAR;


public record PunishmentLog(
        PunishmentType punishment,
        Date date,
        boolean revoke,
        String reason,
        String moderator,
        String prefix,
        String suffix
    ) implements Log {

    @Override
    public LogType getType() {
        return switch (punishment) {
            case BAN -> LogType.BAN;
            case TEMP_BAN -> LogType.TEMP_BAN;
            case IP_BAN -> LogType.IP_BAN;
            case TEMP_IP_BAN -> LogType.TEMP_IP_BAN;
            case MUTE -> LogType.MUTE;
            case TEMP_MUTE -> LogType.TEMP_MUTE;
            case WARNING -> LogType.WARNING;
            case TEMP_WARNING -> LogType.TEMP_WARNING;
            case KICK -> LogType.KICK;
            case NOTE -> LogType.NOTE;
        };
    }

    @Override
    public String getText() {
        return Config.LOG_FORMATS.get(getType())
                .replace("{date}", Config.formatDate(date))
                .replace("{status}", revoke ? "снято" : "выдано")
                .replace("{reason}", reason)
                .replace("{moderator_prefix}", translateHexCodes(prefix))
                .replace("{moderator_suffix}", translateHexCodes(suffix))
                .replace("{moderator}", moderator);
    }

    @Override
    public Map<String, Object> serialize() {
        return new MapBuilder<String, Object>()
                .put("date", date.getTime())
                .put("revoke", revoke)
                .put("moderator", moderator)
                .put("prefix", prefix)
                .put("suffix", suffix)
                .put("reason", reason)
                .put("punishment", punishment.name())
                .build();
    }

    public static String translateHexCodes(String message) {
        Pattern pattern = Pattern.compile("#[a-fA-F0-9]{6}");
        Matcher matcher = pattern.matcher(message);
        while (matcher.find()) {
            String hexCode = message.substring(matcher.start(), matcher.end());
            String replaceSharp = hexCode.replace('#', 'x');

            char[] ch = replaceSharp.toCharArray();
            StringBuilder builder = new StringBuilder("");
            for (char c : ch) {
                builder.append("&" + c);
            }

            message = message.replace(hexCode, builder.toString());
            matcher = pattern.matcher(message);
        }
        return ChatColor.translateAlternateColorCodes('&', message);
    }

    public static PunishmentLog deserialize(Map<String, Object> data) {
        return new PunishmentLog(
                PunishmentType.valueOf((String) data.get("punishment")),
                new Date(((Number) data.get("date")).longValue()),
                (boolean) data.get("revoke"),
                (String) data.get("reason"),
                (String) data.get("moderator"),
                (String) data.getOrDefault("prefix", ""),
                (String) data.getOrDefault("suffix", "")
        );
    }
}

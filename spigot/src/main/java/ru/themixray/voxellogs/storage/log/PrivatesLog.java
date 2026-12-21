package ru.themixray.voxellogs.storage.log;

import lombok.Getter;
import org.bukkit.OfflinePlayer;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;
import ru.themixray.voxellogs.Config;
import ru.themixray.voxellogs.storage.Log;
import ru.themixray.voxellogs.storage.LogType;
import ru.themixray.voxellogs.util.MapBuilder;

import java.util.Date;
import java.util.Map;


public record PrivatesLog(
        Date date,
        String status,
        Vector location,
        int remaining,
        @Nullable String extra
    ) implements Log {

    @Override
    public LogType getType() {
        return LogType.PRIVATES;
    }

    @Override
    public String getText() {
        return Config.LOG_FORMATS.get(getType())
                .replace("{date}", Config.formatDate(date))
                .replace("{status}", status)
                .replace("{location}", location.getBlockX() + "," + location.getBlockY() + "," + location.getBlockZ())
                .replace("{remaining}", String.valueOf(remaining))
                .replace("{extra}", extra == null ? "?" : extra);
    }

    @Override
    public Map<String, Object> serialize() {
        return new MapBuilder<String, Object>()
                .put("date", date.getTime())
                .put("status", status)
                .put("location_x", location.getX())
                .put("location_y", location.getY())
                .put("location_z", location.getZ())
                .put("remaining", remaining)
                .put("extra", extra)
                .build();
    }

    public static PrivatesLog deserialize(Map<String, Object> data) {
        return new PrivatesLog(
                new Date(((Number) data.get("date")).longValue()),
                (String) data.get("status"),
                new Vector(
                        ((Number) data.get("location_x")).doubleValue(),
                        ((Number) data.get("location_y")).doubleValue(),
                        ((Number) data.get("location_z")).doubleValue()
                ), ((Number) data.get("remaining")).intValue(),
                (String) data.get("extra")
        );
    }
}

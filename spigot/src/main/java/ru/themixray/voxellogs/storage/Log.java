package ru.themixray.voxellogs.storage;

import org.bukkit.entity.Player;
import ru.themixray.voxellogs.util.MapBuilder;

import java.util.Map;

public interface Log {
    LogType getType();
    String getText();
    Map<String, Object> serialize();

    static Log deserialize(Map<String,Object> data) {
        return LogType.values()[((Number)data.get("log_type")).intValue()].deserialize(data);
    }

    static Map<String,Object> serialize(Log log) {
        return new MapBuilder<>(log.serialize()).put("log_type", log.getType().ordinal()).build();
    }
}

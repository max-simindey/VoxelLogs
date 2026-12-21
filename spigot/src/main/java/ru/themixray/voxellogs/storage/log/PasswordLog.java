package ru.themixray.voxellogs.storage.log;

import lombok.Getter;
import ru.themixray.voxellogs.Config;
import ru.themixray.voxellogs.storage.Log;
import ru.themixray.voxellogs.storage.LogType;
import ru.themixray.voxellogs.util.MapBuilder;

import java.util.Date;
import java.util.Map;


public record PasswordLog(
        Date date
    ) implements Log {

    public LogType getType() {
        return LogType.PASSWORD;
    }

    public String getText() {
        return Config.LOG_FORMATS.get(getType())
                .replace("{date}", Config.formatDate(date));
    }

    public Map<String, Object> serialize() {
        return new MapBuilder<String, Object>()
                .put("date", date.getTime())
                .build();
    }

    public static PasswordLog deserialize(Map<String, Object> data) {
        return new PasswordLog(
                new Date(((Number) data.get("date")).longValue())
        );
    }
}

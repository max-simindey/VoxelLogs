package ru.themixray.voxellogs.storage.log;

import lombok.Getter;
import ru.themixray.voxellogs.Config;
import ru.themixray.voxellogs.storage.Log;
import ru.themixray.voxellogs.storage.LogType;
import ru.themixray.voxellogs.util.MapBuilder;

import java.util.Date;
import java.util.Map;


public record MessageLog(
        Date date,
        String message
    ) implements Log {

    @Override
    public LogType getType() {
        return LogType.MESSAGES;
    }

    @Override
    public String getText() {
        return Config.LOG_FORMATS.get(getType())
                .replace("{date}", Config.formatDate(date))
                .replace("{message}", message);
    }

    @Override
    public Map<String, Object> serialize() {
        return new MapBuilder<String, Object>()
                .put("date", date.getTime())
                .put("message", message)
                .build();
    }

    public static MessageLog deserialize(Map<String, Object> data) {
        return new MessageLog(
                new Date(((Number) data.get("date")).longValue()),
                (String) data.get("message")
        );
    }
}

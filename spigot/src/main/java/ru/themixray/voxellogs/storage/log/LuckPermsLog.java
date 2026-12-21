package ru.themixray.voxellogs.storage.log;

import lombok.Getter;
import ru.themixray.voxellogs.Config;
import ru.themixray.voxellogs.storage.Log;
import ru.themixray.voxellogs.storage.LogType;
import ru.themixray.voxellogs.util.MapBuilder;

import java.util.Date;
import java.util.Map;


public record LuckPermsLog(
        Date date,
        boolean revoke,
        String group
    ) implements Log {

    @Override
    public LogType getType() {
        return LogType.LUCKPERMS;
    }

    @Override
    public String getText() {
        return Config.LOG_FORMATS.get(getType())
                .replace("{date}", Config.formatDate(date))
                .replace("{status}", revoke ? "снято" : "выдано")
                .replace("{group}", group);
    }

    @Override
    public Map<String, Object> serialize() {
        return new MapBuilder<String, Object>()
                .put("date", date.getTime())
                .put("revoke", revoke)
                .put("group", group)
                .build();
    }

    public static LuckPermsLog deserialize(Map<String, Object> data) {
        return new LuckPermsLog(
                new Date(((Number) data.get("date")).longValue()),
                (boolean) data.get("revoke"),
                (String) data.get("group")
        );
    }
}

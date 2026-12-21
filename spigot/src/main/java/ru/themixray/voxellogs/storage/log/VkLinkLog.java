package ru.themixray.voxellogs.storage.log;

import lombok.Getter;
import ru.themixray.voxellogs.Config;
import ru.themixray.voxellogs.storage.Log;
import ru.themixray.voxellogs.storage.LogType;
import ru.themixray.voxellogs.util.MapBuilder;

import java.util.Date;
import java.util.Map;

public record VkLinkLog(
        Date date,
        boolean revoke,
        String id
    ) implements Log {

    public LogType getType() {
        return LogType.VK;
    }

    public String getText() {
        return Config.LOG_FORMATS.get(getType())
                .replace("{date}", Config.formatDate(date))
                .replace("{status}", revoke ? "снято" : "выдано")
                .replace("{vk_id}", id);
    }

    public Map<String, Object> serialize() {
        return new MapBuilder<String, Object>()
                .put("date", date.getTime())
                .put("revoke", revoke)
                .put("id", id)
                .build();
    }

    public static VkLinkLog deserialize(Map<String, Object> data) {
        return new VkLinkLog(
                new Date(((Number) data.get("date")).longValue()),
                (boolean) data.get("revoke"),
                (String) data.get("id")
        );
    }
}

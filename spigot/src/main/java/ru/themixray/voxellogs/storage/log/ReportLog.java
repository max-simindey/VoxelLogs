package ru.themixray.voxellogs.storage.log;

import lombok.Getter;
import ru.themixray.voxellogs.Config;
import ru.themixray.voxellogs.storage.Log;
import ru.themixray.voxellogs.storage.LogType;
import ru.themixray.voxellogs.util.MapBuilder;

import java.util.Date;
import java.util.Map;


public record ReportLog(
        Date date,
        String reported
    ) implements Log {

    public LogType getType() {
        return LogType.REPORT;
    }

    public String getText() {
        return Config.LOG_FORMATS.get(getType())
                .replace("{date}", Config.formatDate(date))
                .replace("{reported}", reported);
    }

    public Map<String, Object> serialize() {
        return new MapBuilder<String, Object>()
                .put("date", date.getTime())
                .put("reported", reported)
                .build();
    }

    public static ReportLog deserialize(Map<String, Object> data) {
        return new ReportLog(
                new Date(((Number) data.get("date")).longValue()),
                (String) data.get("reported")
        );
    }
}

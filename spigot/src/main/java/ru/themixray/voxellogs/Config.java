package ru.themixray.voxellogs;

import ru.themixray.voxellogs.storage.LogType;
import ru.themixray.voxellogs.util.MapEntry;
import ru.themixray.voxellogs.util.UnrealConfig;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

public class Config {
    public static int MAX_PLAYER_LOGS;
    public static int MAX_PAGE_LOGS;
    public static int SAVE_SCHEDULER;
    public static int ADD_DATE_HOURS;
    public static SimpleDateFormat DATE_FORMAT;
    public static Map<LogType, String> LOG_FORMATS;

    public static String formatDate(Date date) {
        return Config.DATE_FORMAT.format(new Date(date.getTime()+((long) Config.ADD_DATE_HOURS*1000*60*60)));
    }

    public static void loadConfig(UnrealConfig conf) {
        ADD_DATE_HOURS = ((Number) conf.get("add_date_hours")).intValue();
        MAX_PLAYER_LOGS = ((Number) conf.get("max_player_logs")).intValue();
        DATE_FORMAT = new SimpleDateFormat((String) conf.get("date_format"));
        MAX_PAGE_LOGS = ((Number) conf.get("max_page_logs")).intValue();
        SAVE_SCHEDULER = ((Number) conf.get("save_scheduler")).intValue();
        LOG_FORMATS = Map.ofEntries(
            ((Map<String,Object>) conf.get("log_formats"))
                .entrySet()
                .stream()
                .map(o -> new MapEntry<>(
                    LogType.valueOf(o.getKey().toUpperCase()),
                    (String) o.getValue())
                ).toArray(MapEntry[]::new));
    }
}

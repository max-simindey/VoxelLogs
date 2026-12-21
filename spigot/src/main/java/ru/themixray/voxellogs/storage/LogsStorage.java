package ru.themixray.voxellogs.storage;

import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.voxellogs.util.AbstractStorage;
import ru.themixray.voxellogs.util.MapBuilder;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public class LogsStorage extends AbstractStorage<PlayerLogs> {
    public LogsStorage(JavaPlugin plugin, String filename) {
        super(plugin, filename);
    }

    @Override
    protected PlayerLogs loadObject(Map<String, Object> data) {
        return new PlayerLogs(
            (String) data.get("player"),
            ((List<Map<String,Object>>) data.get("logs")).stream().map(Log::deserialize).toList()
        );
    }

    @Override
    protected Map<String, Object> dumpObject(PlayerLogs data) {
        return new MapBuilder<String, Object>()
                .put("player", data.getPlayer())
                .put("logs", data.getLogs().stream().filter(Objects::nonNull).map(o -> Log.serialize(o)).toList())
                .build();
    }
}

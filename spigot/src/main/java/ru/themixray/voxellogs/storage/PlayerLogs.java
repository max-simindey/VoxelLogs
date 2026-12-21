package ru.themixray.voxellogs.storage;

import lombok.Getter;
import lombok.Setter;
import ru.themixray.voxellogs.Config;

import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

@Setter
public class PlayerLogs {
    @Getter
    private final String player;
    private LinkedList<Log> logs;

    public PlayerLogs(String player, List<Log> logs) {
        this.player = player;
        this.logs = new LinkedList<>(logs);
    }

    public LinkedList<Log> getLogs() {
        logs.removeIf(Objects::isNull);
        return logs;
    }

    public void addLog(Log text) {
        if (text == null) return;
        logs.addFirst(text);
        logs = new LinkedList<>(logs.subList(0, Math.min(logs.size(), Config.MAX_PLAYER_LOGS)));
    }
}

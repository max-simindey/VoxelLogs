package ru.themixray.voxellogs.storage;

import me.leoko.advancedban.utils.PunishmentType;
import ru.themixray.voxellogs.storage.log.*;

import java.util.Map;

public enum LogType {
    BAN,
    TEMP_BAN,
    IP_BAN,
    TEMP_IP_BAN,
    MUTE,
    TEMP_MUTE,
    WARNING,
    TEMP_WARNING,
    KICK,
    NOTE,
    PASSWORD,
    VK,
    COINS,
    POINTS,
    REPORT,
    LUCKPERMS,
    PRIVATES,
    MESSAGES;

    public Log deserialize(Map<String,Object> data) {
        return switch (this) {
            case BAN,TEMP_BAN,IP_BAN,TEMP_IP_BAN,MUTE,
                 TEMP_MUTE,WARNING,TEMP_WARNING,KICK,NOTE ->
                    PunishmentLog.deserialize(data);
            case PASSWORD -> PasswordLog.deserialize(data);
            case VK -> VkLinkLog.deserialize(data);
            case COINS,POINTS -> CoinsLog.deserialize(data);
            case REPORT -> ReportLog.deserialize(data);
            case LUCKPERMS -> LuckPermsLog.deserialize(data);
            case PRIVATES -> null;
            case MESSAGES -> MessageLog.deserialize(data);
        };
    }
}

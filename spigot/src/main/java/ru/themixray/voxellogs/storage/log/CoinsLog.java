package ru.themixray.voxellogs.storage.log;

import lombok.Getter;
import ru.themixray.voxellogs.Config;
import ru.themixray.voxellogs.storage.Log;
import ru.themixray.voxellogs.storage.LogType;
import ru.themixray.voxellogs.util.MapBuilder;

import java.util.Date;
import java.util.Map;
import java.util.Objects;


public final class CoinsLog implements Log {
    private final Date date;
    private final double added;
    private final double total;
    private final String reason;
    public String trader;
    private final boolean points;

    public CoinsLog(
            Date date,
            double added,
            double total,
            String reason,
            String trader,
            boolean points
    ) {
        this.date = date;
        this.added = added;
        this.total = total;
        this.reason = reason;
        this.trader = trader;
        this.points = points;
    }

    public LogType getType() {
        return points ? LogType.POINTS : LogType.COINS;
    }

    public String getText() {
        return Config.LOG_FORMATS.get(getType())
                .replace("{date}", Config.formatDate(date))
                .replace("{added}", String.valueOf(added))
                .replace("{total}", String.valueOf(total))
                .replace("{trader}", trader)
                .replace("{reason}", reason);
    }

    public Map<String, Object> serialize() {
        return new MapBuilder<String, Object>()
                .put("date", date.getTime())
                .put("added", added)
                .put("total", total)
                .put("trader", trader)
                .put("reason", reason)
                .put("points", points)
                .build();
    }

    public static CoinsLog deserialize(Map<String, Object> data) {
        return new CoinsLog(
                new Date(((Number) data.get("date")).longValue()),
                ((Number) data.get("added")).intValue(),
                ((Number) data.get("total")).intValue(),
                (String) data.get("trader"),
                (String) data.get("reason"),
                (boolean) data.get("points")
        );
    }

    public Date date() {
        return date;
    }

    public double added() {
        return added;
    }

    public double total() {
        return total;
    }

    public String reason() {
        return reason;
    }

    public String trader() {
        return trader;
    }

    public boolean points() {
        return points;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (CoinsLog) obj;
        return Objects.equals(this.date, that.date) &&
                Double.doubleToLongBits(this.added) == Double.doubleToLongBits(that.added) &&
                Double.doubleToLongBits(this.total) == Double.doubleToLongBits(that.total) &&
                Objects.equals(this.reason, that.reason) &&
                Objects.equals(this.trader, that.trader) &&
                this.points == that.points;
    }

    @Override
    public int hashCode() {
        return Objects.hash(date, added, total, reason, trader, points);
    }

    @Override
    public String toString() {
        return "CoinsLog[" +
                "date=" + date + ", " +
                "added=" + added + ", " +
                "total=" + total + ", " +
                "reason=" + reason + ", " +
                "trader=" + trader + ", " +
                "points=" + points + ']';
    }

}

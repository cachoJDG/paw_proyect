package ar.edu.itba.paw.persistence.helper;

import ar.edu.itba.paw.models.*;
import org.springframework.jdbc.core.RowMapper;

public abstract class SportsDatabaseHelper {
    private final String eventStatTableName;
    private final String sessionStatTableName;
    private final RowMapper<SessionStats> sessionStats;
    private final RowMapper<EventStat> eventStat;

    protected SportsDatabaseHelper(String eventStatTableName, String sessionStatTableName, RowMapper<SessionStats> sessionStats, RowMapper<EventStat> eventStat) {
        this.eventStatTableName = eventStatTableName;
        this.sessionStatTableName = sessionStatTableName;
        this.sessionStats = sessionStats;
        this.eventStat = eventStat;
    }


    public RowMapper<EventStat> getEventStat() {
        return eventStat;
    }

    public String getEventStatTableName() {
        return eventStatTableName;
    }

    public String getSessionStatTableName() {
        return sessionStatTableName;
    }

    public RowMapper<SessionStats> getSessionStats() {
        return sessionStats;
    }


}

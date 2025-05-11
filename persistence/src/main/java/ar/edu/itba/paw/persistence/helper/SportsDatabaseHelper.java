package ar.edu.itba.paw.persistence.helper;

import ar.edu.itba.paw.models.*;
import org.springframework.jdbc.core.RowMapper;

public sealed abstract class SportsDatabaseHelper permits FootballDatabaseHelper, TennisDatabaseHelper {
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

    public static SportsDatabaseHelper forSport(Sports s){
        return switch (s) {
            case FOOTBALL -> new FootballDatabaseHelper();
            case TENNIS -> new TennisDatabaseHelper();
        };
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

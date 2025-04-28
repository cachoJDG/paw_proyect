package ar.edu.itba.paw.persistence.helper;

import ar.edu.itba.paw.models.*;

import java.sql.ResultSet;
import java.util.function.BiFunction;

public abstract class SportsDatabaseHelper {
    private final String eventStatTableName;
    private final String sessionStatTableName;
    private final BiFunction<ResultSet, Integer, SessionStats> sessionStats;
    private final BiFunction<ResultSet,Integer , EventStat> eventStat;

    protected SportsDatabaseHelper(String eventStatTableName, String sessionStatTableName, BiFunction<ResultSet, Integer, SessionStats> sessionStats, BiFunction<ResultSet, Integer, EventStat> eventStat) {
        this.eventStatTableName = eventStatTableName;
        this.sessionStatTableName = sessionStatTableName;
        this.sessionStats = sessionStats;
        this.eventStat = eventStat;
    }


    public BiFunction<ResultSet, Integer, EventStat> getEventStat() {
        return eventStat;
    }

    public String getEventStatTableName() {
        return eventStatTableName;
    }

    public String getSessionStatTableName() {
        return sessionStatTableName;
    }

    public BiFunction<ResultSet, Integer, SessionStats> getSessionStats() {
        return sessionStats;
    }


}

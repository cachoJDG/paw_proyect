package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.*;

import java.sql.ResultSet;
import java.util.function.BiFunction;

public class SportsDatabaseHelper {
    private final String eventStatTableName;
    private final String sessionStatTableName;
    private final BiFunction<ResultSet, Integer, SessionStats> sessionStats;
//    private final BiFunction<ResultSet,Integer , UserWithStats<EventStat>> eventStatWithUser;
    private final BiFunction<ResultSet,Integer , EventStat> eventStat;


    SportsDatabaseHelper(String sessionStatTablename, String eventStatTableName,
                         BiFunction<ResultSet, Integer, SessionStats> sessionStats,
                         BiFunction<ResultSet, Integer, EventStat> eventStat) {
        this.sessionStatTableName = sessionStatTablename;
        this.eventStatTableName = eventStatTableName;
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

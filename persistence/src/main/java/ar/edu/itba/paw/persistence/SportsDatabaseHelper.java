package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.*;

import java.sql.ResultSet;
import java.util.function.BiFunction;

public class SportsDatabaseHelper {
    private final String eventStatTableName;
    private final String sessionStatTableName;
    private final BiFunction<ResultSet, Integer, UserWithSessionStats<SessionStats>> sessionStatsWithUser;
    private final BiFunction<ResultSet,Integer , UserWithStats<EventStat>> eventStatWithUser;
    private final BiFunction<ResultSet,Integer , EventStat> eventStat;

    SportsDatabaseHelper(String sessionStatTablename, String eventStatTableName,
                         BiFunction<ResultSet, Integer, UserWithSessionStats<SessionStats>> sessionStatsWithUser,
                         BiFunction<ResultSet,Integer ,UserWithStats<EventStat>> eventStatWithUser,
                         BiFunction<ResultSet, Integer, EventStat> eventStat) {
        this.sessionStatTableName = sessionStatTablename;
        this.eventStatTableName = eventStatTableName;
        this.sessionStatsWithUser = sessionStatsWithUser;
        this.eventStatWithUser = eventStatWithUser;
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

    public BiFunction<ResultSet, Integer, UserWithSessionStats<SessionStats>> getSessionStatsWithUser() {
        return sessionStatsWithUser;
    }

    public BiFunction<ResultSet, Integer, UserWithStats<EventStat>> getEventStatWithUser() {
        return eventStatWithUser;
    }
}

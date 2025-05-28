//package ar.edu.itba.paw.persistence.helper;
//
//import ar.edu.itba.paw.models.*;
//import ar.edu.itba.paw.models.event.EventStat;
//import ar.edu.itba.paw.models.profile.ProfileStats;
//import ar.edu.itba.paw.models.session.SessionStats;
//import org.springframework.jdbc.core.RowMapper;
//
//public abstract sealed class SportsDatabaseHelper permits FootballDatabaseHelper, TennisDatabaseHelper {
//    private final String eventStatTableName;
//    private final String sessionStatTableName;
//    private final String profileStatsTableName;
//    private final RowMapper<SessionStats> sessionStats;
//    private final RowMapper<EventStat> eventStat;
//    private final RowMapper<ProfileStats> profileStats;
//
//    protected SportsDatabaseHelper(String eventStatTableName, String sessionStatTableName, String profileStatsTableName, RowMapper<SessionStats> sessionStats, RowMapper<EventStat> eventStat, RowMapper<ProfileStats> profileStats) {
//        this.eventStatTableName = eventStatTableName;
//        this.sessionStatTableName = sessionStatTableName;
//        this.profileStatsTableName = profileStatsTableName;
//        this.sessionStats = sessionStats;
//        this.eventStat = eventStat;
//        this.profileStats = profileStats;
//    }
//
//    public static SportsDatabaseHelper forSport(Sports s){
//        return switch (s) {
//            case FOOTBALL -> new FootballDatabaseHelper();
//            case TENNIS -> new TennisDatabaseHelper();
//        };
//    }
//
//    public RowMapper<ProfileStats> getProfileStats() {
//        return profileStats;
//    }
//
//    public RowMapper<EventStat> getEventStat() {
//        return eventStat;
//    }
//
//    public String getEventStatTableName() {
//        return eventStatTableName;
//    }
//
//    public String getSessionStatTableName() {
//        return sessionStatTableName;
//    }
//
//    public RowMapper<SessionStats> getSessionStats() {
//        return sessionStats;
//    }
//
//    public String getProfileStatsTableName() {
//        return profileStatsTableName;
//    }
//
//
//}

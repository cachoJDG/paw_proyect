//package ar.edu.itba.paw.persistence.jdbc;
//
//import ar.edu.itba.paw.models.*;
//import ar.edu.itba.paw.models.event.Events;
//import ar.edu.itba.paw.models.event.FootballEventStat;
//import ar.edu.itba.paw.models.event.TennisEventStat;
//import ar.edu.itba.paw.models.profile.ProfileFootballStats;
//import ar.edu.itba.paw.models.profile.ProfileTennisStats;
//import ar.edu.itba.paw.models.session.*;
//import org.springframework.jdbc.core.RowMapper;
//
//import java.sql.ResultSet;
//import java.sql.SQLException;
//import java.util.UUID;
//
//public final class PersistanceUtils {
//
//
//
//    private PersistanceUtils() {}
//
//
//
//    public static final RowMapper<User> USER_MAPPER = (rs, rowNum) ->
//            new User(rs.getString("mail"), UUID.fromString(rs.getString("u_id")), rs.getString("password"),
//                    rs.getString("firstname"), rs.getString("lastname"),
//                    rs.getString("u_language"), rs.getLong("image_id"), rs.getBoolean("is_guest"),
//                    rs.getBoolean("is_verified"));
//
////    public static final RowMapper<Session> SESSION_MAPPER = (rs, rowNum) ->
////            new Session(rs.getObject("creator_id", UUID.class),
////                    rs.getString("description"),
////                    rs.getString("location"),
////                    Sports.valueOf(rs.getString("sport")),
////                    rs.getLong("s_id"),
////                    LocalDate.parse(rs.getDate("date_created").toString()),
////                    rs.getShort("max_participants"),
////                    rs.getInt("current_participants"),
////                    rs.getString("group_name"),
////                    rs.getBoolean("is_private"));
//
//    public static final RowMapper<Session> SESSION_MAPPER = (rs, rowNum) ->
//        null;
//
//
////    public static final RowMapper<Events> EVENTS_MAPPER = (rs, rowNum) ->
////            new Events(
////                    rs.getLong("ev_id"),
////                    rs.getLong("s_id"),
////                    null,
////                    rs.getString("location"),
////                    rs.getInt("max_participants"),
////                    rs.getInt("win_team"),
////                    rs.getInt("participants"),
////                    rs.getBoolean("finished"),
////                    rs.getBoolean("already_uploaded"),
////                    rs.getBoolean("invalid_event")
////            );
//
//
//    public static final RowMapper<SessionDetails> SESSION_DETAILS_MAPPER =
//            ((rs,
//              rowNum) -> new SessionDetails(
//                      SESSION_MAPPER.mapRow(rs,rowNum),USER_MAPPER.mapRow(rs,rowNum)));
//
//    public static final RowMapper<UUID> USER_SESSION_MAPPER = (rs, rowNum) -> rs.getObject("u_id", UUID.class);
//
//    public static final RowMapper<Long> SESSION_ID_MAPPER = (rs, rowNum) -> rs.getLong("s_id");
//
//
//    public static User getUserFromRs(ResultSet rs, int rowNum) throws SQLException {
//        return new User(
//                rs.getString("mail"),
//                rs.getObject("u_id", UUID.class),
//                rs.getString("password"),
//                rs.getString("firstname"),
//                rs.getString("lastname"),
//                rs.getString("u_language"),
//                rs.getLong("image_id"),
//                rs.getBoolean("is_guest"),
//                rs.getBoolean("is_verified")
//        );
//    }
//
//
//    public static FootballEventStat getFootballEventFromRs(ResultSet rs, int rowNum) throws SQLException {
//        return new FootballEventStat(
//                rs.getLong("ev_id"),
//                rs.getObject("u_id", UUID.class),
//                rs.getInt("goals"),
//                rs.getInt("assists"),
//                rs.getInt("team"),
//                rs.getString("card_status"),
//                rs.getInt("minutes_played")
//
//        );
//
//    }
//    public static TennisEventStat getTennisMatchFromRs(ResultSet rs, int rowNum) throws SQLException {
//        return new TennisEventStat(
//                rs.getLong("ev_id"),
//                rs.getObject("u_id", UUID.class),
//                rs.getObject("set_1_games_won", Integer.class),
//                rs.getObject("set_2_games_won", Integer.class),
//                rs.getObject("set_3_games_won", Integer.class),
//                rs.getObject("set_4_games_won", Integer.class),
//                rs.getObject("set_5_games_won", Integer.class),
//                rs.getInt("aces"),
//                rs.getInt("double_faults"),
//                rs.getInt("team")
//        );
//    }
//
//    public static ProfileFootballStats getProfileFootballStatsFromRs(ResultSet rs, int rowNum) throws SQLException {
//        return FOOTBALL_STAT_ROW_MAPPER.mapRow(rs, rowNum);
//    }
//    public static ProfileTennisStats getProfileTennisStatsFromRs(ResultSet rs, int rowNum) throws SQLException {
//        return TENNIS_STAT_ROW_MAPPER.mapRow(rs, rowNum);
//    }
//
//    public static final RowMapper<SessionFootballStats> SESSION_FOOTBALL_STATS_ROW_MAPPER = (rs, rowNum) -> {
//        return new SessionFootballStats(
//                rs.getInt("goals"),
//                rs.getInt("assists"),
//                rs.getInt("minutes_played"),
//                rs.getInt("yellow_cards"),
//                rs.getInt("red_cards"),
//                rs.getLong("s_id"),
//                rs.getObject("u_id", UUID.class),
//                rs.getInt("wins"),
//                rs.getInt("defeats"),
//                rs.getDouble("win_rate"),
//                rs.getInt("participations")
//        );
//    };
//
//    public static final RowMapper<SessionTennisStats> SESSION_TENNIS_STATS_MAPPER = (rs, rowNum) -> {
//        return new SessionTennisStats(
//                rs.getInt("games_won"),
//                rs.getInt("games_lost"),
//                rs.getInt("sets_won"),
//                rs.getInt("sets_lost"),
//                rs.getInt("aces"),
//                rs.getInt("double_faults"),
//                rs.getLong("s_id"),
//                rs.getObject("u_id", UUID.class),
//                rs.getInt("wins"),
//                rs.getInt("defeats"),
//                rs.getDouble("win_rate"),
//                rs.getInt("participations")
//        );
//    };
//
//    public static final RowMapper<ProfileFootballStats> FOOTBALL_STAT_ROW_MAPPER = (rs, rowNum) -> {
//        return new ProfileFootballStats(
//                rs.getInt("total_matches"),
//                rs.getFloat("win_rate"),
//                rs.getInt("wins"),
//                rs.getInt("defeats"),
//                rs.getInt("goals"),
//                rs.getInt("assists"),
//                rs.getInt("yellow_cards"),
//                rs.getInt("red_cards"),
//                rs.getInt("minutes_played"
//        ));
//    };
//
//    public static final RowMapper<ProfileTennisStats> TENNIS_STAT_ROW_MAPPER = (rs, rowNum) -> {
//        return new ProfileTennisStats(
//                rs.getInt("total_matches"),
//                rs.getFloat("win_rate"),
//                rs.getInt("wins"),
//                rs.getInt("defeats"),
//                rs.getInt("total_aces"),
//                rs.getInt("total_double_faults"),
//                rs.getInt("total_games_won"),
//                rs.getInt("total_games_lost"),
//                rs.getInt("total_sets_won"),
//                rs.getInt("total_sets_lost")
//        );
//    };
//
//    public static SessionFootballStats getSessionFootballStatsFromRs(ResultSet rs, int rw) throws SQLException {
//        return SESSION_FOOTBALL_STATS_ROW_MAPPER.mapRow(rs, rw);
//    }
//    public static SessionTennisStats getSessionTennisStatsFromRs(ResultSet rs, int rw) throws SQLException {
//        return SESSION_TENNIS_STATS_MAPPER.mapRow(rs, rw);
//    }
//}

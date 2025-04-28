package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.*;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.UUID;

public class PersistanceUtils {

    private static final EnumMap<Sports, SportsDatabaseHelper> sportsDatabaseHelperMap = new EnumMap<>(Sports.class){
        {

            put(Sports.FOOTBALL, new SportsDatabaseHelper(
                    "sessionFootball_user_stats",
                    "event_futbol_stats",
                    (rs, rowNum) -> {
                        try {
                            return PersistanceUtils.getSessionFootballStatsFromRs(rs, rowNum);
                        } catch (SQLException e) {
                            try {
                                throw e;
                            } catch (SQLException ex) {
                                throw new RuntimeException(ex);
                            }
                        }
                    },
                    (rs, rowNum) -> {
                        /// TODO, esto es medio horrible el try catch, pero no encontre
                    /// otra manera de poder mandar la excepcion base de SQL, xq sino tengo que tirar
                    /// una runntime exception que no me da buena info de cual es el error
                        try {
                            return  PersistanceUtils.getFootballEventFromRs(rs, rowNum);
                        } catch (SQLException e) {
                            try {
                                throw e;
                            } catch (SQLException ex) {
                                throw new RuntimeException(ex);
                            }
                        }
                    }
            ));

            put(Sports.TENNIS, new SportsDatabaseHelper(
                    "sessionTennis_user_stats",
                    "event_tennis_stats",
                    (rs, rowNum) -> {
                        try {
                            return  PersistanceUtils.getSessionTennisStatsFromRs(rs, rowNum);
                        } catch (SQLException e) {
                            try {
                                throw e;
                            } catch (SQLException ex) {
                                throw new RuntimeException(ex);
                            }
                        }
                    },
                    (rs, rowNum) -> {
                        try {
                            return  PersistanceUtils.getTennisMatchFromRs(rs, rowNum);
                        } catch (SQLException e) {
                            try {
                                throw e;
                            } catch (SQLException ex) {
                                throw new RuntimeException(ex);
                            }
                        }
                    }
            ));
        }
    };

    public static EnumMap<Sports,SportsDatabaseHelper> getHelperMap(){
        return sportsDatabaseHelperMap;
    }


    public static final RowMapper<User> USER_MAPPER = (rs, rowNum) ->
            new User(rs.getString("mail"), rs.getObject("u_id", UUID.class), rs.getString("password"),
                    rs.getString("firstname"), rs.getString("lastname"), rs.getObject("birthdate", java.time.LocalDate.class), rs.getString("gender"),
                    rs.getString("u_language"), rs.getLong("image_id"));

    public static final RowMapper<Session> SESSION_MAPPER = (rs, rowNum) ->
            new Session(rs.getObject("creator_id", UUID.class),
                    rs.getString("description"),
                    rs.getString("location"),
                    Sports.valueOf(rs.getString("sport")),
                    rs.getLong("s_id"),
                    LocalDate.parse(rs.getDate("date_created").toString()),
                    rs.getShort("max_participants"),
                    rs.getInt("current_participants"),
                    rs.getString("group_name"));

    public static final RowMapper<Events> EVENTS_MAPPER = (rs, rowNum) ->
            new Events(
                    rs.getLong("ev_id"),
                    rs.getLong("s_id"),
                    rs.getString("scheduled_at"),
                    rs.getString("location"),
                    rs.getInt("max_participants"),
                    rs.getInt("win_team"),
                    rs.getInt("participants")
            );


    public static User getUserFromRs(ResultSet rs, int rowNum) throws SQLException {
        return new User(
                rs.getString("mail"),
                rs.getObject("u_id", UUID.class),
                rs.getString("password"),
                rs.getString("firstname"),
                rs.getString("lastname"),
                rs.getObject("birthdate", LocalDate.class),
                rs.getString("gender"),
                rs.getString("u_language"),
                rs.getLong("image_id")
        );
    }


    public static Session getSessionFromRs(ResultSet rs, int rowNum) throws SQLException {
        return new Session(rs.getObject("creator_id", UUID.class),
                rs.getString("description"),
                rs.getString("location"),
                Sports.valueOf(rs.getString("sport")),
                rs.getLong("s_id"),
                LocalDate.parse(rs.getDate("date_created").toString()),
                rs.getShort("max_participants"),
                rs.getInt("current_participants"),
                rs.getString("group_name"));
    }

    public static FootballEventStat getFootballEventFromRs(ResultSet rs, int rowNum) throws SQLException {
        return new FootballEventStat(
                rs.getLong("ev_id"),
                rs.getObject("u_id", UUID.class),
                rs.getInt("goals"),
                rs.getInt("assists"),
                rs.getInt("team"),
                rs.getString("card_status"),
                rs.getInt("minutes_played"),
                rs.getBoolean("already_uploaded")
        );

    }
    public static TennisEventStat getTennisMatchFromRs(ResultSet rs, int rowNum) throws SQLException {
        return new TennisEventStat(
                rs.getLong("ev_id"),
                rs.getObject("u_id", UUID.class),
                rs.getObject("set_1_games_won", Integer.class),
                rs.getObject("set_2_games_won", Integer.class),
                rs.getObject("set_3_games_won", Integer.class),
                rs.getObject("set_4_games_won", Integer.class),
                rs.getObject("set_5_games_won", Integer.class),
                rs.getInt("aces"),
                rs.getInt("double_faults"),
                rs.getInt("team"),
                rs.getBoolean("already_uploaded")
        );

    }
    public static final RowMapper<SessionStats> SESSION_STATS_MAPPER = (rs, rowNum) -> {

//        stats.setS_id(rs.getLong("s_id"));
//        stats.setU_id(rs.getObject("u_id", UUID.class));
////        stats.setGoals(rs.getInt("goals"));
////        stats.setAssists(rs.getInt("assists"));
////        stats.setMinutes_played(rs.getInt("minutes_played"));
////        stats.setYellow_cards(rs.getInt("yellow_cards"));
////        stats.setRed_cards(rs.getInt("red_cards"));
//        stats.setParticipations(rs.getInt("participations"));
//        stats.setWins(rs.getInt("wins"));
//        stats.setDefeats(rs.getInt("defeats"));
//        stats.setWinrate(rs.getDouble("winrate"));

        return new SessionStats(
                rs.getLong("s_id"),
                rs.getObject("u_id", UUID.class),
                rs.getInt("participations"),
                rs.getInt("wins"),
                rs.getInt("defeats"),
                rs.getInt("winrate")
        );
    };

    public static final RowMapper<SessionFootballStats> SESSION_FOOTBALL_STATS_ROW_MAPPER = (rs,rowNum) -> {
        return new SessionFootballStats(
                rs.getInt("goals"),
                rs.getInt("assists"),
                rs.getInt("minutes_played"),
                rs.getInt("yellow_cards"),
                rs.getInt("red_cards"),
                rs.getLong("s_id"),
                rs.getObject("u_id", UUID.class),
                rs.getInt("wins"),
                rs.getInt("defeats"),
                rs.getDouble("winrate"),
                rs.getInt("participations")
        );
    };

    public static final RowMapper<SessionTennisStats> SESSION_TENNIS_STATS_MAPPER = (rs, rowNum) -> {
        //        rs.getLong("tennis_ev_id"),
//                rs.getObject("tennis_u_id", UUID.class),
//        stats.setSet1GamesWon(rs.getInt("set_1_games_won"));
//        stats.setSet2GamesWon(rs.getInt("set_2_games_won"));
//        stats.setSet3GamesWon(rs.getInt("set_3_games_won"));
//        stats.setSet4GamesWon(rs.getInt("set_4_games_won"));
//        stats.setSet5GamesWon(rs.getInt("set_5_games_won"));
//        stats.setAces(rs.getInt("aces"));
//        stats.setDouble_faults(rs.getInt("double_faults"));
//        stats.setParticipations(rs.getInt("participations"));
//        stats.setWins(rs.getInt("wins"));
//        stats.setDefeats(rs.getInt("defeats"));
//        stats.setWinrate(rs.getDouble("winrate"));

        return new SessionTennisStats(
                rs.getInt("games_won"),
                rs.getInt("games_lost"),
                rs.getInt("sets_won"),
                rs.getInt("sets_lost"),
                rs.getInt("aces"),
                rs.getInt("double_faults"),
                rs.getLong("s_id"),
                rs.getObject("u_id", UUID.class),
                rs.getInt("wins"),
                rs.getInt("defeats"),
                rs.getDouble("winrate"),
                rs.getInt("participations")
        );
    };



    public static UserWithSessionStats<SessionFootballStats> getSessionFootballStatsWithUser(ResultSet rs, int rw) throws SQLException {
        return new UserWithSessionStats<SessionFootballStats>(USER_MAPPER.mapRow(rs, rw), SESSION_FOOTBALL_STATS_ROW_MAPPER.mapRow(rs, rw));
    }
    public static UserWithSessionStats<SessionTennisStats> getSessionTennisStatsWithUser(ResultSet rs, int rw) throws SQLException {
        return new UserWithSessionStats<SessionTennisStats>(USER_MAPPER.mapRow(rs, rw), SESSION_TENNIS_STATS_MAPPER.mapRow(rs, rw));
    }

    public static UserWithSessionStats<SessionStats> getSessionStatsWithUser(ResultSet rs, int rw) throws SQLException {
        return new UserWithSessionStats<SessionStats>(USER_MAPPER.mapRow(rs, rw),SESSION_STATS_MAPPER.mapRow(rs, rw));
    }
    public static UserWithStats<FootballEventStat> getFootballEventStatWithUser(ResultSet rs, int rw) throws SQLException {
        return new UserWithStats<FootballEventStat>(USER_MAPPER.mapRow(rs, rw), getFootballEventFromRs(rs,rw),rs.getBoolean("already_uploaded"));
    }
    public static UserWithStats<TennisEventStat> getTennisEventStatWithUser(ResultSet rs, int rw) throws SQLException {
        return new UserWithStats<TennisEventStat>(USER_MAPPER.mapRow(rs, rw), getTennisMatchFromRs(rs,rw),rs.getBoolean("already_uploaded"));
    }
    public static SessionFootballStats getSessionFootballStatsFromRs(ResultSet rs, int rw) throws SQLException {
        return SESSION_FOOTBALL_STATS_ROW_MAPPER.mapRow(rs, rw);
    }
    public static SessionTennisStats getSessionTennisStatsFromRs(ResultSet rs, int rw) throws SQLException {
        return SESSION_TENNIS_STATS_MAPPER.mapRow(rs, rw);
    }
    public static SessionStats getSessionStatsFromRs(ResultSet rs, int rw) throws SQLException {
        return SESSION_STATS_MAPPER.mapRow(rs, rw);
    }



}

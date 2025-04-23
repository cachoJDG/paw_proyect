package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.*;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.UUID;

public class PersistanceUtils {

    public static final RowMapper<User> USER_MAPPER = (rs, rowNum) ->
            new User(rs.getString("mail"), rs.getObject("u_id", UUID.class), rs.getString("password"),
                    rs.getString("firstname"), rs.getString("lastname"), rs.getObject("birthdate", java.time.LocalDate.class), rs.getString("gender"),
                    rs.getString("u_language"), rs.getLong("image_id"), rs.getBoolean("is_anonymous"));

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
                    rs.getInt("win_team")
            );


    public static User getUserFromRs(ResultSet rs, int rowNum) throws SQLException {
        return new User(rs.getString("mail"), rs.getObject("u_id", UUID.class), rs.getString("password"),
                rs.getString("firstname"), rs.getString("lastname"), rs.getObject("birthdate", java.time.LocalDate.class), rs.getString("gender"),
                rs.getString("u_language"), rs.getLong("image_id"), rs.getBoolean("is_anonymous"));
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

    public static Football_Event getFootballEventFromRs(ResultSet rs, int rowNum) throws SQLException {
        return new Football_Event(rs.getLong("ev_id"),
                rs.getObject("u_id", UUID.class),
                rs.getInt("goals"),
                rs.getInt("assists"),
                rs.getInt("team"),
                rs.getString("card_status"),
                rs.getInt("minutes_played"));
    }
    public static Tennis_Match getTennisMatchFromRs(ResultSet rs, int rowNum) throws SQLException {
        return new Tennis_Match(rs.getLong("ev_id"),
                rs.getObject("u_id", UUID.class),
                rs.getInt("set_1_games_won"),
                rs.getInt("set_2_games_won"),
                rs.getInt("set_3_games_won"),
                rs.getInt("set_4_games_won"),
                rs.getInt("set_5_games_won"),
                rs.getInt("aces"),
                rs.getInt("double_faults"),
                rs.getInt("team"));
    }
    public static final RowMapper<SessionStats> SESSION_STATS_MAPPER = (rs, rowNum) -> {
        SessionStats stats = new SessionStats();

        stats.setS_id(rs.getLong("s_id"));
        stats.setU_id(rs.getObject("u_id", UUID.class));
        stats.setGoals(rs.getInt("goals"));
        stats.setAssists(rs.getInt("assists"));
        stats.setMinutes_played(rs.getInt("minutes_played"));
        stats.setYellow_cards(rs.getInt("yellow_cards"));
        stats.setRed_cards(rs.getInt("red_cards"));
        stats.setParticipations(rs.getInt("participations"));
        stats.setWins(rs.getInt("wins"));
        stats.setDefeats(rs.getInt("defeats"));
        stats.setWinrate(rs.getDouble("winrate"));

        return stats;
    };

    public static UserWithSessionStats getSessionStatsWithUser(ResultSet rs, int rw) throws SQLException {
        return new UserWithSessionStats(USER_MAPPER.mapRow(rs, rw),SESSION_STATS_MAPPER.mapRow(rs, rw));
    }
}

package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.persistence.helper.FootballDatabaseHelper;
import ar.edu.itba.paw.persistence.helper.SportsDatabaseHelper;
import ar.edu.itba.paw.persistence.helper.TennisDatabaseHelper;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.UUID;

public final class PersistanceUtils {

    /// TODO LIMPIAR LOS MAPERS NO USADOS

    private PersistanceUtils() {}


    /// TODO este mapa CAPAZ se puede sacar y hacer lo mismo que hicimo para el StatFormList de webapp
    /// que habia recomendado sotuyo.
    private static final EnumMap<Sports, SportsDatabaseHelper> sportsDatabaseHelperMap = new EnumMap<>(Sports.class){
        {
            put(Sports.FOOTBALL,new FootballDatabaseHelper());
            put(Sports.TENNIS, new TennisDatabaseHelper());
        }
    };

    public static EnumMap<Sports,SportsDatabaseHelper> getHelperMap(){
        return sportsDatabaseHelperMap;
    }


    public static final RowMapper<User> USER_MAPPER = (rs, rowNum) ->
            new User(rs.getString("mail"), UUID.fromString(rs.getString("u_id")), rs.getString("password"),
                    rs.getString("firstname"), rs.getString("lastname"),
                    rs.getString("u_language"), rs.getLong("image_id"), rs.getBoolean("is_guest"),
                    rs.getBoolean("is_verified"));

    public static final RowMapper<Session> SESSION_MAPPER = (rs, rowNum) ->
            new Session(rs.getObject("creator_id", UUID.class),
                    rs.getString("description"),
                    rs.getString("location"),
                    Sports.valueOf(rs.getString("sport")),
                    rs.getLong("s_id"),
                    LocalDate.parse(rs.getDate("date_created").toString()),
                    rs.getShort("max_participants"),
                    rs.getInt("current_participants"),
                    rs.getString("group_name"),
                    rs.getBoolean("is_private"));

    public static final RowMapper<Events> EVENTS_MAPPER = (rs, rowNum) ->
            new Events(
                    rs.getLong("ev_id"),
                    rs.getLong("s_id"),
                    rs.getString("scheduled_at"),
                    rs.getString("location"),
                    rs.getInt("max_participants"),
                    rs.getInt("win_team"),
                    rs.getInt("participants"),
                    rs.getBoolean("finished"),
                    rs.getBoolean("already_uploaded"),
                    rs.getBoolean("invalid_event")
            );


    public static User getUserFromRs(ResultSet rs, int rowNum) throws SQLException {
        return new User(
                rs.getString("mail"),
                rs.getObject("u_id", UUID.class),
                rs.getString("password"),
                rs.getString("firstname"),
                rs.getString("lastname"),
                rs.getString("u_language"),
                rs.getLong("image_id"),
                rs.getBoolean("is_guest"),
                rs.getBoolean("is_verified")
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
                rs.getString("group_name"),
                rs.getBoolean("is_private"));
    }

    public static FootballEventStat getFootballEventFromRs(ResultSet rs, int rowNum) throws SQLException {
        return new FootballEventStat(
                rs.getLong("ev_id"),
                rs.getObject("u_id", UUID.class),
                rs.getInt("goals"),
                rs.getInt("assists"),
                rs.getInt("team"),
                rs.getString("card_status"),
                rs.getInt("minutes_played")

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
                rs.getInt("team")
        );

    }
    public static final RowMapper<SessionStats> SESSION_STATS_MAPPER = (rs, rowNum) -> {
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

    public static final RowMapper<UserStats> FOOTBALL_STAT_ROW_MAPPER = (rs, rowNum) -> {
        UserStats stat = new UserStats();
        stat.setGoals(rs.getInt("total_goals"));
        stat.setAssists(rs.getInt("total_assists"));
        stat.setMinutesPlayed(rs.getInt("total_minutes"));
        stat.setTotalMatches(rs.getInt("total_matches"));
        stat.setWinRate(rs.getLong("win_rate"));
        return stat;
    };

    public static final RowMapper<UserTennisStats> TENNIS_STAT_ROW_MAPPER = (rs, rowNum) -> {
        UserTennisStats stat = new UserTennisStats();
        stat.setGoals(rs.getInt("total_games_won"));
        stat.setAssists(rs.getInt("total_games_lost"));
        stat.setTotalMatches(rs.getInt("total_matches"));
        stat.setWinRate(rs.getLong("win_rate"));
        stat.setMinutesPlayed(rs.getInt("total_sets"));
        stat.setAces(rs.getInt("total_aces"));
        stat.setDoubleFaults(rs.getInt("total_double_faults"));
        return stat;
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
        return new UserWithStats<FootballEventStat>(USER_MAPPER.mapRow(rs, rw), getFootballEventFromRs(rs,rw));
    }
    public static UserWithStats<TennisEventStat> getTennisEventStatWithUser(ResultSet rs, int rw) throws SQLException {
        return new UserWithStats<TennisEventStat>(USER_MAPPER.mapRow(rs, rw), getTennisMatchFromRs(rs,rw));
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

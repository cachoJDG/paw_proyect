package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.persistence.helper.SportsDatabaseHelper;
import ar.edu.itba.paw.persistenceinterface.EventsDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.sql.Timestamp;
import java.util.*;

import static java.util.Arrays.stream;

@Repository
public class EventsDaoImpl implements EventsDao {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert insertEvent;

    private static final Logger LOGGER = LoggerFactory.getLogger(EventsDaoImpl.class);
    private final EnumMap<Sports, SportsDatabaseHelper> sportsHelperMap;



    @Override
    public Optional<Events> createEvents(long sessionId, Timestamp eventDate, String eventLocation, int maxAttendees, int winner, int participants) {
        Map<String,Object> values= Map.of(
                "s_id", sessionId,
                "scheduled_at", eventDate,
                "location", eventLocation,
                "max_participants", maxAttendees,
                "win_team", winner,
                "participants", participants,
                "finished", false
        );
        Number key= insertEvent.executeAndReturnKey(values);
        return Optional.of(new Events(key.longValue(), sessionId, eventDate.toString(), eventLocation, maxAttendees, winner, participants,false));
    }

    public List<Events> findEventsBySessionId(long s_id) {
        String sql = "SELECT * FROM event_sport WHERE s_id = ?";

        List<Events> events = jdbcTemplate.query(
                sql,
                (ps) -> ps.setLong(1, s_id),
                (rs, rowNum) -> new Events(
                        rs.getLong("ev_id"),
                        rs.getLong("s_id"),
                        rs.getString("scheduled_at"),
                        rs.getString("location"),
                        rs.getInt("max_participants"),
                        rs.getInt("win_team"),
                        rs.getInt("participants"),
                        rs.getBoolean("finished")
                )
        );


        return events;
    }

    @Override
    public boolean isInEvent(long eventId, UUID userId, Sports sports) {
        SportsDatabaseHelper helper = sportsHelperMap.get(sports);
        String sql =String.format("SELECT * FROM %s WHERE ev_id = ? AND u_id = ?",helper.getEventStatTableName());
        List<EventStat> events = jdbcTemplate.query(sql,
                (ps) -> {
                    ps.setLong(1, eventId);
                    ps.setObject(2, userId);
                },
                (rs, rowNum) -> helper.getEventStat().apply(rs,rowNum)
        );
        return !events.isEmpty();

    }

    @Deprecated
    @Override
    public boolean isInEvent(long eventId, UUID userId) {
        String sql = "SELECT * FROM event_futbol_stats WHERE ev_id = ? AND u_id = ?";
        List<FootballEventStat> events = jdbcTemplate.query(
                sql,
                (ps) -> {
                    ps.setLong(1, eventId);
                    ps.setObject(2, userId);
                },
                (rs, rowNum) -> new FootballEventStat(
                        rs.getLong("ev_id"),
                        rs.getObject("u_id",UUID.class),
                        rs.getInt("goals"),
                        rs.getInt("assists"),
                        rs.getInt("team"),
                        rs.getString("card_status"),
                        rs.getInt("minutes_played"),
                        rs.getBoolean("already_uploaded")
                )
        );

        return !events.isEmpty();
    }
    @Deprecated
    @Override
    public boolean isInTennisEvent(long eventId, UUID userId) {
        String sql = "SELECT * FROM event_tennis_stats WHERE ev_id = ? AND u_id = ?";
        List<TennisEventStat> match= jdbcTemplate.query(
                sql,
                (ps) -> {
                    ps.setLong(1, eventId);
                    ps.setObject(2, userId);
                },
                (rs, rowNum) -> new TennisEventStat(
                        rs.getLong("ev_id"),
                        rs.getObject("u_id",UUID.class),
                        rs.getInt("set_1_games_won"),
                        rs.getInt("set_2_games_won"),
                        rs.getInt("set_3_games_won"),
                        rs.getInt("set_4_games_won"),
                        rs.getInt("set_5_games_won"),
                        rs.getInt("aces"),
                        rs.getInt("double_faults"),
                        rs.getInt("team"),
                        rs.getBoolean("already_uploaded")
                )
        );
        return !match.isEmpty();
    }
    @Override
    public Integer getPlayersJoined(long sessionId) { //TENGO QUE CORREGIRLO ESTA MAL PARA QUE ME DIGA LA GENTE POR EVENTO
       /* String sql = "SELECT COUNT(*) FROM event_futbol_stats WHERE s_id = ?";
        return jdbcTemplate.queryForObject(sql, new Object[]{sessionId}, Integer.class);*/
        return 1;
    }

    @Override
    public void addUserToEvent(long eventId, UUID userId, Sports sports) {
        SportsDatabaseHelper helper = sportsHelperMap.get(sports);
        String sql =String.format("INSERT INTO %s (ev_id, u_id) VALUES (?, ?)",helper.getEventStatTableName());
        jdbcTemplate.update(sql, eventId, userId);
        incrementUserCountInEvent(eventId);
    }

    @Deprecated
    @Override
    public void addUserToEvent(long eventId, UUID userId) {
        String sql = "INSERT INTO event_futbol_stats (ev_id, u_id) VALUES (?, ?)";
        jdbcTemplate.update(sql, eventId, userId);
        incrementUserCountInEvent(eventId);
    }

    @Deprecated
    @Override
    public void addUserToTennisEvent(long eventId, UUID userId) {
        String sql = "INSERT INTO event_tennis_stats (ev_id, u_id) VALUES (?, ?)";
        jdbcTemplate.update(sql, eventId, userId);
        incrementUserCountInEvent(eventId);
    }
    private void incrementUserCountInEvent(long eventId) {
        String sql = "UPDATE event_sport SET participants = participants + 1 WHERE ev_id = ?";
        jdbcTemplate.update(sql, eventId);
    }



    @Override
    public List<String> peopleInEvent(long eventId) { //Esto ahora es el mail pero con usarios tiene que ser el nombre y apellido
        String sql = """
        SELECT ua.mail
        FROM event_futbol_stats efs
        JOIN user_accounts ua ON efs.u_id = ua.u_id
        WHERE efs.ev_id = ?
    """;
        return jdbcTemplate.queryForList(sql, String.class, eventId);
    }

    @Override
    public List<UserWithStats<EventStat>> getEventStatsWithUsers(long eventId, Sports sports) {
        SportsDatabaseHelper helper = sportsHelperMap.get(sports);
        String sql = String.format("SELECT * FROM %s as es JOIN user_accounts ON es.u_id = user_accounts.u_id WHERE ev_id = ?",helper.getEventStatTableName());
                return jdbcTemplate.query(
                sql,
                (ps) -> {
                    ps.setLong(1, eventId);
                    ps.setLong(2, eventId);
                },
                (rs, rowNum) -> new UserWithStats<EventStat>(
                        PersistanceUtils.getUserFromRs(rs, rowNum),
                        helper.getEventStat().apply(rs,rowNum),
                        rs.getBoolean("already_uploaded"))

        );
    }

//    /// TODO cambiar rs.getInt(minutesPlayed) por alguna mejor forma de ver si ya se agregaron las stats
//    @Override
//    public List<UserWithStats> getAlldata(long eventId) {
//        String sql = """
//
//                SELECT
//    ua.u_id AS user_id,
//    ua.firstname,
//    ua.lastname,
//    ua.birthdate,
//    ua.mail,
//    ua.password,
//    ua.gender,
//    ua.u_language,
//    ua.image_id,
//
//    -- Football stats
//    efs.ev_id AS futbol_ev_id,
//    efs.u_id AS futbol_u_id,
//    efs.goals,
//    efs.assists,
//    efs.team AS futbol_team,
//    efs.card_status,
//    efs.minutes_played,
//    efs.already_uploaded as futbol_already_uploaded,
//
//    -- Tennis stats
//    ets.ev_id AS tennis_ev_id,
//    ets.u_id AS tennis_u_id,
//    ets.set_1_games_won,
//    ets.set_2_games_won,
//    ets.set_3_games_won,
//    ets.set_4_games_won,
//    ets.set_5_games_won,
//    ets.aces,
//    ets.double_faults,
//    ets.team AS tennis_team,
//    ets.already_uploaded AS tennis_already_uploaded
//
//
//FROM user_accounts ua
//LEFT JOIN event_futbol_stats efs ON ua.u_id = efs.u_id AND efs.ev_id = ?
//LEFT JOIN event_tennis_stats ets ON ua.u_id = ets.u_id AND ets.ev_id = ?
//            """;
//
//        List<UserWithStats> ola= jdbcTemplate.query(
//                sql,
//                (ps) -> {
//                    ps.setLong(1, eventId);
//                    ps.setLong(2, eventId);
//                },
//                (rs, rowNum) -> new UserWithStats(
//                        PersistanceUtils.getUserFromRs(rs, rowNum),
//                        PersistanceUtils.getFootballEventFromRs(rs, rowNum),
//                        PersistanceUtils.getTennisMatchFromRs(rs, rowNum),
//                        rs.getBoolean("futbol_already_uploaded"))
//
//        );
//        LOGGER.info("ola: {}", ola);
//        return ola;
//    }


    /// TODO capaz se puede hacer generico pero me parece que es mas trabajo de lo que vale en este caso
    /// y de todas maneras vos en el front esto le pegas desde distintos endpoints con formularios distintos
    /// asi que por ahora lo voy a dejar asi
    @Override
    public void savePlayerStats(long eventId, UUID userId, int goals, int assists, int team, String card_status, int minutes_played) {
        final String query = "INSERT INTO event_futbol_stats (ev_id, u_id, goals, assists, team, card_status, minutes_played, already_uploaded) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, true) " +
                "ON CONFLICT (ev_id, u_id) DO UPDATE SET " +
                "goals = EXCLUDED.goals, " +
                "assists = EXCLUDED.assists, " +
                "team = EXCLUDED.team, " +
                "card_status = EXCLUDED.card_status, " +
                "minutes_played = EXCLUDED.minutes_played," +
                "already_uploaded = true";

        jdbcTemplate.update(query, eventId, userId, goals, assists, team, card_status, minutes_played);
    }

    @Override
    public void saveTennisStats(
            long eventId,
            UUID userId,
            Integer set1,
            Integer set2,
            Integer set3,
            Integer set4,
            Integer set5,
            int aces,
            int doubleFaults,
            int team
    ) {
        jdbcTemplate.update("""
        INSERT INTO event_tennis_stats (
            ev_id, u_id,
            set_1_games_won, set_2_games_won, set_3_games_won,
            set_4_games_won, set_5_games_won,
            aces, double_faults, team, already_uploaded
        ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, true)
        ON CONFLICT (ev_id, u_id)
        DO UPDATE SET
            set_1_games_won = EXCLUDED.set_1_games_won,
            set_2_games_won = EXCLUDED.set_2_games_won,
            set_3_games_won = EXCLUDED.set_3_games_won,
            set_4_games_won = EXCLUDED.set_4_games_won,
            set_5_games_won = EXCLUDED.set_5_games_won,
            aces = EXCLUDED.aces,
            double_faults = EXCLUDED.double_faults,
            team = EXCLUDED.team,
            already_uploaded = true
    """, eventId, userId, set1, set2, set3, set4, set5, aces, doubleFaults, team);
    }

    @Override
    public void saveWinningTeam(long eventId, int winner) {
        final String query = "UPDATE event_sport SET win_team = ?,finished = true WHERE ev_id = ?";
        jdbcTemplate.update(query, winner, eventId);
    }

    @Override
    public Map<Long, Boolean> getEventsJoinedByUser(long sessionId, UUID uId) {
        final String query = """
        SELECT es.ev_id, CASE WHEN (efs.u_id IS NOT NULL OR ets.u_id IS NOT NULL) THEN true ELSE false END as has_joined
        FROM event_sport es
        LEFT JOIN event_futbol_stats efs ON es.ev_id = efs.ev_id AND efs.u_id = ?
        LEFT JOIN event_tennis_stats ets ON es.ev_id = ets.ev_id AND ets.u_id = ?
        WHERE es.s_id = ?
    """;
        Map<Long, Boolean> eventsJoined = new HashMap<>();
        jdbcTemplate.query(
                query,
                ps -> {
                    ps.setObject(1, uId);
                    ps.setObject(2, uId);
                    ps.setLong(3, sessionId);
                },
                rs -> {
                    eventsJoined.put(rs.getLong("ev_id"), rs.getBoolean("has_joined"));
                }
        );

        return eventsJoined;
    }

    @Override
    public Optional<Events> getEvent(long eventId){
        final String query = "SELECT * FROM event_sport WHERE ev_id = ?";
        return jdbcTemplate.query(query,new Object[]{eventId},PersistanceUtils.EVENTS_MAPPER).stream().findFirst();
    }




    @Override
    public void saveTeams(long eventId, Map<Integer, List<UUID>> teams, Sports sports) {
        SportsDatabaseHelper helper = sportsHelperMap.get(sports);
        String sql = String.format("""
        INSERT INTO %s (ev_id, u_id, team, already_uploaded) VALUES (?, ?, ?, false)
        ON CONFLICT (ev_id, u_id) DO UPDATE SET team = EXCLUDED.team
        """,helper.getEventStatTableName());
            for (Integer teamId : teams.keySet()) {
                List<UUID> teamMembers = teams.get(teamId);
                for (UUID userId : teamMembers) {
                    jdbcTemplate.update(sql, eventId, userId, teamId);
                }
            }
    }

    @Deprecated
    @Override
    public boolean saveTennisTeams(long eventId, Map<Integer, List<UUID>> teams) {
        String sql = """
        INSERT INTO event_tennis_stats (ev_id, u_id, team, already_uploaded) VALUES (?, ?, ?,false)
        ON CONFLICT (ev_id, u_id) DO UPDATE SET team = EXCLUDED.team, already_uploaded = false
        """;

        try{
            for (Integer teamId : teams.keySet()) {
                List<UUID> teamMembers = teams.get(teamId);
                for (UUID userId : teamMembers) {
                    jdbcTemplate.update(sql, eventId, userId, teamId);
                }
            }
            return true;
        }
        catch (Exception e){
            return false;
        }
    }

    @Deprecated
    @Override
    public boolean saveTeams(long eventId, Map<Integer, List<UUID>> teams) {
        String sql = """
        INSERT INTO event_futbol_stats (ev_id, u_id, team, already_uploaded) VALUES (?, ?, ?, false)
        ON CONFLICT (ev_id, u_id) DO UPDATE SET team = EXCLUDED.team
        """;

        try{
            for (Integer teamId : teams.keySet()) {
                List<UUID> teamMembers = teams.get(teamId);
                for (UUID userId : teamMembers) {
                    jdbcTemplate.update(sql, eventId, userId, teamId);
                }
            }
            return true;
        }
        catch (Exception e){
            return false;
        }
    }
    //On conflict es lo que se corre si el insert me tira un error de que la key (ev_id, u_id) ya existe
    //DO es lo que hace
    //corro un UPDATE y seteo la columna team a EXCLUDED.team
    //EXCLUDED seria la row que intente insertar pero no me dejo xq ya existia la key

    //jdcb update parece ser una version no deprecated de correr QUERY para insertar
    //o updatear algo

    @Override
    public Map<Integer, List<User>> getTeams(long eventId, Sports sports) {
        SportsDatabaseHelper helper = sportsHelperMap.get(sports);
        String sql = String.format("""
                SELECT
                    ua.u_id,
                    ua.firstname,
                    ua.lastname,
                    ua.birthdate,
                    ua.mail,
                    ua.password,
                    ua.gender,
                    ua.u_language,
                    ua.image_id,
                    es.team
                    FROM %s es JOIN user_accounts ua ON es.u_id = ua.u_id
                    WHERE es.ev_id = ?
                    ORDER BY es.team
                """, helper.getEventStatTableName());
        List<UsersWithTeam> usersWithTeam = jdbcTemplate.query(
                sql, new Object[]{eventId}, (rs, rn) -> {
                    return new UsersWithTeam(
                            rs.getInt("team"),
                            PersistanceUtils.getUserFromRs(rs, rn)
                    );
                }
        );

        return createTeamMap(usersWithTeam);
    }


    private Map<Integer, List<User>> createTeamMap(List<UsersWithTeam> usersWithTeam) {
        Map<Integer, List<User>> teams = new HashMap<>();
        for (UsersWithTeam pair : usersWithTeam) {
            int team = pair.getTeam();
            User user = pair.getUser();
            List<User> teamList = teams.get(team);
            if (teamList == null) {
                teamList = new ArrayList<>();
            }
            teamList.add(user);
            teams.put(team, teamList);
        }
        return teams;
    }



    @Deprecated
    @Override
    public Map<Integer, List<User>> getTeamsTennis(long eventId) {
        String sql = """
                SELECT
                    ua.u_id AS user_id,
                    ua.firstname,
                    ua.lastname,
                    ua.birthdate,
                    ua.mail,
                    ua.password,
                    ua.gender,
                    ua.u_language,
                    ua.image_id,
                    ets.team
                    FROM event_tennis_stats ets
                    JOIN user_accounts ua ON ets.u_id = ua.u_id
                    WHERE ets.ev_id = ?
                    ORDER BY ets.team
                """;
        List<UsersWithTeam> usersWithTeam = jdbcTemplate.query(
                sql,new Object[]{eventId},(rs,rn) -> {
                    LOGGER.debug("TENNIS TEAM RESULTSET: {}", rs);
                    return new UsersWithTeam(
                            rs.getInt("team"),
                            PersistanceUtils.getUserFromRs(rs,rn)
                    );
                }
        );
        LOGGER.debug("TENNIS TEAM LIST: {}", usersWithTeam);

        Map<Integer, List<User>> teams = new HashMap<>();
        for (UsersWithTeam pair : usersWithTeam) {
            int team = pair.getTeam();
            User user = pair.getUser();
            List<User> teamList = teams.get(team);
            if (teamList == null) {
                teamList = new ArrayList<>();
            }
            teamList.add(user);
            teams.put(team, teamList);
        }

        return teams;
    }

    @Deprecated
    @Override
    public Map<Integer, List<User>> getTeams(long eventId) {


        String sql = """
                SELECT
                    ua.u_id AS user_id,
                    ua.firstname,
                    ua.lastname,
                    ua.birthdate,
                    ua.mail,
                    ua.password,
                    ua.gender,
                    ua.u_language,
                    ua.image_id,
                    es.team
                    FROM event_futbol_stats es
                    JOIN user_accounts ua ON es.u_id = ua.u_id
                    WHERE es.ev_id = ?
                    ORDER BY es.team
                """;


        List<UsersWithTeam> usersWithTeam = jdbcTemplate.query(
                sql,new Object[]{eventId},(rs,rn) -> {
                    return new UsersWithTeam(
                            rs.getInt("team"),
                            PersistanceUtils.getUserFromRs(rs,rn)
                    );
                }
        );


        //creo que se puede usar computeIfAbsent pero no entendi del todo como funciona
        Map<Integer, List<User>> teams = new HashMap<>();
        for (UsersWithTeam pair : usersWithTeam) {
            int team = pair.getTeam();
            User user = pair.getUser();
            List<User> teamList = teams.get(team);
            if (teamList == null) {
                teamList = new ArrayList<>();
            }
            teamList.add(user);
            teams.put(team, teamList);
        }

        return teams;


    }

    //TENGO Q CREAR UNO PARA TENNIS SIN Q SE ROMPA


    @Override
    public List<UserWithStats<? extends EventStat>> getEventUsersWithStats(long eventId, Sports sports){

        SportsDatabaseHelper helper = sportsHelperMap.get(sports);
        String sql = String.format("SELECT * FROM %s as es JOIN user_accounts ON es.u_id = user_accounts.u_id WHERE ev_id = ?",helper.getEventStatTableName());
        return jdbcTemplate.query(sql,new Object[]{eventId},(rs, rowNum) -> {
            LOGGER.info("TRYING TO GET USER USER FROM RS");
            User user = PersistanceUtils.getUserFromRs(rs, rowNum);
            LOGGER.info("TRYING TO GET STAT FROM RS");
            EventStat stat = helper.getEventStat().apply(rs,rowNum);
            LOGGER.info("CASTING TO T, STAT: {}", stat);


            return new UserWithStats<>(user,stat, rs.getBoolean("already_uploaded"));
        });

    }

    @Override
    public List<SessionFootballStats> getSessionFootballStatsByEvent(long eventId) {
        final String query = """
        SELECT sfus.s_id,
               sfus.u_id,
               sfus.goals,
               sfus.assists,
               sfus.minutes_played,
               sfus.yellow_cards,
               sfus.red_cards,
               sfus.participations,
               sfus.wins,
               sfus.defeats,
               sfus.winrate
        FROM sessionFootball_user_stats sfus
        WHERE sfus.s_id = (
            SELECT s_id
            FROM event_sport
            WHERE ev_id = ?
        )
    """;

        return jdbcTemplate.query(
                query,
                new Object[]{eventId},
                PersistanceUtils.SESSION_FOOTBALL_STATS_ROW_MAPPER
        );
    }



    @Deprecated
    @Override
    public List<UserWithStats<FootballEventStat>> getFootballEventUsersWithStats(long eventId) {
        String sql = "Select * from event_futbol_stats join user_accounts on  event_futbol_stats.u_id = user_accounts.u_id where ev_id = ?";
        return jdbcTemplate.query(sql, new Object[]{eventId}, (rs, rowNum) -> {
            FootballEventStat stat = PersistanceUtils.getFootballEventFromRs(rs, rowNum);
            User user = PersistanceUtils.getUserFromRs(rs, rowNum);
            return new UserWithStats<>(user, stat,false);
        });
    }

    @Deprecated
    @Override
    public List<UserWithStats<TennisEventStat>> getTennisEventUsersWithStats(long eventId) {
        String sql = "Select * from event_futbol_stats join user_accounts on  event_futbol_stats.u_id = user_accounts.u_id where ev_id = ?";
        return jdbcTemplate.query(sql, new Object[]{eventId}, (rs, rowNum) -> {
            TennisEventStat stat = PersistanceUtils.getTennisMatchFromRs(rs, rowNum);
            User user = PersistanceUtils.getUserFromRs(rs, rowNum);
            return new UserWithStats<>(user, stat,false);
        });
    }




    /// TODO esto cuando se usa y xq no hay un equivlente para futbol?
    @Override
    public List<TennisEventStat> getTennisInfo(long eventId) {
        final String query = "SELECT ev_id, u_id, set_1_games_won, set_2_games_won, set_3_games_won, " +
                "set_4_games_won, set_5_games_won, aces, double_faults, team,already_uploaded " +
                "FROM event_tennis_stats WHERE ev_id = ?";

        return jdbcTemplate.query(query, new Object[]{eventId}, (rs, rowNum) -> new TennisEventStat(
                rs.getLong("ev_id"),
                UUID.fromString(rs.getString("u_id")),
                rs.getInt("set_1_games_won"),
                rs.getInt("set_2_games_won"),
                rs.getInt("set_3_games_won"),
                rs.getInt("set_4_games_won"),
                rs.getInt("set_5_games_won"),
                rs.getInt("aces"),
                rs.getInt("double_faults"),
                rs.getInt("team"),
                rs.getBoolean("already_uploaded")
        ));
    }

    @Override
    public void editEvent(long eventId, Timestamp scheduledAtAsTimestamp, String location, int maxParticipants) {
        final String sql = "UPDATE event_sport SET scheduled_at = ?, location = ?, max_participants = ? WHERE ev_id = ?";
        jdbcTemplate.update(sql, scheduledAtAsTimestamp, location, maxParticipants, eventId);
    }

    @Override
    public void cancelEvent(long sessionId,long eventId) {
        final String sql = "DELETE from event_sport WHERE ev_id = ?";
        jdbcTemplate.update(sql, eventId);
    }

    @Override
    public void finishScheduledEvents() {
        final String sql = "UPDATE event_sport SET finished = true WHERE scheduled_at < NOW() AND finished = false";
        jdbcTemplate.update(sql);
    }

    @Override
    public void finishEvent(long sessionId, long eventId) {
        final String sql = "UPDATE event_sport SET finished = true WHERE ev_id = ?";
        jdbcTemplate.update(sql,eventId);
    }


    @Autowired
    public EventsDaoImpl(final DataSource dataSource) {
        jdbcTemplate = new JdbcTemplate(dataSource);
        insertEvent = new SimpleJdbcInsert(dataSource).withTableName("event_sport").usingGeneratedKeyColumns("ev_id");
        sportsHelperMap = PersistanceUtils.getHelperMap();
    }


    private static class UsersWithTeam{
        int team;
        User user;
        UsersWithTeam(int team, User user) {
            this.team = team;
            this.user = user;
        }
        public int getTeam() {
            return team;
        }
        public User getUser() {
            return user;
        }
    }

}

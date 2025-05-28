//package ar.edu.itba.paw.persistence.jdbc;
//
//import ar.edu.itba.paw.models.*;
//import ar.edu.itba.paw.models.event.*;
//import ar.edu.itba.paw.models.session.SessionFootballStats;
//import ar.edu.itba.paw.persistence.helper.SportsDatabaseHelper;
//import ar.edu.itba.paw.persistenceinterface.EventsDao;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
//
//import java.time.LocalDateTime;
//import java.util.*;
//
//import static ar.edu.itba.paw.persistence.jdbc.PersistanceUtils.EVENTS_MAPPER;
//
//
//
//
//public abstract class EventsDaoImpl implements EventsDao {
//    private final JdbcTemplate jdbcTemplate = new JdbcTemplate();
//    private final SimpleJdbcInsert insertEvent = new SimpleJdbcInsert(jdbcTemplate.getDataSource());
//
//
//    private static final Logger LOGGER = LoggerFactory.getLogger(EventsDaoImpl.class);
//
//    /// TODO hacer las constantes estaticas en vez de escribirlas cada vez.
//    /// eso para TODOS los daos
//
//
//    @Override
//    public Optional<Events> createEvents(Long sessionId, LocalDateTime eventDate, Long eventLocation, Long maxAttendees, Long winner, Long participants) {
//        Map<@org.jetbrains.annotations.NotNull String, ? extends Long> values= Map.of(
//                "s_id", sessionId,
//                "scheduled_at", eventDate,
//                "location", eventLocation,
//                "max_participants", maxAttendees,
//                "win_team", winner,
//                "finished", false,
//                "already_uploaded", false,
//                "invalid_event", false
//        );
//        Number key= insertEvent.executeAndReturnKey(values);
//        return Optional.of(new Events(key.longValue(), sessionId, null, eventLocation, maxAttendees, winner, participants,false,false,false));
//    }
//
//
//
//    public List<Events> findEventsBySessionId(long sId, int page, int pageSize) {
//        int offset = page * pageSize;
//        String sql =
//                "SELECT " +
//                        "  es.ev_id, es.s_id, es.scheduled_at, es.location, " +
//                        "  es.max_participants, es.win_team, " +
//                        "  es.finished, es.already_uploaded, es.invalid_event, " +
//                        "  ( SELECT COUNT(*) FROM (  " +
//                        "      SELECT 1 AS c FROM event_futbol_stats WHERE ev_id = es.ev_id   " +
//                        "      UNION ALL   " +
//                        "      SELECT 1 AS c FROM event_tennis_stats WHERE ev_id = es.ev_id   " +
//                        "    ) AS u(c)  " +
//                        "  ) AS participants  " +
//                        "FROM event_sport es  " +
//                        "WHERE es.s_id = ?  " +
//                        "ORDER BY es.scheduled_at  " +
//                        "LIMIT ? OFFSET ?";
//        return jdbcTemplate.query(
//                sql,
//                ps -> {
//                    ps.setLong(1, sId);
//                    ps.setInt(2, pageSize);
//                    ps.setInt(3, offset);
//                },
//                EVENTS_MAPPER
//        );
//    }
//    //Ese EVENTS_MAPPER de ahi arriba esta corriendo la funcion .mapRow con los parametros
//    //rs y rw. es una forma corta de escribir todo
//
//    @Override
//    public List<Events> findEventsBySessionIdAndFinished(long sessionId,
//                                                         int page,
//                                                         int pageSize,
//                                                         boolean finished) {
//        // Calcula el offset
//        int offset = page * pageSize;
//
//        String sql = "SELECT es.ev_id, es.s_id, es.scheduled_at, es.location, " +
//                "    es.max_participants, es.win_team, " +
//                "  es.finished, es.already_uploaded, es.invalid_event, " +
//                "(SELECT COUNT(*) from (SELECT 1 FROM event_futbol_stats efs WHERE es.ev_id = efs.ev_id UNION ALL SELECT 1 FROM event_tennis_stats ets WHERE ets.ev_id = es.ev_id)as e) as participants   "
//                + "FROM event_sport es "
//                + "WHERE s_id = ? "
//                + "  AND finished = ? "
//                + "ORDER BY scheduled_at "
//                + "LIMIT ? OFFSET ?";
//
//        return jdbcTemplate.query(
//                sql,
//                ps -> {
//                    ps.setLong(1, sessionId);
//                    ps.setBoolean(2, finished);
//                    ps.setInt(3, pageSize);
//                    ps.setInt(4, offset);
//                }, EVENTS_MAPPER
//        );
//    }
//
//
//
//    /// TODO GAGO
//    private static final String BASE_SQL_FOR_EVENTS = """
//    SELECT DISTINCT
//        es.ev_id,
//        es.s_id,
//        es.scheduled_at,
//        es.location,
//        es.max_participants,
//        es.win_team,
//        es.finished,
//        es.already_uploaded,
//        es.invalid_event,
//        ( SELECT COUNT(*) FROM (
//              SELECT 1
//                FROM event_futbol_stats eft
//               WHERE eft.ev_id = es.ev_id
//               UNION ALL
//              SELECT 1
//                FROM event_tennis_stats ett
//               WHERE ett.ev_id = es.ev_id
//          ) AS e
//        ) AS participants
//      FROM event_sport es
//      JOIN sport_session ss       ON es.s_id = ss.s_id
//      JOIN users_per_session ups  ON ss.s_id = ups.s_id
//      LEFT JOIN event_tennis_stats ets
//        ON es.ev_id = ets.ev_id
//       AND ets.u_id = ?
//       AND ets.team IS NOT NULL
//      LEFT JOIN event_futbol_stats efs
//        ON es.ev_id = efs.ev_id
//       AND efs.u_id = ?
//       AND efs.team IS NOT NULL
//     WHERE ups.u_id = ?
//""";
//
//
//
//    @Override
//    public List<Events> getUpcomingEventsByUserId(UUID u, int page, int pageSize) {
//        String sql = BASE_SQL_FOR_EVENTS + " AND es.finished = FALSE ORDER BY es.scheduled_at ASC LIMIT ? OFFSET ?";
//        return getEventsByUserId(u, page, pageSize, sql);
//    }
//
//    private List<Events> getEventsByUserId(UUID u, int page, int pageSize, String sql) {
//        return jdbcTemplate.query(sql, ps -> {
//            ps.setObject(1, u);
//            ps.setObject(2, u);
//            ps.setObject(3, u);
//            ps.setInt(4, pageSize);
//            ps.setInt(5, (page-1)*pageSize);
//        }, EVENTS_MAPPER);
//    }
//
//    @Override
//    public List<Events> getPastEventsByUserId(UUID u, int page, int pageSize) {
//        String sql = BASE_SQL_FOR_EVENTS + " AND es.finished = TRUE AND es.already_uploaded = FALSE ORDER BY es.scheduled_at DESC LIMIT ? OFFSET ?";
//        return getEventsByUserId(u, page, pageSize, sql);
//    }
//
//    @Override
//    public List<Events> getUploadedEventsByUserId(UUID u, int page, int pageSize) {
//        String sql = BASE_SQL_FOR_EVENTS + " AND es.already_uploaded = TRUE ORDER BY es.scheduled_at DESC LIMIT ? OFFSET ?";
//        return getEventsByUserId(u, page, pageSize, sql);
//    }
//
//
//    @Override
//    public boolean isInEvent(long eventId, UUID userId, Sports sports) {
//        SportsDatabaseHelper helper = SportsDatabaseHelper.forSport(sports);
//        String sql =String.format("SELECT * FROM %s WHERE ev_id = ? AND u_id = ?",helper.getEventStatTableName());
//        List<EventStat> events = jdbcTemplate.query(sql,
//                ps -> {
//                    ps.setLong(1, eventId);
//                    ps.setObject(2, userId);
//                },
//                (rs, rowNum) -> helper.getEventStat().mapRow(rs,rowNum)
//        );
//        return !events.isEmpty();
//
//    }
//
//
//
//    @Override
//    public int countParticipants(long eventId) {
//        final String sql =
//                "SELECT COUNT(*) FROM (  " +
//                        "  SELECT 1 AS c FROM event_futbol_stats WHERE ev_id = ?  " +
//                        "  UNION ALL  " +
//                        "  SELECT 1 AS c FROM event_tennis_stats WHERE ev_id = ?  " +
//                        ") AS u(c)";
//        return jdbcTemplate.queryForObject(sql, Integer.class, eventId, eventId);
//    }
//    @Override
//    public String getEventLocation(long eventId) {
//        final String sql = "SELECT location FROM event_sport WHERE ev_id = ?";
//        return jdbcTemplate.queryForObject(sql, String.class, eventId);
//    }
//
//
//    @Override
//    public void addUserToEvent(long eventId, UUID userId, Sports sports) {
//        SportsDatabaseHelper helper = SportsDatabaseHelper.forSport(sports);
//        String sql =String.format("INSERT INTO %s (ev_id, u_id) VALUES (?, ?)",helper.getEventStatTableName());
//        jdbcTemplate.update(sql, eventId, userId);
//
//    }
//
//    @Override
//    public LocalDateTime getEventDate(long eventId) {
//        String sql = "SELECT scheduled_at FROM event_sport WHERE ev_id = ?";
//        return jdbcTemplate.queryForObject(sql, LocalDateTime.class, eventId);
//    }
//
//
//    @Override
//    public List<User> getEventParticipants(long eventId, long sessionId, Sports sport) {
//        SportsDatabaseHelper helper = SportsDatabaseHelper.forSport(sport);
//        String sql = String.format("SELECT ua.u_id, ua.firstname, ua.lastname, ua.mail, ua.password, ua.u_language, ua.image_id, ua.is_guest,ua.is_verified FROM %s es JOIN user_accounts ua ON es.u_id = ua.u_id WHERE es.ev_id = ?",helper.getEventStatTableName());
//        return jdbcTemplate.query(sql,new Object[]{eventId}, PersistanceUtils::getUserFromRs);
//    }
//
//
//    @Override
//    public void saveFootballPlayerStats(long eventId,
//                                        UUID userId,
//                                        int goals,
//                                        int assists,
//                                        int team,
//                                        String card_status,
//                                        int minutes_played) {
//        // 1) Intento UPDATE
//        final String updateSql =
//                "UPDATE event_futbol_stats SET " +
//                        "  goals = ?, assists = ?, team = ?, card_status = ?, minutes_played = ? " +
//                        "WHERE ev_id = ? AND u_id = ?";
//        int rows = jdbcTemplate.update(updateSql,
//                goals, assists, team, card_status, minutes_played,
//                eventId, userId
//        );
//        if (rows == 0) {
//            // 2) Si no existía, hago INSERT
//            final String insertSql =
//                    "INSERT INTO event_futbol_stats " +
//                            "(ev_id, u_id, goals, assists, team, card_status, minutes_played) " +
//                            "VALUES (?, ?, ?, ?, ?, ?, ?)";
//            jdbcTemplate.update(insertSql,
//                    eventId, userId, goals, assists, team, card_status, minutes_played
//            );
//        }
//    }
//
//    @Override
//    public void saveTennisPlayerStats(long eventId,
//                                      UUID userId,
//                                      Integer set1,
//                                      Integer set2,
//                                      Integer set3,
//                                      Integer set4,
//                                      Integer set5,
//                                      int aces,
//                                      int doubleFaults,
//                                      int team) {
//        // 1) UPDATE
//        final String updateSql =
//                "UPDATE event_tennis_stats SET " +
//                        "  set_1_games_won = ?, set_2_games_won = ?, set_3_games_won = ?, " +
//                        "  set_4_games_won = ?, set_5_games_won = ?, aces = ?, double_faults = ?, team = ? " +
//                        "WHERE ev_id = ? AND u_id = ?";
//        int rows = jdbcTemplate.update(updateSql,
//                set1, set2, set3, set4, set5, aces, doubleFaults, team,
//                eventId, userId
//        );
//        if (rows == 0) {
//            // 2) INSERT
//            final String insertSql =
//                    "INSERT INTO event_tennis_stats " +
//                            "(ev_id, u_id, set_1_games_won, set_2_games_won, set_3_games_won, " +
//                            " set_4_games_won, set_5_games_won, aces, double_faults, team) " +
//                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
//            jdbcTemplate.update(insertSql,
//                    eventId, userId, set1, set2, set3, set4, set5, aces, doubleFaults, team
//            );
//        }
//    }
//    @Override
//    public void saveWinningTeam(long eventId, int winner) {
//        final String query = "UPDATE event_sport SET win_team = ?,finished = true WHERE ev_id = ?";
//        jdbcTemplate.update(query, winner, eventId);
//    }
//
//    @Override
//    public Map<Long, Boolean> getEventsJoinedByUserInSession(long sessionId, UUID uId) {
//        final String query = """
//        SELECT es.ev_id, CASE WHEN (efs.u_id IS NOT NULL OR ets.u_id IS NOT NULL) THEN true ELSE false END as has_joined
//        FROM event_sport es
//        LEFT JOIN event_futbol_stats efs ON es.ev_id = efs.ev_id AND efs.u_id = ?
//        LEFT JOIN event_tennis_stats ets ON es.ev_id = ets.ev_id AND ets.u_id = ?
//        WHERE es.s_id = ?
//    """;
//        Map<Long, Boolean> eventsJoined = new HashMap<>();
//        jdbcTemplate.query(
//                query,
//                ps -> {
//                    ps.setObject(1, uId);
//                    ps.setObject(2, uId);
//                    ps.setLong(3, sessionId);
//                },
//                rs -> {
//                    eventsJoined.put(rs.getLong("ev_id"), rs.getBoolean("has_joined"));
//                }
//        );
//
//        return eventsJoined;
//    }
//
//    @Override
//    public Optional<Events> getEvent(long eventId) {
//        String sql =
//                "SELECT " +
//                        "  es.ev_id, es.s_id, es.scheduled_at, es.location, " +
//                        "  es.max_participants, es.win_team, " +
//                        "  es.finished, es.already_uploaded, es.invalid_event, " +
//                        "  ( SELECT COUNT(*) FROM (  " +
//                        "      SELECT 1 AS c FROM event_futbol_stats WHERE ev_id = ?  " +
//                        "      UNION ALL  " +
//                        "      SELECT 1 AS c FROM event_tennis_stats WHERE ev_id = ?  " +
//                        "    ) AS u(c)  " +
//                        "  ) AS participants  " +
//                        "FROM event_sport es  " +
//                        "WHERE es.ev_id = ?";
//        return jdbcTemplate.query(
//                sql,
//                new Object[]{eventId, eventId, eventId},
//                EVENTS_MAPPER
//        ).stream().findFirst();
//    }
//
//
//
//
//
//    @Override
//    public void saveTeams(long eventId, Map<Integer, List<UUID>> teams, Sports sports) {
//        String table = SportsDatabaseHelper.forSport(sports).getEventStatTableName();
//        String updateSql = String.format(
//                "UPDATE %s SET team = ? WHERE ev_id = ? AND u_id = ?", table);
//        String insertSql = String.format(
//                "INSERT INTO %s (ev_id, u_id, team) VALUES (?, ?, ?)", table);
//
//        for (var entry : teams.entrySet()) {
//            int teamId = entry.getKey();
//            for (UUID userId : entry.getValue()) {
//                int rows = jdbcTemplate.update(updateSql, teamId, eventId, userId);
//                if (rows == 0) {
//                    jdbcTemplate.update(insertSql, eventId, userId, teamId);
//                }
//            }
//        }
//    }
//
//
//
//    //On conflict es lo que se corre si el insert me tira un error de que la key (ev_id, u_id) ya existe
//    //DO es lo que hace
//    //corro un UPDATE y seteo la columna team a EXCLUDED.team
//    //EXCLUDED seria la row que intente insertar pero no me dejo xq ya existia la key
//
//    //jdcb update parece ser una version no deprecated de correr QUERY para insertar
//    //o updatear algo
//
//    @Override
//    public Map<Integer, List<User>> getTeams(long eventId, Sports sports) {
//        SportsDatabaseHelper helper = SportsDatabaseHelper.forSport(sports);
//        String sql = String.format("""
//                SELECT
//                    ua.u_id,
//                    ua.firstname,
//                    ua.lastname,
//                    ua.mail,
//                    ua.password,
//                    ua.u_language,
//                    ua.image_id,
//                    ua.is_guest,
//                    ua.is_verified,
//                    es.team
//                    FROM %s es JOIN user_accounts ua ON es.u_id = ua.u_id
//                    WHERE es.ev_id = ?
//                    ORDER BY es.team
//                """, helper.getEventStatTableName());
//        List<UsersWithTeam> usersWithTeam = jdbcTemplate.query(
//                sql, new Object[]{eventId}, (rs, rn) -> {
//                    return new UsersWithTeam(
//                            rs.getInt("team"),
//                            PersistanceUtils.getUserFromRs(rs, rn)
//                    );
//                }
//        );
//
//        return createTeamMap(usersWithTeam);
//    }
//
//
//
//
//
//
//    private Map<Integer, List<User>> createTeamMap(List<UsersWithTeam> usersWithTeam) {
//        Map<Integer, List<User>> teams = new HashMap<>();
//        for (UsersWithTeam pair : usersWithTeam) {
//            int team = pair.getTeam();
//            User user = pair.getUser();
//            List<User> teamList = teams.get(team);
//            if (teamList == null) {
//                teamList = new ArrayList<>();
//            }
//            teamList.add(user);
//            teams.put(team, teamList);
//        }
//        return teams;
//    }
//
//    @Override
//    public List<UserWithEventStats<? extends EventStat>> getEventUsersWithStats(long eventId, Sports sports){
//
//        SportsDatabaseHelper helper = SportsDatabaseHelper.forSport(sports);
//        String sql = String.format("SELECT * FROM %s as es JOIN user_accounts ON es.u_id = user_accounts.u_id WHERE ev_id = ?",helper.getEventStatTableName());
//        return jdbcTemplate.query(sql,new Object[]{eventId},(rs, rowNum) -> {
//
//            User user = PersistanceUtils.getUserFromRs(rs, rowNum);
//
//            EventStat stat = helper.getEventStat().mapRow(rs,rowNum);
//
//
//
//            return new UserWithEventStats<>(user,stat);
//        });
//
//    }
//
//    @Override
//    public List<SessionFootballStats> getSessionFootballStatsByEvent(long eventId) {
//        final String query = """
//        SELECT sfus.s_id,
//               sfus.u_id,
//               sfus.goals,
//               sfus.assists,
//               sfus.minutes_played,
//               sfus.yellow_cards,
//               sfus.red_cards,
//               sfus.participations,
//               sfus.wins,
//               sfus.defeats,
//               sfus.win_rate
//        FROM sessionFootball_user_stats sfus
//        WHERE sfus.s_id = (
//            SELECT s_id
//            FROM event_sport
//            WHERE ev_id = ?
//        )
//    """;
//
//        return jdbcTemplate.query(
//                query,
//                new Object[]{eventId},
//                PersistanceUtils.SESSION_FOOTBALL_STATS_ROW_MAPPER
//        );
//    }
//
//
//    @Override
//    public void editEvent(long eventId, LocalDateTime scheduledAtAsTimestamp, Long location, Long maxParticipants) {
//        final String sql = "UPDATE event_sport SET scheduled_at = ?, location = ?, max_participants = ? WHERE ev_id = ?";
//        jdbcTemplate.update(sql, scheduledAtAsTimestamp, location, maxParticipants, eventId);
//    }
//
//    @Override
//    public void cancelEvent(long sessionId,long eventId) {
//        // Elimino si son las estadísticas de fútbol
//        final String deleteFootballStats = "DELETE FROM event_futbol_stats WHERE ev_id = ?";
//        jdbcTemplate.update(deleteFootballStats, eventId);
//
//        // Elimino si son las estadísticas de tenis
//        final String deleteTennisStats = "DELETE FROM event_tennis_stats WHERE ev_id = ?";
//        jdbcTemplate.update(deleteTennisStats, eventId);
//
//        final String sql = "DELETE from event_sport WHERE ev_id = ?";
//        jdbcTemplate.update(sql, eventId);
//    }
//
//    @Override
//    public void finishScheduledEvents() {
//
//        ///Check if invalid event and mark them
//        final String sql = "UPDATE event_sport SET invalid_event = true WHERE scheduled_at < NOW() AND finished = false and invalid_event = false " +
//                "AND (NOT EXISTS(select 1 " +
//                "            from event_futbol_stats eft " +
//                "            where eft.ev_id = event_sport.ev_id " +
//                "              and eft.team = 1 " +
//                "            UNION " +
//                "            select 1 " +
//                "            from event_tennis_stats ets " +
//                "            where ets.ev_id = event_sport.ev_id " +
//                "              and ets.team = 1) " +
//                "        OR NOT EXISTS(select 1 " +
//                "                   from event_futbol_stats eft " +
//                "                   where eft.ev_id = event_sport.ev_id " +
//                "                     and eft.team = 2 " +
//                "                   UNION " +
//                "                   select 1 " +
//                "                   from event_tennis_stats ets " +
//                "                   where ets.ev_id = event_sport.ev_id " +
//                "                     and ets.team = 2) " +
//                "        );";
//
//        /// finish valid events
//        final String sql2 = "update event_sport set finished = true where finished = false and scheduled_at < now() and invalid_event = false";
//        jdbcTemplate.update(sql);
//        jdbcTemplate.update(sql2);
//    }
//
//    @Override
//    public void finishEvent(long sessionId, long eventId) {
//        final String sql = "UPDATE event_sport SET finished = true WHERE ev_id = ?";
//        jdbcTemplate.update(sql,eventId);
//    }
//
//    @Override
//    public void setAlreadyUploaded(long eventId) {
//        final String sql = "UPDATE event_sport SET already_uploaded = true WHERE ev_id = ?";
//        jdbcTemplate.update(sql,eventId);
//    }
//
//    @Override
//    public void setInvalidEvent(long eventId,boolean value) {
//        final String sql = "UPDATE event_sport SET invalid_event = ? WHERE ev_id = ?";
//        jdbcTemplate.update(sql,value,eventId);
//    }
//
////
////    @Autowired
////    public EventsDaoImpl(final DataSource dataSource) {
////        jdbcTemplate = new JdbcTemplate(dataSource);
////        insertEvent = new SimpleJdbcInsert(dataSource).withTableName("event_sport").usingGeneratedKeyColumns("ev_id");
////
////    }
//
//
//    private static class UsersWithTeam{
//        int team;
//        User user;
//        UsersWithTeam(int team, User user) {
//            this.team = team;
//            this.user = user;
//        }
//        public int getTeam() {
//            return team;
//        }
//        public User getUser() {
//            return user;
//        }
//    }
//
//}

//package ar.edu.itba.paw.persistence;
//
//import ar.edu.itba.paw.models.Sports;
//import ar.edu.itba.paw.models.User;
//import ar.edu.itba.paw.models.event.EventStat;
//import ar.edu.itba.paw.models.event.Events;
//import ar.edu.itba.paw.models.event.FootballEventStat;
//import ar.edu.itba.paw.models.event.UserWithEventStats;
//import ar.edu.itba.paw.models.session.SessionFootballStats;
//import ar.edu.itba.paw.persistence.config.TestConfig;
//import org.junit.Before;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.test.annotation.Rollback;
//import org.springframework.test.context.ContextConfiguration;
//import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
//import org.springframework.test.jdbc.JdbcTestUtils;
//import org.springframework.transaction.annotation.Transactional;
//
//import javax.persistence.EntityManager;
//import javax.persistence.PersistenceContext;
//import javax.sql.DataSource;
//import java.sql.Timestamp;
//import java.time.LocalDateTime;
//import java.time.temporal.ChronoUnit;
//import java.util.List;
//import java.util.Map;
//import java.util.Optional;
//import java.util.UUID;
//
//import static org.junit.Assert.*;
//
//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(classes = TestConfig.class)
//@Transactional
//@Rollback
//public class EventsDaoJpaTest {
//
//    private static final Long TEST_SESSION_ID   = 1L;
//    private static final long TEST_EVENT_ID     = 2L;
//    private static final UUID   TEST_USER_ID      = UUID.randomUUID();
//    private static final String TEST_LOCATION     = "TestLocation";
//    private static final int    MAX_PARTICIPANTS  = 10;
//    private static final int    WINNER            = 0;
//
//    @Autowired
//    private DataSource ds;
//
//    @Autowired
//    private EventsDaoJpa eventsDao;
//
//    private JdbcTemplate jdbcTemplate;
//
//    @PersistenceContext
//    private EntityManager em;
//
//    @Before
//    public void setUp() {
//        jdbcTemplate = new JdbcTemplate(ds);
//
//        // 1) Usuario de prueba (con password para no violar NOT NULL)
//        jdbcTemplate.update(
//                "INSERT INTO user_accounts " +
//                        "(u_id, mail, firstname, lastname, password, is_guest, is_verified) " +
//                        "VALUES (?, ?, ?, ?, ?, FALSE, FALSE)",
//                TEST_USER_ID, "test@example.com", "Test", "User", "dummyPassword"
//        );
//
//        // 2) Sesión de prueba
//        jdbcTemplate.update(
//                "INSERT INTO sport_session " +
//                        "(s_id, creator_id, description, sport, location, max_participants, date_created, group_name) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, CURRENT_DATE, ?)",
//                TEST_SESSION_ID, TEST_USER_ID, "Test Session", "FOOTBALL", TEST_LOCATION, MAX_PARTICIPANTS, "Test Group"
//        );
//
//        // 3) Evento de prueba con ev_id fijo
//        jdbcTemplate.update(
//                "INSERT INTO event_sport " +
//                        "(ev_id, s_id, scheduled_at, location, max_participants, win_team, finished, already_uploaded, invalid_event) " +
//                        "VALUES (?, ?, CURRENT_TIMESTAMP, ?, ?, ?, FALSE, FALSE, FALSE)",
//                TEST_EVENT_ID, TEST_SESSION_ID, TEST_LOCATION, MAX_PARTICIPANTS, WINNER
//        );
//    }
//
//    @Test
//    public void testCreateEvents() {
//        // Act: creamos el evento
//        Optional<Events> optEvent = eventsDao.createEvents(
//                TEST_SESSION_ID,
//                LocalDateTime.now(),
//                TEST_LOCATION,
//                MAX_PARTICIPANTS,
//                WINNER,
//                0L
//        );
//
//        // Assert básico
//        assertTrue(optEvent.isPresent());
//        em.flush();
//
//        Events event = optEvent.get();
//        // Ahora sí vemos 2 filas en la tabla
//        assertEquals(TEST_SESSION_ID, event.getSession().getsId());
//        assertEquals(TEST_LOCATION,   event.getLocation());
//        assertEquals(2, JdbcTestUtils.countRowsInTable(jdbcTemplate, "event_sport"));
//        assertEquals(1, JdbcTestUtils.countRowsInTableWhere(
//                jdbcTemplate,
//                "event_sport",
//                "ev_id = " + event.getEvId()
//        ));
//    }
//
//
//    @Test
//    public void testFindEventsBySessionId() {
//        List<Events> events = eventsDao.findEventsBySessionId(
//                TEST_SESSION_ID, 0, 10
//        );
//
//        assertNotNull(events);
//        assertEquals(1, events.size());
//        assertEquals(TEST_SESSION_ID, events.get(0).getSession().getsId());
//    }
//
//    @Test
//    public void testFindEventsBySessionIdAndFinished() {
//
//        // 1) Inserto vía JDBC un segundo evento finalizado
//        final long finishedEvId = TEST_EVENT_ID + 1;
//        jdbcTemplate.update(
//                "INSERT INTO event_sport " +
//                        "(ev_id, s_id, scheduled_at, location, max_participants, win_team, finished, already_uploaded, invalid_event) " +
//                        "VALUES (?, ?, CURRENT_TIMESTAMP, ?, ?, ?, TRUE, FALSE, FALSE)",
//                finishedEvId,
//                TEST_SESSION_ID,
//                TEST_LOCATION,
//                MAX_PARTICIPANTS,
//                WINNER
//        );
//
//        em.clear();
//
//        List<Events> finished = eventsDao.findEventsBySessionIdAndFinished(
//                TEST_SESSION_ID,
//                0,
//                10,
//                true
//        );
//
//        // 4) Verificaciones
//        assertEquals(1, finished.size());
//        Events only = finished.get(0);
//        assertEquals(finishedEvId, only.getEvId());
//        assertTrue(only.isFinished());
//    }
//
//
//    @Test
//    public void testIsInEventFalse() {
//        em.clear();
//        assertFalse(eventsDao.isInEvent(TEST_EVENT_ID, TEST_USER_ID, Sports.FOOTBALL));
//    }
//
//
//    @Test
//    public void testCountParticipants() {
//        jdbcTemplate.update(
//                "INSERT INTO event_futbol_stats (ev_id, u_id) VALUES (?, ?)",
//                TEST_EVENT_ID, TEST_USER_ID
//        );
//        em.clear();
//        int count = eventsDao.countParticipants(TEST_EVENT_ID);
//        assertEquals(1, count);
//    }
//
//    @Test
//    public void testCountParticipantsZero() {
//        em.clear();
//        int count = eventsDao.countParticipants(TEST_EVENT_ID);
//        assertEquals(0, count);
//    }
//
//
//
//    @Test
//    public void testGetEventsJoinedByUser() {
//        // 1) Inserto un segundo evento directamente por JDBC
//        final long secondEvId = TEST_EVENT_ID + 1;
//        jdbcTemplate.update(
//                "INSERT INTO event_sport " +
//                        "(ev_id, s_id, scheduled_at, location, max_participants, win_team, finished, already_uploaded, invalid_event) " +
//                        "VALUES (?, ?, CURRENT_TIMESTAMP, ?, ?, ?, FALSE, FALSE, FALSE)",
//                secondEvId,
//                TEST_SESSION_ID,
//                TEST_LOCATION,
//                MAX_PARTICIPANTS,
//                WINNER
//        );
//
//        // 2) Inserto al usuario como participante de fútbol en el primer evento
//        jdbcTemplate.update(
//                "INSERT INTO event_futbol_stats VALUES (?, ?, 0, 0, 0, 0, 0)",
//                TEST_EVENT_ID,
//                TEST_USER_ID
//        );
//
//        // 3) Inserto al usuario como participante de tenis en el segundo evento
//        jdbcTemplate.update(
//                "INSERT INTO event_tennis_stats VALUES (?, ?, 0, 0, 0, 0, 0, 0, 0, 0)",
//                secondEvId,
//                TEST_USER_ID
//        );
//
//        em.clear();
//
//        Map<Long, Boolean> joined = eventsDao.getEventsJoinedByUserInSession(
//                TEST_SESSION_ID,
//                TEST_USER_ID
//        );
//
//        assertEquals(2, joined.size());
//        assertTrue(joined.get(TEST_EVENT_ID));
//        assertTrue(joined.get(secondEvId));
//    }
//
//
//    @Test
//    public void testGetEventParticipantsFootball() {
//        // 1) Preparo el participante en la tabla de fútbol sin usar el DAO
//        jdbcTemplate.update(
//                "INSERT INTO event_futbol_stats VALUES (?, ?, ?, ?, ?, ?, ?)",
//                TEST_EVENT_ID, TEST_USER_ID, 0, 0, 0, 0, 0
//        );
//
//        // 2) Limpio el contexto de JPA para forzar recarga desde BD
//        em.clear();
//
//
//        List<User> participants = eventsDao.getEventParticipants(
//                TEST_EVENT_ID,
//                TEST_SESSION_ID,
//                Sports.FOOTBALL
//        );
//
//        // 4) Verificaciones
//        assertEquals(1, participants.size());
//        assertEquals(TEST_USER_ID, participants.get(0).getuId());
//    }
//
//    @Test
//    public void testGetEventParticipantsTennis() {
//        jdbcTemplate.update(
//                "INSERT INTO event_tennis_stats VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
//                TEST_EVENT_ID, TEST_USER_ID, 0, 0, 0, 0, 0, 0, 0, 0
//        );
//
//        em.clear();
//
//        List<User> participants = eventsDao.getEventParticipants(
//                TEST_EVENT_ID,
//                TEST_SESSION_ID,
//                Sports.TENNIS
//        );
//
//        assertEquals(1, participants.size());
//        assertEquals(TEST_USER_ID, participants.getFirst().getuId());
//    }
//
//    @Test
//    public void testGetSessionFootballStatsByEvent() {
//        jdbcTemplate.update(
//                "UPDATE event_sport SET finished = ? WHERE ev_id = ?",
//                true, TEST_EVENT_ID
//        );
//        jdbcTemplate.update(
//                "INSERT INTO users_per_session (s_id, u_id) VALUES (?, ?)",
//                TEST_SESSION_ID, TEST_USER_ID
//        );
//        jdbcTemplate.update(
//                "INSERT INTO event_futbol_stats (ev_id, u_id, goals, assists, team, card_status, minutes_played) VALUES (?, ?, ?, ?, ?, ?, ?)",
//                TEST_EVENT_ID, TEST_USER_ID, 5, 3, 1, "Y", 80
//        );
//        List<SessionFootballStats> stats = eventsDao.getSessionFootballStatsByEvent(TEST_EVENT_ID, TEST_SESSION_ID);
//        assertEquals(1, stats.size());
//        SessionFootballStats sfs = stats.getFirst();
//        assertEquals(TEST_SESSION_ID, sfs.getSession().getsId());
//        assertEquals(TEST_USER_ID, sfs.getUser().getuId());
//        assertEquals(5, sfs.getGoals());
//        assertEquals(3, sfs.getAssists());
//
//    }
//
//    @Test
//    public void testAddUserToEventTennis_Unitario() {
//        eventsDao.addUserToEvent(TEST_EVENT_ID, TEST_USER_ID, Sports.TENNIS);
//
//        em.flush();
//        assertEquals(
//                1,
//                JdbcTestUtils.countRowsInTableWhere(
//                        jdbcTemplate,
//                        "event_tennis_stats",
//                        "ev_id = " + TEST_EVENT_ID + " AND u_id = '" + TEST_USER_ID + "'"
//                )
//        );
//
//        int count = jdbcTemplate.queryForObject(
//                "SELECT COUNT(*) FROM event_tennis_stats WHERE ev_id = ? AND u_id = ?",
//                Integer.class,
//                TEST_EVENT_ID,
//                TEST_USER_ID
//        );
//        assertEquals(1, count);
//    }
//
//    @Test
//    public void testSaveFootballPlayerStatsInsert() {
//        // 0) Precondición: asegurar que existe un FootballEventStat para evitar NPE
//        jdbcTemplate.update(
//                "INSERT INTO event_futbol_stats " +
//                        "(ev_id, u_id, goals, assists, team, card_status, minutes_played) " +
//                        "VALUES (?, ?, 0, 0, 0, 'N', 0)",
//                TEST_EVENT_ID, TEST_USER_ID
//        );
//
//        // 1) Llamada al método bajo prueba
//        eventsDao.saveFootballPlayerStats(
//                TEST_EVENT_ID,TEST_USER_ID,7,4,2,"N",75
//        );
//        em.flush();  // forzar persistencia de los cambios
//
//        // 2) Verificación de los valores en la base
//        Map<String,Object> row = jdbcTemplate.queryForMap(
//                "SELECT goals, assists, team, card_status, minutes_played " +
//                        "FROM event_futbol_stats WHERE ev_id = ? AND u_id = ?",
//                TEST_EVENT_ID, TEST_USER_ID
//        );
//        assertEquals(7, row.get("goals"));
//        assertEquals(4, row.get("assists"));
//        assertEquals(2, row.get("team"));
//        assertEquals("N", row.get("card_status"));
//        assertEquals(75, row.get("minutes_played"));
//    }
//
//
//    @Test
//    public void testSaveFootballPlayerStatsUpdate(){
//        // 1) Inserto el estado inicial
//        jdbcTemplate.update(
//                "INSERT INTO event_futbol_stats " +
//                        "(ev_id, u_id, goals, assists, team, card_status, minutes_played) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
//                TEST_EVENT_ID, TEST_USER_ID, 5, 2, 1, "Y", 60);
//
//        // 2) Llamo al DAO para actualizar
//        eventsDao.saveFootballPlayerStats(
//                TEST_EVENT_ID,
//                TEST_USER_ID, 10, 0, 1, "Y", 90
//        );
//
//        em.flush();
//
//        Map<String, Object> row = jdbcTemplate.queryForMap(
//                "SELECT goals, assists, team, card_status, minutes_played " +
//                        "FROM event_futbol_stats WHERE ev_id = ? AND u_id = ?",
//                TEST_EVENT_ID, TEST_USER_ID
//        );
//        assertEquals(10, row.get("goals"));
//        assertEquals(0,  row.get("assists"));
//        assertEquals(1,  row.get("team"));
//        assertEquals("Y",row.get("card_status"));
//        assertEquals(90, row.get("minutes_played"));
//    }
//
//
//    @Test
//    public void testSaveTennisPlayerStatsInsert() {
//        // 1) Pre–insertamos la fila para que em.find(...) no devuelva null
//        jdbcTemplate.update(
//                "INSERT INTO event_tennis_stats (ev_id, u_id, team) VALUES (?, ?, ?)",
//                TEST_EVENT_ID, TEST_USER_ID, 0
//        );
//        // Limpiamos el contexto JPA para forzar la lectura desde BD
//        em.flush();
//        em.clear();
//
//        // 2) Ahora llamamos al método bajo prueba
//        eventsDao.saveTennisPlayerStats(
//                TEST_EVENT_ID, TEST_USER_ID, 1, 1, 1, 1, 1, 3, 1, 2
//        );
//        em.flush();
//
//        // 3) Verificamos que se hayan actualizado los valores
//        Map<String, Object> row = jdbcTemplate.queryForMap(
//                "SELECT set_1_games_won, set_5_games_won, aces, double_faults, team " +
//                        "FROM event_tennis_stats WHERE ev_id = ? AND u_id = ?",
//                TEST_EVENT_ID, TEST_USER_ID
//        );
//        assertEquals(1, row.get("set_1_games_won"));
//        assertEquals(1, row.get("set_5_games_won"));
//        assertEquals(3, row.get("aces"));
//        assertEquals(1, row.get("double_faults"));
//        assertEquals(2, row.get("team"));
//    }
//
//
//    @Test
//    public void testSaveTennisPlayerStatsUpdate() {
//        // 1) Inserto valores iniciales en la tabla de tenis
//        jdbcTemplate.update(
//                "INSERT INTO event_tennis_stats " +
//                        "(ev_id, u_id, set_1_games_won, set_5_games_won, aces, double_faults, team) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
//                TEST_EVENT_ID, TEST_USER_ID, 2, 2, 2, 2, 1);
//
//        eventsDao.saveTennisPlayerStats(
//                TEST_EVENT_ID, TEST_USER_ID, 5, 4, 3, 2, 1, 8, 0, 1
//        );
//
//        em.flush();
//
//        Map<String, Object> row = jdbcTemplate.queryForMap(
//                "SELECT set_1_games_won, set_5_games_won, aces, double_faults, team " +
//                        "FROM event_tennis_stats WHERE ev_id = ? AND u_id = ?",
//                TEST_EVENT_ID, TEST_USER_ID
//        );
//        assertEquals(5,   row.get("set_1_games_won"));
//        assertEquals(1,   row.get("set_5_games_won"));
//        assertEquals(8,   row.get("aces"));
//        assertEquals(0,   row.get("double_faults"));
//        assertEquals(1,   row.get("team"));
//    }
//
//    @Test
//    public void testSaveTeamsFootballInsert_Unitario() {
//        UUID otherUser = UUID.randomUUID();
//        jdbcTemplate.update(
//                "INSERT INTO user_accounts " +
//                        "(u_id, mail, firstname, lastname, password, is_guest, is_verified) " +
//                        "VALUES (?, ?, ?, ?, ?, FALSE, FALSE)",
//                otherUser, "o@example.com", "O", "User", "dummyPassword"
//        );
//
//        jdbcTemplate.update(
//                "INSERT INTO event_futbol_stats " +
//                        "(ev_id, u_id, goals, assists, minutes_played, card_status, team) " +
//                        "VALUES (?, ?, 0, 0, 0, ?, 0)",
//                TEST_EVENT_ID, TEST_USER_ID, "none"
//        );
//        jdbcTemplate.update(
//                "INSERT INTO event_futbol_stats " +
//                        "(ev_id, u_id, goals, assists, minutes_played, card_status, team) " +
//                        "VALUES (?, ?, 0, 0, 0, ?, 0)",
//                TEST_EVENT_ID, otherUser, "none"
//        );
//
//        em.clear();
//
//        Map<Integer, List<UUID>> teams = Map.of(
//                1, List.of(TEST_USER_ID),
//                2, List.of(otherUser)
//        );
//        eventsDao.saveTeams(TEST_EVENT_ID, teams, Sports.FOOTBALL);
//        em.flush();
//
//        Integer team1 = jdbcTemplate.queryForObject(
//                "SELECT team FROM event_futbol_stats WHERE ev_id = ? AND u_id = ?",
//                Integer.class, TEST_EVENT_ID, TEST_USER_ID
//        );
//        Integer team2 = jdbcTemplate.queryForObject(
//                "SELECT team FROM event_futbol_stats WHERE ev_id = ? AND u_id = ?",
//                Integer.class, TEST_EVENT_ID, otherUser
//        );
//
//        assertEquals(Integer.valueOf(1), team1);
//        assertEquals(Integer.valueOf(2), team2);
//    }
//
//    @Test
//    public void testSaveTeamsFootballUpdate() {
//        UUID otherUser = UUID.randomUUID();
//        // 1) Damos de alta al otro usuario con todos los campos NOT NULL
//        jdbcTemplate.update(
//                "INSERT INTO user_accounts " +
//                        "(u_id, mail, firstname, lastname, password, is_guest, is_verified) " +
//                        "VALUES (?, ?, ?, ?, ?, FALSE, FALSE)",
//                otherUser, "o@example.com", "O", "User", "dummyPassword"
//        );
//
//        jdbcTemplate.update(
//                "INSERT INTO event_futbol_stats " +
//                        "(ev_id, u_id, goals, assists, team, card_status, minutes_played) " +
//                        "VALUES (?, ?, 0, 0, ?, 'N', 0)",
//                TEST_EVENT_ID, TEST_USER_ID, 1
//        );
//        jdbcTemplate.update(
//                "INSERT INTO event_futbol_stats " +
//                        "(ev_id, u_id, goals, assists, team, card_status, minutes_played) " +
//                        "VALUES (?, ?, 0, 0, ?, 'N', 0)",
//                TEST_EVENT_ID, otherUser, 2
//        );
//
//        // 3) Limpiamos caché JPA y lanzamos sólo el UPDATE
//        em.clear();
//        Map<Integer, List<UUID>> teams = Map.of(
//                1, List.of(otherUser),
//                2, List.of(TEST_USER_ID)
//        );
//        eventsDao.saveTeams(TEST_EVENT_ID, teams, Sports.FOOTBALL);
//        em.flush();
//
//        // 4) Verificamos que el campo `team` se haya intercambiado
//        Integer teamForTestUser = jdbcTemplate.queryForObject(
//                "SELECT team FROM event_futbol_stats WHERE ev_id = ? AND u_id = ?",
//                Integer.class, TEST_EVENT_ID, TEST_USER_ID
//        );
//        Integer teamForOther    = jdbcTemplate.queryForObject(
//                "SELECT team FROM event_futbol_stats WHERE ev_id = ? AND u_id = ?",
//                Integer.class, TEST_EVENT_ID, otherUser
//        );
//
//        assertEquals(Integer.valueOf(2), teamForTestUser);
//        assertEquals(Integer.valueOf(1), teamForOther);
//    }
//
//
//    @Test
//    public void testSaveTeamsTennis_Update() {
//        UUID otherUser = UUID.randomUUID();
//        // 1) Damos de alta al otro usuario correctamente
//        jdbcTemplate.update(
//                "INSERT INTO user_accounts " +
//                        "(u_id, mail, firstname, lastname, password, is_guest, is_verified) " +
//                        "VALUES (?, ?, ?, ?, ?, FALSE, FALSE)",
//                otherUser, "o@example.com", "O", "User", "dummyPassword"
//        );
//
//        // 2) Pre-insertamos ambas filas en event_tennis_stats con todos los campos a 0
//        jdbcTemplate.update(
//                "INSERT INTO event_tennis_stats " +
//                        "(ev_id, u_id, set_1_games_won, set_2_games_won, set_3_games_won, " +
//                        " set_4_games_won, set_5_games_won, aces, double_faults, team) " +
//                        "VALUES (?, ?, 0, 0, 0, 0, 0, 0, 0, 0)",
//                TEST_EVENT_ID, TEST_USER_ID
//        );
//        jdbcTemplate.update(
//                "INSERT INTO event_tennis_stats " +
//                        "(ev_id, u_id, set_1_games_won, set_2_games_won, set_3_games_won, " +
//                        " set_4_games_won, set_5_games_won, aces, double_faults, team) " +
//                        "VALUES (?, ?, 0, 0, 0, 0, 0, 0, 0, 0)",
//                TEST_EVENT_ID, otherUser
//        );
//
//        // 3) Clear JPA cache y ejecutamos solo el UPDATE
//        em.clear();
//        Map<Integer, List<UUID>> teams = Map.of(
//                1, List.of(TEST_USER_ID),
//                2, List.of(otherUser)
//        );
//        eventsDao.saveTeams(TEST_EVENT_ID, teams, Sports.TENNIS);
//        em.flush();
//
//        // 4) Comprobamos que el `team` se actualizó
//        Integer teamForTestUser = jdbcTemplate.queryForObject(
//                "SELECT team FROM event_tennis_stats WHERE ev_id = ? AND u_id = ?",
//                Integer.class, TEST_EVENT_ID, TEST_USER_ID
//        );
//        Integer teamForOther    = jdbcTemplate.queryForObject(
//                "SELECT team FROM event_tennis_stats WHERE ev_id = ? AND u_id = ?",
//                Integer.class, TEST_EVENT_ID, otherUser
//        );
//
//        assertEquals(Integer.valueOf(1), teamForTestUser);
//        assertEquals(Integer.valueOf(2), teamForOther);
//    }
//
//    @Test
//    public void testCancelEvent() {
//
//        eventsDao.cancelEvent(TEST_SESSION_ID, TEST_EVENT_ID);
//        em.flush();
//
//        int remaining = JdbcTestUtils.countRowsInTableWhere(
//                jdbcTemplate,
//                "event_sport",
//                "ev_id = " + TEST_EVENT_ID
//        );
//        assertEquals(0, remaining);
//    }
//
//    @Test
//    public void testFinishEvent() {
//        eventsDao.finishEvent(TEST_SESSION_ID, TEST_EVENT_ID);
//
//        em.flush();
//        Boolean finished = jdbcTemplate.queryForObject(
//                "SELECT finished FROM event_sport WHERE ev_id = ?",
//                Boolean.class, TEST_EVENT_ID
//        );
//        assertTrue(finished);
//    }
//
//    @Test
//    public void testSetAlreadyUploaded() {
//        eventsDao.setAlreadyUploaded(TEST_EVENT_ID);
//        em.flush();
//
//        Boolean uploaded = jdbcTemplate.queryForObject(
//                "SELECT already_uploaded FROM event_sport WHERE ev_id = ?",
//                Boolean.class, TEST_EVENT_ID
//        );
//        assertTrue(uploaded);
//    }
//
//    @Test
//    public void testSetInvalidEvent() {
//        eventsDao.setInvalidEvent(TEST_EVENT_ID, true);
//        em.flush();
//
//        Boolean invalid = jdbcTemplate.queryForObject(
//                "SELECT invalid_event FROM event_sport WHERE ev_id = ?",
//                Boolean.class, TEST_EVENT_ID
//        );
//        assertTrue(invalid);
//    }
//
//
//    @Test
//    public void testGetEvent() {
//        Optional<Events> result = eventsDao.getEvent(TEST_EVENT_ID);
//        em.flush();
//        assertTrue(result.isPresent());
//        assertEquals(TEST_EVENT_ID, result.get().getEvId());
//        assertEquals(TEST_SESSION_ID, result.get().getSession().getsId());
//    }
//
//    @Test
//    public void testAddUserToEvent() {
//        // Ejecutamos solo el método bajo prueba
//        eventsDao.addUserToEvent(TEST_EVENT_ID, TEST_USER_ID, Sports.FOOTBALL);
//        // Forzamos el flush para que la inserción llegue a la BD
//        em.flush();
//
//        // Comprobamos directamente en la BD que se creó exactamente una fila
//        int count = jdbcTemplate.queryForObject(
//                "SELECT COUNT(*) FROM event_futbol_stats WHERE ev_id = ? AND u_id = ?",
//                Integer.class,
//                TEST_EVENT_ID,
//                TEST_USER_ID
//        );
//        assertEquals(1, count);
//    }
//
//
//    @Test
//    public void testSaveWinningTeam() {
//        int winningTeam = 2;
//        eventsDao.saveWinningTeam(TEST_EVENT_ID, winningTeam);
//
//        em.flush();
//        var result = jdbcTemplate.queryForMap(
//                "SELECT win_team, finished FROM event_sport WHERE ev_id = ?",
//                TEST_EVENT_ID);
//        assertEquals(winningTeam, result.get("win_team"));
//    }
//
//    @Test
//    public void testGetEventLocation() {
//        String loc = eventsDao.getEventLocation(TEST_EVENT_ID);
//        assertEquals(TEST_LOCATION, loc);
//    }
//
//    @Test
//    public void testGetEventDate() {
//        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
//        LocalDateTime date = eventsDao.getEventDate(TEST_EVENT_ID);
//        LocalDateTime expected = now.toLocalDateTime().truncatedTo(ChronoUnit.MINUTES);
//        LocalDateTime actual = date.truncatedTo(ChronoUnit.MINUTES);
//        assertEquals(expected, actual);
//    }
//
//    @Test
//    public void testGetEventStatsWithUsers() {
//        jdbcTemplate.update(
//                "INSERT INTO event_futbol_stats " +
//                        "(ev_id, u_id, goals, assists, team, card_status, minutes_played) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
//                TEST_EVENT_ID, TEST_USER_ID, 2, 1, 1, "Y", 90
//        );
//
//        List<UserWithEventStats<? extends EventStat>> list = eventsDao.getEventUsersWithStats(TEST_EVENT_ID, Sports.FOOTBALL);
//        assertEquals(1, list.size());
//
//        FootballEventStat stat = (FootballEventStat) list.getFirst().getEventStat();
//        assertEquals(2, stat.getGoals());
//        assertEquals(1, stat.getAssists());
//    }
//
//    @Test
//    public void testGetEventUsersWithStats() {
//        jdbcTemplate.update(
//                "INSERT INTO event_futbol_stats " +
//                        "(ev_id, u_id, goals, assists, team, card_status, minutes_played) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
//                TEST_EVENT_ID, TEST_USER_ID, 3, 0, 2, "R", 60
//        );
//
//        List<UserWithEventStats<? extends EventStat>> list =
//                eventsDao.getEventUsersWithStats(TEST_EVENT_ID, Sports.FOOTBALL);
//        assertEquals(1, list.size());
//
//        FootballEventStat stat = (FootballEventStat) list.getFirst().getEventStat();
//        assertEquals(3, stat.getGoals());
//    }
//}
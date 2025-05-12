package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.persistence.config.TestConfig;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.jdbc.JdbcTestUtils;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Transactional
public class EventsDaoImplTest {

    private static final long TEST_SESSION_ID = 1;
    private static final long TEST_EVENT_ID   = 1;
    private static final long TEST_2EVENT_ID   = 2;
    private static final UUID TEST_USER_ID    = UUID.randomUUID();
    private static final String TEST_LOCATION = "TestLocation";
    private static final int MAX_PARTICIPANTS = 10;
    private static final int WINNER           = 0;

    @Autowired
    private DataSource ds;

    @Autowired
    private EventsDaoImpl eventsDao;

    private JdbcTemplate jdbcTemplate;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
        // Limpio tablas en un orden seguro
        JdbcTestUtils.deleteFromTables(jdbcTemplate,
                "event_futbol_stats",
                "event_tennis_stats",
                "users_per_session",
                "event_sport",
                "sport_session",
                "user_accounts");

        jdbcTemplate.update(
                "INSERT INTO user_accounts (u_id, mail, firstname, lastname) VALUES (?, ?, ?, ?)",
                TEST_USER_ID, "test@example.com", "Test", "User"
        );

        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        jdbcTemplate.update(
                "INSERT INTO sport_session " +
                        "(s_id, creator_id, description, sport, location, max_participants, date_created, group_name) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                TEST_SESSION_ID,
                TEST_USER_ID,
                "Test Session",
                "FOOTBALL",
                TEST_LOCATION,
                MAX_PARTICIPANTS,
                now,
                "Test Group"
        );
    }

    @After
    public void tearDown() {
        JdbcTestUtils.deleteFromTables(jdbcTemplate,
                "event_futbol_stats",
                "event_tennis_stats",
                "users_per_session",
                "event_sport",
                "sport_session",
                "user_accounts");
    }

    @Test
    public void testCreateEvents() {
        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
        Optional<Events> event = eventsDao.createEvents(
                TEST_SESSION_ID,
                eventDate,
                TEST_LOCATION,
                MAX_PARTICIPANTS,
                WINNER,
                0
        );

        assertTrue(event.isPresent());
        assertEquals(TEST_SESSION_ID, event.get().getS_id());
        assertEquals(TEST_LOCATION,   event.get().getLocation());
        // sólo compruebo que haya 1 fila en event_sport
        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "event_sport"));
    }

    @Test
    public void testFindEventsBySessionId() {
        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
        jdbcTemplate.update(
                "INSERT INTO event_sport " +
                        "(ev_id, s_id, scheduled_at, location, max_participants, win_team) " +
                        "VALUES (?, ?, ?, ?, ?, ?)",
                TEST_EVENT_ID,
                TEST_SESSION_ID,
                eventDate,
                TEST_LOCATION,
                MAX_PARTICIPANTS,
                WINNER
        );

        List<Events> events = eventsDao.findEventsBySessionId(
                TEST_SESSION_ID, 0, 10
        );

        assertNotNull(events);
        assertEquals(1, events.size());
        assertEquals(TEST_SESSION_ID, events.get(0).getS_id());
    }

    @Test
    public void testFindEventsBySessionIdAndFinished() {
        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
        // Evento no finished
        jdbcTemplate.update(
                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team, finished) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
                TEST_EVENT_ID, TEST_SESSION_ID, eventDate, TEST_LOCATION, MAX_PARTICIPANTS, WINNER, false
        );
        // Evento finished
        jdbcTemplate.update(
                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team, finished) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
                TEST_2EVENT_ID, TEST_SESSION_ID, eventDate, TEST_LOCATION, MAX_PARTICIPANTS, WINNER, true
        );
        List<Events> finished = eventsDao.findEventsBySessionIdAndFinished(TEST_SESSION_ID, 0, 10, true);
        assertEquals(1, finished.size());
        assertTrue(finished.stream().allMatch(Events::isFinished));
    }

    @Test
    public void testIsInEventTrue() {
        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
        jdbcTemplate.update(
                "INSERT INTO event_sport " +
                        "(ev_id, s_id, scheduled_at, location, max_participants, win_team) " +
                        "VALUES (?, ?, ?, ?, ?, ?)",
                TEST_EVENT_ID,
                TEST_SESSION_ID,
                eventDate,
                TEST_LOCATION,
                MAX_PARTICIPANTS,
                WINNER
        );
        jdbcTemplate.update(
                "INSERT INTO event_futbol_stats (ev_id, u_id) VALUES (?, ?)",
                TEST_EVENT_ID, TEST_USER_ID
        );

        assertTrue(eventsDao.isInEvent(
                TEST_EVENT_ID, TEST_USER_ID, Sports.FOOTBALL));
    }

    @Test
    public void testIsInEventFalse() {
        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
        jdbcTemplate.update(
                "INSERT INTO event_sport " +
                        "(ev_id, s_id, scheduled_at, location, max_participants, win_team) " +
                        "VALUES (?, ?, ?, ?, ?, ?)",
                TEST_EVENT_ID,
                TEST_SESSION_ID,
                eventDate,
                TEST_LOCATION,
                MAX_PARTICIPANTS,
                WINNER
        );

        assertFalse(eventsDao.isInEvent(
                TEST_EVENT_ID, TEST_USER_ID, Sports.FOOTBALL));
    }

    @Test
    public void testCountParticipants() {
        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
        jdbcTemplate.update(
                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team) VALUES (?, ?, ?, ?, ?, ?)",
                TEST_EVENT_ID, TEST_SESSION_ID, eventDate, TEST_LOCATION, MAX_PARTICIPANTS, WINNER
        );
        jdbcTemplate.update("INSERT INTO event_futbol_stats (ev_id, u_id) VALUES (?, ?)", TEST_EVENT_ID, TEST_USER_ID);
        jdbcTemplate.update("INSERT INTO event_tennis_stats (ev_id, u_id) VALUES (?, ?)", TEST_EVENT_ID, TEST_USER_ID);
        int count = eventsDao.countParticipants(TEST_EVENT_ID);
        assertEquals(2, count);
    }

    @Test
    public void testGetEventsJoinedByUser() {
        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
        // Dos eventos
        jdbcTemplate.update("INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team) VALUES (?, ?, ?, ?, ?, ?)", TEST_EVENT_ID, TEST_SESSION_ID, eventDate, TEST_LOCATION, MAX_PARTICIPANTS, WINNER);
        jdbcTemplate.update("INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team) VALUES (?, ?, ?, ?, ?, ?)", TEST_2EVENT_ID, TEST_SESSION_ID, eventDate, TEST_LOCATION, MAX_PARTICIPANTS, WINNER);
        // User se une a ambos
        jdbcTemplate.update("INSERT INTO event_futbol_stats (ev_id, u_id) VALUES (?, ?)", TEST_EVENT_ID, TEST_USER_ID);
        jdbcTemplate.update("INSERT INTO event_tennis_stats (ev_id, u_id) VALUES (?, ?)", TEST_2EVENT_ID, TEST_USER_ID);
        Map<Long, Boolean> joined = eventsDao.getEventsJoinedByUser(TEST_SESSION_ID, TEST_USER_ID);
        assertEquals(2, joined.size());
        assertTrue(joined.get(TEST_EVENT_ID));
        assertTrue(joined.get(TEST_2EVENT_ID));
    }

    // 4

    @Test
    public void testGetEventParticipantsFootball() {
        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        // preparo el evento
        jdbcTemplate.update(
                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team) VALUES (?, ?, ?, ?, ?, ?)",
                TEST_EVENT_ID, TEST_SESSION_ID, now, TEST_LOCATION, MAX_PARTICIPANTS, WINNER
        );
        // inserto al usuario como participante de fútbol
        jdbcTemplate.update(
                "INSERT INTO event_futbol_stats (ev_id, u_id) VALUES (?, ?)",
                TEST_EVENT_ID, TEST_USER_ID
        );
        // ejecuto y verifico
        List<User> participants = eventsDao.getEventParticipants(
                TEST_EVENT_ID, TEST_SESSION_ID, Sports.FOOTBALL
        );
        assertEquals(1, participants.size());
        assertEquals(TEST_USER_ID, participants.get(0).getU_id());
    }

    @Test
    public void testGetEventParticipantsTennis() {
        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        // preparo el evento
        jdbcTemplate.update(
                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team) VALUES (?, ?, ?, ?, ?, ?)",
                TEST_EVENT_ID, TEST_SESSION_ID, now, TEST_LOCATION, MAX_PARTICIPANTS, WINNER
        );
        // inserto al usuario como participante de tenis
        jdbcTemplate.update(
                "INSERT INTO event_tennis_stats (ev_id, u_id) VALUES (?, ?)",
                TEST_EVENT_ID, TEST_USER_ID
        );
        // ejecuto y verifico
        List<User> participants = eventsDao.getEventParticipants(
                TEST_EVENT_ID, TEST_SESSION_ID, Sports.TENNIS
        );
        assertEquals(1, participants.size());
        assertEquals(TEST_USER_ID, participants.get(0).getU_id());
    }

    @Test
    public void testGetSessionFootballStatsByEvent() {
        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        // inserto evento y asociación sesión–usuario
        jdbcTemplate.update(
                "INSERT INTO event_sport " +
                        "(ev_id, s_id, scheduled_at, location, max_participants, win_team, finished) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
                TEST_EVENT_ID, TEST_SESSION_ID, now, TEST_LOCATION, MAX_PARTICIPANTS, WINNER, true
        );
        jdbcTemplate.update(
                "INSERT INTO users_per_session (s_id, u_id) VALUES (?, ?)",
                TEST_SESSION_ID, TEST_USER_ID
        );
        // estatísticas de fútbol para ese usuario
        jdbcTemplate.update(
                "INSERT INTO event_futbol_stats (ev_id, u_id, goals, assists, team, card_status, minutes_played) VALUES (?, ?, ?, ?, ?, ?, ?)",
                TEST_EVENT_ID, TEST_USER_ID, 5, 3, 1, "Y", 80
        );
        // ejecuto y verifico
        List<SessionFootballStats> stats = eventsDao.getSessionFootballStatsByEvent(TEST_EVENT_ID);
        assertEquals(1, stats.size());
        SessionFootballStats sfs = stats.get(0);
        assertEquals(TEST_SESSION_ID, sfs.getS_id());
        assertEquals(TEST_USER_ID, sfs.getU_id());
        assertEquals(5, sfs.getGoals());
        assertEquals(3, sfs.getAssists());
    }

    @Test
    public void testGetTennisInfo() {
        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        // preparo el evento
        jdbcTemplate.update(
                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team) VALUES (?, ?, ?, ?, ?, ?)",
                TEST_EVENT_ID, TEST_SESSION_ID, now, TEST_LOCATION, MAX_PARTICIPANTS, WINNER
        );
        // inserto datos de tenis
        jdbcTemplate.update(
                "INSERT INTO event_tennis_stats (ev_id, u_id, set_1_games_won, set_2_games_won, set_3_games_won, set_4_games_won, set_5_games_won, aces, double_faults, team) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                TEST_EVENT_ID, TEST_USER_ID,
                1, 2, 3, 4, 5,
                6, 2, 1
        );
        // ejecuto y verifico
        List<TennisEventStat> matches = eventsDao.getTennisInfo(TEST_EVENT_ID);
        assertEquals(1, matches.size());
        TennisEventStat te = matches.get(0);
        assertEquals(TEST_EVENT_ID,   te.getEv_id());
        assertEquals(TEST_USER_ID,    te.getU_id());
        assertEquals((Integer) 1, te.getSet_1_games_won());
        assertEquals(6, te.getAces());
    }

    @Test
    public void testAddUserToEventTennis() {
        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        // preparo el evento
        jdbcTemplate.update(
                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team) " +
                        "VALUES (?, ?, ?, ?, ?, ?)",
                TEST_EVENT_ID, TEST_SESSION_ID, now, TEST_LOCATION, MAX_PARTICIPANTS, WINNER
        );
        // llamo al método genérico para TENNIS
        eventsDao.addUserToEvent(TEST_EVENT_ID, TEST_USER_ID, Sports.TENNIS);
        // verifico la participación
        assertTrue(eventsDao.isInEvent(TEST_EVENT_ID, TEST_USER_ID, Sports.TENNIS));
        // y la fila en la tabla específica
        int count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM event_tennis_stats WHERE ev_id = ? AND u_id = ?",
                Integer.class, TEST_EVENT_ID, TEST_USER_ID
        );
        assertEquals(1, count);
    }

    @Test
    public void testSaveFootballPlayerStatsInsertAndUpdate() {
        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        // creo el evento
        jdbcTemplate.update(
                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team) " +
                        "VALUES (?, ?, ?, ?, ?, ?)",
                TEST_EVENT_ID, TEST_SESSION_ID, now, TEST_LOCATION, MAX_PARTICIPANTS, WINNER
        );
        // primera inserción
        eventsDao.saveFootballPlayerStats(TEST_EVENT_ID, TEST_USER_ID, 7, 4, 2, "N", 75);
        Map<String,Object> row = jdbcTemplate.queryForMap(
                "SELECT goals, assists, team, card_status, minutes_played " +
                        "  FROM event_futbol_stats WHERE ev_id = ? AND u_id = ?",
                TEST_EVENT_ID, TEST_USER_ID
        );
        assertEquals(7, row.get("goals"));
        assertEquals(4, row.get("assists"));
        assertEquals(2, row.get("team"));
        assertEquals("N", row.get("card_status"));
        assertEquals(75, row.get("minutes_played"));
        // actualización ON CONFLICT
        eventsDao.saveFootballPlayerStats(TEST_EVENT_ID, TEST_USER_ID, 10, 0, 1, "Y", 90);
        row = jdbcTemplate.queryForMap(
                "SELECT goals, assists, team, card_status, minutes_played " +
                        "  FROM event_futbol_stats WHERE ev_id = ? AND u_id = ?",
                TEST_EVENT_ID, TEST_USER_ID
        );
        assertEquals(10, row.get("goals"));
        assertEquals(0, row.get("assists"));
        assertEquals(1, row.get("team"));
        assertEquals("Y", row.get("card_status"));
        assertEquals(90, row.get("minutes_played"));
    }

    @Test
    public void testSaveTennisPlayerStatsInsertAndUpdate() {
        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        jdbcTemplate.update(
                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team) " +
                        "VALUES (?, ?, ?, ?, ?, ?)",
                TEST_EVENT_ID, TEST_SESSION_ID, now, TEST_LOCATION, MAX_PARTICIPANTS, WINNER
        );
        // inserción inicial
        eventsDao.saveTennisPlayerStats(TEST_EVENT_ID, TEST_USER_ID,
                1, 1, 1, 1, 1, 3, 1, 2
        );
        Map<String,Object> row = jdbcTemplate.queryForMap(
                "SELECT set_1_games_won, set_5_games_won, aces, double_faults, team " +
                        "  FROM event_tennis_stats WHERE ev_id = ? AND u_id = ?",
                TEST_EVENT_ID, TEST_USER_ID
        );
        assertEquals(1, row.get("set_1_games_won"));
        assertEquals(1, row.get("set_5_games_won"));
        assertEquals(3, row.get("aces"));
        assertEquals(1, row.get("double_faults"));
        assertEquals(2, row.get("team"));
        // actualización ON CONFLICT
        eventsDao.saveTennisPlayerStats(TEST_EVENT_ID, TEST_USER_ID,
                5, 4, 3, 2, 1, 8, 0, 1
        );
        row = jdbcTemplate.queryForMap(
                "SELECT set_1_games_won, set_5_games_won, aces, double_faults, team " +
                        "  FROM event_tennis_stats WHERE ev_id = ? AND u_id = ?",
                TEST_EVENT_ID, TEST_USER_ID
        );
        assertEquals(5, row.get("set_1_games_won"));
        assertEquals(1, row.get("set_5_games_won"));
        assertEquals(8, row.get("aces"));
        assertEquals(0, row.get("double_faults"));
        assertEquals(1, row.get("team"));
    }

    @Test
    public void testSaveTeamsFootballInsertAndUpdate() {
        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        // preparo evento y usuarios
        jdbcTemplate.update(
                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team) VALUES (?, ?, ?, ?, ?, ?)",
                TEST_EVENT_ID, TEST_SESSION_ID, now, TEST_LOCATION, MAX_PARTICIPANTS, WINNER
        );
        UUID otherUser = UUID.randomUUID();
        jdbcTemplate.update(
                "INSERT INTO user_accounts (u_id, mail, firstname, lastname) VALUES (?, ?, ?, ?)",
                otherUser, "o@example.com", "O", "User"
        );
        // primer mapa de equipos
        Map<Integer,List<UUID>> teams = Map.of(
                1, List.of(TEST_USER_ID),
                2, List.of(otherUser)
        );
        eventsDao.saveTeams(TEST_EVENT_ID, teams, Sports.FOOTBALL);
        Map<String,Object> row1 = jdbcTemplate.queryForMap(
                "SELECT team FROM event_futbol_stats WHERE ev_id = ? AND u_id = ?",
                TEST_EVENT_ID, TEST_USER_ID
        );
        Map<String,Object> row2 = jdbcTemplate.queryForMap(
                "SELECT team FROM event_futbol_stats WHERE ev_id = ? AND u_id = ?",
                TEST_EVENT_ID, otherUser
        );
        assertEquals(1, row1.get("team"));
        assertEquals(2, row2.get("team"));
        // invierto asignaciones
        teams = Map.of(
                1, List.of(otherUser),
                2, List.of(TEST_USER_ID)
        );
        eventsDao.saveTeams(TEST_EVENT_ID, teams, Sports.FOOTBALL);
        row1 = jdbcTemplate.queryForMap(
                "SELECT team FROM event_futbol_stats WHERE ev_id = ? AND u_id = ?",
                TEST_EVENT_ID, TEST_USER_ID
        );
        row2 = jdbcTemplate.queryForMap(
                "SELECT team FROM event_futbol_stats WHERE ev_id = ? AND u_id = ?",
                TEST_EVENT_ID, otherUser
        );
        assertEquals(2, row1.get("team"));
        assertEquals(1, row2.get("team"));
    }

    @Test
    public void testSaveTeamsTennisInsertAndUpdate() {
        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        jdbcTemplate.update(
                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team) VALUES (?, ?, ?, ?, ?, ?)",
                TEST_EVENT_ID, TEST_SESSION_ID, now, TEST_LOCATION, MAX_PARTICIPANTS, WINNER
        );
        UUID otherUser = UUID.randomUUID();
        jdbcTemplate.update(
                "INSERT INTO user_accounts (u_id, mail, firstname, lastname) VALUES (?, ?, ?, ?)",
                otherUser, "o@example.com", "O", "User"
        );
        Map<Integer,List<UUID>> teams = Map.of(
                1, List.of(TEST_USER_ID),
                2, List.of(otherUser)
        );
        eventsDao.saveTeams(TEST_EVENT_ID, teams, Sports.TENNIS);
        Map<String,Object> row1 = jdbcTemplate.queryForMap(
                "SELECT team FROM event_tennis_stats WHERE ev_id = ? AND u_id = ?",
                TEST_EVENT_ID, TEST_USER_ID
        );
        Map<String,Object> row2 = jdbcTemplate.queryForMap(
                "SELECT team FROM event_tennis_stats WHERE ev_id = ? AND u_id = ?",
                TEST_EVENT_ID, otherUser
        );
        assertEquals(1, row1.get("team"));
        assertEquals(2, row2.get("team"));
        // actualizo
        teams = Map.of(
                1, List.of(otherUser),
                2, List.of(TEST_USER_ID)
        );
        eventsDao.saveTeams(TEST_EVENT_ID, teams, Sports.TENNIS);
        row1 = jdbcTemplate.queryForMap(
                "SELECT team FROM event_tennis_stats WHERE ev_id = ? AND u_id = ?",
                TEST_EVENT_ID, TEST_USER_ID
        );
        row2 = jdbcTemplate.queryForMap(
                "SELECT team FROM event_tennis_stats WHERE ev_id = ? AND u_id = ?",
                TEST_EVENT_ID, otherUser
        );
        assertEquals(2, row1.get("team"));
        assertEquals(1, row2.get("team"));
    }

    @Test
    public void testEditEvent() {
        // Inserto evento original
        Timestamp oldDate = Timestamp.valueOf(LocalDateTime.now());
        jdbcTemplate.update(
                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team) " +
                        "VALUES (?, ?, ?, ?, ?, ?)",
                TEST_EVENT_ID, TEST_SESSION_ID, oldDate, TEST_LOCATION, MAX_PARTICIPANTS, WINNER
        );

        // Nuevo estado
        Timestamp newDate     = Timestamp.valueOf(LocalDateTime.now().plusDays(1));
        String    newLocation = "ModifiedLocation";
        int       newMax      = 20;

        // Ejecuto editEvent
        eventsDao.editEvent(TEST_EVENT_ID, newDate, newLocation, newMax);

        // Verifico cambios
        Map<String,Object> row = jdbcTemplate.queryForMap(
                "SELECT scheduled_at, location, max_participants FROM event_sport WHERE ev_id = ?",
                TEST_EVENT_ID
        );
        Timestamp dbDate = (Timestamp) row.get("scheduled_at");
        assertEquals(
                newDate.toLocalDateTime().truncatedTo(ChronoUnit.SECONDS),
                dbDate .toLocalDateTime().truncatedTo(ChronoUnit.SECONDS)
        );
        assertEquals(newLocation,  row.get("location"));
        assertEquals(newMax,       ((Number)row.get("max_participants")).intValue());
    }

    @Test
    public void testCancelEvent() {
        // Inserto evento + stats
        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        jdbcTemplate.update(
                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team) " +
                        "VALUES (?, ?, ?, ?, ?, ?)",
                TEST_EVENT_ID, TEST_SESSION_ID, now, TEST_LOCATION, MAX_PARTICIPANTS, WINNER
        );
        jdbcTemplate.update("INSERT INTO event_futbol_stats (ev_id, u_id) VALUES (?, ?)", TEST_EVENT_ID, TEST_USER_ID);
        jdbcTemplate.update("INSERT INTO event_tennis_stats (ev_id, u_id) VALUES (?, ?)", TEST_EVENT_ID, TEST_USER_ID);

        // Ejecuto cancelEvent
        eventsDao.cancelEvent(TEST_SESSION_ID, TEST_EVENT_ID);

        // Debe desaparecer todo
        assertEquals(0, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "event_sport",       "ev_id = " + TEST_EVENT_ID));
        assertEquals(0, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "event_futbol_stats", "ev_id = " + TEST_EVENT_ID));
        assertEquals(0, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "event_tennis_stats","ev_id = " + TEST_EVENT_ID));
    }

    @Test
    public void testFinishEvent() {
        // Inserto evento no terminado
        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        jdbcTemplate.update(
                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team, finished) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
                TEST_EVENT_ID, TEST_SESSION_ID, now, TEST_LOCATION, MAX_PARTICIPANTS, WINNER, false
        );

        // Ejecuto finishEvent
        eventsDao.finishEvent(TEST_SESSION_ID, TEST_EVENT_ID);

        // Debe quedar finished = true
        Boolean finished = jdbcTemplate.queryForObject(
                "SELECT finished FROM event_sport WHERE ev_id = ?",
                Boolean.class, TEST_EVENT_ID
        );
        assertTrue(finished);
    }

    @Test
    public void testSetAlreadyUploaded() {
        // Inserto evento no subido
        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        jdbcTemplate.update(
                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team, already_uploaded) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
                TEST_EVENT_ID, TEST_SESSION_ID, now, TEST_LOCATION, MAX_PARTICIPANTS, WINNER, false
        );

        // Marco como subido
        eventsDao.setAlreadyUploaded(TEST_EVENT_ID);

        Boolean uploaded = jdbcTemplate.queryForObject(
                "SELECT already_uploaded FROM event_sport WHERE ev_id = ?",
                Boolean.class, TEST_EVENT_ID
        );
        assertTrue(uploaded);
    }

    @Test
    public void testSetInvalidEvent() {
        // Inserto evento válido
        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        jdbcTemplate.update(
                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team, invalid_event) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
                TEST_EVENT_ID, TEST_SESSION_ID, now, TEST_LOCATION, MAX_PARTICIPANTS, WINNER, false
        );

        // Marco como inválido
        eventsDao.setInvalidEvent(TEST_EVENT_ID, true);

        Boolean invalid = jdbcTemplate.queryForObject(
                "SELECT invalid_event FROM event_sport WHERE ev_id = ?",
                Boolean.class, TEST_EVENT_ID
        );
        assertTrue(invalid);
    }

    @Test
    public void testFinishScheduledEvents() {
        Timestamp past   = Timestamp.valueOf(LocalDateTime.now().minusHours(1));
        // 1) Evento sin stats → inválido
        jdbcTemplate.update(
                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team, finished) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
                TEST_EVENT_ID, TEST_SESSION_ID, past, TEST_LOCATION, MAX_PARTICIPANTS, WINNER, false
        );
        // 2) Evento con ambos equipos → terminado
        long validId = TEST_2EVENT_ID;
        jdbcTemplate.update(
                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team, finished) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
                validId, TEST_SESSION_ID, past, TEST_LOCATION, MAX_PARTICIPANTS, WINNER, false
        );
        UUID other = UUID.randomUUID();
        jdbcTemplate.update(
                "INSERT INTO user_accounts (u_id, mail, firstname, lastname) VALUES (?, ?, ?, ?)",
                other, "u2@example.com", "U2", "User"
        );
        jdbcTemplate.update("INSERT INTO event_futbol_stats (ev_id, u_id, team) VALUES (?, ?, ?)", validId, TEST_USER_ID, 1);
        jdbcTemplate.update("INSERT INTO event_futbol_stats (ev_id, u_id, team) VALUES (?, ?, ?)", validId, other,      2);

        // Ejecuto finalización
        eventsDao.finishScheduledEvents();

        // 1) Debe quedar invalid_event=true, finished=false
        Boolean inv1 = jdbcTemplate.queryForObject("SELECT invalid_event FROM event_sport WHERE ev_id = ?", Boolean.class, TEST_EVENT_ID);
        Boolean fin1 = jdbcTemplate.queryForObject("SELECT finished       FROM event_sport WHERE ev_id = ?", Boolean.class, TEST_EVENT_ID);
        assertTrue(inv1);
        assertFalse(fin1);

        // 2) Debe quedar finished=true, invalid_event=false
        Boolean inv2 = jdbcTemplate.queryForObject("SELECT invalid_event FROM event_sport WHERE ev_id = ?", Boolean.class, validId);
        Boolean fin2 = jdbcTemplate.queryForObject("SELECT finished       FROM event_sport WHERE ev_id = ?", Boolean.class, validId);
        assertFalse(inv2);
        assertTrue(fin2);
    }

    @Test
    public void testGetEvent() {
        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
        jdbcTemplate.update(
                "INSERT INTO event_sport " +
                        "(ev_id, s_id, scheduled_at, location, max_participants, win_team) " +
                        "VALUES (?, ?, ?, ?, ?, ?)",
                TEST_EVENT_ID,
                TEST_SESSION_ID,
                eventDate,
                TEST_LOCATION,
                MAX_PARTICIPANTS,
                WINNER
        );

        Optional<Events> result = eventsDao.getEvent(TEST_EVENT_ID);
        assertTrue(result.isPresent());
        assertEquals(TEST_EVENT_ID, result.get().getEv_id());
        assertEquals(TEST_SESSION_ID, result.get().getS_id());
    }

    @Test
    public void testAddUserToEvent() {
        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
        jdbcTemplate.update(
                "INSERT INTO event_sport " +
                        "(ev_id, s_id, scheduled_at, location, max_participants, win_team) " +
                        "VALUES (?, ?, ?, ?, ?, ?)",
                TEST_EVENT_ID,
                TEST_SESSION_ID,
                eventDate,
                TEST_LOCATION,
                MAX_PARTICIPANTS,
                WINNER
        );

        eventsDao.addUserToEvent(
                TEST_EVENT_ID, TEST_USER_ID, Sports.FOOTBALL);

        assertTrue(eventsDao.isInEvent(
                TEST_EVENT_ID, TEST_USER_ID, Sports.FOOTBALL));

        // en lugar de leer 'participants', contamos la fila en event_futbol_stats
        int statsCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM event_futbol_stats WHERE ev_id = ? AND u_id = ?",
                Integer.class,
                TEST_EVENT_ID, TEST_USER_ID
        );
        assertEquals(1, statsCount);
    }

    @Test
    public void testSaveWinningTeam() {
        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
        jdbcTemplate.update(
                "INSERT INTO event_sport " +
                        "(ev_id, s_id, scheduled_at, location, max_participants, win_team, finished) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
                TEST_EVENT_ID,
                TEST_SESSION_ID,
                eventDate,
                TEST_LOCATION,
                MAX_PARTICIPANTS,
                WINNER,
                false
        );

        int winningTeam = 2;
        eventsDao.saveWinningTeam(TEST_EVENT_ID, winningTeam);

        var result = jdbcTemplate.queryForMap(
                "SELECT win_team, finished FROM event_sport WHERE ev_id = ?",
                TEST_EVENT_ID);
        assertEquals(winningTeam, result.get("win_team"));
        assertEquals(true,        result.get("finished"));
    }

    @Test
    public void testGetEventLocation() {
        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        jdbcTemplate.update(
                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team) VALUES (?, ?, ?, ?, ?, ?)",
                TEST_EVENT_ID, TEST_SESSION_ID, now, TEST_LOCATION, MAX_PARTICIPANTS, WINNER
        );

        String loc = eventsDao.getEventLocation(TEST_EVENT_ID);
        assertEquals(TEST_LOCATION, loc);
    }

    @Test
    public void testGetEventDate() {
        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        jdbcTemplate.update(
                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team) VALUES (?, ?, ?, ?, ?, ?)",
                TEST_EVENT_ID, TEST_SESSION_ID, now, TEST_LOCATION, MAX_PARTICIPANTS, WINNER
        );

        Timestamp date = eventsDao.getEventDate(TEST_EVENT_ID);
        // Comparamos solo hasta los minutos
        LocalDateTime expected = now.toLocalDateTime().truncatedTo(ChronoUnit.MINUTES);
        LocalDateTime actual   = date.toLocalDateTime().truncatedTo(ChronoUnit.MINUTES);
        assertEquals(expected, actual);
    }

    @Test
    public void testGetPlayersJoined() {
        // this method currently returns a constant 1
        int joined = eventsDao.getPlayersJoined(TEST_SESSION_ID);
        assertEquals(1, joined);
    }


    @Test
    public void testGetEventStatsWithUsers() {
        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        // Una sola llamada: primero creamos el evento padre, luego la fila de stats
        jdbcTemplate.execute(
                "INSERT INTO event_sport " +
                        "  (ev_id, s_id, scheduled_at, location, max_participants, win_team) " +
                        "VALUES (" + TEST_EVENT_ID + ", " + TEST_SESSION_ID + ", '" + now + "', '" + TEST_LOCATION + "', " +
                        MAX_PARTICIPANTS + ", " + WINNER + "); " +
                        "INSERT INTO event_futbol_stats " +
                        "  (ev_id, u_id, goals, assists, team, card_status, minutes_played) " +
                        "VALUES (" + TEST_EVENT_ID + ", '" + TEST_USER_ID + "', 2, 1, 1, 'Y', 90)"
        );

        List<UserWithStats<EventStat>> list =
                eventsDao.getEventStatsWithUsers(TEST_EVENT_ID, Sports.FOOTBALL);
        assertEquals(1, list.size());

        // Asegúrate de que getStat() devuelve un FootballEventStat
        FootballEventStat stat = (FootballEventStat) list.get(0).getEvent();
        assertEquals(2, stat.getGoals());
        assertEquals(1, stat.getAssists());
    }

    // todo chequearlo chuan porque usa genericos si lo estoy testeando bien deberia ser tanto de tennis como de gutbol no ?
    @Test
    public void testGetEventUsersWithStats() {
        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        jdbcTemplate.execute(
                "INSERT INTO event_sport " +
                        "  (ev_id, s_id, scheduled_at, location, max_participants, win_team) " +
                        "VALUES (" + TEST_EVENT_ID + ", " + TEST_SESSION_ID + ", '" + now + "', '" + TEST_LOCATION + "', " +
                        MAX_PARTICIPANTS + ", " + WINNER + "); " +
                        "INSERT INTO event_futbol_stats " +
                        "  (ev_id, u_id, goals, assists, team, card_status, minutes_played) " +
                        "VALUES (" + TEST_EVENT_ID + ", '" + TEST_USER_ID + "', 3, 0, 2, 'R', 60)"
        );

        List<UserWithStats<? extends EventStat>> list =
                eventsDao.getEventUsersWithStats(TEST_EVENT_ID, Sports.FOOTBALL);
        assertEquals(1, list.size());

        FootballEventStat stat = (FootballEventStat) list.get(0).getEvent();
        assertEquals(3, stat.getGoals());
    }




}

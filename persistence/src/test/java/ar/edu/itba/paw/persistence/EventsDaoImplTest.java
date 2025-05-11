package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.event.Events;
import ar.edu.itba.paw.models.Sports;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.jdbc.JdbcTestUtils;

import javax.sql.DataSource;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
public class EventsDaoImplTest {

    private static final long TEST_SESSION_ID = 1;
    private static final long TEST_EVENT_ID   = 1;
    private static final UUID TEST_USER_ID    = UUID.randomUUID();
    private static final String TEST_LOCATION = "Test Location";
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

        // Creo un usuario de prueba
        jdbcTemplate.update(
                "INSERT INTO user_accounts (u_id, mail, firstname, lastname) VALUES (?, ?, ?, ?)",
                TEST_USER_ID, "test@example.com", "Test", "User"
        );

        // Creo una sesión sin columna 'participants'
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
                0            // aunque recibas este parámetro, tu DAO ya no lo usará en el INSERT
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
}

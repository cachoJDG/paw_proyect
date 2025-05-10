//package ar.edu.itba.paw.persistence;
//
//import ar.edu.itba.paw.models.Events;
//import ar.edu.itba.paw.models.Sports;
//import org.junit.After;
//import org.junit.Before;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.test.context.ContextConfiguration;
//import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
//import org.springframework.test.jdbc.JdbcTestUtils;
//
//import javax.sql.DataSource;
//import java.sql.Timestamp;
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.Optional;
//import java.util.UUID;
//
//import static org.junit.Assert.*;
//
//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(classes = TestConfig.class)
//public class EventsDaoImplTest {
//
//    private static final long TEST_SESSION_ID = 1;
//    private static final long TEST_EVENT_ID   = 1;
//    private static final UUID TEST_USER_ID    = UUID.randomUUID();
//    private static final String TEST_LOCATION = "Test Location";
//    private static final int MAX_PARTICIPANTS = 10;
//    private static final int WINNER           = 0;
//    private static final int PARTICIPANTS     = 0;
//
//    @Autowired
//    private DataSource ds;
//
//    @Autowired
//    private EventsDaoImpl eventsDao;
//
//    private JdbcTemplate jdbcTemplate;
//
//    @Before
//    public void setUp() {
//        jdbcTemplate = new JdbcTemplate(ds);
//        // Clean up all relevant tables
//        JdbcTestUtils.deleteFromTables(jdbcTemplate,
//                "event_sport",
//                "event_futbol_stats",
//                "event_tennis_stats",
//                "users_per_session",
//                "sport_session",
//                "user_accounts");
//
//        // Insert a user
//        jdbcTemplate.update(
//                "INSERT INTO user_accounts (u_id, mail, firstname, lastname) VALUES (?, ?, ?, ?)",
//                TEST_USER_ID, "test@example.com", "Test", "User"
//        );
//
//        // Insert a session – note: no current_participants column in HSQLDB schema
//        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
//        jdbcTemplate.update(
//                "INSERT INTO sport_session " +
//                        "(s_id, creator_id, description, sport, location, max_participants, date_created, group_name) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
//                TEST_SESSION_ID,
//                TEST_USER_ID,
//                "Test Session",
//                "FOOTBALL",
//                TEST_LOCATION,
//                MAX_PARTICIPANTS,
//                now,
//                "Test Group"
//        );
//    }
//
//    @After
//    public void tearDown() {
//        JdbcTestUtils.deleteFromTables(jdbcTemplate,
//                "event_futbol_stats",
//                "event_tennis_stats",
//                "users_per_session",
//                "event_sport",
//                "sport_session",
//                "user_accounts");
//    }
//
//    @Test
//    public void testCreateEvents() {
//        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
//        Optional<Events> event = eventsDao.createEvents(
//                TEST_SESSION_ID, eventDate, TEST_LOCATION, MAX_PARTICIPANTS, WINNER, PARTICIPANTS
//        );
//
//        assertTrue(event.isPresent());
//        assertEquals(TEST_SESSION_ID, event.get().getS_id());
//        assertEquals(TEST_LOCATION,   event.get().getLocation());
//        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "event_sport"));
//
//        //NO Borrar  Como debugear algo que me daba mal
////        List<Map<String,Object>> rows = jdbcTemplate.queryForList("SELECT * FROM event_sport");
////        System.out.println("event_sport rows after createEvents():");
////        rows.forEach(System.out::println);
////
////        int count = JdbcTestUtils.countRowsInTable(jdbcTemplate, "event_sport");
////        assertEquals("expected exactly one row in event_sport, but got: " + count,
////                1, count);
//    }
//
////    @Test
////    public void testFindEventsBySessionId() {
////        // Insert one event
////        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
////        jdbcTemplate.update(
////                "INSERT INTO event_sport " +
////                        "(ev_id, s_id, scheduled_at, location, max_participants, win_team, participants) " +
////                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
////                TEST_EVENT_ID,
////                TEST_SESSION_ID,
////                eventDate,
////                TEST_LOCATION,
////                MAX_PARTICIPANTS,
////                WINNER,
////                PARTICIPANTS
////        );
////
////        // now call the three-arg signature
////        List<Events> events = eventsDao.findEventsBySessionId(
////                TEST_SESSION_ID, /* page = */ 0, /* pageSize = */ 10
////        );
////
////        assertNotNull(events);
////        assertEquals(1, events.size());
////        assertEquals(TEST_SESSION_ID, events.get(0).getS_id());
////    }
//
//    @Test
//    public void testIsInEventTrue() {
//        // Insert event + a futbol_stats row
//        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
//        jdbcTemplate.update(
//                "INSERT INTO event_sport " +
//                        "(ev_id, s_id, scheduled_at, location, max_participants, win_team, participants) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
//                TEST_EVENT_ID,
//                TEST_SESSION_ID,
//                eventDate,
//                TEST_LOCATION,
//                MAX_PARTICIPANTS,
//                WINNER,
//                PARTICIPANTS
//        );
//        jdbcTemplate.update(
//                "INSERT INTO event_futbol_stats (ev_id, u_id) VALUES (?, ?)",
//                TEST_EVENT_ID, TEST_USER_ID
//        );
//
//        assertTrue(eventsDao.isInEvent(
//                TEST_EVENT_ID, TEST_USER_ID, Sports.FOOTBALL));
//    }
//
//    @Test
//    public void testIsInEventFalse() {
//        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
//        jdbcTemplate.update(
//                "INSERT INTO event_sport " +
//                        "(ev_id, s_id, scheduled_at, location, max_participants, win_team, participants) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
//                TEST_EVENT_ID,
//                TEST_SESSION_ID,
//                eventDate,
//                TEST_LOCATION,
//                MAX_PARTICIPANTS,
//                WINNER,
//                PARTICIPANTS
//        );
//
//        assertFalse(eventsDao.isInEvent(
//                TEST_EVENT_ID, TEST_USER_ID, Sports.FOOTBALL));
//    }
//
////    @Test
////    public void testGetEvent() {
////        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
////        jdbcTemplate.update(
////                "INSERT INTO event_sport " +
////                        "(ev_id, s_id, scheduled_at, location, max_participants, win_team, participants) " +
////                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
////                TEST_EVENT_ID,
////                TEST_SESSION_ID,
////                eventDate,
////                TEST_LOCATION,
////                MAX_PARTICIPANTS,
////                WINNER,
////                PARTICIPANTS
////        );
////
////        Optional<Events> result = eventsDao.getEvent(TEST_EVENT_ID);
////        assertTrue(result.isPresent());
////        assertEquals(TEST_EVENT_ID, result.get().getEv_id());
////        assertEquals(TEST_SESSION_ID, result.get().getS_id());
////    }
////
////    @Test
////    public void testAddUserToEvent() {
////        // Insert base event
////        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
////        jdbcTemplate.update(
////                "INSERT INTO event_sport " +
////                        "(ev_id, s_id, scheduled_at, location, max_participants, win_team, participants) " +
////                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
////                TEST_EVENT_ID,
////                TEST_SESSION_ID,
////                eventDate,
////                TEST_LOCATION,
////                MAX_PARTICIPANTS,
////                WINNER,
////                PARTICIPANTS
////        );
////
////        eventsDao.addUserToEvent(
////                TEST_EVENT_ID, TEST_USER_ID, Sports.FOOTBALL);
////
////        assertTrue(eventsDao.isInEvent(
////                TEST_EVENT_ID, TEST_USER_ID, Sports.FOOTBALL));
////
////        int count = jdbcTemplate.queryForObject(
////                "SELECT participants FROM event_sport WHERE ev_id = ?",
////                Integer.class, TEST_EVENT_ID);
////        assertEquals(1, count);
////    }
//
//    @Test
//    public void testSaveWinningTeam() {
//        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
//        // note: supply the "finished" flag at the end
//        jdbcTemplate.update(
//                "INSERT INTO event_sport " +
//                        "(ev_id, s_id, scheduled_at, location, max_participants, win_team, participants, finished) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
//                TEST_EVENT_ID,
//                TEST_SESSION_ID,
//                eventDate,
//                TEST_LOCATION,
//                MAX_PARTICIPANTS,
//                WINNER,
//                PARTICIPANTS,
//                false
//        );
//
//        int winningTeam = 2;
//        eventsDao.saveWinningTeam(TEST_EVENT_ID, winningTeam);
//
//        var result = jdbcTemplate.queryForMap(
//                "SELECT win_team, finished FROM event_sport WHERE ev_id = ?",
//                TEST_EVENT_ID);
//        assertEquals(winningTeam, result.get("win_team"));
//        assertEquals(true,        result.get("finished"));
//    }
//}

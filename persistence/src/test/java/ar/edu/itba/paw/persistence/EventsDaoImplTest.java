//package ar.edu.itba.paw.persistence;
//
//import ar.edu.itba.paw.models.*;
//import org.junit.After;
//import org.junit.Assert;
//import org.junit.Before;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.test.context.ContextConfiguration;
//import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
//import org.springframework.test.jdbc.JdbcTestUtils;
//
//import javax.sql.DataSource;
//import java.sql.Timestamp;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.util.*;
//
//import static org.junit.Assert.*;
//
//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(classes = TestConfig.class)
//public class EventsDaoImplTest {
//
//    private static final long TEST_SESSION_ID = 1;
//    private static final long TEST_EVENT_ID = 1;
//    private static final UUID TEST_USER_ID = UUID.randomUUID();
//    private static final String TEST_LOCATION = "Test Location";
//    private static final int MAX_PARTICIPANTS = 10;
//    private static final int WINNER = 0;
//    private static final int PARTICIPANTS = 0;
//    private static final String PASSWORD = "password";
//
//    private static final Logger LOGGER = LoggerFactory.getLogger(EventsDaoImplTest.class);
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
//        // Clean up relevant tables
//        JdbcTestUtils.deleteFromTables(jdbcTemplate, "event_sport", "event_futbol_stats", "event_tennis_stats",
//                "user_accounts", "sport_session");
//
//        // Insert test data for dependencies
//        jdbcTemplate.update(
//                "INSERT INTO user_accounts (u_id, mail, firstname, lastname) VALUES (?, ?, ?, ?)",
//                TEST_USER_ID, "test@example.com", "Test", "User"
//        );
//
//        jdbcTemplate.update(
//                "INSERT INTO sport_session (s_id, creator_id, description, location, sport, max_participants, date_created, current_participants, group_name) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
//                TEST_SESSION_ID, TEST_USER_ID, "Test Session", TEST_LOCATION, "FOOTBALL", MAX_PARTICIPANTS, LocalDate.now(), 0, "Test Group"
//        );
//    }
//    @After
//    public void tearDown() {
//
//        JdbcTestUtils.deleteFromTables(jdbcTemplate, "event_futbol_stats");
//        JdbcTestUtils.deleteFromTables(jdbcTemplate, "event_tennis_stats");
//        JdbcTestUtils.deleteFromTables(jdbcTemplate, "users_per_session");
//        JdbcTestUtils.deleteFromTables(jdbcTemplate, "event_sport");
//        JdbcTestUtils.deleteFromTables(jdbcTemplate, "sport_session");
//        JdbcTestUtils.deleteFromTables(jdbcTemplate, "user_accounts");
//    }
//
//    @Test
//    public void testCreateEvents() {
//        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
//        Optional<Events> event = eventsDao.createEvents(TEST_SESSION_ID, eventDate, TEST_LOCATION, MAX_PARTICIPANTS, WINNER, PARTICIPANTS);
//
//        assertTrue(event.isPresent());
//        assertEquals(TEST_SESSION_ID, event.get().getS_id());
//        assertEquals(TEST_LOCATION, event.get().getLocation());
//        assertEquals(MAX_PARTICIPANTS, event.get().getMax_participants());
//        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "event_sport"));
//    }
//
//    @Test
//    public void testFindEventsBySessionId() {
//        // Insert test event
//        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
//        jdbcTemplate.update(
//                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team, participants) VALUES (?, ?, ?, ?, ?, ?, ?)",
//                TEST_EVENT_ID, TEST_SESSION_ID, eventDate, TEST_LOCATION, MAX_PARTICIPANTS, WINNER, PARTICIPANTS
//        );
//
//        List<Events> events = eventsDao.findEventsBySessionId(TEST_SESSION_ID);
//
//        assertNotNull(events);
//        assertEquals(1, events.size());
//        assertEquals(TEST_SESSION_ID, events.get(0).getS_id());
//    }
//
//    @Test
//    public void testIsInEventTrue() {
//        // Insert test event
//        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
//        jdbcTemplate.update(
//                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team, participants) VALUES (?, ?, ?, ?, ?, ?, ?)",
//                TEST_EVENT_ID, TEST_SESSION_ID, eventDate, TEST_LOCATION, MAX_PARTICIPANTS, WINNER, PARTICIPANTS
//        );
//
//        // Add user to event
//        jdbcTemplate.update(
//                "INSERT INTO event_futbol_stats (ev_id, u_id) VALUES (?, ?)",
//                TEST_EVENT_ID, TEST_USER_ID
//        );
//
//        // Test when user is in event
//        boolean isInEvent = eventsDao.isInEvent(TEST_EVENT_ID, TEST_USER_ID, Sports.FOOTBALL);
//        assertTrue(isInEvent);
//    }
//
//    @Test
//    public void testIsInEventFalse() {
//
//        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
//        jdbcTemplate.update(
//                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team, participants) VALUES (?, ?, ?, ?, ?, ?, ?)",
//                TEST_EVENT_ID, TEST_SESSION_ID, eventDate, TEST_LOCATION, MAX_PARTICIPANTS, WINNER, PARTICIPANTS
//        );
//
//        // Test when user is not in event
//        boolean isInEvent = eventsDao.isInEvent(TEST_EVENT_ID, TEST_USER_ID, Sports.FOOTBALL);
//        assertFalse(isInEvent);
//    }
//
//    @Test
//    public void testGetEvent() {
//        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
//        jdbcTemplate.update(
//                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team, participants) VALUES (?, ?, ?, ?, ?, ?, ?)",
//                TEST_EVENT_ID, TEST_SESSION_ID, eventDate, TEST_LOCATION, MAX_PARTICIPANTS, WINNER, PARTICIPANTS
//        );
//        Optional<Events> result = eventsDao.getEvent(TEST_EVENT_ID);
//
//        // Assert
//        assertTrue(result.isPresent());
//        assertEquals(TEST_EVENT_ID, result.get().getEv_id());
//        assertEquals(TEST_SESSION_ID, result.get().getS_id());
//    }
//
//
//    @Test
//    public void testAddUserToEvent() {
//        // Insert test event
//        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
//        jdbcTemplate.update(
//                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team, participants) VALUES (?, ?, ?, ?, ?, ?, ?)",
//                TEST_EVENT_ID, TEST_SESSION_ID, eventDate, TEST_LOCATION, MAX_PARTICIPANTS, WINNER, PARTICIPANTS
//        );
//
//        eventsDao.addUserToEvent(TEST_EVENT_ID, TEST_USER_ID, Sports.FOOTBALL);
//
//        // Verify user was added
//        boolean isInEvent = eventsDao.isInEvent(TEST_EVENT_ID, TEST_USER_ID, Sports.FOOTBALL);
//        assertTrue(isInEvent);
//
//        // Verify participants count was incremented
//        int participantsCount = jdbcTemplate.queryForObject(
//                "SELECT participants FROM event_sport WHERE ev_id = ?",
//                Integer.class,
//                TEST_EVENT_ID
//        );
//        assertEquals(1, participantsCount);
//    }
//
//
//    /// TODO HSQLDB no soporta que usemos ON CONFLICT entonces
//    /// ES intesteable el metodo con esto
//    ///
////    @Test
////    public void testSavePlayerStats() {
////        // Insert test event and user
////        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
////        jdbcTemplate.update(
////                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team, participants) VALUES (?, ?, ?, ?, ?, ?, ?)",
////                TEST_EVENT_ID, TEST_SESSION_ID, eventDate, TEST_LOCATION, MAX_PARTICIPANTS, WINNER, PARTICIPANTS
////        );
////
////        jdbcTemplate.update(
////                "INSERT INTO event_futbol_stats (ev_id, u_id) VALUES (?, ?)",
////                TEST_EVENT_ID, TEST_USER_ID
////        );
////
////        // Save stats
////        int goals = 2;
////        int assists = 1;
////        int team = 1;
////        String cardStatus = "YELLOW";
////        int minutesPlayed = 90;
////
////        eventsDao.saveFootballPlayerStats(TEST_EVENT_ID, TEST_USER_ID, goals, assists, team, cardStatus, minutesPlayed);
////
////        // Verify stats were saved
////        Map<String, Object> stats = jdbcTemplate.queryForMap(
////                "SELECT goals, assists, team, card_status, minutes_played, already_uploaded FROM event_futbol_stats WHERE ev_id = ? AND u_id = ?",
////                TEST_EVENT_ID, TEST_USER_ID
////        );
////
////        assertEquals(goals, stats.get("goals"));
////        assertEquals(assists, stats.get("assists"));
////        assertEquals(team, stats.get("team"));
////        assertEquals(cardStatus, stats.get("card_status"));
////        assertEquals(minutesPlayed, stats.get("minutes_played"));
////        assertEquals(true, stats.get("already_uploaded"));
////    }
//
////    @Test
////    public void testSaveTennisStats() {
////        // Insert test event and user
////        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
////        jdbcTemplate.update(
////                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team, participants) VALUES (?, ?, ?, ?, ?, ?, ?)",
////                TEST_EVENT_ID, TEST_SESSION_ID, eventDate, TEST_LOCATION, MAX_PARTICIPANTS, WINNER, PARTICIPANTS
////        );
////
////        jdbcTemplate.update(
////                "INSERT INTO event_tennis_stats (ev_id, u_id) VALUES (?, ?)",
////                TEST_EVENT_ID, TEST_USER_ID
////        );
////
////        // Save tennis stats
////        Integer set1 = 6;
////        Integer set2 = 4;
////        Integer set3 = 7;
////        Integer set4 = null;
////        Integer set5 = null;
////        int aces = 5;
////        int doubleFaults = 2;
////        int team = 1;
////
////        eventsDao.saveTennisPlayerStats(TEST_EVENT_ID, TEST_USER_ID, set1, set2, set3, set4, set5, aces, doubleFaults, team);
////
////        // Verify stats were saved
////        Map<String, Object> stats = jdbcTemplate.queryForMap(
////                "SELECT set_1_games_won, set_2_games_won, set_3_games_won, set_4_games_won, set_5_games_won, aces, double_faults, team, already_uploaded FROM event_tennis_stats WHERE ev_id = ? AND u_id = ?",
////                TEST_EVENT_ID, TEST_USER_ID
////        );
////
////        assertEquals(set1, stats.get("set_1_games_won"));
////        assertEquals(set2, stats.get("set_2_games_won"));
////        assertEquals(set3, stats.get("set_3_games_won"));
////        assertNull(stats.get("set_4_games_won"));
////        assertNull(stats.get("set_5_games_won"));
////        assertEquals(aces, stats.get("aces"));
////        assertEquals(doubleFaults, stats.get("double_faults"));
////        assertEquals(team, stats.get("team"));
////        assertEquals(true, stats.get("already_uploaded"));
////    }
//
//    @Test
//    public void testSaveWinningTeam() {
//        // Insert test event
//        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
//        jdbcTemplate.update(
//                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team, participants, finished) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
//                TEST_EVENT_ID, TEST_SESSION_ID, eventDate, TEST_LOCATION, MAX_PARTICIPANTS, WINNER, PARTICIPANTS, false
//        );
//
//        int winningTeam = 2;
//        eventsDao.saveWinningTeam(TEST_EVENT_ID, winningTeam);
//
//        // Verify winning team was saved
//        Map<String, Object> result = jdbcTemplate.queryForMap(
//                "SELECT win_team, finished FROM event_sport WHERE ev_id = ?",
//                TEST_EVENT_ID
//        );
//
//        assertEquals(winningTeam, result.get("win_team"));
//        assertEquals(true, result.get("finished"));
//    }
//
//
//
//}
//

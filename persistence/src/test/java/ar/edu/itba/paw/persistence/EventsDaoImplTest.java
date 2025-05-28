//package ar.edu.itba.paw.persistence;
//
//import ar.edu.itba.paw.models.event.*;
//import ar.edu.itba.paw.models.Sports;
//import ar.edu.itba.paw.models.*;
//import ar.edu.itba.paw.models.session.SessionFootballStats;
//import ar.edu.itba.paw.persistence.config.TestConfig;
//import ar.edu.itba.paw.persistence.jdbc.EventsDaoImpl;
//import org.junit.Before;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.test.context.ContextConfiguration;
//import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
//import org.springframework.test.jdbc.JdbcTestUtils;
//import org.springframework.transaction.annotation.Transactional;
//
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
//public class EventsDaoImplTest {
//
//    private static final Long TEST_SESSION_ID = 1;
//    private static final long TEST_EVENT_ID = 1;
//    private static final long TEST_2EVENT_ID = 2;
//    private static final long TEST_3EVENT_ID = 3;
//    private static final long TEST_4EVENT_ID = 4;
//    private static final UUID TEST_USER_ID = UUID.randomUUID();
//    private static final Long TEST_LOCATION = "TestLocation";
//    private static final Long MAX_PARTICIPANTS = 10;
//    private static final Long WINNER = 0;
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
//
//        // 1) Limpiar todas las tablas que usamos en estos tests
//        JdbcTestUtils.deleteFromTables(jdbcTemplate,
//                "event_tennis_stats",
//                "event_futbol_stats",
//                "users_per_session",
//                "event_sport",
//                "sport_session",
//                "user_accounts"
//        );
//
//        // 2) Sembrar un usuario de pruebas
//        jdbcTemplate.update(
//                "INSERT INTO user_accounts (u_id, mail, firstname, lastname) VALUES (?, ?, ?, ?)",
//                TEST_USER_ID, "test@example.com", "Test", "User"
//        );
//
//        // 3) Sembrar una sesión;
//        jdbcTemplate.update(
//                "INSERT INTO sport_session " +
//                        "(s_id, creator_id, description, sport, location, max_participants, date_created, group_name) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, CURRENT_DATE, ?)",
//                TEST_SESSION_ID,
//                TEST_USER_ID,
//                "Test Session",
//                "FOOTBALL",
//                TEST_LOCATION,
//                MAX_PARTICIPANTS,
//                "Test Group"
//        );
//
//        // 4) Sembrar un evento;
//        jdbcTemplate.update(
//                "INSERT INTO event_sport " +
//                        "(ev_id, s_id, scheduled_at, location, max_participants, win_team, finished, already_uploaded, invalid_event) " +
//                        "VALUES (?, ?, CURRENT_TIMESTAMP, ?, ?, ?, FALSE, FALSE, FALSE)",
//                TEST_EVENT_ID,
//                TEST_SESSION_ID,
//                TEST_LOCATION,
//                MAX_PARTICIPANTS,
//                WINNER
//        );
//    }
//
//
//    @Test
//    public void testCreateEvents() {
//        Optional<Events> event = eventsDao.createEvents(
//                TEST_SESSION_ID,
//                LocalDateTime.now(),
//                TEST_LOCATION,
//                MAX_PARTICIPANTS,
//                WINNER,
//                0
//        );
//
//        assertTrue(event.isPresent());
//        assertEquals(TEST_SESSION_ID, event.get().getsId());
//        assertEquals(TEST_LOCATION, event.get().getLocation());
//        assertEquals(2, JdbcTestUtils.countRowsInTable(jdbcTemplate, "event_sport"));
//        assertEquals(1,JdbcTestUtils.countRowsInTableWhere(jdbcTemplate,"event_sport" ,"ev_id = " + event.get().getEvId()));
//    }
//
//    @Test
//    public void testFindEventsBySessionId() {
//        List<Events> events = eventsDao.findEventsBySessionId(
//                TEST_SESSION_ID, 0, 10
//        );
//
//        assertNotNull(events);
//        assertEquals(1, events.size());
//        assertEquals(TEST_SESSION_ID, events.get(0).getsId());
//    }
//
//    @Test
//    public void testFindEventsBySessionIdAndFinished() {
//        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
//        jdbcTemplate.update(
//                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team, finished) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
//                TEST_2EVENT_ID, TEST_SESSION_ID, eventDate, TEST_LOCATION, MAX_PARTICIPANTS, WINNER, true
//        );
//        List<Events> finished = eventsDao.findEventsBySessionIdAndFinished(TEST_SESSION_ID, 0, 10, true);
//        assertEquals(1, finished.size());
//        assertTrue(finished.stream().allMatch(Events::isFinished));
//    }
//
//    @Test
//    public void testIsInEventTrue() {
//        jdbcTemplate.update(
//                "INSERT INTO event_futbol_stats (ev_id, u_id) VALUES (?, ?)",
//                TEST_EVENT_ID, TEST_USER_ID
//        );
//
//        assertTrue(eventsDao.isInEvent(
//                TEST_EVENT_ID, TEST_USER_ID, Sports.FOOTBALL));
//        assertEquals(1, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "event_futbol_stats", "ev_id = " + TEST_EVENT_ID + " AND u_id = '" + TEST_USER_ID + "'"));
//    }
//
//    @Test
//    public void testIsInEventFalse() {
//        assertFalse(eventsDao.isInEvent(
//                TEST_EVENT_ID, TEST_USER_ID, Sports.FOOTBALL));
//    }
//
//    @Test
//    public void testCountParticipants() {
//        jdbcTemplate.update("INSERT INTO event_futbol_stats (ev_id, u_id) VALUES (?, ?)", TEST_EVENT_ID, TEST_USER_ID);
//        jdbcTemplate.update("INSERT INTO event_tennis_stats (ev_id, u_id) VALUES (?, ?)", TEST_EVENT_ID, TEST_USER_ID);
//        int count = eventsDao.countParticipants(TEST_EVENT_ID);
//        assertEquals(2, count);
//    }
//
//    @Test
//    public void testGetEventsJoinedByUser() {
//        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
//        jdbcTemplate.update("INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team) VALUES (?, ?, ?, ?, ?, ?)", TEST_2EVENT_ID, TEST_SESSION_ID, eventDate, TEST_LOCATION, MAX_PARTICIPANTS, WINNER);
//        jdbcTemplate.update("INSERT INTO event_futbol_stats (ev_id, u_id) VALUES (?, ?)", TEST_EVENT_ID, TEST_USER_ID);
//        jdbcTemplate.update("INSERT INTO event_tennis_stats (ev_id, u_id) VALUES (?, ?)", TEST_2EVENT_ID, TEST_USER_ID);
//        Map<Long, Boolean> joined = eventsDao.getEventsJoinedByUserInSession(TEST_SESSION_ID, TEST_USER_ID);
//        assertEquals(2, joined.size());
//        assertTrue(joined.get(TEST_EVENT_ID));
//        assertTrue(joined.get(TEST_2EVENT_ID));
//    }
//
//    @Test
//    public void testGetEventParticipantsFootball() {
//        jdbcTemplate.update(
//                "INSERT INTO event_futbol_stats (ev_id, u_id) VALUES (?, ?)",
//                TEST_EVENT_ID, TEST_USER_ID
//        );
//        List<User> participants = eventsDao.getEventParticipants(
//                TEST_EVENT_ID, TEST_SESSION_ID, Sports.FOOTBALL
//        );
//        assertEquals(1, participants.size());
//        assertEquals(TEST_USER_ID, participants.get(0).getuId());
//    }
//
//    @Test
//    public void testGetEventParticipantsTennis() {
//        jdbcTemplate.update(
//                "INSERT INTO event_tennis_stats (ev_id, u_id) VALUES (?, ?)",
//                TEST_EVENT_ID, TEST_USER_ID
//        );
//        List<User> participants = eventsDao.getEventParticipants(
//                TEST_EVENT_ID, TEST_SESSION_ID, Sports.TENNIS
//        );
//        assertEquals(1, participants.size());
//        assertEquals(TEST_USER_ID, participants.get(0).getuId());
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
//        List<SessionFootballStats> stats = eventsDao.getSessionFootballStatsByEvent(TEST_EVENT_ID);
//        assertEquals(1, stats.size());
//        SessionFootballStats sfs = stats.getFirst();
//        assertEquals(TEST_SESSION_ID, sfs.getsId());
//        assertEquals(TEST_USER_ID, sfs.getuId());
//        assertEquals(5, sfs.getGoals());
//        assertEquals(3, sfs.getAssists());
//
//    }
//
//    @Test
//    public void testAddUserToEventTennis() {
//        eventsDao.addUserToEvent(TEST_EVENT_ID, TEST_USER_ID, Sports.TENNIS);
//        assertEquals(1, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "event_tennis_stats", "ev_id = " + TEST_EVENT_ID + " AND u_id = '" + TEST_USER_ID + "'"));
//        int count = jdbcTemplate.queryForObject(
//                "SELECT COUNT(*) FROM event_tennis_stats WHERE ev_id = ? AND u_id = ?",
//                Integer.class, TEST_EVENT_ID, TEST_USER_ID
//        );
//        assertEquals(1, count);
//    }
//
//    @Test
//    public void testSaveFootballPlayerStatsInsert() {
//        eventsDao.saveFootballPlayerStats(TEST_EVENT_ID, TEST_USER_ID, 7, 4, 2, "N", 75);
//        Map<String, Object> row = jdbcTemplate.queryForMap(
//                "SELECT goals, assists, team, card_status, minutes_played " +
//                        "FROM event_futbol_stats WHERE ev_id = ? AND u_id = ?",
//                TEST_EVENT_ID, TEST_USER_ID
//        );
//        assertEquals(7, row.get("goals"));
//        assertEquals(4, row.get("assists"));
//        assertEquals(2, row.get("team"));
//        assertEquals("N", row.get("card_status"));
//        assertEquals(75, row.get("minutes_played"));
//
//    }
//
//    @Test
//    public void testSaveFootballPlayerStatsUpdate(){
//
//        jdbcTemplate.update(
//                "INSERT INTO event_futbol_stats (ev_id, u_id, goals, assists, team, card_status, minutes_played) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
//                TEST_EVENT_ID, TEST_USER_ID, 5, 2, 1, "Y", 60
//        );
//        eventsDao.saveFootballPlayerStats(TEST_EVENT_ID, TEST_USER_ID, 10, 0, 1, "Y", 90);
//        Map<String, Object> row = jdbcTemplate.queryForMap(
//                "SELECT goals, assists, team, card_status, minutes_played " +
//                        "FROM event_futbol_stats WHERE ev_id = ? AND u_id = ?",
//                TEST_EVENT_ID, TEST_USER_ID
//        );
//        assertEquals(10, row.get("goals"));
//        assertEquals(0, row.get("assists"));
//        assertEquals(1, row.get("team"));
//        assertEquals("Y", row.get("card_status"));
//        assertEquals(90, row.get("minutes_played"));
//    }
//
//    @Test
//    public void testSaveTennisPlayerStatsInsert() {
//        eventsDao.saveTennisPlayerStats(TEST_EVENT_ID, TEST_USER_ID,
//                1, 1, 1, 1, 1, 3, 1, 2
//        );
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
//
//    }
//
//    @Test
//    public void testSaveTennisPlayerStatsUpdate() {
//
//        jdbcTemplate.update(
//                "INSERT INTO event_tennis_stats (ev_id, u_id, set_1_games_won, set_5_games_won, aces, double_faults, team) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
//                TEST_EVENT_ID, TEST_USER_ID, 2, 2, 2, 2, 1
//        );
//
//        eventsDao.saveTennisPlayerStats(TEST_EVENT_ID, TEST_USER_ID,
//                5, 4, 3, 2, 1, 8, 0, 1
//        );
//        Map<String, Object> row = jdbcTemplate.queryForMap(
//                "SELECT set_1_games_won, set_5_games_won, aces, double_faults, team " +
//                        "FROM event_tennis_stats WHERE ev_id = ? AND u_id = ?",
//                TEST_EVENT_ID, TEST_USER_ID
//        );
//        assertEquals(5, row.get("set_1_games_won"));
//        assertEquals(1, row.get("set_5_games_won"));
//        assertEquals(8, row.get("aces"));
//        assertEquals(0, row.get("double_faults"));
//        assertEquals(1, row.get("team"));
//    }
//
//    @Test
//    public void testSaveTeamsFootballInsert() {
//        UUID otherUser = UUID.randomUUID();
//        jdbcTemplate.update(
//                "INSERT INTO user_accounts (u_id, mail, firstname, lastname) VALUES (?, ?, ?, ?)",
//                otherUser, "o@example.com", "O", "User"
//        );
//        Map<Integer, List<UUID>> teams = Map.of(
//                1, List.of(TEST_USER_ID),
//                2, List.of(otherUser)
//        );
//        eventsDao.saveTeams(TEST_EVENT_ID, teams, Sports.FOOTBALL);
//        Map<String, Object> row1 = jdbcTemplate.queryForMap(
//                "SELECT team FROM event_futbol_stats WHERE ev_id = ? AND u_id = ?",
//                TEST_EVENT_ID, TEST_USER_ID
//        );
//        Map<String, Object> row2 = jdbcTemplate.queryForMap(
//                "SELECT team FROM event_futbol_stats WHERE ev_id = ? AND u_id = ?",
//                TEST_EVENT_ID, otherUser
//        );
//        assertEquals(1, row1.get("team"));
//        assertEquals(2, row2.get("team"));
//    }
//
//    @Test
//    public void testSaveTeamsFootballUpdate(){
//        UUID otherUser = UUID.randomUUID();
//        jdbcTemplate.update(
//                "INSERT INTO user_accounts (u_id, mail, firstname, lastname) VALUES (?, ?, ?, ?)",
//                otherUser, "o@example.com", "O", "User"
//        );
//        jdbcTemplate.update(
//                "INSERT INTO event_futbol_stats (ev_id, u_id, team) VALUES (?, ?, ?)",
//                TEST_EVENT_ID, TEST_USER_ID, 1
//        );
//        jdbcTemplate.update(
//                "INSERT INTO event_futbol_stats (ev_id, u_id, team) VALUES (?, ?, ?)",
//                TEST_EVENT_ID, otherUser, 2
//        );
//
//        Map<Integer, List<UUID>> teams = Map.of(
//                1, List.of(otherUser),
//                2, List.of(TEST_USER_ID)
//        );
//        eventsDao.saveTeams(TEST_EVENT_ID, teams, Sports.FOOTBALL);
//        Map<String, Object>  row1 = jdbcTemplate.queryForMap(
//                "SELECT team FROM event_futbol_stats WHERE ev_id = ? AND u_id = ?",
//                TEST_EVENT_ID, TEST_USER_ID
//        );
//        Map<String, Object> row2 = jdbcTemplate.queryForMap(
//                "SELECT team FROM event_futbol_stats WHERE ev_id = ? AND u_id = ?",
//                TEST_EVENT_ID, otherUser
//        );
//        assertEquals(2, row1.get("team"));
//        assertEquals(1, row2.get("team"));
//    }
//
//    @Test
//    public void testSaveTeamsTennisInsert() {
//        UUID otherUser = UUID.randomUUID();
//        jdbcTemplate.update(
//                "INSERT INTO user_accounts (u_id, mail, firstname, lastname) VALUES (?, ?, ?, ?)",
//                otherUser, "o@example.com", "O", "User"
//        );
//        Map<Integer, List<UUID>> teams = Map.of(
//                1, List.of(TEST_USER_ID),
//                2, List.of(otherUser)
//        );
//        eventsDao.saveTeams(TEST_EVENT_ID, teams, Sports.TENNIS);
//        Map<String, Object> row1 = jdbcTemplate.queryForMap(
//                "SELECT team FROM event_tennis_stats WHERE ev_id = ? AND u_id = ?",
//                TEST_EVENT_ID, TEST_USER_ID
//        );
//        Map<String, Object> row2 = jdbcTemplate.queryForMap(
//                "SELECT team FROM event_tennis_stats WHERE ev_id = ? AND u_id = ?",
//                TEST_EVENT_ID, otherUser
//        );
//        assertEquals(1, row1.get("team"));
//        assertEquals(2, row2.get("team"));
//    }
//
//    @Test
//    public void testSaveTeamsTennisUpdate(){
//        UUID otherUser = UUID.randomUUID();
//        jdbcTemplate.update(
//                "INSERT INTO user_accounts (u_id, mail, firstname, lastname) VALUES (?, ?, ?, ?)",
//                otherUser, "o@example.com", "O", "User"
//        );
//        jdbcTemplate.update(
//                "INSERT INTO event_tennis_stats (ev_id, u_id, team) VALUES (?, ?, ?)",
//                TEST_EVENT_ID, TEST_USER_ID, 1
//        );
//        jdbcTemplate.update(
//                "INSERT INTO event_tennis_stats (ev_id, u_id, team) VALUES (?, ?, ?)",
//                TEST_EVENT_ID, otherUser, 2
//        );
//
//
//        Map<Integer, List<UUID>> teams = Map.of(
//                1, List.of(otherUser),
//                2, List.of(TEST_USER_ID)
//        );
//        eventsDao.saveTeams(TEST_EVENT_ID, teams, Sports.TENNIS);
//        Map<String, Object> row1 = jdbcTemplate.queryForMap(
//                "SELECT team FROM event_tennis_stats WHERE ev_id = ? AND u_id = ?",
//                TEST_EVENT_ID, TEST_USER_ID
//        );
//        Map<String, Object> row2 = jdbcTemplate.queryForMap(
//                "SELECT team FROM event_tennis_stats WHERE ev_id = ? AND u_id = ?",
//                TEST_EVENT_ID, otherUser
//        );
//        assertEquals(2, row1.get("team"));
//        assertEquals(1, row2.get("team"));
//
//    }
//
//    @Test
//    public void testEditEvent() {
//        Timestamp newDate = Timestamp.valueOf(LocalDateTime.now().plusDays(1));
//        Long newLocation = "ModifiedLocation";
//        Long newMax = 20;
//
//        eventsDao.editEvent(TEST_EVENT_ID, LocalDateTime.now().plusDays(1), newLocation, newMax);
//
//        Map<String, Object> row = jdbcTemplate.queryForMap(
//                "SELECT scheduled_at, location, max_participants FROM event_sport WHERE ev_id = ?",
//                TEST_EVENT_ID
//        );
//        Timestamp dbDate = (Timestamp) row.get("scheduled_at");
//        assertEquals(
//                newDate.toLocalDateTime().truncatedTo(ChronoUnit.SECONDS),
//                dbDate.toLocalDateTime().truncatedTo(ChronoUnit.SECONDS)
//        );
//        assertEquals(newLocation, row.get("location"));
//        assertEquals(newMax, ((Number) row.get("max_participants")).intValue());
//    }
//
//    @Test
//    public void testCancelEvent() {
//        jdbcTemplate.update("INSERT INTO event_futbol_stats (ev_id, u_id) VALUES (?, ?)", TEST_EVENT_ID, TEST_USER_ID);
//        jdbcTemplate.update("INSERT INTO event_tennis_stats (ev_id, u_id) VALUES (?, ?)", TEST_EVENT_ID, TEST_USER_ID);
//
//        eventsDao.cancelEvent(TEST_SESSION_ID, TEST_EVENT_ID);
//
//        assertEquals(0, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "event_sport", "ev_id = " + TEST_EVENT_ID));
//        assertEquals(0, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "event_futbol_stats", "ev_id = " + TEST_EVENT_ID));
//        assertEquals(0, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "event_tennis_stats", "ev_id = " + TEST_EVENT_ID));
//    }
//
//    @Test
//    public void testFinishEvent() {
//        eventsDao.finishEvent(TEST_SESSION_ID, TEST_EVENT_ID);
//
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
//
//        Boolean invalid = jdbcTemplate.queryForObject(
//                "SELECT invalid_event FROM event_sport WHERE ev_id = ?",
//                Boolean.class, TEST_EVENT_ID
//        );
//        assertTrue(invalid);
//    }
//
//    @Test
//    public void testFinishScheduledEvents() {
//        Timestamp past = Timestamp.valueOf(LocalDateTime.now().minusHours(1));
//        jdbcTemplate.update(
//                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team, finished) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
//                TEST_3EVENT_ID, TEST_SESSION_ID, past, TEST_LOCATION, MAX_PARTICIPANTS, WINNER, false
//        );
//        long validId = TEST_4EVENT_ID;
//        jdbcTemplate.update(
//                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team, finished) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
//                validId, TEST_SESSION_ID, past, TEST_LOCATION, MAX_PARTICIPANTS, WINNER, false
//        );
//        UUID other = UUID.randomUUID();
//        jdbcTemplate.update(
//                "INSERT INTO user_accounts (u_id, mail, firstname, lastname) VALUES (?, ?, ?, ?)",
//                other, "u2@example.com", "U2", "User"
//        );
//        jdbcTemplate.update("INSERT INTO event_futbol_stats (ev_id, u_id, team) VALUES (?, ?, ?)", validId, TEST_USER_ID, 1);
//        jdbcTemplate.update("INSERT INTO event_futbol_stats (ev_id, u_id, team) VALUES (?, ?, ?)", validId, other, 2);
//
//        eventsDao.finishScheduledEvents();
//
//        Boolean inv1 = jdbcTemplate.queryForObject("SELECT invalid_event FROM event_sport WHERE ev_id = ?", Boolean.class, TEST_3EVENT_ID);
//        Boolean fin1 = jdbcTemplate.queryForObject("SELECT finished FROM event_sport WHERE ev_id = ?", Boolean.class, TEST_3EVENT_ID);
//        assertTrue(inv1);
//        assertFalse(fin1);
//
//        Boolean inv2 = jdbcTemplate.queryForObject("SELECT invalid_event FROM event_sport WHERE ev_id = ?", Boolean.class, validId);
//        Boolean fin2 = jdbcTemplate.queryForObject("SELECT finished FROM event_sport WHERE ev_id = ?", Boolean.class, validId);
//        assertFalse(inv2);
//        assertTrue(fin2);
//    }
//
//    @Test
//    public void testGetEvent() {
//        Optional<Events> result = eventsDao.getEvent(TEST_EVENT_ID);
//        assertTrue(result.isPresent());
//        assertEquals(TEST_EVENT_ID, result.get().getEvId());
//        assertEquals(TEST_SESSION_ID, result.get().getsId());
//    }
//
//    @Test
//    public void testAddUserToEvent() {
//        eventsDao.addUserToEvent(
//                TEST_EVENT_ID, TEST_USER_ID, Sports.FOOTBALL);
//
//        assertTrue(eventsDao.isInEvent(
//                TEST_EVENT_ID, TEST_USER_ID, Sports.FOOTBALL));
//
//        int statsCount = jdbcTemplate.queryForObject(
//                "SELECT COUNT(*) FROM event_futbol_stats WHERE ev_id = ? AND u_id = ?",
//                Integer.class,
//                TEST_EVENT_ID, TEST_USER_ID
//        );
//        assertEquals(1, statsCount);
//    }
//
//    @Test
//    public void testSaveWinningTeam() {
//        int winningTeam = 2;
//        eventsDao.saveWinningTeam(TEST_EVENT_ID, winningTeam);
//
//        var result = jdbcTemplate.queryForMap(
//                "SELECT win_team, finished FROM event_sport WHERE ev_id = ?",
//                TEST_EVENT_ID);
//        assertEquals(winningTeam, result.get("win_team"));
//        assertEquals(true, result.get("finished"));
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
//        FootballEventStat stat = (FootballEventStat) list.getFirst().getEvent();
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
//        FootballEventStat stat = (FootballEventStat) list.getFirst().getEvent();
//        assertEquals(3, stat.getGoals());
//    }
//}
//package ar.edu.itba.paw.persistence;
//
//import ar.edu.itba.paw.models.Session;
//import ar.edu.itba.paw.models.SessionDetails;
//import ar.edu.itba.paw.models.Sports;
//import ar.edu.itba.paw.models.User;
//import ar.edu.itba.paw.persistence.config.TestConfig;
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
//import java.time.LocalDate;
//import java.util.List;
//import java.util.Optional;
//import java.util.UUID;
//
//import static org.junit.Assert.*;
//
//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(classes = TestConfig.class)
//@Transactional
//public class SessionDaoImplTest {
//
//    private static final String USER_EMAIL = "test@example.com";
//    private static final String USER_PASSWORD = "password";
//    private static final String USER_LANGUAGE = "en";
//    private static final String USER_FIRSTNAME = "John";
//    private static final String USER_LASTNAME = "Doe";
//    private static final String SESSION_DESCRIPTION = "Test session";
//    private static final String SESSION_LOCATION = "Buenos Aires";
//    private static final String SESSION_SPORT = "FOOTBALL";
//    private static final int SESSION_MAX_PARTICIPANTS = 10;
//    private static final String SESSION_GROUP_NAME = "Test Group";
//    private static final boolean SESSION_IS_PRIVATE = false;
//
//    @Autowired
//    private DataSource ds;
//
//    @Autowired
//    private SessionDaoImpl sessionDao;
//
//    private JdbcTemplate jdbcTemplate;
//    private UUID creatorId;
//
//    @Before
//    public void setUp() {
//        jdbcTemplate = new JdbcTemplate(ds);
//        // Limpia todas las tablas en el orden correcto para respetar claves foráneas
//        JdbcTestUtils.deleteFromTables(jdbcTemplate,
//                "event_tennis_stats",
//                "event_futbol_stats",
//                "event_sport",
//                "users_per_session",
//                "session_requests",
//                "sport_session",
//                "mail_verification_requests",
//                "images",
//                "user_accounts"
//        );
//
//        // Reinicia los contadores de IDENTITY
//        jdbcTemplate.execute("ALTER TABLE sport_session ALTER COLUMN s_id RESTART WITH 1");
//        jdbcTemplate.execute("ALTER TABLE images ALTER COLUMN image_id RESTART WITH 1");
//        jdbcTemplate.execute("ALTER TABLE event_sport ALTER COLUMN ev_id RESTART WITH 1");
//
//        // Inserta un usuario de prueba
//        creatorId = UUID.randomUUID();
//        jdbcTemplate.update(
//                "INSERT INTO user_accounts (u_id, mail, password, firstname, lastname, u_language, is_guest, is_verified) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
//                creatorId, USER_EMAIL, USER_PASSWORD, USER_FIRSTNAME, USER_LASTNAME, USER_LANGUAGE, false, true
//        );
//    }
//
//    @Test
//    public void testCreateSession() {
//        // Act
//        Optional<Session> session = sessionDao.create(
//                creatorId, SESSION_DESCRIPTION, SESSION_LOCATION, Sports.valueOf(SESSION_SPORT),
//                SESSION_MAX_PARTICIPANTS, SESSION_GROUP_NAME, SESSION_IS_PRIVATE
//        );
//
//        // Assert
//        assertNotNull(session);
//        assertTrue(session.isPresent());
//        assertEquals(creatorId, session.get().getCreator_ID());
//        assertEquals(SESSION_DESCRIPTION, session.get().getDescription());
//        assertEquals(SESSION_LOCATION, session.get().getLocation());
//        assertEquals(Sports.FOOTBALL, session.get().getSport());
//        assertEquals(SESSION_MAX_PARTICIPANTS, session.get().getMax_players());
//        assertEquals(SESSION_GROUP_NAME, session.get().getGroupName());
//        assertEquals(SESSION_IS_PRIVATE, session.get().getIsPrivate());
//        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "sport_session"));
//    }
//
//    @Test
//    public void testJoinSession() {
//        // Arrange
//        jdbcTemplate.update(
//                "INSERT INTO sport_session (creator_id, description, location, sport, max_participants, date_created, group_name, is_private) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
//                creatorId, SESSION_DESCRIPTION, SESSION_LOCATION, SESSION_SPORT, SESSION_MAX_PARTICIPANTS,
//                LocalDate.now(), SESSION_GROUP_NAME, SESSION_IS_PRIVATE
//        );
//        Long sessionId = jdbcTemplate.queryForObject("SELECT max(s_id) FROM sport_session", Long.class);
//        UUID userId = UUID.randomUUID();
//        jdbcTemplate.update(
//                "INSERT INTO user_accounts (u_id, mail, password, firstname, lastname, u_language, is_guest, is_verified) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
//                userId, "joiner@example.com", USER_PASSWORD, "Alice", "Smith", USER_LANGUAGE, false, true
//        );
//
//        // Act
//        boolean joined = sessionDao.joinSession(userId, sessionId);
//
//        // Assert
//        assertTrue(joined);
//        assertTrue(sessionDao.isUserJoinedInSession(userId, sessionId));
//        assertEquals(1, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "users_per_session", "s_id = " + sessionId));
//    }
//
//    @Test
//    public void testCountParticipants() {
//        // Arrange
//        jdbcTemplate.update(
//                "INSERT INTO sport_session (creator_id, description, location, sport, max_participants, date_created, group_name, is_private) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
//                creatorId, SESSION_DESCRIPTION, SESSION_LOCATION, SESSION_SPORT, SESSION_MAX_PARTICIPANTS,
//                LocalDate.now(), SESSION_GROUP_NAME, SESSION_IS_PRIVATE
//        );
//        Long sessionId = jdbcTemplate.queryForObject("SELECT max(s_id) FROM sport_session", Long.class);
//        UUID userId = UUID.randomUUID();
//        jdbcTemplate.update(
//                "INSERT INTO user_accounts (u_id, mail, password, firstname, lastname, u_language, is_guest, is_verified) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
//                userId, "joiner@example.com", USER_PASSWORD, "Alice", "Smith", USER_LANGUAGE, false, true
//        );
//        jdbcTemplate.update(
//                "INSERT INTO users_per_session (u_id, s_id) VALUES (?, ?)",
//                userId, sessionId
//        );
//
//        // Act
//        int count = sessionDao.countParticipants(sessionId);
//
//        // Assert
//        assertEquals(1, count);
//    }
//
//    @Test
//    public void testGetFilteredSessions() {
//        // Arrange
//        jdbcTemplate.update(
//                "INSERT INTO sport_session (creator_id, description, location, sport, max_participants, date_created, group_name, is_private) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
//                creatorId, SESSION_DESCRIPTION, SESSION_LOCATION, SESSION_SPORT, SESSION_MAX_PARTICIPANTS,
//                LocalDate.now(), SESSION_GROUP_NAME, SESSION_IS_PRIVATE
//        );
//        Long sessionId = jdbcTemplate.queryForObject("SELECT max(s_id) FROM sport_session", Long.class);
//
//        // Act
//        List<SessionDetails> sessions = sessionDao.getFilteredSessions(
//                SESSION_LOCATION, SESSION_GROUP_NAME, null, null, null, false, false, SESSION_IS_PRIVATE, SESSION_SPORT, 0, 10
//        );
//
//        // Assert
//        assertEquals(1, sessions.size());
//        SessionDetails session = sessions.get(0);
//        assertEquals(sessionId.longValue(), session.getSession().getS_id());
//        assertEquals(SESSION_GROUP_NAME, session.getSession().getGroupName());
//        assertEquals(USER_EMAIL, session.getCreator().getMail());
//    }
//
//    @Test
//    public void testDeleteSession() {
//        // Arrange
//        jdbcTemplate.update(
//                "INSERT INTO sport_session (creator_id, description, location, sport, max_participants, date_created, group_name, is_private) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
//                creatorId, SESSION_DESCRIPTION, SESSION_LOCATION, SESSION_SPORT, SESSION_MAX_PARTICIPANTS,
//                LocalDate.now(), SESSION_GROUP_NAME, SESSION_IS_PRIVATE
//        );
//        Long sessionId = jdbcTemplate.queryForObject("SELECT max(s_id) FROM sport_session", Long.class);
//
//        // Act
//        sessionDao.deleteSession(sessionId);
//
//        // Assert
//        assertEquals(0, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "sport_session", "s_id = " + sessionId));
//        assertEquals(0, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "users_per_session", "s_id = " + sessionId));
//    }
//
//    @Test
//    public void testGetSessionCreator() {
//        // Arrange
//        jdbcTemplate.update(
//                "INSERT INTO sport_session (creator_id, description, location, sport, max_participants, date_created, group_name, is_private) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
//                creatorId, SESSION_DESCRIPTION, SESSION_LOCATION, SESSION_SPORT, SESSION_MAX_PARTICIPANTS,
//                LocalDate.now(), SESSION_GROUP_NAME, SESSION_IS_PRIVATE
//        );
//        Long sessionId = jdbcTemplate.queryForObject("SELECT max(s_id) FROM sport_session", Long.class);
//
//        // Act
//        Optional<User> creator = sessionDao.getSessionCreator(sessionId);
//
//        // Assert
//        assertNotNull(creator);
//        assertTrue(creator.isPresent());
//        assertEquals(creatorId, creator.get().getU_id());
//        assertEquals(USER_EMAIL, creator.get().getMail());
//    }
//
//    @Test
//    public void testGetSessionSport() {
//        // Arrange
//        jdbcTemplate.update(
//                "INSERT INTO sport_session (creator_id, description, location, sport, max_participants, date_created, group_name, is_private) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
//                creatorId, SESSION_DESCRIPTION, SESSION_LOCATION, SESSION_SPORT, SESSION_MAX_PARTICIPANTS,
//                LocalDate.now(), SESSION_GROUP_NAME, SESSION_IS_PRIVATE
//        );
//        Long sessionId = jdbcTemplate.queryForObject("SELECT max(s_id) FROM sport_session", Long.class);
//
//        // Act
//        String sport = sessionDao.getSessionSport(sessionId);
//
//        // Assert
//        assertEquals(SESSION_SPORT, sport);
//    }
//
//    @Test
//    public void testGetSessionMaxPlayers() {
//        // Arrange
//        jdbcTemplate.update(
//                "INSERT INTO sport_session (creator_id, description, location, sport, max_participants, date_created, group_name, is_private) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
//                creatorId, SESSION_DESCRIPTION, SESSION_LOCATION, SESSION_SPORT, SESSION_MAX_PARTICIPANTS,
//                LocalDate.now(), SESSION_GROUP_NAME, SESSION_IS_PRIVATE
//        );
//        Long sessionId = jdbcTemplate.queryForObject("SELECT max(s_id) FROM sport_session", Long.class);
//
//        // Act
//        Integer maxPlayers = sessionDao.getSessionMaxPlayers(sessionId);
//
//        // Assert
//        assertEquals(SESSION_MAX_PARTICIPANTS, maxPlayers.intValue());
//    }
//}
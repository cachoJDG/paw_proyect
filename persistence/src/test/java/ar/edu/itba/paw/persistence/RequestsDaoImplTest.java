package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.persistence.config.TestConfig;
import ar.edu.itba.paw.persistenceinterface.RequestsDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.jdbc.JdbcTestUtils;

import javax.sql.DataSource;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
public class RequestsDaoImplTest {

    private static final long SESSION_ID = 1L;
    private static final UUID USER_ID = UUID.randomUUID();
    private static final String USER_MAIL = "test@example.com";
    private static final String USER_LANGUAGE = "en";

    @Autowired
    private DataSource ds;

    @Autowired
    private RequestsDao requestsDao;

    private JdbcTemplate jdbcTemplate;
    private SimpleJdbcInsert userInsert;
    private SimpleJdbcInsert sessionInsert;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
        // Drop views first to avoid dependency issues
        jdbcTemplate.execute("DROP VIEW IF EXISTS sessionTennis_user_stats");
        jdbcTemplate.execute("DROP VIEW IF EXISTS sessionFootball_user_stats");
        jdbcTemplate.execute("DROP VIEW IF EXISTS user_futbol_stats");
        // Clean tables in reverse order of dependencies
        JdbcTestUtils.deleteFromTables(jdbcTemplate,
                "event_tennis_stats",
                "event_futbol_stats",
                "event_sport",
                "users_per_session",
                "session_requests",
                "mail_verification_requests",
                "sport_session",
                "user_accounts",
                "images"
        );
        userInsert = new SimpleJdbcInsert(ds)
                .withTableName("user_accounts")
                .usingGeneratedKeyColumns("u_id");
        sessionInsert = new SimpleJdbcInsert(ds)
                .withTableName("sport_session")
                .usingGeneratedKeyColumns("s_id");
    }



    private void insertTestUser() {
        jdbcTemplate.update(
                "INSERT INTO user_accounts (u_id, mail, u_language, is_guest, is_verified, image_id) " +
                        "VALUES (?, ?, ?, ?, ?, ?)",
                USER_ID, USER_MAIL, USER_LANGUAGE, false, true, null
        );
    }

    private void insertTestSession(long sessionId) {
        insertTestUser(); // Ensure creator exists
        jdbcTemplate.update(
                "INSERT INTO sport_session (s_id, sport, creator_id, max_participants, is_private) " +
                        "VALUES (?, ?, ?, ?, ?)",
                sessionId, "football", USER_ID, 20, false
        );
    }

    @Test
    public void testRequestJoin() {
        // Arrange
        insertTestSession(SESSION_ID);

        // Act
        requestsDao.requestJoin(SESSION_ID, USER_ID);

        // Assert
        int count = JdbcTestUtils.countRowsInTableWhere(
                jdbcTemplate,
                "session_requests",
                "s_id = " + SESSION_ID + " AND u_id = '" + USER_ID + "'"
        );
        assertEquals(1, count);
    }

    @Test
    public void testCleanUpRequest() {
        // Arrange
        insertTestSession(SESSION_ID);
        jdbcTemplate.update(
                "INSERT INTO session_requests (u_id, s_id) VALUES (?, ?)",
                USER_ID, SESSION_ID
        );

        // Act
        requestsDao.cleanUpRequest(SESSION_ID, USER_ID);

        // Assert
        int count = JdbcTestUtils.countRowsInTableWhere(
                jdbcTemplate,
                "session_requests",
                "s_id = " + SESSION_ID + " AND u_id = '" + USER_ID + "'"
        );
        assertEquals(0, count);
    }

    @Test
    public void testGetRequests() {
        // Arrange
        insertTestSession(SESSION_ID);
        jdbcTemplate.update(
                "INSERT INTO session_requests (u_id, s_id) VALUES (?, ?)",
                USER_ID, SESSION_ID
        );

        // Act
        List<User> users = requestsDao.getRequests(SESSION_ID);

        // Assert
        assertEquals(1, users.size());
        User user = users.get(0);
        assertEquals(USER_ID, user.getU_id());
        assertEquals(USER_MAIL, user.getMail());
        assertEquals(USER_LANGUAGE, user.getU_language());
        assertFalse(user.isGuest());
        assertTrue(user.isVerified());
    }

    @Test
    public void testGetRequestsEmpty() {
        // Arrange
        insertTestSession(SESSION_ID); // Session must exist

        // Act
        List<User> users = requestsDao.getRequests(SESSION_ID);

        // Assert
        assertTrue(users.isEmpty());
    }

    @Test
    public void testFindRequestExists() {
        // Arrange
        insertTestSession(SESSION_ID);
        jdbcTemplate.update(
                "INSERT INTO session_requests (u_id, s_id) VALUES (?, ?)",
                USER_ID, SESSION_ID
        );

        // Act
        Long foundSessionId = requestsDao.findRequest(SESSION_ID, USER_ID);

        // Assert
        assertNotNull(foundSessionId);
        assertEquals(SESSION_ID, foundSessionId.longValue());
    }

    @Test
    public void testFindRequestNotExists() {
        // Arrange
        insertTestSession(SESSION_ID);

        // Act
        Long foundSessionId = requestsDao.findRequest(SESSION_ID, USER_ID);

        // Assert
        assertNull(foundSessionId);
    }

    @Test
    public void testGetUserPendingSessionRequests() {
        // Arrange
        long sessionId2 = 2L;
        insertTestUser(); // Insert user once
        // Insert two sessions with the same creator_id
        jdbcTemplate.update(
                "INSERT INTO sport_session (s_id, sport, creator_id, max_participants, is_private) " +
                        "VALUES (?, ?, ?, ?, ?)",
                SESSION_ID, "football", USER_ID, 20, false
        );
        jdbcTemplate.update(
                "INSERT INTO sport_session (s_id, sport, creator_id, max_participants, is_private) " +
                        "VALUES (?, ?, ?, ?, ?)",
                sessionId2, "football", USER_ID, 20, false
        );
        jdbcTemplate.update(
                "INSERT INTO session_requests (u_id, s_id) VALUES (?, ?)",
                USER_ID, SESSION_ID
        );
        jdbcTemplate.update(
                "INSERT INTO session_requests (u_id, s_id) VALUES (?, ?)",
                USER_ID, sessionId2
        );

        // Act
        List<Long> sessionIds = requestsDao.getUserPendingSessionRequests(USER_ID);

        // Assert
        assertEquals(2, sessionIds.size());
        assertTrue(sessionIds.contains(SESSION_ID));
        assertTrue(sessionIds.contains(sessionId2));
    }

    @Test
    public void testGetUserPendingSessionRequestsEmpty() {
        // Arrange
        insertTestUser(); // User must exist

        // Act
        List<Long> sessionIds = requestsDao.getUserPendingSessionRequests(USER_ID);

        // Assert
        assertTrue(sessionIds.isEmpty());
    }
}
package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.event.Events;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.models.session.SessionDetails;
import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.persistence.config.TestConfig;
import ar.edu.itba.paw.persistence.SessionDaoJpa;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.jdbc.JdbcTestUtils;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Transactional
public class SessionDaoImplTest {

    private static final String USER_EMAIL           = "test@example.com";
    private static final String USER_PASSWORD        = "password";
    private static final String USER_LANGUAGE        = "en";
    private static final String USER_FIRSTNAME       = "John";
    private static final String USER_LASTNAME        = "Doe";
    private static final String SESSION_DESCRIPTION  = "Test session";
    private static final String SESSION_LOCATION     = "Buenos Aires";
    private static final String SESSION_SPORT        = "FOOTBALL";
    private static final int    SESSION_MAX_PARTICIPANTS = 10;
    private static final String SESSION_GROUP_NAME   = "Test Group";
    private static final boolean SESSION_IS_PRIVATE  = false;

    private static final UUID CREATOR_ID               = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final long EMPTY_SESSION_ID         = 0L;
    private static final long X_LOCATION_SESSION_ID    = 1L;
    private static final long ALPHA_GROUP_SESSION_ID   = 2L;
    private static final long BETA_GROUP_SESSION_ID    = 3L;

    @Autowired
    private DataSource ds;

    @Autowired
    private SessionDaoJpa sessionDao;

    @PersistenceContext
    private EntityManager em;

    private JdbcTemplate jdbcTemplate;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);

        // 1) Limpiar todas las tablas implicadas
        JdbcTestUtils.deleteFromTables(jdbcTemplate,
                "event_tennis_stats",
                "event_futbol_stats",
                "event_sport",
                "users_per_session",
                "session_requests",
                "sport_session",
                "mail_verification_requests",
                "images",
                "user_accounts"
        );
        // 2) Sembrar la tabla de imágenes, sino rompe al correr mvn clean test
//        jdbcTemplate.execute("ALTER TABLE sport_session ALTER COLUMN s_id RESTART WITH 1");
        jdbcTemplate.execute("ALTER SEQUENCE sport_session_s_id_seq RESTART WITH 1");
//        jdbcTemplate.execute("ALTER TABLE images ALTER COLUMN image_id RESTART WITH 1"); NO FUNCA
        jdbcTemplate.execute("ALTER SEQUENCE images_image_id_seq RESTART WITH 1");
//        jdbcTemplate.execute("ALTER TABLE event_sport ALTER COLUMN ev_id RESTART WITH 1");
        jdbcTemplate.execute("ALTER SEQUENCE event_sport_ev_id_seq RESTART WITH 1");

        // 3) Insertar un único usuario “creator”
        jdbcTemplate.update(
                "INSERT INTO user_accounts " +
                        "(u_id, mail, password, firstname, lastname, u_language, is_guest, is_verified) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                CREATOR_ID,
                USER_EMAIL,
                USER_PASSWORD,
                USER_FIRSTNAME,
                USER_LASTNAME,
                USER_LANGUAGE,
                false,
                true
        );

        // a) vacía
        jdbcTemplate.update(
                "INSERT INTO sport_session " +
                        "(s_id, creator_id, description, sport, location, max_participants, date_created, group_name, is_private) " +
                        "VALUES (?, ?, ?, ?, ?, ?, CURRENT_DATE, ?, ?)",
                EMPTY_SESSION_ID, CREATOR_ID, SESSION_DESCRIPTION, SESSION_SPORT, SESSION_LOCATION,
                SESSION_MAX_PARTICIPANTS, SESSION_GROUP_NAME, SESSION_IS_PRIVATE
        );
        // b) misma pero location = "X"
        jdbcTemplate.update(
                "INSERT INTO sport_session " +
                        "(s_id, creator_id, description, sport, location, max_participants, date_created, group_name, is_private) " +
                        "VALUES (?, ?, ?, ?, ?, ?, CURRENT_DATE, ?, ?)",
                X_LOCATION_SESSION_ID, CREATOR_ID, SESSION_DESCRIPTION, SESSION_SPORT, "X",
                SESSION_MAX_PARTICIPANTS, SESSION_GROUP_NAME, SESSION_IS_PRIVATE
        );
        // c) misma pero group_name = "AlphaGroup"
        jdbcTemplate.update(
                "INSERT INTO sport_session " +
                        "(s_id, creator_id, description, sport, location, max_participants, date_created, group_name, is_private) " +
                        "VALUES (?, ?, ?, ?, ?, ?, CURRENT_DATE, ?, ?)",
                ALPHA_GROUP_SESSION_ID, CREATOR_ID, SESSION_DESCRIPTION, SESSION_SPORT, SESSION_LOCATION,
                SESSION_MAX_PARTICIPANTS, "AlphaGroup", SESSION_IS_PRIVATE
        );
        // d) misma pero group_name = "Beta"
        jdbcTemplate.update(
                "INSERT INTO sport_session " +
                        "(s_id, creator_id, description, sport, location, max_participants, date_created, group_name, is_private) " +
                        "VALUES (?, ?, ?, ?, ?, ?, CURRENT_DATE, ?, ?)",
                BETA_GROUP_SESSION_ID, CREATOR_ID, SESSION_DESCRIPTION, SESSION_SPORT, SESSION_LOCATION,
                SESSION_MAX_PARTICIPANTS, "Beta", SESSION_IS_PRIVATE
        );
        em.flush();
    }

    @Test
    public void testCreateSession() {
        // 1) filas antes
        int before = JdbcTestUtils.countRowsInTable(jdbcTemplate, "sport_session");

        // 2) Act: creamos la sesión
        Optional<Session> created = sessionDao.create(
                CREATOR_ID,
                SESSION_DESCRIPTION,
                SESSION_LOCATION,
                Sports.valueOf(SESSION_SPORT),
                SESSION_MAX_PARTICIPANTS,
                SESSION_GROUP_NAME,
                SESSION_IS_PRIVATE
        );
        em.flush();

        // 3) Assertions
        assertTrue(created.isPresent());
        int after = JdbcTestUtils.countRowsInTable(jdbcTemplate, "sport_session");
        assertEquals(before + 1, after);


        long maxId = jdbcTemplate.queryForObject("SELECT MAX(s_id) FROM sport_session", Long.class);
        assertEquals(Optional.of(maxId).get(), created.get().getsId());
    }

    @Test
    public void testJoinSession() {
        // Arrange: inserto un nuevo usuario que no sea el creator
        UUID joiner = UUID.randomUUID();
        jdbcTemplate.update(
                "INSERT INTO user_accounts " +
                        "(u_id, mail, password, firstname, lastname, u_language, is_guest, is_verified) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                joiner, "joiner@example.com", "pw", "Alice", "Smith", "en", false, true
        );

        // Act
        boolean joined = sessionDao.joinSession(joiner, EMPTY_SESSION_ID);

        // Assert: solo comprobación JDBC
        assertTrue(joined);
        int count = JdbcTestUtils.countRowsInTableWhere(
                jdbcTemplate, "users_per_session",
                "s_id = " + EMPTY_SESSION_ID + " AND u_id = '" + joiner + "'"
        );
        assertEquals(1, count);
    }

    @Test
    public void testCountParticipants() {
        // Arrange: manualmente uno en users_per_session
        UUID p = UUID.randomUUID();
        jdbcTemplate.update(
                "INSERT INTO user_accounts (u_id, mail, password, firstname, lastname, u_language, is_guest, is_verified) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                p, "p@example.com", "pw", "P","Q","en",false,true
        );
        jdbcTemplate.update("INSERT INTO users_per_session (u_id, s_id) VALUES (?, ?)", p, EMPTY_SESSION_ID);

        // Act
        int cnt = sessionDao.countParticipants(EMPTY_SESSION_ID);

        // Assert
        assertEquals(1, cnt);
    }

    @Test
    public void testCountParticipantsZero() {
        // Act
        int cnt = sessionDao.countParticipants(EMPTY_SESSION_ID);

        // Assert
        assertEquals(0, cnt);
    }

//    @Test
//    public void testGetFilteredSessionsNoMatch() {
//        // Act
//        List<SessionDetails> list = sessionDao.getFilteredSessions(
//                "Y", null, null, null,
//                null, false, false, false, null, 0, 10
//        );
//        // Assert
//        assertTrue(list.isEmpty());
//    }

//    @Test
//    public void testGetFilteredSessionsByGroupNameSubstring() {
//        // Act
//        List<SessionDetails> list = sessionDao.getFilteredSessions(
//                null, "pha", null, null,
//                null, false, false, false, null, 0, 10
//        );
//        // Assert
//        assertEquals(1, list.size());
//        assertEquals(Optional.of(ALPHA_GROUP_SESSION_ID), list.get(0).getSession().getsId());
//    }

    @Test
    public void testGetUserSessionsIDsEmpty() {
        // Act
        List<Long> ids = sessionDao.getUserSessionsIDs(CREATOR_ID);
        // Assert
        assertTrue(ids.isEmpty());
    }

    @Test
    public void testGetSesionParticipantsNone() {
        // Act
        List<User> parts = sessionDao.getSesionParticipants(EMPTY_SESSION_ID);
        // Assert
        assertTrue(parts.isEmpty());
    }

    @Test
    public void testGetSessionCreator() {
        // Act
        Optional<User> opt = sessionDao.getSessionCreator(EMPTY_SESSION_ID);
        // Assert
        assertTrue(opt.isPresent());
        assertEquals(CREATOR_ID, opt.get().getuId());
        assertEquals(USER_EMAIL, opt.get().getMail());
    }

    @Test
    public void testGetSessionCreatorNotExists() {
        // Act
        Optional<User> opt = sessionDao.getSessionCreator(9999L);
        // Assert
        assertTrue(opt.isEmpty());
    }

    @Test
    public void testGetSessionSport() {
        // Act
        String sport = sessionDao.getSessionSport(EMPTY_SESSION_ID);
        // Assert
        assertEquals(SESSION_SPORT, sport);
    }

    @Test
    public void testGetSessionMaxPlayers() {
        // Act
        int mp = sessionDao.getSessionMaxPlayers(EMPTY_SESSION_ID);
        // Assert
        assertEquals(SESSION_MAX_PARTICIPANTS, mp);
    }

    @Test
    public void testDeleteSessionCascadesStatsAndJoins() {
        // Arrange: crear participante y stats sobre la sesión 2 (location X, id=2)
        UUID p = UUID.randomUUID();
        jdbcTemplate.update(
                "INSERT INTO user_accounts (u_id, mail, password, firstname, lastname, u_language, is_guest, is_verified) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                p, "x@x.com", "pw","X","Y","en",false,true
        );
        jdbcTemplate.update("INSERT INTO users_per_session (u_id, s_id) VALUES (?, ?)", p, X_LOCATION_SESSION_ID);
        jdbcTemplate.update(
                "INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team) " +
                        "VALUES (?, ?, CURRENT_DATE, ?, ?, ?)",
                100L, X_LOCATION_SESSION_ID, SESSION_LOCATION, 5, 0
        );
        jdbcTemplate.update("INSERT INTO event_futbol_stats (ev_id, u_id) VALUES (?, ?)", 100L, p);

        // Act
        sessionDao.deleteSession(X_LOCATION_SESSION_ID);

        // Assert
        assertEquals(0, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "sport_session",     "s_id=" + X_LOCATION_SESSION_ID));
        assertEquals(0, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "users_per_session","s_id=" + X_LOCATION_SESSION_ID));
        assertEquals(0, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "event_sport",       "s_id=" + X_LOCATION_SESSION_ID));
        assertEquals(0, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "event_futbol_stats","ev_id=100"));
    }

    @Test
    public void testDeleteUserFromSessionWhenNotJoined() {
        // Act: intentar borrar a un user que nunca se unió de la sesión 3
        sessionDao.deleteUserFromSession(UUID.randomUUID(), ALPHA_GROUP_SESSION_ID);

        // Assert
        assertEquals(0, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "users_per_session",
                "s_id=" + ALPHA_GROUP_SESSION_ID));
    }
}

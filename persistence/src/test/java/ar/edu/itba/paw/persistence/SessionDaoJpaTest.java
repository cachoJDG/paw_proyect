package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.models.session.SessionDetails;
import ar.edu.itba.paw.persistence.config.TestConfig;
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
import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Transactional
public class SessionDaoJpaTest {

    private static final UUID CREATOR_ID             = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final long EMPTY_SESSION_ID       = 0L;
    private static final long X_LOCATION_SESSION_ID  = 1L;
    private static final long ALPHA_GROUP_SESSION_ID = 2L;
    private static final long BETA_GROUP_SESSION_ID  = 3L;

    @Autowired
    private DataSource ds;

    @Autowired
    private SessionDaoJpa sessionDao;

    @PersistenceContext
    private EntityManager em;

    private JdbcTemplate jdbc;

    @Before
    public void setUp() {
        jdbc = new JdbcTemplate(ds);

        // 1) Borrar todas las tablas involucradas
        JdbcTestUtils.deleteFromTables(jdbc,
                "event_futbol_stats",
                "event_tennis_stats",
                "event_sport",
                "users_per_session",
                "sport_session",
                "images",
                "user_accounts"
        );

        // 2) Reiniciar las secuencias **por encima** del máximo ID ya insertado
        jdbc.execute("ALTER SEQUENCE sport_session_s_id_seq RESTART WITH 4");      // <--- antes era RESTART WITH 1
        jdbc.execute("ALTER SEQUENCE event_sport_ev_id_seq RESTART WITH 1");
        jdbc.execute("ALTER SEQUENCE images_image_id_seq RESTART WITH 1");

        // 3) Crear el usuario “creator”
        jdbc.update(
                "INSERT INTO user_accounts (u_id, mail, password, firstname, lastname, u_language, is_guest, is_verified) " +
                        "VALUES (?, ?, ?, ?, ?, ?, FALSE, TRUE)",
                CREATOR_ID, "test@example.com", "password", "John", "Doe", "en"
        );

        // 4) Insertar cuatro sesiones de prueba con IDs 0,1,2,3
        for (long id : new long[]{EMPTY_SESSION_ID, X_LOCATION_SESSION_ID, ALPHA_GROUP_SESSION_ID, BETA_GROUP_SESSION_ID}) {
            String location = (id == X_LOCATION_SESSION_ID) ? "X" : "Buenos Aires";
            String group    = (id == ALPHA_GROUP_SESSION_ID) ? "AlphaGroup"
                    : (id == BETA_GROUP_SESSION_ID) ? "Beta"
                    : "Test Group";
            jdbc.update(
                    "INSERT INTO sport_session " +
                            "(s_id, creator_id, description, sport, location, max_participants, date_created, group_name, is_private) " +
                            "VALUES (?, ?, ?, ?, ?, ?, CURRENT_DATE, ?, FALSE)",
                    id, CREATOR_ID, "Test session", "FOOTBALL", location, 10, group
            );
        }

        em.clear();
    }



    @Test
    public void testCreateSession() {
        int before = JdbcTestUtils.countRowsInTable(jdbc, "sport_session");
        Optional<Session> created = sessionDao.create(
                CREATOR_ID,
                "Test session",
                "Buenos Aires",
                Sports.FOOTBALL,
                10,
                "Test Group",
                false
        );
        assertTrue(created.isPresent());
        em.flush();
        em.clear();
        int after = JdbcTestUtils.countRowsInTable(jdbc, "sport_session");
        assertEquals(before + 1, after);
        long maxId = jdbc.queryForObject("SELECT MAX(s_id) FROM sport_session", Long.class);
        assertEquals(maxId, created.get().getsId().longValue());
    }

    @Test
    public void testJoinSession() {
        UUID joiner = UUID.randomUUID();
        User user = new User("joiner@example.com", "pw", "Alice", "Smith", "en", false, true);
        user.setuId(joiner);
        em.persist(user);
        boolean joined = sessionDao.joinSession(joiner, EMPTY_SESSION_ID);
        assertTrue(joined);
        em.flush();
        int count = JdbcTestUtils.countRowsInTableWhere(
                jdbc, "users_per_session", "s_id = " + EMPTY_SESSION_ID + " AND u_id = '" + joiner + "'"
        );
        assertEquals(1, count);
    }

    @Test
    public void testCountParticipants(){
        UUID p = UUID.randomUUID();
        jdbc.update("INSERT INTO user_accounts (u_id, mail, password, firstname, lastname, u_language, is_guest, is_verified) " +
                "VALUES (?, ?, ?, ?, ?, ?, FALSE, TRUE)", p, "p@example.com", "pw", "P","Q","en");
        jdbc.update("INSERT INTO users_per_session (u_id, s_id) VALUES (?, ?)", p, EMPTY_SESSION_ID);
        int cnt = sessionDao.countParticipants(EMPTY_SESSION_ID);
        assertEquals(1, cnt);
    }

    @Test
    public void testCountParticipantsZero() {
        assertEquals(0, sessionDao.countParticipants(EMPTY_SESSION_ID));
    }

    @Test
    public void testGetUserSessionsIDsEmpty() {
        List<Long> ids = sessionDao.getUserSessionsIDs(CREATOR_ID);
        assertTrue(ids.isEmpty());
    }

    @Test
    public void testGetSesionParticipantsNone() {
        assertTrue(sessionDao.getSesionParticipants(EMPTY_SESSION_ID).isEmpty());
    }

    @Test
    public void testGetSessionCreator() {
        Optional<User> opt = sessionDao.getSessionCreator(EMPTY_SESSION_ID);
        assertTrue(opt.isPresent());
        assertEquals(CREATOR_ID, opt.get().getuId());
        assertEquals("test@example.com", opt.get().getMail());
    }

    @Test
    public void testGetSessionCreatorNotExists() {
        assertTrue(sessionDao.getSessionCreator(9999L).isEmpty());
    }

    @Test
    public void testGetSessionSport() {
        assertEquals("FOOTBALL", sessionDao.getSessionSport(EMPTY_SESSION_ID));
    }

//    @Test
//    public void testGetSessionMaxPlayers() {
//        assertEquals(10, sessionDao.getSessionMaxPlayers(EMPTY_SESSION_ID));
//    }

    @Test
    public void testDeleteSessionCascadesStatsAndJoins() {
        UUID p = UUID.randomUUID();
        jdbc.update("INSERT INTO user_accounts (u_id, mail, password, firstname, lastname, u_language, is_guest, is_verified) " +
                "VALUES (?, ?, ?, ?, ?, ?, FALSE, TRUE)", p, "x@x.com", "pw","X","Y","en");
        jdbc.update("INSERT INTO users_per_session (u_id, s_id) VALUES (?, ?)", p, X_LOCATION_SESSION_ID);
        jdbc.update("INSERT INTO event_sport (ev_id, s_id, scheduled_at, location, max_participants, win_team) " +
                "VALUES (?, ?, CURRENT_DATE, ?, ?, ?)", 100L, X_LOCATION_SESSION_ID, "Buenos Aires", 5, 0);
        jdbc.update("INSERT INTO event_futbol_stats (ev_id, u_id) VALUES (?, ?)", 100L, p);
        sessionDao.deleteSession(X_LOCATION_SESSION_ID);
        em.flush();
        assertEquals(0, JdbcTestUtils.countRowsInTableWhere(jdbc, "sport_session",     "s_id=" + X_LOCATION_SESSION_ID));
        assertEquals(0, JdbcTestUtils.countRowsInTableWhere(jdbc, "users_per_session","s_id=" + X_LOCATION_SESSION_ID));
        assertEquals(0, JdbcTestUtils.countRowsInTableWhere(jdbc, "event_sport",       "s_id=" + X_LOCATION_SESSION_ID));
        assertEquals(0, JdbcTestUtils.countRowsInTableWhere(jdbc, "event_futbol_stats","ev_id=100"));
    }

    @Test
    public void testDeleteUserFromSessionWhenNotJoined() {
        sessionDao.deleteUserFromSession(UUID.randomUUID(), ALPHA_GROUP_SESSION_ID);
        em.flush();
        assertEquals(0, JdbcTestUtils.countRowsInTableWhere(
                jdbc, "users_per_session", "s_id=" + ALPHA_GROUP_SESSION_ID
        ));
    }
}

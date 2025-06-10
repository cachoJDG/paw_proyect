package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.persistence.config.TestConfig;
import ar.edu.itba.paw.persistenceinterface.RequestsDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.jdbc.JdbcTestUtils;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.sql.DataSource;
import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Transactional
@Rollback
public class RequestDaoJpaTest {

    // Coincide con los seeds de insert.sql
    private static final long SESSION_ID = 1L;
    private static final UUID USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000003");
    private static final String USER_MAIL = "testrequest@example.com";
    private static final String USER_LANGUAGE = "en";

    @Autowired
    private DataSource ds;

    @Autowired
    private RequestsDao requestsDao;

    @PersistenceContext
    private EntityManager em;

    private JdbcTemplate jdbc;

    @Before
    public void setUp() {
        jdbc = new JdbcTemplate(ds);

        // 1) Limpio en orden inverso de dependencias:
        JdbcTestUtils.deleteFromTables(jdbc,
                "session_requests",
                "users_per_session",
                "sport_session",
                "user_accounts"
        );

        // 2) Creamos el User principal vía JPA (para que Hibernate inicialice cualquier mapeo asociado)
        User principal = new User(USER_ID);
        principal.setuId(USER_ID);
        principal.setMail(USER_MAIL);
        principal.setPassword("");
        principal.setFirstName("");
        principal.setLastName("");
        principal.setuLanguage(USER_LANGUAGE);
        principal.setGuest(false);
        principal.setVerified(true);
        em.persist(principal);
        em.flush();

        // 3) Sembrar la sesión con s_id = 1 (usamos JDBC porque el DAO no provee creación de sesiones)
        jdbc.update(
                "INSERT INTO sport_session " +
                        " (s_id, sport, creator_id, description, max_participants, date_created, group_name, is_private, location) " +
                        "VALUES (?, ?, ?, ?, ?, CURRENT_DATE, ?, FALSE, ?)",
                SESSION_ID,
                "FOOTBALL",
                USER_ID,
                "Seeded session",
                20,
                "SeedGroup",
                "SeedLocation"
        );
    }

    @Test
    public void testRequestJoin() {
        requestsDao.requestJoin(SESSION_ID, USER_ID);
        em.flush();  // forzar que JPA escriba en la base antes de chequear

        int count = JdbcTestUtils.countRowsInTableWhere(
                jdbc,
                "session_requests",
                "s_id = " + SESSION_ID + " AND u_id = '" + USER_ID + "'"
        );
        assertEquals(1, count);
    }

    @Test
    public void testCleanUpRequest() {
        // Arrange: creamos la petición usando el DAO
        requestsDao.requestJoin(SESSION_ID, USER_ID);
        em.flush();

        // Act: la limpiamos
        requestsDao.cleanUpRequest(SESSION_ID, USER_ID);
        em.flush();

        // Assert: ya no debe quedar ninguna
        int count = JdbcTestUtils.countRowsInTableWhere(
                jdbc,
                "session_requests",
                "s_id = " + SESSION_ID + " AND u_id = '" + USER_ID + "'"
        );
        assertEquals(0, count);
    }


    @Test
    public void testGetRequests() {
        // 1) Creamos la petición usando el DAO
        requestsDao.requestJoin(SESSION_ID, USER_ID);
        em.flush();

        // 2) Obtenemos la lista de usuarios que solicitaron unirse
        List<User> users = requestsDao.getRequests(SESSION_ID);

        // 3) Validamos
        assertEquals(1, users.size());
        User user = users.get(0);
        assertEquals(USER_ID, user.getuId());
        assertEquals(USER_MAIL, user.getMail());
        assertEquals(USER_LANGUAGE, user.getuLanguage());
        assertFalse(user.isGuest());
        assertTrue(user.isVerified());
    }


    @Test
    public void testGetRequestsEmpty() {
        List<User> users = requestsDao.getRequests(SESSION_ID);
        assertTrue(users.isEmpty());
    }

    @Test
    public void testFindRequestExists() {
        // Arrange: creamos la petición usando el DAO
        requestsDao.requestJoin(SESSION_ID, USER_ID);
        em.flush();

        // Act:
        Long found = requestsDao.findRequest(SESSION_ID, USER_ID);

        // Assert:
        assertNotNull(found);
        assertEquals(SESSION_ID, found.longValue());
    }

    @Test
    public void testFindRequestNotExists() {
        // Sin inserciones previas
        Long found = requestsDao.findRequest(SESSION_ID, USER_ID);
        assertNull(found);
    }

    @Test
    public void testGetUserPendingSessionRequests() {
        long otherSession = 798L;

        // Insert the second session para evitar violación de FK
        jdbc.update(
                "INSERT INTO sport_session " +
                        " (s_id, sport, creator_id, description, max_participants, date_created, group_name, is_private, location) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                otherSession, "FOOTBALL", USER_ID, "Second session", 20, new Timestamp(System.currentTimeMillis()), "Seed2", false, "Loc2"
        );

        // Ambas solicitudes usando el DAO
        requestsDao.requestJoin(SESSION_ID, USER_ID);
        requestsDao.requestJoin(otherSession, USER_ID);
        em.flush();

        // Act:
        List<Long> pending = requestsDao.getUserPendingSessionRequests(USER_ID);

        // Assert:
        assertEquals(2, pending.size());
        assertTrue(pending.contains(SESSION_ID));

    }
}

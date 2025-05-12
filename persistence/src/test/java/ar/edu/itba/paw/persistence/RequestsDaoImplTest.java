package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.persistence.config.TestConfig;
import ar.edu.itba.paw.persistenceinterface.RequestsDao;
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
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Transactional
public class RequestsDaoImplTest {

    // Coincide con los seeds de insert.sql
    private static final long    SESSION_ID   = 1L;
    private static final UUID    USER_ID      = UUID.fromString("00000000-0000-0000-0000-000000000003");
    private static final String  USER_MAIL    = "testrequest@example.com";
    private static final String  USER_LANGUAGE= "en";

    @Autowired
    private DataSource    ds;

    @Autowired
    private RequestsDao   requestsDao;

    private JdbcTemplate  jdbc;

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

        // 2) Si tu tabla de user_accounts tiene más columnas NOT NULL, ajusta este INSERT
        jdbc.update(
                "INSERT INTO user_accounts " +
                        " (u_id, mail, password, firstname, lastname, u_language, is_guest, is_verified, image_id) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                USER_ID,            // 00000000-0000-0000-0000-000000000003
                USER_MAIL,          // testrequest@example.com
                "",                 // password vacío
                "",                 // firstname vacío
                "",                 // lastname vacío
                USER_LANGUAGE,      // "en"
                false,              // is_guest
                true,               // is_verified
                null                // image_id
        );

        // 3) Sembrar la sesión con s_id = 1
        jdbc.update(
                "INSERT INTO sport_session " +
                        " (s_id, sport, creator_id, description, max_participants, date_created, group_name, is_private, location) " +
                        "VALUES (?, ?, ?, ?, ?, CURRENT_DATE, ?, FALSE, ?)",
                SESSION_ID,         // 1L
                "FOOTBALL",         // sport arbitrario
                USER_ID,            // creador = nuestro user
                "Seeded session",   // descripción
                20,                 // max_participants
                "SeedGroup",        // group_name
                "SeedLocation"      // location
        );

    }

    @Test
    public void testRequestJoin() {
        requestsDao.requestJoin(SESSION_ID, USER_ID);

        int count = JdbcTestUtils.countRowsInTableWhere(
                jdbc,
                "session_requests",
                "s_id = " + SESSION_ID + " AND u_id = '" + USER_ID + "'"
        );
        assertEquals(1, count);
    }

    @Test
    public void testCleanUpRequest() {
        // Arrange: semilla + una fila manual
        jdbc.update("INSERT INTO session_requests (u_id, s_id) VALUES (?, ?)", USER_ID, SESSION_ID);

        // Act: la limpiamos
        requestsDao.cleanUpRequest(SESSION_ID, USER_ID);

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
        // Arrange: una petición viva
        jdbc.update("INSERT INTO session_requests (u_id, s_id) VALUES (?, ?)", USER_ID, SESSION_ID);

        // Act:
        List<User> users = requestsDao.getRequests(SESSION_ID);

        // Assert:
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
        // Si no hay ningún session_requests
        List<User> users = requestsDao.getRequests(SESSION_ID);
        assertTrue(users.isEmpty());
    }

    @Test
    public void testFindRequestExists() {
        // Arrange
        jdbc.update("INSERT INTO session_requests (u_id, s_id) VALUES (?, ?)", USER_ID, SESSION_ID);

        // Act
        Long found = requestsDao.findRequest(SESSION_ID, USER_ID);

        // Assert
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
        // Arrange: create two session requests
        long otherSession = 798L;

        // Insert the second session to avoid foreign key violation
        jdbc.update(
                "INSERT INTO sport_session (s_id, sport, creator_id, description, max_participants, date_created, group_name, is_private, location) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                otherSession, "FOOTBALL", USER_ID, "Second session", 20, new java.sql.Timestamp(System.currentTimeMillis()), "Seed2", false, "Loc2"
        );

        // Insert session requests
        jdbc.update("INSERT INTO session_requests (u_id, s_id) VALUES (?, ?)", USER_ID, SESSION_ID);
        jdbc.update("INSERT INTO session_requests (u_id, s_id) VALUES (?, ?)", USER_ID, otherSession);

        // Act
        List<Long> pending = requestsDao.getUserPendingSessionRequests(USER_ID);

        // Assert
        assertEquals(2, pending.size());
        assertTrue(pending.contains(SESSION_ID));
        assertTrue(pending.contains(otherSession));
    }

    @Test
    public void testGetUserPendingSessionRequestsEmpty() {
        // Ninguna solicitud
        List<Long> pending = requestsDao.getUserPendingSessionRequests(USER_ID);
        assertTrue(pending.isEmpty());
    }


    @Test
    public void testCleanUpRequestNonExisting() {
        // Tabla vacía
        int before = JdbcTestUtils.countRowsInTable(jdbc, "session_requests");
        assertEquals(0, before);

        // Borro un request que no existe → no debe fallar
        requestsDao.cleanUpRequest(SESSION_ID, USER_ID);
        int after = JdbcTestUtils.countRowsInTable(jdbc, "session_requests");
        assertEquals(0, after);
    }

    @Test
    public void testGetRequestsMultipleUsers() {
        // Sembramos dos usuarios distintos
        UUID u2 = UUID.randomUUID();
        jdbc.update("INSERT INTO user_accounts (u_id, mail, password, firstname, lastname, u_language, is_guest, is_verified) VALUES (?,?,?,?,?,?,?,?)",
                u2, "a2@example.com", "", "", "", USER_LANGUAGE, false, true);
        // Ambos piden unirse
        jdbc.update("INSERT INTO session_requests (u_id, s_id) VALUES (?,?)", USER_ID, SESSION_ID);
        jdbc.update("INSERT INTO session_requests (u_id, s_id) VALUES (?,?)", u2,        SESSION_ID);

        List<User> list = requestsDao.getRequests(SESSION_ID);
        assertEquals(2, list.size());
        // Deben aparecer ambos IDs
        assertTrue(list.stream().anyMatch(u -> u.getuId().equals(USER_ID)));
        assertTrue(list.stream().anyMatch(u -> u.getuId().equals(u2)));
    }

    @Test
    public void testFindRequestDifferentSession() {
        // Inserto request para otra sesión
        long other = SESSION_ID + 1;
        jdbc.update(
                "INSERT INTO sport_session (s_id, sport, creator_id, description, max_participants, date_created, group_name, is_private, location) " +
                        "VALUES (?, ?, ?, ?, ?, CURRENT_DATE, ?, ?, ?)", other, "FOOTBALL", USER_ID, "X", 5, "G", false, "L"
        );
        jdbc.update("INSERT INTO session_requests (u_id, s_id) VALUES (?,?)", USER_ID, other);

        // findRequest en SESSION_ID debe devolver null
        assertNull(requestsDao.findRequest(SESSION_ID, USER_ID));
        // findRequest en other sí
        assertEquals(Long.valueOf(other), requestsDao.findRequest(other, USER_ID));
    }


}

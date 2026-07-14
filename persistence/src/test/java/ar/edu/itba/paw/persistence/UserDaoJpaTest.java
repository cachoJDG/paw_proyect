//package ar.edu.itba.paw.persistence;
//
//import ar.edu.itba.paw.models.User;
//import ar.edu.itba.paw.models.VerifyRequestModel;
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
//import javax.persistence.EntityManager;
//import javax.persistence.PersistenceContext;
//import javax.sql.DataSource;
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.Optional;
//import java.util.UUID;
//
//import static org.junit.Assert.*;
//
//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(classes = TestConfig.class)
//@Transactional
//public class UserDaoJpaTest {
//
//    private static final UUID SEEDED_USER_ID      = UUID.fromString("00000000-0000-0000-0000-000000000001");
//    private static final String SEEDED_MAIL       = "jgago@gmail.com";
//    private static final UUID SEEDED_GUEST_ID     = UUID.fromString("00000000-0000-0000-0000-000000000002");
//    private static final String SEEDED_GUEST_MAIL = "guest@example.com";
//    private static final long   TEST_SESSION_ID   = 1L;
//
//    private static final String OLD_PASS = "old_pass";
//    private static final String NEW_PASS = "newpassword";
//    private static final String LANGUAGE = "en";
//    private static final String FIRST    = "Juan";
//    private static final String LAST     = "Gago";
//
//    @Autowired
//    private DataSource ds;
//
//    @Autowired
//    private UserDaoJpa userDao;
//
//    @PersistenceContext
//    private EntityManager em;
//
//    private JdbcTemplate jdbc;
//
//    @Before
//    public void setUp() {
//        jdbc = new JdbcTemplate(ds);
//        // Limpiar tablas
//        JdbcTestUtils.deleteFromTables(jdbc,
//                "mail_verification_requests",
//                "event_futbol_stats",
//                "event_tennis_stats",
//                "event_sport",
//                "sport_session",
//                "user_accounts"
//        );
//
//        // Insertar usuario y guest con image_id NULL
//        jdbc.update(
//                "INSERT INTO user_accounts (u_id, mail, password, firstname, lastname, u_language, is_guest, is_verified, image_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
//                SEEDED_USER_ID,
//                SEEDED_MAIL,
//                OLD_PASS,
//                FIRST,
//                LAST,
//                LANGUAGE,
//                false,
//                false,
//                (Object) null
//        );
//        jdbc.update(
//                "INSERT INTO user_accounts (u_id, mail, password, firstname, lastname, u_language, is_guest, is_verified, image_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
//                SEEDED_GUEST_ID,
//                SEEDED_GUEST_MAIL,
//                "",
//                "",
//                "",
//                LANGUAGE,
//                true,
//                true,
//                (Object) null
//        );
//
//        // Insertar sesión dummy
//        jdbc.update(
//                "INSERT INTO sport_session (s_id, creator_id, description, sport, location, max_participants, date_created, group_name, is_private) VALUES (?, ?, ?, ?, ?, ?, CURRENT_DATE, ?, FALSE)",
//                TEST_SESSION_ID,
//                SEEDED_USER_ID,
//                "Dummy session",
//                "FOOTBALL",
//                "DummyLoc",
//                10,
//                "SeedGroup"
//        );
//    }
//
//    @Test
//    public void testCreateUser() {
//        String email = "new_" + UUID.randomUUID() + "@example.com";
//        Optional<User> created = userDao.create(email, OLD_PASS, LANGUAGE, FIRST, LAST);
//        em.flush();  // asegurar que se escriba en la DB
//
//        assertTrue(created.isPresent());
//        assertEquals(email, created.get().getMail());
//
//        int count = JdbcTestUtils.countRowsInTableWhere(
//                jdbc, "user_accounts", "mail = '" + email + "'"
//        );
//        assertEquals(1, count);
//    }
//
//    @Test
//    public void testCreateVerificationRequest() {
//        // Act
//        VerifyRequestModel req = userDao.createVerificationRequest(SEEDED_USER_ID).orElseThrow(
//                () -> new IllegalStateException("No se pudo crear la solicitud de verificación")
//        );
//        em.flush(); // fuerza el INSERT en la BD
//
//        // El objeto devuelto debe tener el mismo userId
//        assertEquals(SEEDED_USER_ID, req.getUser().getuId());
//        // Y un requestId no nulo
//        assertNotNull(req.getRequestId());
//
//        // Compruebo que hay exactamente 1 fila en la tabla con ese código
//        int count = JdbcTestUtils.countRowsInTableWhere(
//                jdbc,
//                "mail_verification_requests",
//                "verification_code = '" + req.getRequestId() + "'"
//        );
//        assertEquals(1, count);
//
//        // Y que el u_id almacenado coincide con el usuario
//        UUID storedUserId = jdbc.queryForObject(
//                "SELECT u_id FROM mail_verification_requests WHERE verification_code = ?",
//                (rs, rowNum) -> (UUID) rs.getObject("u_id"),
//                req.getRequestId()
//        );
//        assertEquals(SEEDED_USER_ID, storedUserId);
//    }
//
//
//    @Test
//    public void testVerifyUserWithInvalidRequestDoesNothing() {
//        Boolean before = jdbc.queryForObject(
//                "SELECT is_verified FROM user_accounts WHERE u_id = ?",
//                Boolean.class, SEEDED_USER_ID
//        );
//        assertFalse(before);
//
//        boolean result = userDao.verifyUser(UUID.randomUUID());
//        em.flush();
//        assertFalse(result);
//
//        Boolean after = jdbc.queryForObject(
//                "SELECT is_verified FROM user_accounts WHERE u_id = ?",
//                Boolean.class, SEEDED_USER_ID
//        );
//        assertFalse(after);
//    }
//
//    @Test
//    public void testDeleteVerificationRequest() {
//        UUID reqId = UUID.randomUUID();
//        jdbc.update(
//                "INSERT INTO mail_verification_requests (verification_code, u_id, expires_at) VALUES (?, ?, CURRENT_TIMESTAMP)",
//                reqId, SEEDED_USER_ID
//        );
//
//        boolean deleted = userDao.deleteVerificationRequest(reqId);
//        assertTrue(deleted);
//
//        int count = JdbcTestUtils.countRowsInTableWhere(
//                jdbc, "mail_verification_requests", "verification_code = '" + reqId + "'"
//        );
//        assertEquals(0, count);
//    }
//
//    @Test
//    public void testDeleteVerificationRequestNonExisting() {
//        UUID existing = UUID.randomUUID();
//        jdbc.update(
//                "INSERT INTO mail_verification_requests (verification_code, u_id, expires_at) VALUES (?, ?, CURRENT_TIMESTAMP)",
//                existing, SEEDED_USER_ID
//        );
//        int before = JdbcTestUtils.countRowsInTable(jdbc, "mail_verification_requests");
//        assertEquals(1, before);
//
//        boolean deleted = userDao.deleteVerificationRequest(UUID.randomUUID());
//        assertFalse(deleted);
//
//        int after = JdbcTestUtils.countRowsInTable(jdbc, "mail_verification_requests");
//        assertEquals(1, after);
//    }
//
//    @Test
//    public void testGetAllMailRequests() {
//        UUID r1 = UUID.randomUUID();
//        UUID r2 = UUID.randomUUID();
//        jdbc.update("INSERT INTO mail_verification_requests (verification_code, u_id, expires_at) VALUES (?, ?, CURRENT_TIMESTAMP)", r1, SEEDED_USER_ID);
//        jdbc.update("INSERT INTO mail_verification_requests (verification_code, u_id, expires_at) VALUES (?, ?, CURRENT_TIMESTAMP)", r2, SEEDED_USER_ID);
//
//        List<VerifyRequestModel> list = userDao.getAllMailRequests();
//        assertEquals(2, list.size());
//        assertTrue(list.stream().anyMatch(r -> r.getRequestId().equals(r1)));
//        assertTrue(list.stream().anyMatch(r -> r.getRequestId().equals(r2)));
//    }
//
//    @Test
//    public void testCreateInvitedUser() {
//        String email = "guest_" + UUID.randomUUID() + "@example.com";
//        Optional<User> guest = userDao.createInvitedUser(email);
//
//        assertTrue(guest.isPresent());
//        assertEquals(email, guest.get().getMail());
//        assertTrue(guest.get().isGuest());
//        assertTrue(guest.get().isVerified());
//    }
//
//    @Test
//    public void testCreateInvitedUserAlreadyExists() {
//        Optional<User> dup = userDao.createInvitedUser(SEEDED_GUEST_MAIL);
//        assertFalse(dup.isPresent());
//    }
//
//    @Test
//    public void testFindGuestByMail() {
//        Optional<User> guest = userDao.findGuestByMail(SEEDED_GUEST_MAIL);
//        assertTrue(guest.isPresent());
//        assertEquals(SEEDED_GUEST_MAIL, guest.get().getMail());
//    }
//
//    @Test
//    public void testFindGuestByMailWhenNotGuest() {
//        Optional<User> u = userDao.findGuestByMail(SEEDED_MAIL);
//        assertFalse(u.isPresent());
//    }
//
//    @Test
//    public void testRegisterGuest() {
//        boolean updated = userDao.registerGuest(SEEDED_GUEST_ID, NEW_PASS);
//        assertTrue(updated);
//        em.flush();
//        String pwd = jdbc.queryForObject(
//                "SELECT password FROM user_accounts WHERE u_id = ?", String.class, SEEDED_GUEST_ID
//        );
//        assertEquals(NEW_PASS, pwd);
//    }
//
//    @Test
//    public void testRegisterGuestNonExisting() {
//        boolean ok = userDao.registerGuest(UUID.randomUUID(), "whatever");
//        assertFalse(ok);
//    }
//
//    @Test
//    public void testUpdateUserDetailsWithoutPassword() {
//        boolean ok = userDao.updateUserDetailsWithoutPassword(SEEDED_USER_ID, FIRST, LAST, LANGUAGE, null);
//        assertTrue(ok);
//        String fname = jdbc.queryForObject(
//                "SELECT firstname FROM user_accounts WHERE u_id = ?", String.class, SEEDED_USER_ID
//        );
//        assertEquals(FIRST, fname);
//    }
//
//    @Test
//    public void testUpdateUserDetailsWithoutPasswordNonExisting() {
//        boolean ok = userDao.updateUserDetailsWithoutPassword(UUID.randomUUID(), "X", "Y", "pt", null);
//        assertFalse(ok);
//    }
//
//    @Test
//    public void testUpdatePassword() {
//        boolean ok = userDao.updatePassword(SEEDED_USER_ID, NEW_PASS);
//        assertTrue(ok);
//        em.flush();
//        String pwd = jdbc.queryForObject(
//                "SELECT password FROM user_accounts WHERE u_id = ?", String.class, SEEDED_USER_ID
//        );
//        assertEquals(NEW_PASS, pwd);
//    }
//
//    @Test
//    public void testUpdatePasswordNonExisting() {
//        boolean ok = userDao.updatePassword(UUID.randomUUID(), "new");
//        assertFalse(ok);
//    }
//
//    @Test
//    public void testUpdateUserDetails() {
//        UUID id = UUID.randomUUID();
//        String mail = "upd_" + UUID.randomUUID() + "@example.com";
//        jdbc.update(
//                "INSERT INTO user_accounts (u_id, mail, password, firstname, lastname, u_language, is_guest, is_verified, image_id) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
//                id, mail, OLD_PASS, "", "", LANGUAGE, false, true, 0
//        );
//
//        boolean ok = userDao.updateUserDetails(id, NEW_PASS, FIRST, LAST, "en");
//        assertTrue(ok);
//        em.flush();
//
//        String fname = jdbc.queryForObject(
//                "SELECT firstname FROM user_accounts WHERE u_id = ?", String.class, id
//        );
//        String lname = jdbc.queryForObject(
//                "SELECT lastname FROM user_accounts WHERE u_id = ?", String.class, id
//        );
//        String pwd = jdbc.queryForObject(
//                "SELECT password FROM user_accounts WHERE u_id = ?", String.class, id
//        );
//
//        assertEquals(FIRST, fname);
//        assertEquals(LAST, lname);
//        assertEquals(NEW_PASS, pwd);
//    }
//
//    @Test
//    public void testFindByIdExists() {
//        Optional<User> user = userDao.findById(SEEDED_USER_ID);
//        assertTrue(user.isPresent());
//        assertEquals(SEEDED_MAIL, user.get().getMail());
//    }
//
////    Testing de friends
//
//    @Test
//    public void testGetFriendsReturnsCorrectUsers() {
//        UUID friend1 = UUID.fromString("00000000-0000-0000-0000-000000000010");
//        UUID friend2 = UUID.fromString("00000000-0000-0000-0000-000000000011");
//
//        jdbc.update("INSERT INTO user_accounts (u_id, mail, password, firstname, lastname, u_language, is_guest, is_verified, image_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
//                friend1, "friend1@example.com", "", "A", "Uno", "en", false, true, null);
//        jdbc.update("INSERT INTO user_accounts (u_id, mail, password, firstname, lastname, u_language, is_guest, is_verified, image_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
//                friend2, "friend2@example.com", "", "B", "Dos", "en", false, true, null);
//
//        jdbc.update("INSERT INTO friendships (user_id, friend_id) VALUES (?, ?)", SEEDED_USER_ID, friend1);
//        jdbc.update("INSERT INTO friendships (user_id, friend_id) VALUES (?, ?)", SEEDED_USER_ID, friend2);
//
//        List<User> friends = userDao.getFriends(SEEDED_USER_ID, 1, 10);
//
//        assertEquals(2, friends.size());
//        List<UUID> resultIds = friends.stream().map(User::getuId).toList();
//        assertTrue(resultIds.contains(friend1));
//        assertTrue(resultIds.contains(friend2));
//    }
//
//    @Test
//    public void testGetFriendsReturnsEmptyListIfNoFriends() {
//        jdbc.update("DELETE FROM friendships WHERE user_id = ?", SEEDED_USER_ID);
//
//        List<User> friends = userDao.getFriends(SEEDED_USER_ID, 1, 10);
//
//        assertTrue(friends.isEmpty());
//    }
//
//    @Test
//    public void testGetFriendsInSessionReturnsCorrectUsers() {
//        UUID friendInSession = UUID.fromString("00000000-0000-0000-0000-000000000020");
//
//        // Insertar amigo en user_accounts
//        jdbc.update("INSERT INTO user_accounts (u_id, mail, password, firstname, lastname, u_language, is_guest, is_verified, image_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
//                friendInSession, "sessionfriend@example.com", "", "Carlos", "Sesión", "en", false, true, null);
//
//        // Insertar amistad entre usuario y amigo
//        jdbc.update("INSERT INTO friendships (user_id, friend_id) VALUES (?, ?)", SEEDED_USER_ID, friendInSession);
//
//        // Insertar amigo en la sesión
//        jdbc.update("INSERT INTO users_per_session (s_id, u_id) VALUES (?, ?)", TEST_SESSION_ID, friendInSession);
//
//        // Ejecutar método
//        List<User> result = userDao.getFriendsInSession(SEEDED_USER_ID, TEST_SESSION_ID, 1, 10);
//
//        // Verificar
//        assertEquals(1, result.size());
//        assertEquals(friendInSession, result.get(0).getuId());
//    }
//
//    @Test
//    public void testGetFriendsInSessionReturnsEmptyIfNoFriendsInSession() {
//        UUID friendNotInSession = UUID.fromString("00000000-0000-0000-0000-000000000021");
//
//        // Insertar amigo en user_accounts
//        jdbc.update("INSERT INTO user_accounts (u_id, mail, password, firstname, lastname, u_language, is_guest, is_verified, image_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
//                friendNotInSession, "nofriendinsession@example.com", "", "Pedro", "Afuera", "en", false, true, null);
//
//        // Insertar amistad
//        jdbc.update("INSERT INTO friendships (user_id, friend_id) VALUES (?, ?)", SEEDED_USER_ID, friendNotInSession);
//
//        // No insertamos al amigo en `users_per_session`
//
//        // Ejecutar método
//        List<User> result = userDao.getFriendsInSession(SEEDED_USER_ID, TEST_SESSION_ID, 1, 10);
//
//        assertTrue(result.isEmpty());
//    }
//
//    /// TODO IMPORTANTE UNITARIO
//    @Test
//    public void testGetFriendsInSessionPage1() {
//        UUID friendA = UUID.fromString("00000000-0000-0000-0000-000000000031");
//        UUID friendB = UUID.fromString("00000000-0000-0000-0000-000000000032");
//        for (UUID f : List.of(friendA, friendB)) {
//            jdbc.update(
//                    "INSERT INTO user_accounts (u_id, mail, password, firstname, lastname, u_language, is_guest, is_verified, image_id) " +
//                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
//                    f, f + "@example.com", "", "F", "Last", "en", false, true, null
//            );
//            jdbc.update("INSERT INTO friendships (user_id, friend_id) VALUES (?, ?)", SEEDED_USER_ID, f);
//            jdbc.update("INSERT INTO users_per_session (s_id, u_id) VALUES (?, ?)", TEST_SESSION_ID, f);
//        }
//        em.flush();
//        List<User> page1 = userDao.getFriendsInSession(SEEDED_USER_ID, TEST_SESSION_ID, 1, 1);
//        assertEquals(1, page1.size());
//    }
//
//    @Test
//    public void testGetFriendsInSessionPage2() {
//        UUID friendA = UUID.fromString("00000000-0000-0000-0000-000000000031");
//        UUID friendB = UUID.fromString("00000000-0000-0000-0000-000000000032");
//        for (UUID f : List.of(friendA, friendB)) {
//            jdbc.update(
//                    "INSERT INTO user_accounts (u_id, mail, password, firstname, lastname, u_language, is_guest, is_verified, image_id) " +
//                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
//                    f, f + "@example.com", "", "F", "Last", "en", false, true, null
//            );
//            jdbc.update("INSERT INTO friendships (user_id, friend_id) VALUES (?, ?)", SEEDED_USER_ID, f);
//            jdbc.update("INSERT INTO users_per_session (s_id, u_id) VALUES (?, ?)", TEST_SESSION_ID, f);
//        }
//        em.flush();
//        List<User> page2 = userDao.getFriendsInSession(SEEDED_USER_ID, TEST_SESSION_ID, 2, 1);
//        assertEquals(1, page2.size());
//    }
//
//
//    @Test
//    public void testGetFriendsInSessionEmptyPage() {
//        UUID friendA = UUID.fromString("00000000-0000-0000-0000-000000000031");
//        UUID friendB = UUID.fromString("00000000-0000-0000-0000-000000000032");
//
//        for (UUID f : List.of(friendA, friendB)) {
//            jdbc.update(
//                    "INSERT INTO user_accounts (u_id, mail, password, firstname, lastname, u_language, is_guest, is_verified, image_id) " +
//                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
//                    f, f + "@example.com", "", "F", "Last", "en", false, true, null
//            );
//            jdbc.update(
//                    "INSERT INTO friendships (user_id, friend_id) VALUES (?, ?)",
//                    SEEDED_USER_ID, f
//            );
//            jdbc.update(
//                    "INSERT INTO users_per_session (s_id, u_id) VALUES (?, ?)",
//                    TEST_SESSION_ID, f
//            );
//        }
//        em.flush();
//
//        List<User> page3 = userDao.getFriendsInSession(SEEDED_USER_ID, TEST_SESSION_ID, 3, 1);
//        assertTrue(page3.isEmpty());
//    }
//
//
//
//
//
//
//
//
//
//}
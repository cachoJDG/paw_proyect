//package ar.edu.itba.paw.persistence;
//
//import ar.edu.itba.paw.models.Sports;
//import ar.edu.itba.paw.models.User;
//import ar.edu.itba.paw.models.VerifyRequestModel;
//import ar.edu.itba.paw.models.profile.ProfileStats;
//import ar.edu.itba.paw.persistence.config.TestConfig;
//import org.junit.Before;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.test.context.ContextConfiguration;
//import org.springframework.test.jdbc.JdbcTestUtils;
//import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
//import org.springframework.transaction.annotation.Transactional;
//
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
//public class UserDaoImplTest {
//
//    /*  filas ya sembradas en insert.sql  */
//    private static final UUID SEEDED_USER_ID      = UUID.fromString("00000000-0000-0000-0000-000000000001");
//    private static final String SEEDED_MAIL       = "jgago@gmail.com";
//    private static final UUID SEEDED_GUEST_ID     = UUID.fromString("00000000-0000-0000-0000-000000000002");
//    private static final String SEEDED_GUEST_MAIL = "guest@example.com";
//    private static final UUID SEEDED_VERIFY_ID    = UUID.fromString("11111111-1111-1111-1111-111111111111");
//    private static final long TEST_SESSION_ID     = 1L;
//
//    private static final String OLD_PASS = "old_pass";
//    private static final String NEW_PASS = "newpassword";
//    private static final String LANGUAGE = "en";
//    private static final String FIRST    = "Juan";
//    private static final String LAST     = "Gago";
//
//    @Autowired private DataSource ds;
//    @Autowired private UserDaoImpl userDao;
//
//    private JdbcTemplate jdbc;
//
//    @Before
//    public void setUp() {
//        jdbc = new JdbcTemplate(ds);
//        JdbcTestUtils.deleteFromTables(jdbc,
//                "mail_verification_requests",
//                "user_accounts"
//        );
//
//        jdbc.update(
//                "INSERT INTO user_accounts " +
//                        "(u_id, mail, password, firstname, lastname, u_language, is_guest, is_verified, image_id) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
//                SEEDED_USER_ID,
//                SEEDED_MAIL,
//                OLD_PASS,
//                FIRST,
//                LAST,
//                LANGUAGE,
//                false,
//                false,
//                0
//        );
//
//        jdbc.update(
//                "INSERT INTO user_accounts " +
//                        "(u_id, mail, password, firstname, lastname, u_language, is_guest, is_verified, image_id) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
//                SEEDED_GUEST_ID,
//                SEEDED_GUEST_MAIL,
//                "",
//                "",
//                "",
//                LANGUAGE,
//                true,
//                true,
//                null
//        );
//        jdbc.update(
//                "INSERT INTO sport_session " +
//                        "(s_id, creator_id, description, sport, location, max_participants, date_created, group_name, is_private) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, CURRENT_DATE, ?, FALSE)",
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
//
//    @Test
//    public void testCreateUser() {
//        // 1) Genero un email único
//        String email = "new_" + UUID.randomUUID() + "@example.com";
//
//        // 2) Creo el usuario
//        Optional<User> created = userDao.create(email, OLD_PASS, LANGUAGE, FIRST, LAST);
//
//        // 3) Compruebo que el Optional venga con valor y con el mail correcto
//        assertTrue(created.isPresent());
//        assertEquals(email, created.get().getMail());
//
//        // 4) Verifico que en la tabla user_accounts hay exactamente 1 fila con ese mail
//        int count = JdbcTestUtils.countRowsInTableWhere(
//                jdbc,
//                "user_accounts",
//                "mail = '" + email + "'"
//        );
//        assertEquals(1, count);
//    }
//
//
//    @Test
//    public void testCreateVerificationRequest() {
//        VerifyRequestModel req = userDao.createVerificationRequest(SEEDED_USER_ID);
//
//        assertEquals(SEEDED_USER_ID, req.getUserId());
//        assertNotNull(req.getRequestId());
//        assertEquals(1,
//                JdbcTestUtils.countRowsInTableWhere(
//                        jdbc,
//                        "mail_verification_requests",
//                        "verification_code = '" + req.getRequestId() + "'"));
//    }
//
//    @Test
//    public void testVerifyUser() {
//        UUID reqId = UUID.randomUUID();
//        jdbc.update("INSERT INTO mail_verification_requests (verification_code,u_id,expires_at) VALUES (?,?,?)",
//                reqId, SEEDED_USER_ID, LocalDateTime.now().plusMinutes(10));
//
//        userDao.verifyUser(reqId);
//
//        Boolean verified = jdbc.queryForObject(
//                "SELECT is_verified FROM user_accounts WHERE u_id = ?", Boolean.class, SEEDED_USER_ID);
//        assertTrue(verified);
//    }
//
//    @Test
//    public void testDeleteVerificationRequest() {
//        UUID reqId = UUID.randomUUID();
//        jdbc.update("INSERT INTO mail_verification_requests (verification_code,u_id,expires_at) VALUES (?,?,CURRENT_TIMESTAMP)",
//                reqId, SEEDED_USER_ID);
//
//        userDao.deleteVerificationRequest(reqId);
//
//        assertEquals(0,
//                JdbcTestUtils.countRowsInTableWhere(
//                        jdbc, "mail_verification_requests",
//                        "verification_code = '" + reqId + "'"));
//    }
//
//    @Test
//    public void testGetAllMailRequests() {
//        UUID req1 = UUID.randomUUID();
//        UUID req2 = UUID.randomUUID();
//        jdbc.update(
//                "INSERT INTO mail_verification_requests (verification_code, u_id, expires_at) VALUES (?, ?, CURRENT_TIMESTAMP)",
//                req1, SEEDED_USER_ID
//        );
//        jdbc.update(
//                "INSERT INTO mail_verification_requests (verification_code, u_id, expires_at) VALUES (?, ?, CURRENT_TIMESTAMP)",
//                req2, SEEDED_USER_ID
//        );
//
//        // Act
//        List<VerifyRequestModel> list = userDao.getAllMailRequests();
//
//        // Assert
//        assertEquals(2, list.size());
//        assertTrue(list.stream().anyMatch(r -> r.getRequestId().equals(req1)));
//        assertTrue(list.stream().anyMatch(r -> r.getRequestId().equals(req2)));
//    }
//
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
//    public void testFindGuestByMail() {
//        Optional<User> guest = userDao.findGuestByMail(SEEDED_GUEST_MAIL);
//        assertEquals(SEEDED_GUEST_MAIL, guest.get().getMail());
//    }
//
//    @Test
//    public void testRegisterGuest() {
//        boolean updated = userDao.registerGuest(SEEDED_GUEST_ID, NEW_PASS);
//
//        assertTrue(updated);
//        String pwd = jdbc.queryForObject(
//                "SELECT password FROM user_accounts WHERE u_id = ?", String.class, SEEDED_GUEST_ID);
//        assertEquals(NEW_PASS, pwd);
//    }
//
//
//    @Test
//    public void testUpdateUserDetailsWithoutPassword() {
//        boolean ok = userDao.updateUserDetailsWithoutPassword(
//                SEEDED_USER_ID, FIRST, LAST, LANGUAGE);
//
//        assertTrue(ok);
//        String fname = jdbc.queryForObject(
//                "SELECT firstname FROM user_accounts WHERE u_id = ?",
//                String.class, SEEDED_USER_ID);
//        assertEquals(FIRST, fname);
//    }
//
//    @Test
//    public void testUpdatePassword() {
//        boolean ok = userDao.updatePassword(SEEDED_USER_ID, NEW_PASS);
//
//        assertTrue(ok);
//        String pwd = jdbc.queryForObject(
//                "SELECT password FROM user_accounts WHERE u_id = ?",
//                String.class, SEEDED_USER_ID);
//        assertEquals(NEW_PASS, pwd);
//    }
//
//    @Test
//    public void testUpdateUserPersistsChanges() {
//        UUID id   = UUID.randomUUID();
//        String mail = "upd_" + UUID.randomUUID() + "@example.com";
//        jdbc.update(
//                "INSERT INTO user_accounts (u_id, mail, password, u_language, is_guest, is_verified, image_id) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
//                id, mail, OLD_PASS, LANGUAGE, false, true, 0
//        );
//
//        assertTrue(userDao.updateUserDetails(id, NEW_PASS, FIRST, LAST));
//
//        User u = jdbc.query(
//                "SELECT mail, u_id, password, firstname, lastname, u_language, image_id, is_guest, is_verified " +
//                        "  FROM user_accounts WHERE u_id = ?",
//                new Object[]{id},
//                (rs, rowNum) -> new User(
//                        rs.getString("mail"),
//                        (UUID) rs.getObject("u_id"),
//                        rs.getString("password"),
//                        rs.getString("firstname"),
//                        rs.getString("lastname"),
//                        rs.getString("u_language"),
//                        rs.getInt("image_id"),
//                        rs.getBoolean("is_guest"),
//                        rs.getBoolean("is_verified")
//                )
//        ).get(0);
//
//        assertEquals(FIRST,   u.getFirstName());
//        assertEquals(LAST,    u.getLastName());
//        assertEquals(NEW_PASS, u.getPassword());
//    }
//
//
//    @Test
//    public void testGetLanguage() {
//        String lang = userDao.getLanguage(SEEDED_USER_ID);
//        assertEquals(LANGUAGE, lang);
//    }
//
//    @Test
//    public void testFindUserByUserIdExists() {
//        Optional<User> user = userDao.findById(SEEDED_USER_ID);
//        assertTrue(user.isPresent());
//        assertEquals(SEEDED_MAIL, user.get().getMail());
//    }
//
//    @Test
//    public void testFindUserByUserIdNotExists() {
//        Optional<User> user = userDao.findById(UUID.randomUUID());
//        assertTrue(user.isEmpty());
//    }
//
//    @Test
//    public void testFindUserByUsernameExists() {
//        Optional<User> user = userDao.findByUsername(SEEDED_MAIL);
//        assertTrue(user.isPresent());
//        assertEquals(SEEDED_MAIL, user.get().getMail());
//    }
//
//    @Test
//    public void testCreateVerificationRequest_InsertsRow() {
//        // Act
//        VerifyRequestModel req = userDao.createVerificationRequest(SEEDED_USER_ID);
//
//        int count = JdbcTestUtils.countRowsInTableWhere(
//                jdbc,
//                "mail_verification_requests",
//                "verification_code = '" + req.getRequestId() + "'");
//        assertEquals(1, count);
//
//        UUID storedUserId = jdbc.queryForObject(
//                "SELECT u_id FROM mail_verification_requests WHERE verification_code = ?",
//                (rs, rowNum) -> (UUID) rs.getObject("u_id"),
//                req.getRequestId());
//        assertEquals(SEEDED_USER_ID, storedUserId);
//    }
//
//
//    @Test
//    public void testGetVerificationRequestNotFound() {
//        Optional<VerifyRequestModel> opt = userDao.getVerificationRequest(UUID.randomUUID());
//        assertTrue(opt.isEmpty());
//    }
//
//    @Test
//    public void testVerifyUserWithInvalidRequestDoesNothing() {
//        // Antes, el seeded user no está verificado
//        Boolean before = jdbc.queryForObject(
//                "SELECT is_verified FROM user_accounts WHERE u_id = ?",
//                Boolean.class, SEEDED_USER_ID);
//        assertFalse(before);
//
//        // Intento verificar con un request inexistente
//        userDao.verifyUser(UUID.randomUUID());
//
//        Boolean after = jdbc.queryForObject(
//                "SELECT is_verified FROM user_accounts WHERE u_id = ?",
//                Boolean.class, SEEDED_USER_ID);
//        assertFalse(after);
//    }
//
//    @Test
//    public void testDeleteVerificationRequestNonExisting() {
//
//        UUID dummyCode = UUID.randomUUID();
//        jdbc.update(
//                "INSERT INTO mail_verification_requests (verification_code, u_id, expires_at) VALUES (?,?,CURRENT_TIMESTAMP)",
//                dummyCode, SEEDED_USER_ID
//        );
//        int before = JdbcTestUtils.countRowsInTable(jdbc, "mail_verification_requests");
//        assertEquals(1, before);
//
//        userDao.deleteVerificationRequest(UUID.randomUUID());
//
//        int after = JdbcTestUtils.countRowsInTable(jdbc, "mail_verification_requests");
//        assertEquals(1, after);
//    }
//
//    @Test
//    public void testCreateInvitedUserAlreadyExists() {
//        Optional<User> dup = userDao.createInvitedUser(SEEDED_GUEST_MAIL);
//        assertTrue(dup.isEmpty());
//    }
//
//    @Test
//    public void testRegisterGuestNonExisting() {
//        boolean ok = userDao.registerGuest(UUID.randomUUID(), "whatever");
//        assertFalse(ok);
//    }
//
//    @Test
//    public void testUpdateUserDetailsWithoutPasswordNonExisting() {
//        boolean ok = userDao.updateUserDetailsWithoutPassword(
//                UUID.randomUUID(), "X", "Y", "pt");
//        assertFalse(ok);
//    }
//
//    @Test
//    public void testUpdatePasswordNonExisting() {
//        boolean ok = userDao.updatePassword(UUID.randomUUID(), "new");
//        assertFalse(ok);
//    }
//
//    @Test
//    public void testFindGuestByMailWhenNotGuest() {
//        Optional<User> u = userDao.findGuestByMail(SEEDED_MAIL);
//        assertTrue(u.isEmpty());
//    }
//
//    @Test
//    public void testFindByEmailNonExisting() {
//        Optional<User> u = userDao.findByEmail("noone@example.com");
//        assertTrue(u.isEmpty());
//    }
//
//
//    @Test
//    public void testGetProfileStatsByUserIdEmpty() {
//        Optional<ProfileStats> stats = userDao.getProfileStatsByUserId(SEEDED_USER_ID, Sports.FOOTBALL);
//        assertTrue(stats.isEmpty());
//    }
//
//    @Test
//    public void testGetNumberOfSessionsJoinedZero() {
//        int joined = userDao.getNumberOfSessionsJoined(SEEDED_USER_ID);
//        assertEquals(0, joined);
//    }
//
//    @Test
//    public void testGetNumberOfEventsJoinedZero() {
//        int joined = userDao.getNumberOfEventsJoined(SEEDED_USER_ID);
//        assertEquals(0, joined);
//    }
//
//    @Test
//    public void testGetNumberOfEventsJoinedUnionUnique() {
//        long ev = 42L;
//        jdbc.update(
//                "INSERT INTO event_sport " +
//                        "(ev_id, s_id, scheduled_at, location, max_participants, win_team) " +
//                        "VALUES (?, ?, CURRENT_TIMESTAMP, ?, ?, ?)",
//                ev, 1, "DummyLoc", 10, 0
//        );
//
//        jdbc.update("INSERT INTO event_futbol_stats(ev_id, u_id) VALUES (?, ?)", ev, SEEDED_USER_ID);
//        jdbc.update("INSERT INTO event_tennis_stats(ev_id, u_id) VALUES (?, ?)", ev, SEEDED_USER_ID);
//
//        int cnt = userDao.getNumberOfEventsJoined(SEEDED_USER_ID);
//        assertEquals(1, cnt);
//    }
//
//
//}

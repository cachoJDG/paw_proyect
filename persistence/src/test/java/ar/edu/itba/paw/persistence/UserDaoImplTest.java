package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.VerifyRequestModel;
import ar.edu.itba.paw.persistence.config.TestConfig;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.jdbc.JdbcTestUtils;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Transactional
public class UserDaoImplTest {

    /*  filas ya sembradas en insert.sql  */
    private static final UUID SEEDED_USER_ID      = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final String SEEDED_MAIL       = "jgago@gmail.com";
    private static final UUID SEEDED_GUEST_ID     = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final String SEEDED_GUEST_MAIL = "guest@example.com";
    private static final UUID SEEDED_VERIFY_ID    = UUID.fromString("11111111-1111-1111-1111-111111111111");

    private static final String OLD_PASS = "old_pass";
    private static final String NEW_PASS = "newpassword";
    private static final String LANGUAGE = "en";
    private static final String FIRST    = "Juan";
    private static final String LAST     = "Gago";

    @Autowired private DataSource ds;
    @Autowired private UserDaoImpl userDao;

    private JdbcTemplate jdbc;

    @Before
    public void setUp() {
        jdbc = new JdbcTemplate(ds);

    }

    /* ---------- creación ---------- */

    @Test
    public void testCreateUser() {
        String email = "new_" + UUID.randomUUID() + "@example.com";
        int before   = JdbcTestUtils.countRowsInTable(jdbc, "user_accounts");

        Optional<User> created = userDao.create(email, OLD_PASS, LANGUAGE, FIRST, LAST);

        int after = JdbcTestUtils.countRowsInTable(jdbc, "user_accounts");
        assertTrue(created.isPresent());
        assertEquals(email, created.get().getMail());
        assertEquals(before + 1, after);
    }

    /* ---------- mail-verification ---------- */

    @Test
    public void testCreateVerificationRequest() {
        VerifyRequestModel req = userDao.createVerificationRequest(SEEDED_USER_ID);

        assertEquals(SEEDED_USER_ID, req.getUserId());
        assertNotNull(req.getRequestId());
        assertEquals(1,
                JdbcTestUtils.countRowsInTableWhere(
                        jdbc,
                        "mail_verification_requests",
                        "verification_code = '" + req.getRequestId() + "'"));
    }

    @Test
    public void testVerifyUser() {
        UUID reqId = UUID.randomUUID();
        jdbc.update("INSERT INTO mail_verification_requests (verification_code,u_id,expires_at) VALUES (?,?,?)",
                reqId, SEEDED_USER_ID, LocalDateTime.now().plusMinutes(10));

        userDao.verifyUser(reqId);

        Boolean verified = jdbc.queryForObject(
                "SELECT is_verified FROM user_accounts WHERE u_id = ?", Boolean.class, SEEDED_USER_ID);
        assertTrue(verified);
    }

    @Test
    public void testDeleteVerificationRequest() {
        UUID reqId = UUID.randomUUID();
        jdbc.update("INSERT INTO mail_verification_requests (verification_code,u_id,expires_at) VALUES (?,?,CURRENT_TIMESTAMP)",
                reqId, SEEDED_USER_ID);

        userDao.deleteVerificationRequest(reqId);

        assertEquals(0,
                JdbcTestUtils.countRowsInTableWhere(
                        jdbc, "mail_verification_requests",
                        "verification_code = '" + reqId + "'"));
    }

    @Test
    public void testGetAllMailRequests() {
        int before = userDao.getAllMailRequests().size();

        UUID extraReq = UUID.randomUUID();
        jdbc.update("INSERT INTO mail_verification_requests (verification_code,u_id,expires_at) VALUES (?,?,CURRENT_TIMESTAMP)",
                extraReq, SEEDED_USER_ID);

        List<VerifyRequestModel> list = userDao.getAllMailRequests();
        assertEquals(before + 1, list.size());
        assertTrue(list.stream().anyMatch(v -> v.getRequestId().equals(extraReq)));
    }

    /* ---------- invitados ---------- */

    @Test
    public void testCreateInvitedUser() {
        String email = "guest_" + UUID.randomUUID() + "@example.com";
        Optional<User> guest = userDao.createInvitedUser(email);

        assertTrue(guest.isPresent());
        assertEquals(email, guest.get().getMail());
        assertTrue(guest.get().isGuest());
        assertTrue(guest.get().isVerified());
    }

    @Test
    public void testFindGuestByMail() {
        // ahora usamos el mail sembrado en insert.sql para el guest
        Optional<User> guest = userDao.findGuestByMail(SEEDED_GUEST_MAIL);
        assertEquals(SEEDED_GUEST_MAIL, guest.get().getMail());
    }

    @Test
    public void testRegisterGuest() {
        boolean updated = userDao.registerGuest(SEEDED_GUEST_ID, NEW_PASS);

        assertTrue(updated);
        String pwd = jdbc.queryForObject(
                "SELECT password FROM user_accounts WHERE u_id = ?", String.class, SEEDED_GUEST_ID);
        assertEquals(NEW_PASS, pwd);
    }

    /* ---------- updates ---------- */

    @Test
    public void testUpdateUserDetailsWithoutPassword() {
        boolean ok = userDao.updateUserDetailsWithoutPassword(
                SEEDED_USER_ID, FIRST, LAST, LANGUAGE);

        assertTrue(ok);
        String fname = jdbc.queryForObject(
                "SELECT firstname FROM user_accounts WHERE u_id = ?",
                String.class, SEEDED_USER_ID);
        assertEquals(FIRST, fname);
    }

    @Test
    public void testUpdatePassword() {
        boolean ok = userDao.updatePassword(SEEDED_USER_ID, NEW_PASS);

        assertTrue(ok);
        String pwd = jdbc.queryForObject(
                "SELECT password FROM user_accounts WHERE u_id = ?",
                String.class, SEEDED_USER_ID);
        assertEquals(NEW_PASS, pwd);
    }

    @Test
    public void testUpdateUserPersistsChanges() {
        UUID id   = UUID.randomUUID();
        String mail = "upd_" + UUID.randomUUID() + "@example.com";
        jdbc.update(
                "INSERT INTO user_accounts (u_id, mail, password, u_language, is_guest, is_verified, image_id) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
                id, mail, OLD_PASS, LANGUAGE, false, true, 0
        );

        assertTrue(userDao.updateUserDetails(id, NEW_PASS, FIRST, LAST));

        User u = jdbc.query(
                "SELECT mail, u_id, password, firstname, lastname, u_language, image_id, is_guest, is_verified " +
                        "  FROM user_accounts WHERE u_id = ?",
                new Object[]{id},
                (rs, rowNum) -> new User(
                        rs.getString("mail"),
                        (UUID) rs.getObject("u_id"),
                        rs.getString("password"),
                        rs.getString("firstname"),
                        rs.getString("lastname"),
                        rs.getString("u_language"),
                        rs.getInt("image_id"),
                        rs.getBoolean("is_guest"),
                        rs.getBoolean("is_verified")
                )
        ).get(0);

        assertEquals(FIRST,   u.getFirstName());
        assertEquals(LAST,    u.getLastName());
        assertEquals(NEW_PASS, u.getPassword());
    }

    /* ---------- lecturas ---------- */

    @Test
    public void testGetLanguage() {
        String lang = userDao.getLanguage(SEEDED_USER_ID);
        assertEquals(LANGUAGE, lang);
    }

    @Test
    public void testFindUserByUserIdExists() {
        Optional<User> user = userDao.findById(SEEDED_USER_ID);
        assertTrue(user.isPresent());
        assertEquals(SEEDED_MAIL, user.get().getMail());
    }

    @Test
    public void testFindUserByUserIdNotExists() {
        Optional<User> user = userDao.findById(UUID.randomUUID());
        assertTrue(user.isEmpty());
    }

    @Test
    public void testFindUserByUsernameExists() {
        Optional<User> user = userDao.findByUsername(SEEDED_MAIL);
        assertTrue(user.isPresent());
        assertEquals(SEEDED_MAIL, user.get().getMail());
    }
}

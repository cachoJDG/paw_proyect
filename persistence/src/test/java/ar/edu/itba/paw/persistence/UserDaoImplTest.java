package ar.edu.itba.paw.persistence;


import ar.edu.itba.paw.models.VerifyRequestModel;
import ar.edu.itba.paw.persistence.config.TestConfig;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.jdbc.JdbcTestUtils;
import ar.edu.itba.paw.models.User;
import javax.sql.DataSource;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
//@Sql("classpath:schema.sql") // this is if i need the table to not be empty
public class UserDaoImplTest {

    private static final String USERNAME = "jgago@gmail.com";
    private static final String OLD_PASS   = "old_pass";
    private static final String NEW_PASS   = "newpassword";
    private static final String LANGUAGE = "en";
    private static final String FIRSTNAME = "Juan";
    private static final String LASTNAME = "Gago";

    @Autowired
    private DataSource ds;
    @Autowired
    private UserDaoImpl userDao;

    private JdbcTemplate jdbcTemplate;
    private SimpleJdbcInsert insert;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
        JdbcTestUtils.deleteFromTables(jdbcTemplate, "user_accounts");
        insert = new SimpleJdbcInsert(ds).withTableName("user_accounts")
                .usingGeneratedKeyColumns("u_id");
    }

    @Test
    public void testCreateUser() {
        JdbcTestUtils.deleteFromTables(jdbcTemplate, "user_accounts");
        final Optional<User> user = userDao.create(USERNAME, OLD_PASS, LANGUAGE, FIRSTNAME, LASTNAME);
        assertNotNull(user);
        assertTrue(user.isPresent());
        assertEquals(USERNAME, user.get().getMail());
        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "user_accounts"));
    }

    @Test
    public void testCreateVerificationRequest() {
        UUID userId = UUID.randomUUID();
        jdbcTemplate.update("INSERT INTO user_accounts (u_id, mail) VALUES (?, ?)", userId, USERNAME);
        VerifyRequestModel vrm = userDao.createVerificationRequest(userId);
        assertEquals(userId, vrm.getUserId());
        assertNotNull(vrm.getRequestId());
    }

    // TOdo preguntarle a chuan si hay algo de este estilo no se bien q es el VerificationRequest y si puedo obtenerlas
//    @Test
//    public void testFindVerificationRequest() {
//        UUID userId = UUID.randomUUID();
//        UUID requestId = UUID.randomUUID();
//        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(10);
//
//        jdbcTemplate.update("INSERT INTO user_accounts (u_id, mail) VALUES (?, ?)", userId, USERNAME);
//        jdbcTemplate.update("INSERT INTO mail_verification_requests (verification_code, u_id, expires_at) VALUES (?, ?, ?)", requestId, userId, expiresAt);
//
//        Optional<VerifyRequestModel> found = userDao.findVerificationRequest(requestId);
//        assertTrue(found.isPresent());
//        assertEquals(userId, found.get().getUserId());
//    }

    @Test
    public void testVerifyUser() {
        UUID userId = UUID.randomUUID();
        UUID requestId = UUID.randomUUID();
        jdbcTemplate.update("INSERT INTO user_accounts (u_id, mail, is_verified) VALUES (?, ?, ?)", userId, USERNAME, false);
        jdbcTemplate.update("INSERT INTO mail_verification_requests (verification_code, u_id, expires_at) VALUES (?, ?, ?)", requestId, userId, LocalDateTime.now().plusMinutes(10));

        userDao.verifyUser(requestId);

        Boolean isVerified = jdbcTemplate.queryForObject("SELECT is_verified FROM user_accounts WHERE u_id = ?", Boolean.class, userId);
        assertEquals(true, isVerified);
    }

    @Test
    public void testDeleteVerificationRequest() {
        UUID userId = UUID.randomUUID();
        UUID requestId = UUID.randomUUID();
        jdbcTemplate.update("INSERT INTO user_accounts (u_id, mail) VALUES (?, ?)", userId, USERNAME);
        jdbcTemplate.update("INSERT INTO mail_verification_requests (verification_code, u_id, expires_at) VALUES (?, ?, ?)", requestId, userId, LocalDateTime.now());

        userDao.deleteVerificationRequest(requestId);
        int count = JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "mail_verification_requests", "verification_code = '" + requestId + "'");
        assertEquals(0, count);
    }

    @Test
    public void testCreateInvitedUser() {
        Optional<User> guest = userDao.createInvitedUser(USERNAME);
        assertTrue(guest.isPresent());
        assertEquals(USERNAME, guest.get().getMail());
        assertTrue(guest.get().isGuest());
        assertTrue(guest.get().isVerified());
    }

    @Test
    public void testFindGuestByMail() {
        UUID id = UUID.randomUUID();
        jdbcTemplate.update("INSERT INTO user_accounts (u_id, mail, is_guest) VALUES (?, ?, ?)", id, USERNAME, true);
        Optional<User> user = userDao.findGuestByMail(USERNAME);
        assertTrue(user.isPresent());
        assertEquals(USERNAME, user.get().getMail());
    }

    @Test
    public void testRegisterGuest() {
        UUID id = UUID.randomUUID();
        jdbcTemplate.update("INSERT INTO user_accounts (u_id, mail, password, is_guest) VALUES (?, ?, '', true)", id, USERNAME);
        boolean updated = userDao.registerGuest(id, NEW_PASS);
        assertTrue(updated);
        String password = jdbcTemplate.queryForObject("SELECT password FROM user_accounts WHERE u_id = ?", String.class, id);
        assertEquals(NEW_PASS, password);
    }

    @Test
    public void testUpdateUserDetailsWithoutPassword() {
        UUID id = UUID.randomUUID();
        jdbcTemplate.update("INSERT INTO user_accounts (u_id, mail, firstname, lastname, u_language) VALUES (?, ?, ?, ?, ?)", id, USERNAME, "", "", "en");
        boolean updated = userDao.updateUserDetailsWithoutPassword(id, FIRSTNAME, LASTNAME, LANGUAGE);
        assertTrue(updated);
        String fname = jdbcTemplate.queryForObject("SELECT firstname FROM user_accounts WHERE u_id = ?", String.class, id);
        assertEquals(FIRSTNAME, fname);
    }

    @Test
    public void testUpdatePassword() {
        UUID id = UUID.randomUUID();
        jdbcTemplate.update("INSERT INTO user_accounts (u_id, mail, password) VALUES (?, ?, ?)", id, USERNAME, OLD_PASS);
        boolean updated = userDao.updatePassword(id, NEW_PASS);
        assertTrue(updated);
        String newPass = jdbcTemplate.queryForObject("SELECT password FROM user_accounts WHERE u_id = ?", String.class, id);
        assertEquals(NEW_PASS, newPass);
    }

    @Test
    public void testGetLanguage() {
        UUID id = UUID.randomUUID();
        jdbcTemplate.update("INSERT INTO user_accounts (u_id, mail, u_language) VALUES (?, ?, ?)", id, USERNAME, LANGUAGE);
        String lang = userDao.getLanguage(id);
        assertEquals(LANGUAGE, lang);
    }

    @Test
    public void testGetAllMailRequests() {
        UUID userId = UUID.randomUUID();
        UUID requestId = UUID.randomUUID();
        jdbcTemplate.update("INSERT INTO user_accounts (u_id, mail) VALUES (?, ?)", userId, USERNAME);
        jdbcTemplate.update("INSERT INTO mail_verification_requests (verification_code, u_id, expires_at) VALUES (?, ?, ?)", requestId, userId, LocalDateTime.now());

        List<VerifyRequestModel> all = userDao.getAllMailRequests();
        assertEquals(1, all.size());
        assertEquals(userId, all.get(0).getUserId());
    }

    @Test
    public void testFindUserByUserIdExists() {
        JdbcTestUtils.deleteFromTables(jdbcTemplate, "user_accounts");

        UUID key = UUID.randomUUID();
        jdbcTemplate.update(
                "INSERT INTO user_accounts (u_id, mail) VALUES (?, ?)",
                key, USERNAME);
        final Optional<User> user = userDao.findById(key);
        assertNotNull(user);
        assertTrue(user.isPresent());
        assertEquals(USERNAME, user.get().getMail());
        JdbcTestUtils.deleteFromTables(jdbcTemplate, "user_accounts");

    }

    @Test
    public void testFindUserByUserIdNotExists() {
        JdbcTestUtils.deleteFromTables(jdbcTemplate, "user_accounts");

        UUID userId = UUID.randomUUID();

        final Optional<User> user = userDao.findById(userId);
        assertNotNull(user);
        assertTrue(user.isEmpty());
    }

    @Test
    public void testUpdateUserReturnsTrue() {
        UUID id = UUID.randomUUID();
        jdbcTemplate.update(
                "INSERT INTO user_accounts (u_id, mail, password, u_language, is_guest, is_verified, image_id) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
                id, USERNAME, OLD_PASS, LANGUAGE, false, false, 0
        );

        boolean result = userDao.updateUserDetails(id, NEW_PASS, FIRSTNAME, LASTNAME);
        assertTrue("updateUserDetails debería devolver true cuando existe el usuario", result);
    }

    @Test
    public void testUpdateUserPersistsChanges() {
        UUID id = UUID.randomUUID();
        // Insertamos con OLD_PASS y valores por defecto para los demás campos
        jdbcTemplate.update(
                "INSERT INTO user_accounts (u_id, mail, password, u_language, is_guest, is_verified, image_id) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
                id, USERNAME, OLD_PASS, LANGUAGE, false, true, 0
        );

        // Ejecutamos el update
        assertTrue(userDao.updateUserDetails(id, NEW_PASS, FIRSTNAME, LASTNAME));

        // Recuperamos todos los campos que pide el constructor
        String sql = ""
                + "SELECT mail, u_id, password, firstname, lastname, "
                + "       u_language, image_id, is_guest, is_verified "
                + "  FROM user_accounts "
                + " WHERE u_id = ?";
        User updated = jdbcTemplate.query(sql, new Object[]{id}, (rs, rowNum) ->
                new User(
                        rs.getString("mail"),
                        rs.getObject("u_id", UUID.class),
                        rs.getString("password"),
                        rs.getString("firstname"),
                        rs.getString("lastname"),
                        rs.getString("u_language"),
                        rs.getInt("image_id"),
                        rs.getBoolean("is_guest"),
                        rs.getBoolean("is_verified")
                )
        ).stream().findFirst().orElse(null);

        assertNotNull("El usuario debe existir tras el update", updated);
        assertEquals("Juan",      updated.getFirstName());
        assertEquals("Gago",      updated.getLastName());
        assertEquals(USERNAME,    updated.getMail());
        assertEquals(NEW_PASS,    updated.getPassword());
        assertEquals(0,           updated.getImageId());
        assertEquals(LANGUAGE,    updated.getU_language());
        assertFalse(updated.isGuest());
        assertTrue(updated.isVerified());
    }

    @Test
    public void testFindUserByUsernameExists() {
        JdbcTestUtils.deleteFromTables(jdbcTemplate, "user_accounts");
//        Number key = insert.executeAndReturnKey(Map.of("u_id",UUID.randomUUID(),"mail", USERNAME));

        UUID testUuid = UUID.randomUUID();
        jdbcTemplate.update(
                "INSERT INTO user_accounts (u_id, mail) VALUES (?, ?)",
                testUuid, USERNAME);



        final Optional<User> user = userDao.findByUsername(USERNAME);
        assertNotNull(user);
        assertTrue(user.isPresent());
        assertEquals(USERNAME, user.get().getMail());
    }


}
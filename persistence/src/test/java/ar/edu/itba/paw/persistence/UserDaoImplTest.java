package ar.edu.itba.paw.persistence;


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

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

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
        Assert.assertTrue(user.isPresent());
        assertEquals(USERNAME, user.get().getMail());
        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "user_accounts"));
    }

    @Test
    public void testFindUserByUserIdExists() {
        JdbcTestUtils.deleteFromTables(jdbcTemplate, "user_accounts");
//        Object keyObj = insert.executeAndReturnKey(Map.of("mail", USERNAME));
//        UUID uuidKey = (UUID) keyObj;
        UUID key = UUID.randomUUID();
        jdbcTemplate.update(
                "INSERT INTO user_accounts (u_id, mail) VALUES (?, ?)",
                key, USERNAME);
        final Optional<User> user = userDao.findById(key);
        assertNotNull(user);
        Assert.assertTrue(user.isPresent());
        assertEquals(USERNAME, user.get().getMail());
        JdbcTestUtils.deleteFromTables(jdbcTemplate, "user_accounts");

    }

    @Test
    public void testFindUserByUserIdNotExists() {
        JdbcTestUtils.deleteFromTables(jdbcTemplate, "user_accounts");

        UUID userId = UUID.randomUUID();

        final Optional<User> user = userDao.findById(userId);
        assertNotNull(user);
        Assert.assertTrue(user.isEmpty());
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
        Assert.assertTrue("updateUserDetails debería devolver true cuando existe el usuario", result);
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
        Assert.assertTrue(userDao.updateUserDetails(id, NEW_PASS, FIRSTNAME, LASTNAME));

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

        Assert.assertNotNull("El usuario debe existir tras el update", updated);
        Assert.assertEquals("Juan",      updated.getFirstName());
        Assert.assertEquals("Gago",      updated.getLastName());
        Assert.assertEquals(USERNAME,    updated.getMail());
        Assert.assertEquals(NEW_PASS,    updated.getPassword());
        Assert.assertEquals(0,           updated.getImageId());
        Assert.assertEquals(LANGUAGE,    updated.getU_language());
        Assert.assertFalse(updated.isGuest());
        Assert.assertTrue(updated.isVerified());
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
        Assert.assertTrue(user.isPresent());
        assertEquals(USERNAME, user.get().getMail());
    }

    @Test
    public void testFindUserByUsernameNotExists() {
        JdbcTestUtils.deleteFromTables(jdbcTemplate, "user_accounts");

        UUID userId = UUID.randomUUID();

        final Optional<User> user = userDao.findById(userId);
        assertNotNull(user);
        Assert.assertTrue(user.isEmpty());
    }
}
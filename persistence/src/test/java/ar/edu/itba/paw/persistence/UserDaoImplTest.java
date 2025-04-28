package ar.edu.itba.paw.persistence;


import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    private static final String PASSWORD = "password";
    private static final Logger LOGGER = LoggerFactory.getLogger(UserDaoImplTest.class);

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
        final Optional<User> user = userDao.create(USERNAME, PASSWORD);
        assertNotNull(user);
        Assert.assertTrue(user.isPresent());
        assertEquals(USERNAME, user.get().getMail());
        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "user_accounts"));
    }

    @Test
    public void testFindUserByUserIdExists() {
//        JdbcTestUtils.deleteFromTables(jdbcTemplate, "user_accounts");
//        Object keyObj = insert.executeAndReturnKey(Map.of("mail", USERNAME));
//        UUID uuidKey = (UUID) keyObj;
//        final Optional<User> user = userDao.findById(uuidKey);
//        assertNotNull(user);
//        Assert.assertTrue(user.isPresent());
//        assertEquals(USERNAME, user.get().getMail());
        // Clean up
        JdbcTestUtils.deleteFromTables(jdbcTemplate, "user_accounts");

        // Generate a UUID for testing
        UUID testUuid = UUID.randomUUID();

        // Insert directly with SQL using string representation
        jdbcTemplate.update(
                "INSERT INTO user_accounts (u_id, mail) VALUES (?, ?)",
                testUuid.toString(), USERNAME);
        System.out.println(testUuid);

        // Find the user
        final Optional<User> user = userDao.findById(testUuid);

        assertNotNull(user);
        Assert.assertTrue(user.isPresent());
        assertEquals(USERNAME, user.get().getMail());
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
    public void testFindUserByUsernameExists() {
        JdbcTestUtils.deleteFromTables(jdbcTemplate, "user_accounts");
        Number key = insert.executeAndReturnKey(Map.of("mail", USERNAME));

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
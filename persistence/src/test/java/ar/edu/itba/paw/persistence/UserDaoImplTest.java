//package ar.edu.itba.paw.persistence;
//
//
//import org.junit.Assert;
//import org.junit.Before;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
//import org.springframework.test.context.ContextConfiguration;
//import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
//import org.springframework.test.jdbc.JdbcTestUtils;
//import ar.edu.itba.paw.models.User;
//import javax.sql.DataSource;
//
//import java.util.Map;
//import java.util.Optional;
//import java.util.UUID;
//
//import static org.junit.Assert.assertEquals;
//import static org.junit.Assert.assertNotNull;
//
//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(classes = TestConfig.class)
////@Sql("classpath:schema.sql") // this is if i need the table to not be empty
//public class UserDaoImplTest {
//
//    private static final String USERNAME = "jgago@gmail.com";
//    private static final String PASSWORD = "password";
//    private static final String LANGUAGE = "en";
//    private static final Logger LOGGER = LoggerFactory.getLogger(UserDaoImplTest.class);
//
//    @Autowired
//    private DataSource ds;
//    @Autowired
//    private UserDaoImpl userDao;
//
//    private JdbcTemplate jdbcTemplate;
//    private SimpleJdbcInsert insert;
//
//    @Before
//    public void setUp() {
//        jdbcTemplate = new JdbcTemplate(ds);
//        JdbcTestUtils.deleteFromTables(jdbcTemplate, "user_accounts");
//        insert = new SimpleJdbcInsert(ds).withTableName("user_accounts")
//                .usingGeneratedKeyColumns("u_id");
//    }
//
//    @Test
//    public void testCreateUser() {
//        JdbcTestUtils.deleteFromTables(jdbcTemplate, "user_accounts");
//        final Optional<User> user = userDao.create(USERNAME, PASSWORD, LANGUAGE);
//        assertNotNull(user);
//        Assert.assertTrue(user.isPresent());
//        assertEquals(USERNAME, user.get().getMail());
//        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "user_accounts"));
//    }
//
//    @Test
//    public void testFindUserByUserIdExists() {
//        JdbcTestUtils.deleteFromTables(jdbcTemplate, "user_accounts");
////        Object keyObj = insert.executeAndReturnKey(Map.of("mail", USERNAME));
////        UUID uuidKey = (UUID) keyObj;
//        UUID key = UUID.randomUUID();
//        jdbcTemplate.update(
//                "INSERT INTO user_accounts (u_id, mail) VALUES (?, ?)",
//                key, USERNAME);
//        final Optional<User> user = userDao.findById(key);
//        assertNotNull(user);
//        Assert.assertTrue(user.isPresent());
//        assertEquals(USERNAME, user.get().getMail());
//        JdbcTestUtils.deleteFromTables(jdbcTemplate, "user_accounts");
//
//    }
//
//    @Test
//    public void testFindUserByUserIdNotExists() {
//        JdbcTestUtils.deleteFromTables(jdbcTemplate, "user_accounts");
//
//        UUID userId = UUID.randomUUID();
//
//        final Optional<User> user = userDao.findById(userId);
//        assertNotNull(user);
//        Assert.assertTrue(user.isEmpty());
//    }
//
////    @Test
////    public void testUpdateUser() {
////        JdbcTestUtils.deleteFromTables(jdbcTemplate, "user_accounts");
////        User u = new User(USERNAME,UUID.randomUUID(), PASSWORD, null, null, null, null, null, 0);
////        jdbcTemplate.update(
////                "INSERT INTO user_accounts (u_id, mail) VALUES (?, ?)",
////                UUID.randomUUID(), USERNAME);
////        boolean b = userDao.updateUserDetails(u.getU_id(), PASSWORD, "Juan", "Gago", "M", null);
////        Assert.assertTrue(b);
////        String sql = "SELECT * FROM user_accounts WHERE u_id = ?";
////        Object o = jdbcTemplate.query(sql,new Object[]{u.getU_id(),}, (rs, rw) -> {
////            System.out.println("USER FOUND " + rs.getString("mail"));
////            return new Object();
////        });
////        User user = jdbcTemplate.query(sql, new Object[]{u.getU_id()}, (rs, rw) ->
////                new User(
////                        rs.getString("mail"),
////                        rs.getObject("u_id", UUID.class),
////                        rs.getString("password"),
////                        rs.getString("firstname"),
////                        rs.getString("lastname"),
////                        null,
////                        rs.getString("gender"),
////                        null,
////                        0
////                )
////        ).stream().findFirst().orElse(null);
////        assertNotNull(user);
////        assertEquals("Juan", user.getFirstName());
////        assertEquals("Gago", user.getLastName());
////        assertEquals("M", user.getGender());
////        assertEquals(USERNAME, user.getMail());
////        assertEquals(PASSWORD, user.getPassword());
////        assertEquals(0, user.getImageId());
////
////
////
////
////    }
//
//    @Test
//    public void testFindUserByUsernameExists() {
//        JdbcTestUtils.deleteFromTables(jdbcTemplate, "user_accounts");
////        Number key = insert.executeAndReturnKey(Map.of("u_id",UUID.randomUUID(),"mail", USERNAME));
//
//        UUID testUuid = UUID.randomUUID();
//        jdbcTemplate.update(
//                "INSERT INTO user_accounts (u_id, mail) VALUES (?, ?)",
//                testUuid, USERNAME);
//
//
//
//        final Optional<User> user = userDao.findByUsername(USERNAME);
//        assertNotNull(user);
//        Assert.assertTrue(user.isPresent());
//        assertEquals(USERNAME, user.get().getMail());
//    }
//
//    @Test
//    public void testFindUserByUsernameNotExists() {
//        JdbcTestUtils.deleteFromTables(jdbcTemplate, "user_accounts");
//
//        UUID userId = UUID.randomUUID();
//
//        final Optional<User> user = userDao.findById(userId);
//        assertNotNull(user);
//        Assert.assertTrue(user.isEmpty());
//    }
//}
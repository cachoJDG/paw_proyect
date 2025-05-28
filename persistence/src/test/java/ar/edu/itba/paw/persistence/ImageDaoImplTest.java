//package ar.edu.itba.paw.persistence;
//
//import ar.edu.itba.paw.persistence.config.TestConfig;
//import ar.edu.itba.paw.persistence.jdbc.ImageDaoImpl;
//import org.junit.Before;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.mock.web.MockMultipartFile;
//import org.springframework.test.context.ContextConfiguration;
//import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
//import org.springframework.test.jdbc.JdbcTestUtils;
//import org.springframework.web.multipart.MultipartFile;
//
//import javax.sql.DataSource;
//import java.sql.Timestamp;
//import java.time.LocalDateTime;
//import java.util.Optional;
//import java.util.UUID;
//
//import static org.junit.Assert.*;
//import static org.junit.Assert.assertTrue;
//
//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(classes = TestConfig.class)
//public class ImageDaoImplTest {
//
//    private static final long TEST_SESSION_ID = 1;
//    private static final long TEST_EVENT_ID = 1;
//    private static final long TEST_2EVENT_ID = 2;
//    private static final long TEST_3EVENT_ID = 3;
//    private static final long TEST_4EVENT_ID = 4;
//    private static final UUID TEST_USER_ID = UUID.randomUUID();
//    private static final String TEST_LOCATION = "TestLocation";
//    private static final int MAX_PARTICIPANTS = 10;
//    private static final int WINNER = 0;
//
//    private static final byte[] TEST_IMAGE_BYTES = {0x01, 0x02, 0x03, 0x04, 0x05};
//
//    @Autowired
//    private DataSource ds;
//
//    @Autowired
//    private ImageDaoImpl imageDao;
//
//    private JdbcTemplate jdbcTemplate;
//
//    @Before
//    public void setUp() {
//        jdbcTemplate = new JdbcTemplate(ds);
//        JdbcTestUtils.deleteFromTables(jdbcTemplate,
//                "event_futbol_stats",
//                "event_tennis_stats",
//                "users_per_session",
//                "event_sport",
//                "sport_session",
//                "user_accounts",
//                "images");
//
//        // Reinicia los contadores de IDENTITY
//        jdbcTemplate.execute("ALTER TABLE sport_session ALTER COLUMN s_id RESTART WITH 1");
//        jdbcTemplate.execute("ALTER TABLE images ALTER COLUMN image_id RESTART WITH 1");
//
//        jdbcTemplate.update(
//                "INSERT INTO user_accounts (u_id, mail, firstname, lastname) VALUES (?, ?, ?, ?)",
//                TEST_USER_ID, "test@example.com", "Test", "User"
//        );
//        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
//        jdbcTemplate.update(
//                "INSERT INTO sport_session " +
//                        "(s_id, creator_id, description, sport, location, max_participants, date_created, group_name) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
//                TEST_SESSION_ID,
//                TEST_USER_ID,
//                "Test Session",
//                "FOOTBALL",
//                TEST_LOCATION,
//                MAX_PARTICIPANTS,
//                now,
//                "Test Group"
//        );
//    }
//
//    private MultipartFile createTestImage() {
//        return new MockMultipartFile(
//                "test_image.jpg",
//                "test_image.jpg",
//                "image/jpeg",
//                TEST_IMAGE_BYTES
//        );
//    }
//
//    @Test
//    public void testUploadSessionImage() {
//
//        MultipartFile image = createTestImage();
//        boolean result = imageDao.uploadSessionImage(TEST_SESSION_ID, image);
//        assertTrue(result);
//        Integer imageId = jdbcTemplate.queryForObject(
//                "SELECT image_id FROM sport_session WHERE s_id = ?",
//                Integer.class, TEST_SESSION_ID);
//        assertNotNull(imageId);
//
//        byte[] imageRes = jdbcTemplate.queryForObject("SELECT content FROM images WHERE image_id = ?",
//                new Object[]{imageId}, byte[].class);
//
//        assertEquals(TEST_IMAGE_BYTES.length, imageRes.length);
//
//    }
//
//    @Test
//    public void testGetNonExistentSessionImage() {
//
//        Optional<byte[]> retrievedImage = imageDao.getSessionImage(TEST_SESSION_ID);
//        assertFalse(retrievedImage.isPresent());
//    }
//
//    @Test
//    public void testUploadUserImage() {
//
//        MultipartFile image = createTestImage();
//        boolean result = imageDao.uploadUserImage(TEST_USER_ID, image);
//        assertTrue(result);
//        Integer imageId = jdbcTemplate.queryForObject(
//                "SELECT image_id FROM user_accounts WHERE u_id = ?",
//                Integer.class, TEST_USER_ID);
//        assertNotNull(imageId);
//
//        byte[] imageRes = jdbcTemplate.queryForObject("SELECT content FROM images WHERE image_id = ?",
//                new Object[]{imageId}, byte[].class);
//
//        assertEquals(TEST_IMAGE_BYTES.length, imageRes.length);
//    }
//
//    @Test
//    public void testGetNonExistentUserImage() {
//
//        Optional<byte[]> retrievedImage = imageDao.getUserImage(TEST_USER_ID);
//        assertFalse(retrievedImage.isPresent());
//    }
//
//
//
//
//
//}

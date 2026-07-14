//package ar.edu.itba.paw.persistence;
//
//import ar.edu.itba.paw.models.Image;
//import ar.edu.itba.paw.models.User;
//import ar.edu.itba.paw.models.session.Session;
//import ar.edu.itba.paw.persistence.config.TestConfig;
//import ar.edu.itba.paw.persistenceinterface.ImageDao;
//import org.junit.Before;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.mock.web.MockMultipartFile;
//import org.springframework.test.context.ContextConfiguration;
//import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
//import org.springframework.test.jdbc.JdbcTestUtils;
//import org.springframework.transaction.annotation.Transactional;
//import org.springframework.web.multipart.MultipartFile;
//
//import javax.persistence.EntityManager;
//import javax.persistence.PersistenceContext;
//import javax.sql.DataSource;
//import java.sql.Timestamp;
//import java.time.LocalDateTime;
//import java.util.Optional;
//import java.util.UUID;
//
//import static org.junit.Assert.*;
//
//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(classes = TestConfig.class)
//@Transactional
//public class ImageDaoJpaTest {
//
//    private static final long TEST_SESSION_ID = 1L;
//    private static final UUID TEST_USER_ID = UUID.randomUUID();
//    private static final byte[] TEST_IMAGE_BYTES = {0x01, 0x02, 0x03, 0x04, 0x05};
//
//    @Autowired
//    private DataSource ds;
//
//    @Autowired
//    private ImageDao imageDao;
//
//    @PersistenceContext
//    private EntityManager em;
//
//    @Before
//    public void setUp() {
//        JdbcTemplate jdbc = new JdbcTemplate(ds);
//        // Limpio tablas y reinicio secuencias como antes
//        JdbcTestUtils.deleteFromTables(jdbc,
//                "event_futbol_stats",
//                "event_tennis_stats",
//                "users_per_session",
//                "event_sport",
//                "sport_session",
//                "user_accounts",
//                "images"
//        );
//        jdbc.execute("ALTER TABLE sport_session ALTER COLUMN s_id RESTART WITH 1");
//        jdbc.execute("ALTER TABLE images ALTER COLUMN image_id RESTART WITH 1");
//
//        // Inserto usuario y sesión con JDBC (más sencillo para el setup)
//        jdbc.update(
//                "INSERT INTO user_accounts (u_id, mail, firstname, lastname, password) VALUES (?, ?, ?, ?, ?)",
//                TEST_USER_ID, "test@example.com", "Test", "User", "initialPass"
//        );
//        jdbc.update(
//                "INSERT INTO sport_session " +
//                        "(s_id, creator_id, description, sport, location, max_participants, date_created, group_name) " +
//                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
//                TEST_SESSION_ID,
//                TEST_USER_ID,
//                "Test Session",
//                "FOOTBALL",
//                "TestLocation",
//                10,
//                Timestamp.valueOf(LocalDateTime.now()),
//                "Test Group"
//        );
//
//        // Limpio el contexto de persistencia para forzar recarga desde BD
//        em.clear();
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
////    @Test
////    public void testUploadSessionImage() {
////        // Subo la imagen
////        assertTrue(imageDao.uploadSessionImage(TEST_SESSION_ID, createTestImage()));
////
////        // Fuerzo flush y clear para que la siguiente em.find recargue desde BD
////        em.flush();
////        em.clear();
////
////        // Verifico con JPA que la sesión tenga la imagen correcta
////        Session session = em.find(Session.class, TEST_SESSION_ID);
////        assertNotNull("La sesión debería existir", session);
////        Image img = session.getImage();
////        assertNotNull("La imagen de sesión no debe ser null", img);
////        assertEquals("El largo del contenido debe coincidir",
////                TEST_IMAGE_BYTES.length, img.getContent().length);
////    }
//
////    @Test
////    public void testGetNonExistentSessionImage() {
////        Optional<byte[]> retrieved = imageDao.getSessionImage(TEST_SESSION_ID);
////        assertFalse("No debería existir imagen para la sesión", retrieved.isPresent());
////    }
//
////    @Test
////    public void testUploadUserImage() {
////        // Subo la imagen de perfil
////        assertTrue(imageDao.uploadUserImage(TEST_USER_ID, createTestImage()));
////
////        em.flush();
////        em.clear();
////
////        // Verifico con JPA que el usuario tenga la imagen de perfil correcta
////        User user = em.find(User.class, TEST_USER_ID);
////        assertNotNull("El usuario debería existir", user);
////        Image img = user.getProfileImg();
////        assertNotNull("La imagen de perfil no debe ser null", img);
////        assertEquals("El largo del contenido debe coincidir",
////                TEST_IMAGE_BYTES.length, img.getContent().length);
////    }
//
////    @Test
////    public void testGetNonExistentUserImage() {
////        Optional<byte[]> retrieved = imageDao.getUserImage(TEST_USER_ID);
////        assertFalse("No debería existir imagen de usuario", retrieved.isPresent());
////    }
//}

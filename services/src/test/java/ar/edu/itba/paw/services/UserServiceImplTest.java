//package ar.edu.itba.paw.services;
//
//import ar.edu.itba.paw.interfaces.MailService;
//import ar.edu.itba.paw.models.User;
//import ar.edu.itba.paw.models.VerifyRequestModel;
//import ar.edu.itba.paw.persistenceinterface.UserDao;
//import org.junit.Before;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.Mockito;
//import org.mockito.junit.MockitoJUnitRunner;
//import org.springframework.security.crypto.password.PasswordEncoder;
//
//import java.time.LocalDateTime;
//import java.util.NoSuchElementException;
//import java.util.Optional;
//import java.util.UUID;
//
//import static org.junit.Assert.*;
//
//@RunWith(MockitoJUnitRunner.class)
//public class UserServiceImplTest {
//
//    private static final String PASSWORD         = "passwordpassword";
//    private static final String USERNAME         = "username";
//    private static final String ENCODED_PASSWORD = "encoded_password";
//    private static final String LANGUAGE         = "en";
//    private static final String FIRSTNAME        = "Juan";
//    private static final String LASTNAME         = "Gago";
//
//    @InjectMocks
//    private UserServiceImpl userService;
//
//    @Mock
//    private UserDao mockDao;
//
//    @Mock
//    private PasswordEncoder mockPasswordEncoder;
//
//    @Mock
//    private MailService mockEmailService;
//
//    @Before
//    public void setUp() {
//        // Siempre encodeamos igual
//        Mockito.when(mockPasswordEncoder.encode(PASSWORD))
//                .thenReturn(ENCODED_PASSWORD);
//    }
//
//    @Test
//    public void testCreateUserSuccess() {
//        // 1) Simulamos que el DAO crea el usuario
//        UUID userId = UUID.randomUUID();
//        User daoUser = new User(
//                USERNAME,
//                userId,
//                ENCODED_PASSWORD,
//                FIRSTNAME,
//                LASTNAME,
//                LANGUAGE,
//                0, false, false
//        );
//        Mockito.when(mockDao.create(
//                USERNAME,
//                ENCODED_PASSWORD,
//                LANGUAGE,
//                FIRSTNAME,
//                LASTNAME
//        )).thenReturn(Optional.of(daoUser));
//
//        // 2) Simulamos la creación de la request de verificación para que no sea null
//        VerifyRequestModel vrm = new VerifyRequestModel(
//                UUID.randomUUID(),
//                userId,
//                LocalDateTime.now().toString()
//        );
//        Mockito.when(mockDao.createVerificationRequest(userId))
//                .thenReturn(vrm);
//
//        // 3) Ejecutamos
//        Optional<User> maybeUser = userService.createUser(
//                USERNAME, PASSWORD, FIRSTNAME, LASTNAME
//        );
//
//        // 4) Asertos
//        assertTrue("Debe devolver Optional con usuario", maybeUser.isPresent());
//        User u = maybeUser.get();
//        assertEquals(USERNAME,         u.getMail());
//        assertEquals(ENCODED_PASSWORD, u.getPassword());
//        assertEquals(FIRSTNAME,        u.getFirstName());
//        assertEquals(LASTNAME,         u.getLastName());
//        assertEquals(LANGUAGE,         u.getU_language());
//    }
//
//    @Test(expected = NoSuchElementException.class)
//    public void testCreateUserAlreadyExists() {
//        // Simulamos que el DAO NO crea el usuario (ya existía)
//        Mockito.when(mockDao.create(
//                USERNAME,
//                ENCODED_PASSWORD,
//                LANGUAGE,
//                FIRSTNAME,
//                LASTNAME
//        )).thenReturn(Optional.empty());
//
//        // Al .get() interno de tu service se disparará NoSuchElementException
//        userService.createUser(USERNAME, PASSWORD, FIRSTNAME, LASTNAME);
//    }
//}

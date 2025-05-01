//package ar.edu.itba.paw.services;
//
//
//import ar.edu.itba.paw.persistenceinterface.UserDao;
//import org.junit.Assert;
//import org.junit.Before;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.Mockito;
//import org.mockito.junit.MockitoJUnitRunner;
//import ar.edu.itba.paw.models.User;
//import org.springframework.security.crypto.password.PasswordEncoder;
//
//import java.util.Optional;
//import java.util.UUID;
//
//@RunWith(MockitoJUnitRunner.class)
//public class UserServiceImplTest {
//
//    private final String PASSWORD = "passwordpassword";
//    private static final String USERNAME = "username";
//    private static final String ENCODED_PASSWORD = "encoded_password";
//    private static final String LANGUAGE = "en";
//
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
//    @Before
//    public void setUp() {
//        Mockito.when(mockPasswordEncoder.encode(Mockito.eq(PASSWORD))).thenReturn(ENCODED_PASSWORD);
//        Mockito.when(mockDao.create(Mockito.eq(USERNAME),Mockito.eq(ENCODED_PASSWORD), Mockito.eq(LANGUAGE)))
//                .thenReturn(Optional.empty());
//    }
//
//    @Test
//    public void testCreateUser() {
//        //1. SETUP
//        UUID userId = UUID.randomUUID();
//
//        Mockito.when(mockDao.create(Mockito.eq(USERNAME),Mockito.eq(ENCODED_PASSWORD), Mockito.eq(LANGUAGE))).thenReturn(Optional.of(new User(USERNAME,userId, ENCODED_PASSWORD, null, null, null, null, null, 0)));
//
//
//        // 2. "ejercito" la class under test
//        Optional<User> maybeUser = userService.createUser(USERNAME,PASSWORD);
//
//
//
//
//        // 3. ASSERTS
//        Assert.assertNotNull(maybeUser);
//        Assert.assertTrue(maybeUser.isPresent());
//        Assert.assertEquals(USERNAME, maybeUser.get().getMail());
//        Assert.assertEquals(ENCODED_PASSWORD, maybeUser.get().getPassword());
//
//        /// Yo  aca puedo testear directamente los valores xq el metodo de devuelve el usuario
//        /// SI el metodo NO devuelve el usuario, no puedo testear los valores. Lo mas lejos que puedo
//        /// hacer es usar mockito.verify para testear que las funciones del DAO fueron llamadas correctamente.
//
//    }
//    @Test
//    public void testCreateAlreadyExists() {
//
//
//
//        // 2. "ejercito" la class under test
//        Optional<User> maybeUser = userService.createUser(USERNAME,PASSWORD);
//
//
//        // 3. Asserts!
//        Assert.assertNotNull(maybeUser);
//        Assert.assertFalse(maybeUser.isPresent());
//    }
//}
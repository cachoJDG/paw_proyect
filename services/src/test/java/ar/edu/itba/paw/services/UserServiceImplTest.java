//package ar.edu.itba.paw.services;
//
//
//import ar.edu.itba.paw.persistenceinterface.UserDao;
//import org.junit.Assert;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.Mockito;
//import org.mockito.junit.MockitoJUnitRunner;
//import ar.edu.itba.paw.models.User;
//
//import java.util.Optional;
//import java.util.UUID;
//
//@RunWith(MockitoJUnitRunner.class)
//public class UserServiceImplTest {
//
//    private final String PASSWORD = "passwordpassword";
//    private static final String USERNAME = "username";
//
//
//    @InjectMocks
//    private UserServiceImpl userService;
//
//    @Mock
//    private UserDao mockDao;
//
//    @Test
//    public void testCreateUser() {
//        //1. SETUP
//        UUID userId = UUID.randomUUID();
//
//        Mockito.when(mockDao.create(Mockito.eq(USERNAME))).thenReturn(Optional.of(new User(USERNAME,userId, PASSWORD, null, null, null, null, null, 0)));
//
//
//        // 2. "ejercito" la class under test
//        Optional<User> maybeUser = userService.createUser(USERNAME);
//
//
//        // 3. ASSERTS
//        Assert.assertNotNull(maybeUser);
//        Assert.assertTrue(maybeUser.isPresent());
//        Assert.assertEquals(USERNAME, maybeUser.get().getMail());
//
//    }
//    @Test
//    public void testCreateAlreadyExists() {
//
//        // 1. Setup!
//        Mockito.when(mockDao.create(Mockito.eq(USERNAME)))
//                .thenReturn(Optional.empty());
//
//        // 2. "ejercito" la class under test
//        Optional<User> maybeUser = userService.createUser(USERNAME);
//
//
//        // 3. Asserts!
//        Assert.assertNotNull(maybeUser);
//        Assert.assertFalse(maybeUser.isPresent());
//    }
//}
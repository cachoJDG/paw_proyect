package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.persistenceinterface.UserDao;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;
import java.util.UUID;

@RunWith(MockitoJUnitRunner.class)
public class UserServiceImplTest {

    private final String PASSWORD = "passwordpassword";
    private static final String USERNAME = "username";

    @InjectMocks
    private UserServiceImpl userService;

    @Mock
    private UserDao mockDao;

    @Test
    public void testCreateUser() {
        // 1. Setup
        UUID userId = UUID.randomUUID();

        Mockito.when(mockDao.create(Mockito.eq(USERNAME)))
                .thenReturn(Optional.of(new User(
                        USERNAME,
                        userId,
                        PASSWORD,
                        null, null, null, null, null,
                        null // image_id también puede ser UUID ahora
                )));

        // 2. Ejecuto la clase bajo test
        Optional<User> maybeUser = userService.createUser(USERNAME);

        // 3. Asserts
        Assert.assertNotNull(maybeUser);
        Assert.assertTrue(maybeUser.isPresent());
        Assert.assertEquals(USERNAME, maybeUser.get().getMail());
        Assert.assertEquals(userId, maybeUser.get().getU_id());
    }

    @Test
    public void testCreateAlreadyExists() {
        // 1. Setup
        Mockito.when(mockDao.create(Mockito.eq(USERNAME)))
                .thenReturn(Optional.empty());

        // 2. Ejecuto la clase bajo test
        Optional<User> maybeUser = userService.createUser(USERNAME);

        // 3. Asserts
        Assert.assertNotNull(maybeUser);
        Assert.assertFalse(maybeUser.isPresent());
    }
}

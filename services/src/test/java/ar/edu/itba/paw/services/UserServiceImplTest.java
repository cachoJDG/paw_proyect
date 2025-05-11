package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.interfaces.exceptions.UserExistsException;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.VerifyRequestModel;
import ar.edu.itba.paw.persistenceinterface.UserDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.*;

@RunWith(MockitoJUnitRunner.class)
public class UserServiceImplTest {

    private static final String PASSWORD         = "passwordpassword";
    private static final String USERNAME         = "username";
    private static final String ENCODED_PASSWORD = "encoded_password";
    private static final String LANGUAGE         = "en";
    private static final String FIRSTNAME        = "Juan";
    private static final String LASTNAME         = "Gago";

    @InjectMocks
    private UserServiceImpl userService;

    @Mock
    private UserDao mockDao;

    @Mock
    private PasswordEncoder mockPasswordEncoder;

    @Mock
    private MailService mockEmailService;

    @Before
    public void setUp() {
        // Siempre encodeamos igual
        Mockito.when(mockPasswordEncoder.encode(PASSWORD))
                .thenReturn(ENCODED_PASSWORD);
    }

    @Test
    public void testCreateUserSuccess() {
        // Arrange
        UUID userId = UUID.randomUUID();
        User daoUser = new User(
                USERNAME,
                userId,
                ENCODED_PASSWORD,
                FIRSTNAME,
                LASTNAME,
                LANGUAGE,
                0, false, false
        );

        Mockito.when(mockDao.findByUsername(USERNAME)).thenReturn(Optional.empty());
        Mockito.when(mockPasswordEncoder.encode(PASSWORD)).thenReturn(ENCODED_PASSWORD);
        Mockito.when(mockDao.create(USERNAME, ENCODED_PASSWORD, LANGUAGE, FIRSTNAME, LASTNAME))
                .thenReturn(Optional.of(daoUser));

        UUID requestId = UUID.randomUUID();
        Mockito.when(mockDao.createVerificationRequest(userId))
                .thenReturn(new VerifyRequestModel(requestId, userId, LocalDateTime.now().toString()));

        // Act
        userService.createUser(USERNAME, PASSWORD, FIRSTNAME, LASTNAME);

        // Assert: verificamos que se llamaron las operaciones esperadas
        Mockito.verify(mockDao).findByUsername(USERNAME);
        Mockito.verify(mockPasswordEncoder).encode(PASSWORD);
        Mockito.verify(mockDao).create(USERNAME, ENCODED_PASSWORD, LANGUAGE, FIRSTNAME, LASTNAME);
        Mockito.verify(mockDao).createVerificationRequest(userId);
        Mockito.verify(mockEmailService).sendVerifyUserEmail(USERNAME, requestId, Locale.ENGLISH);
    }


    @Test(expected = UserExistsException.class)
    public void testCreateUserAlreadyExists() {
        Mockito.when(mockDao.create(
                USERNAME,
                ENCODED_PASSWORD,
                LANGUAGE,
                FIRSTNAME,
                LASTNAME
        )).thenThrow(new UserExistsException(USERNAME));

        // Al .get() interno de tu service se disparará NoSuchElementException
        userService.createUser(USERNAME, PASSWORD, FIRSTNAME, LASTNAME);
    }
}

//package ar.edu.itba.paw.services;
//
//import ar.edu.itba.paw.interfaces.MailService;
//import ar.edu.itba.paw.interfaces.SessionService;
//import ar.edu.itba.paw.interfaces.exceptions.InvalidEmailException;
//import ar.edu.itba.paw.interfaces.exceptions.InvalidRequestId;
//import ar.edu.itba.paw.interfaces.exceptions.UserExistsException;
//import ar.edu.itba.paw.interfaces.exceptions.UserNotFoundException;
//import ar.edu.itba.paw.models.Sports;
//import ar.edu.itba.paw.models.User;
////import ar.edu.itba.paw.models.UserStats;
////import ar.edu.itba.paw.models.UserTennisStats;
//import ar.edu.itba.paw.models.VerifyRequestModel;
//import ar.edu.itba.paw.models.profile.ProfileStats;
//import ar.edu.itba.paw.persistenceinterface.UserDao;
//import org.junit.Before;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.Mockito;
//import org.mockito.junit.MockitoJUnitRunner;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.web.servlet.i18n.SessionLocaleResolver;
//
//import javax.servlet.http.HttpServletRequest;
//import javax.servlet.http.HttpSession;
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//import java.util.Locale;
//import java.util.Optional;
//import java.util.UUID;
//
//import static org.junit.Assert.*;
//import static org.mockito.Mockito.*;
//
//@RunWith(MockitoJUnitRunner.class)
//public class UserServiceImplTest {
//
//    private static final String PASSWORD = "passwordpassword";
//    private static final String USERNAME = "username";
//    private static final String EMAIL = "user@example.com";
//    private static final String ENCODED_PASSWORD = "encoded_password";
//    private static final String LANGUAGE = "en";
//    private static final String FIRSTNAME = "Juan";
//    private static final String LASTNAME = "Gago";
//    private static final UUID USER_ID = UUID.randomUUID();
//    private static final UUID REQUEST_ID = UUID.randomUUID();
//    private static final long SESSION_ID = 123L;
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
//    @Mock
//    private SessionService mockSessionService;
//
//    @Mock
//    private HttpServletRequest mockRequest;
//
//    @Mock
//    private HttpSession mockSession;
//
//    @Before
//    public void setUp() {
//        when(mockPasswordEncoder.encode(anyString())).thenReturn(ENCODED_PASSWORD);
//        when(mockRequest.getSession()).thenReturn(mockSession);
//    }
//
//    @Test
//    public void testCreateUserSuccess() {
//        // Arrange
//        User daoUser = new User(
//                USERNAME,
//                USER_ID,
//                ENCODED_PASSWORD,
//                FIRSTNAME,
//                LASTNAME,
//                LANGUAGE,
//                0, false, false
//        );
//
//        when(mockDao.findByUsername(USERNAME)).thenReturn(Optional.empty());
//        when(mockDao.create(USERNAME, ENCODED_PASSWORD, LANGUAGE, FIRSTNAME, LASTNAME))
//                .thenReturn(Optional.of(daoUser));
//        when(mockDao.createVerificationRequest(USER_ID))
//                .thenReturn(new VerifyRequestModel(REQUEST_ID, USER_ID, LocalDateTime.now().toString()));
//
//        // Act
//        userService.createUser(USERNAME, PASSWORD, FIRSTNAME, LASTNAME);
//
//        // Assert: No exception means success (since method is void)
//        // No Mockito.verify used
//    }
//
//    @Test(expected = UserExistsException.class)
//    public void testCreateUserAlreadyExists() {
//        // Arrange
//        when(mockDao.findByUsername(USERNAME)).thenReturn(Optional.of(new User(
//                USERNAME, USER_ID, ENCODED_PASSWORD, FIRSTNAME, LASTNAME, LANGUAGE, 0, false, false
//        )));
//
//        // Act
//        userService.createUser(USERNAME, PASSWORD, FIRSTNAME, LASTNAME);
//    }
//
//
//    @Test(expected = InvalidRequestId.class)
//    public void testVerifyUserInvalidRequestId() {
//        // Arrange
//        when(mockDao.getVerificationRequest(REQUEST_ID)).thenReturn(Optional.empty());
//
//        // Act
//        userService.verifyUser(REQUEST_ID);
//    }
//
//
//    @Test
//    public void testResendVerificationMailSuccess() {
//        // Arrange
//        User user = new User(EMAIL, USER_ID, ENCODED_PASSWORD, FIRSTNAME, LASTNAME, LANGUAGE, 0, false, false);
//        when(mockDao.findByEmail(EMAIL)).thenReturn(Optional.of(user));
//        when(mockDao.getVerificationRequest(USER_ID)).thenReturn(Optional.empty());
//        when(mockDao.createVerificationRequest(USER_ID))
//                .thenReturn(new VerifyRequestModel(REQUEST_ID, USER_ID, LocalDateTime.now().toString()));
//
//        // Act
//        userService.resendVerificationMail(EMAIL);
//
//        // Assert: No exception means success (since method is void)
//    }
//
//    @Test
//    public void testResendVerificationMailUserNotFound() {
//        // Arrange
//        when(mockDao.findByEmail(EMAIL)).thenReturn(Optional.empty());
//
//        // Act
//        userService.resendVerificationMail(EMAIL);
//
//        // Assert: No exception means success (method silently returns)
//    }
//
//    @Test
//    public void testFindUserByIdSuccess() {
//        // Arrange
//        User user = new User(USERNAME, USER_ID, ENCODED_PASSWORD, FIRSTNAME, LASTNAME, LANGUAGE, 0, false, false);
//        when(mockDao.findById(USER_ID)).thenReturn(Optional.of(user));
//
//        // Act
//        User result = userService.findUserById(USER_ID);
//
//        // Assert
//        assertEquals(user, result);
//    }
//
//    @Test(expected = UserNotFoundException.class)
//    public void testFindUserByIdNotFound() {
//        // Arrange
//        when(mockDao.findById(USER_ID)).thenReturn(Optional.empty());
//
//        // Act
//        userService.findUserById(USER_ID);
//    }
//
//    @Test
//    public void testFindByIdOptionalSuccess() {
//        // Arrange
//        User user = new User(USERNAME, USER_ID, ENCODED_PASSWORD, FIRSTNAME, LASTNAME, LANGUAGE, 0, false, false);
//        when(mockDao.findById(USER_ID)).thenReturn(Optional.of(user));
//
//        // Act
//        Optional<User> result = userService.findByIdOptional(USER_ID);
//
//        // Assert
//        assertTrue(result.isPresent());
//        assertEquals(user, result.get());
//    }
//
//    @Test
//    public void testFindByIdOptionalNotFound() {
//        // Arrange
//        when(mockDao.findById(USER_ID)).thenReturn(Optional.empty());
//
//        // Act
//        Optional<User> result = userService.findByIdOptional(USER_ID);
//
//        // Assert
//        assertFalse(result.isPresent());
//    }
//
//    @Test
//    public void testFindUserByUsernameSuccess() {
//        // Arrange
//        User user = new User(USERNAME, USER_ID, ENCODED_PASSWORD, FIRSTNAME, LASTNAME, LANGUAGE, 0, false, false);
//        when(mockDao.findByUsername(USERNAME)).thenReturn(Optional.of(user));
//
//        // Act
//        User result = userService.findUserByUsername(USERNAME);
//
//        // Assert
//        assertEquals(user, result);
//    }
//
//    @Test(expected = UserNotFoundException.class)
//    public void testFindUserByUsernameNotFound() {
//        // Arrange
//        when(mockDao.findByUsername(USERNAME)).thenReturn(Optional.empty());
//
//        // Act
//        userService.findUserByUsername(USERNAME);
//    }
//
//    @Test
//    public void testFindByUsernameOptionalSuccess() {
//        // Arrange
//        User user = new User(USERNAME, USER_ID, ENCODED_PASSWORD, FIRSTNAME, LASTNAME, LANGUAGE, 0, false, false);
//        when(mockDao.findByUsername(USERNAME)).thenReturn(Optional.of(user));
//
//        // Act
//        Optional<User> result = userService.findByUsernameOptional(USERNAME);
//
//        // Assert
//        assertTrue(result.isPresent());
//        assertEquals(user, result.get());
//    }
//
//    @Test
//    public void testFindByUsernameOptionalNotFound() {
//        // Arrange
//        when(mockDao.findByUsername(USERNAME)).thenReturn(Optional.empty());
//
//        // Act
//        Optional<User> result = userService.findByUsernameOptional(USERNAME);
//
//        // Assert
//        assertFalse(result.isPresent());
//    }
//
//    @Test
//    public void testFindUserByEmailSuccess() {
//        // Arrange
//        User user = new User(EMAIL, USER_ID, ENCODED_PASSWORD, FIRSTNAME, LASTNAME, LANGUAGE, 0, false, false);
//        when(mockDao.findByEmail(EMAIL)).thenReturn(Optional.of(user));
//
//        // Act
//        User result = userService.findUserByEmail(EMAIL);
//
//        // Assert
//        assertEquals(user, result);
//    }
//
//    @Test(expected = UserNotFoundException.class)
//    public void testFindUserByEmailNotFound() {
//        // Arrange
//        when(mockDao.findByEmail(EMAIL)).thenReturn(Optional.empty());
//
//        // Act
//        userService.findUserByEmail(EMAIL);
//    }
//
//    @Test
//    public void testFindGuestByMailSuccess() {
//        // Arrange
//        User user = new User(EMAIL, USER_ID, ENCODED_PASSWORD, FIRSTNAME, LASTNAME, LANGUAGE, 0, true, false);
//        when(mockDao.findGuestByMail(EMAIL)).thenReturn(Optional.of(user));
//
//        // Act
//        User result = userService.findGuestByMail(EMAIL);
//
//        // Assert
//        assertEquals(user, result);
//    }
//
//    @Test(expected = UserNotFoundException.class)
//    public void testFindGuestByMailNotFound() {
//        // Arrange
//        when(mockDao.findGuestByMail(EMAIL)).thenReturn(Optional.empty());
//
//        // Act
//        userService.findGuestByMail(EMAIL);
//    }
//
//    @Test
//    public void testFindUserByRequestIdSuccess() {
//        // Arrange
//        User user = new User(EMAIL, USER_ID, ENCODED_PASSWORD, FIRSTNAME, LASTNAME, LANGUAGE, 0, false, false);
//        VerifyRequestModel request = new VerifyRequestModel(REQUEST_ID, USER_ID, LocalDateTime.now().toString());
//        when(mockDao.getVerificationRequest(REQUEST_ID)).thenReturn(Optional.of(request));
//        when(mockDao.findById(USER_ID)).thenReturn(Optional.of(user));
//
//        // Act
//        User result = userService.findUserByRequestId(REQUEST_ID);
//
//        // Assert
//        assertEquals(user, result);
//    }
//
//    @Test(expected = InvalidRequestId.class)
//    public void testFindUserByRequestIdInvalidRequest() {
//        // Arrange
//        when(mockDao.getVerificationRequest(REQUEST_ID)).thenReturn(Optional.empty());
//
//        // Act
//        userService.findUserByRequestId(REQUEST_ID);
//    }
//
//    @Test
//    public void testDeleteTokenPasswordChange() {
//        // Act
//        userService.deleteTokenPasswordChange(REQUEST_ID);
//
//        // Assert: No exception means success (since method is void)
//    }
//
//
//    @Test
//    public void testIsTokenValidFalse() {
//        // Arrange
//        when(mockDao.getVerificationRequest(REQUEST_ID)).thenReturn(Optional.empty());
//
//        // Act
//        boolean result = userService.isTokenValid(REQUEST_ID);
//
//        // Assert
//        assertFalse(result);
//    }
//
//    @Test
//    public void testRegisterGuestSuccess() {
//        // Arrange
//        User guest = new User(EMAIL, USER_ID, null, FIRSTNAME, LASTNAME, LANGUAGE, 0, true, false);
//        when(mockDao.findById(USER_ID)).thenReturn(Optional.of(guest));
//        when(mockDao.registerGuest(USER_ID, ENCODED_PASSWORD)).thenReturn(true);
//
//        // Act
//        userService.registerGuest(USER_ID, PASSWORD, SESSION_ID);
//
//        // Assert: No exception means success (since method is void)
//    }
//
//    @Test(expected = IllegalStateException.class)
//    public void testRegisterGuestNotGuest() {
//        // Arrange
//        User user = new User(EMAIL, USER_ID, ENCODED_PASSWORD, FIRSTNAME, LASTNAME, LANGUAGE, 0, false, false);
//        when(mockDao.findById(USER_ID)).thenReturn(Optional.of(user));
//
//        // Act
//        userService.registerGuest(USER_ID, PASSWORD, SESSION_ID);
//    }
//
//    @Test
//    public void testUpdateUserDetailsSuccess() {
//        // Arrange
//        User user = new User(EMAIL, USER_ID, ENCODED_PASSWORD, FIRSTNAME, LASTNAME, LANGUAGE, 0, false, false);
//        when(mockDao.findById(USER_ID)).thenReturn(Optional.of(user));
//        when(mockDao.updateUserDetails(USER_ID, ENCODED_PASSWORD, FIRSTNAME, LASTNAME)).thenReturn(true);
//
//        // Act
//        userService.updateUserDetails(USER_ID, PASSWORD, FIRSTNAME, LASTNAME);
//
//        // Assert: No exception means success (since method is void)
//    }
//
//
//    @Test
//    public void testUpdateUserDetailsWithoutPasswordSuccess() {
//        // Arrange
//        User user = new User(EMAIL, USER_ID, ENCODED_PASSWORD, FIRSTNAME, LASTNAME, LANGUAGE, 0, false, false);
//        when(mockDao.findById(USER_ID)).thenReturn(Optional.of(user));
//        when(mockDao.updateUserDetailsWithoutPassword(USER_ID, FIRSTNAME, LASTNAME, LANGUAGE)).thenReturn(true);
//
//        // Act
//        userService.updateUserDetailsWithoutPassword(USER_ID, FIRSTNAME, LASTNAME, LANGUAGE);
//
//        // Assert: No exception means success (since method is void)
//    }
//
//    @Test(expected = UserNotFoundException.class)
//    public void testUpdateUserDetailsWithoutPasswordUserNotFound() {
//        // Arrange
//        when(mockDao.findById(USER_ID)).thenReturn(Optional.empty());
//
//        // Act
//        userService.updateUserDetailsWithoutPassword(USER_ID, FIRSTNAME, LASTNAME, LANGUAGE);
//    }
//
//    @Test
//    public void testUpdatePasswordByIdSuccess() {
//        // Arrange
//        User user = new User(EMAIL, USER_ID, ENCODED_PASSWORD, FIRSTNAME, LASTNAME, LANGUAGE, 0, false, false);
//        when(mockDao.findById(USER_ID)).thenReturn(Optional.of(user));
//        when(mockDao.updatePassword(USER_ID, ENCODED_PASSWORD)).thenReturn(true);
//
//        // Act
//        userService.updatePassword(USER_ID, PASSWORD);
//
//        // Assert: No exception means success (since method is void)
//    }
//
//    @Test(expected = UserNotFoundException.class)
//    public void testUpdatePasswordByIdUserNotFound() {
//        // Arrange
//        when(mockDao.findById(USER_ID)).thenReturn(Optional.empty());
//
//        // Act
//        userService.updatePassword(USER_ID, PASSWORD);
//    }
//
//    @Test
//    public void testUpdatePasswordByRequestIdSuccess() {
//        // Arrange
//        User user = new User(EMAIL, USER_ID, ENCODED_PASSWORD, FIRSTNAME, LASTNAME, LANGUAGE, 0, false, false);
//        VerifyRequestModel request = new VerifyRequestModel(REQUEST_ID, USER_ID, LocalDateTime.now().toString());
//        when(mockDao.getVerificationRequest(REQUEST_ID)).thenReturn(Optional.of(request));
//        when(mockDao.findById(USER_ID)).thenReturn(Optional.of(user));
//        when(mockDao.updatePassword(USER_ID, ENCODED_PASSWORD)).thenReturn(true);
//
//        // Act
//        boolean result = userService.updatePassword(PASSWORD, PASSWORD, REQUEST_ID);
//
//        // Assert
//        assertTrue(result);
//    }
//
//    @Test
//    public void testUpdatePasswordByRequestIdPasswordsMismatch() {
//        // Arrange
//        User user = new User(EMAIL, USER_ID, ENCODED_PASSWORD, FIRSTNAME, LASTNAME, LANGUAGE, 0, false, false);
//        VerifyRequestModel request = new VerifyRequestModel(REQUEST_ID, USER_ID, LocalDateTime.now().toString());
//        when(mockDao.getVerificationRequest(REQUEST_ID)).thenReturn(Optional.of(request));
//        when(mockDao.findById(USER_ID)).thenReturn(Optional.of(user));
//
//        // Act
//        boolean result = userService.updatePassword(PASSWORD, "different_password", REQUEST_ID);
//
//        // Assert
//        assertFalse(result);
//    }
//
//    @Test
//    public void testGetLanguage() {
//        // Arrange
//        when(mockDao.getLanguage(USER_ID)).thenReturn(LANGUAGE);
//
//        // Act
//        String result = userService.getLanguage(USER_ID);
//
//        // Assert
//        assertEquals(LANGUAGE, result);
//    }
//
//    @Test
//    public void testChangeUserLocale() {
//        // Arrange
//        String newLanguage = "es";
//
//        // Act
//        userService.changeUserLocale(newLanguage, mockRequest);
//
//        // Assert: Cannot directly assert LocaleContextHolder state, so no exception means success
//    }
//
//    @Test
//    public void testCreateInvitedUserSuccess() {
//        // Arrange
//        User invitedUser = new User(EMAIL, USER_ID, null, null, null, LANGUAGE, 0, true, false);
//        when(mockDao.findByUsername(EMAIL)).thenReturn(Optional.empty());
//        when(mockDao.createInvitedUser(EMAIL)).thenReturn(Optional.of(invitedUser));
//
//        // Act
//        User result = userService.createInvitedUser(EMAIL);
//
//        // Assert
//        assertEquals(invitedUser, result);
//    }
//
//    @Test(expected = UserExistsException.class)
//    public void testCreateInvitedUserAlreadyExists() {
//        // Arrange
//        when(mockDao.findByUsername(EMAIL)).thenReturn(Optional.of(new User(
//                EMAIL, USER_ID, ENCODED_PASSWORD, FIRSTNAME, LASTNAME, LANGUAGE, 0, false, false
//        )));
//
//        // Act
//        userService.createInvitedUser(EMAIL);
//    }
//
//    @Test
//    public void testGetFootballStatsByUserId_Found() {
//        // Arrange
//        ProfileStats stats = mock(ProfileStats.class);
//        when(mockDao.getProfileStatsByUserId(USER_ID, Sports.FOOTBALL))
//                .thenReturn(Optional.of(stats));
//
//        // Act
//        Optional<ProfileStats> result = userService.getFootballStatsByUserId(USER_ID);
//
//        // Assert
//        assertTrue(result.isPresent());
//        assertEquals(stats, result.get());
//    }
//
//    @Test
//    public void testGetFootballStatsByUserId_NotFound() {
//        // Arrange
//        when(mockDao.getProfileStatsByUserId(USER_ID, Sports.FOOTBALL))
//                .thenReturn(Optional.empty());
//
//        // Act
//        Optional<ProfileStats> result = userService.getFootballStatsByUserId(USER_ID);
//
//        // Assert
//        assertFalse(result.isPresent());
//    }
//
//    @Test
//    public void testGetTennisStatsByUserId_Found() {
//        // Arrange
//        ProfileStats stats = mock(ProfileStats.class);
//        when(mockDao.getProfileStatsByUserId(USER_ID, Sports.TENNIS))
//                .thenReturn(Optional.of(stats));
//
//        // Act
//        Optional<ProfileStats> result = userService.getTennisStatsByUserId(USER_ID);
//
//        // Assert
//        assertTrue(result.isPresent());
//        assertEquals(stats, result.get());
//    }
//
//    @Test
//    public void testGetTennisStatsByUserId_NotFound() {
//        // Arrange
//        when(mockDao.getProfileStatsByUserId(USER_ID, Sports.TENNIS))
//                .thenReturn(Optional.empty());
//
//        // Act
//        Optional<ProfileStats> result = userService.getTennisStatsByUserId(USER_ID);
//
//        // Assert
//        assertFalse(result.isPresent());
//    }
//
////    @Test
////    public void testGetMyTotalSessions() {
////        // Arrange
////        int totalSessions = 10;
////        when(mockDao.getMyTotalSessions(USER_ID)).thenReturn(totalSessions);
////
////        // Act
////        int result = userService.getMyTotalSessions(USER_ID);
////
////        // Assert
////        assertEquals(totalSessions, result);
////    }
//
////    @Test
////    public void testGetMyTotalEvents() {
////        // Arrange
////        int totalEvents = 5;
////        when(mockDao.getMyTotalEvents(USER_ID)).thenReturn(totalEvents);
////
////        // Act
////        int result = userService.getMyTotalEvents(USER_ID);
////
////        // Assert
////        assertEquals(totalEvents, result);
////    }
//
//    @Test
//    public void testCreateTokenPasswordChangeSuccess() {
//        // Arrange
//        User user = new User(EMAIL, USER_ID, ENCODED_PASSWORD, FIRSTNAME, LASTNAME, LANGUAGE, 0, false, false);
//        when(mockDao.findByEmail(EMAIL)).thenReturn(Optional.of(user));
//        when(mockDao.createVerificationRequest(USER_ID))
//                .thenReturn(new VerifyRequestModel(REQUEST_ID, USER_ID, LocalDateTime.now().toString()));
//
//        // Act
//        userService.createTokenPasswordChange(EMAIL);
//
//        // Assert: No exception means success (since method is void)
//    }
//
//    @Test(expected = InvalidEmailException.class)
//    public void testCreateTokenPasswordChangeUserNotFound() {
//        // Arrange
//        when(mockDao.findByEmail(EMAIL)).thenReturn(Optional.empty());
//
//        // Act
//        userService.createTokenPasswordChange(EMAIL);
//    }
//
//    // TODO VER como serian Chuan
//
////    @Test
////    public void testVerifyUserSuccess() {
////        // Arrange
////        VerifyRequestModel request = new VerifyRequestModel(REQUEST_ID, USER_ID, LocalDateTime.now().toString());
////        when(mockDao.getVerificationRequest(REQUEST_ID)).thenReturn(Optional.of(request));
////        when(request.isExpired()).thenReturn(false);
////
////        // Act
////        userService.verifyUser(REQUEST_ID);
////
////        // Assert: No exception means success (since method is void)
////    }
////
////    @Test(expected = InvalidRequestId.class)
////    public void testVerifyUserExpiredRequest() {
////        // Arrange
////        String formattedDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
////        VerifyRequestModel request = new VerifyRequestModel(REQUEST_ID, USER_ID, formattedDate);
////        when(mockDao.getVerificationRequest(REQUEST_ID)).thenReturn(Optional.of(request));
////        when(request.isExpired()).thenReturn(true);
////
////        // Act
////        userService.verifyUser(REQUEST_ID);
////    }
////
////    @Test
////    public void testIsTokenValidTrue() {
////        // Arrange
////        String formattedDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));
////        VerifyRequestModel request = new VerifyRequestModel(REQUEST_ID, USER_ID, formattedDate);
////        when(mockDao.getVerificationRequest(REQUEST_ID)).thenReturn(Optional.of(request));
////        when(request.isExpired()).thenReturn(false);
////
////        // Act
////        boolean result = userService.isTokenValid(REQUEST_ID);
////
////        // Assert
////        assertTrue(result);
////    }
//}
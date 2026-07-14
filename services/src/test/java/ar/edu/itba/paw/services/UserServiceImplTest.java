//package ar.edu.itba.paw.services;
//
//import ar.edu.itba.paw.interfaces.MailService;
//import ar.edu.itba.paw.interfaces.SessionService;
//import ar.edu.itba.paw.interfaces.exceptions.badrequest.InvalidEmailException;
//import ar.edu.itba.paw.interfaces.exceptions.badrequest.InvalidRequestId;
//import ar.edu.itba.paw.interfaces.exceptions.conflict.UserExistsException;
//import ar.edu.itba.paw.interfaces.exceptions.notfound.UserNotFoundException;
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
//import org.mockito.junit.MockitoJUnitRunner;
//import org.springframework.security.crypto.password.PasswordEncoder;
//
//import javax.servlet.http.HttpServletRequest;
//import javax.servlet.http.HttpSession;
//import java.time.LocalDateTime;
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
//    }
//
//    @Test
//    public void testCreateUserSuccess() {
//        // Arrange
//        User daoUser = new User(EMAIL,ENCODED_PASSWORD,FIRSTNAME,LASTNAME, LANGUAGE, false, true);
//        daoUser.setuId(USER_ID);
//
//        when(mockDao.findByEmail(EMAIL)).thenReturn(Optional.empty());
//        when(mockDao.create(EMAIL, ENCODED_PASSWORD, LANGUAGE, FIRSTNAME, LASTNAME)).thenReturn(Optional.of(daoUser));
//        when(mockDao.createVerificationRequest(USER_ID)).thenReturn(Optional.of(new VerifyRequestModel(daoUser, LocalDateTime.now())));
//
//        // Act
//        userService.createUser(EMAIL, PASSWORD, FIRSTNAME, LASTNAME);
//
//        // Assert: No exception means success (since method is void)
//
//    }
//
//    @Test(expected = UserExistsException.class)
//    public void testCreateUserAlreadyExists() {
//        // Arrange
//        when(mockDao.findByEmail(USERNAME)).thenReturn(Optional.of(new User(EMAIL,ENCODED_PASSWORD,FIRSTNAME,LASTNAME, LANGUAGE, false, true)));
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
//       // userService.verifyUser(REQUEST_ID, );
//    }
//
//
//
//    @Test
//    public void testFindUserByIdSuccess() {
//        // Arrange
//        User user = new User(EMAIL,ENCODED_PASSWORD,FIRSTNAME,LASTNAME, LANGUAGE, false, true);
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
//        User user = new User(EMAIL,ENCODED_PASSWORD,FIRSTNAME,LASTNAME, LANGUAGE, false, false); //TODO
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
//
//    @Test(expected = UserNotFoundException.class)
//    public void testFindUserByUsernameNotFound() {
//        when(mockDao.findByEmail(EMAIL)).thenReturn(Optional.empty());
//
//        // Act
//        User result = userService.findUserByEmail(EMAIL);
//
//    }
//
//    @Test
//    public void testFindByEmailOptionalSuccess() {
//        // Arrange
//        User user = new User(EMAIL,ENCODED_PASSWORD,FIRSTNAME,LASTNAME, LANGUAGE, false, true);
//        user.setuId(USER_ID);
//        when(mockDao.findByEmail(EMAIL)).thenReturn(Optional.of(user));
//
//        // Act
//        Optional<User> result = userService.findByUsernameOptional(EMAIL);
//
//        // Assert
//        assertTrue(result.isPresent());
//        assertEquals(user, result.get());
//    }
//
//
//    @Test
//    public void testFindUserByEmailSuccess() {
//        // Arrange
//        User user = new User(EMAIL,ENCODED_PASSWORD,FIRSTNAME,LASTNAME, LANGUAGE, false, true);
//        user.setuId(USER_ID);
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
//        User user = new User(EMAIL,ENCODED_PASSWORD,FIRSTNAME,LASTNAME, LANGUAGE, false, true);
//        user.setuId(USER_ID);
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
//        User user = new User(EMAIL,ENCODED_PASSWORD,FIRSTNAME,LASTNAME, LANGUAGE, false, true);
//        user.setuId(USER_ID);
//        VerifyRequestModel request = new VerifyRequestModel(user, LocalDateTime.now());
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
//        User guest = new User(EMAIL,ENCODED_PASSWORD,FIRSTNAME,LASTNAME, LANGUAGE, true, false);
//        guest.setuId(USER_ID);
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
//        User user = new User(EMAIL,ENCODED_PASSWORD,FIRSTNAME,LASTNAME, LANGUAGE, false, true);
//        user.setuId(USER_ID);
//        when(mockDao.findById(USER_ID)).thenReturn(Optional.of(user));
//
//        // Act
//        userService.registerGuest(USER_ID, PASSWORD, SESSION_ID);
//    }
//
////    @Test
////    public void testUpdateUserDetailsSuccess() {
////        // Arrange
////        User user = new User(EMAIL,ENCODED_PASSWORD,FIRSTNAME,LASTNAME, LANGUAGE, false, true);
////        user.setuId(USER_ID);
////        when(mockDao.findById(USER_ID)).thenReturn(Optional.of(user));
////        when(mockDao.updateUserDetails(USER_ID, ENCODED_PASSWORD, FIRSTNAME, LASTNAME)).thenReturn(true);
////
////        // Act
////        userService.updateUserDetails(USER_ID, PASSWORD, FIRSTNAME, LASTNAME);
////
////        // Assert: No exception means success (since method is void)
////    }
//
//
//    @Test
//    public void testUpdateUserDetailsWithoutPasswordSuccess() {
//        // Arrange
//        User user = new User(EMAIL,ENCODED_PASSWORD,FIRSTNAME,LASTNAME, LANGUAGE, false, true);
//        user.setuId(USER_ID);
//        when(mockDao.findById(USER_ID)).thenReturn(Optional.of(user));
//        when(mockDao.updateUserDetailsWithoutPassword(USER_ID, FIRSTNAME, LASTNAME, LANGUAGE, null)).thenReturn(true);
//
//        // Act
//        userService.updateUserDetailsWithoutPassword(USER_ID, FIRSTNAME, LASTNAME, LANGUAGE, null);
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
//        userService.updateUserDetailsWithoutPassword(USER_ID, FIRSTNAME, LASTNAME, LANGUAGE, null);
//    }
//
//    @Test
//    public void testUpdatePasswordByIdSuccess() {
//        // Arrange
//        User user = new User(EMAIL,ENCODED_PASSWORD,FIRSTNAME,LASTNAME, LANGUAGE, false, true);
//        user.setuId(USER_ID);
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
//    public void testUpdatePasswordOLDByIdUserNotFound() {
//        // Arrange
//        when(mockDao.findById(USER_ID)).thenReturn(Optional.empty());
//
//        // Act
//        userService.updatePassword(USER_ID, PASSWORD);
//    }
//
//    @Test
//    public void testUpdatePasswordOLDByRequestIdSuccess() {
//        // Arrange
//        User user = new User(EMAIL,ENCODED_PASSWORD,FIRSTNAME,LASTNAME, LANGUAGE, false, true);
//        user.setuId(USER_ID);
//        VerifyRequestModel request = new VerifyRequestModel(user, LocalDateTime.now());
//        when(mockDao.getVerificationRequest(REQUEST_ID)).thenReturn(Optional.of(request));
//        when(mockDao.findById(USER_ID)).thenReturn(Optional.of(user));
//        when(mockDao.updatePassword(USER_ID, ENCODED_PASSWORD)).thenReturn(true);
//
//        // Act
//        boolean result = userService.updatePassword(PASSWORD, REQUEST_ID);
//
//        // Assert
//        assertTrue(result);
//    }
//
//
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
//
//
//    @Test
//    public void testCreateInvitedUserSuccess() {
//        // Arrange
//        User invitedUser = new User(EMAIL,null,FIRSTNAME,LASTNAME, LANGUAGE, true, false);
//        invitedUser.setuId(USER_ID);
//        when(mockDao.findByEmail(EMAIL)).thenReturn(Optional.empty());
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
//        when(mockDao.findByEmail(EMAIL)).thenReturn(Optional.of(new User(EMAIL,null,FIRSTNAME,LASTNAME, LANGUAGE, false, false)));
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
//    @Test
//    public void testGetMyTotalSessions() {
//        // Arrange
//        int totalSessions = 10;
//        when(mockDao.getNumberOfSessionsJoined(USER_ID)).thenReturn(totalSessions);
//
//        // Act
//        int result = userService.getNumberOfSessionsJoined(USER_ID);
//
//        // Assert
//        assertEquals(totalSessions, result);
//    }
//
//    @Test
//    public void testGetMyTotalEvents() {
//        // Arrange
//        int totalEvents = 5;
//        when(mockDao.getNumberOfEventsJoined(USER_ID)).thenReturn(totalEvents);
//
//        // Act
//        int result = userService.getNumberOfEventsJoined(USER_ID);
//
//        // Assert
//        assertEquals(totalEvents, result);
//    }
//
//    @Test
//    public void testCreateTokenPasswordChangeSuccess() {
//        // Arrange
//        User user = new User(EMAIL,null,FIRSTNAME,LASTNAME, LANGUAGE, false, false);
//        user.setuId(USER_ID);
//        when(mockDao.findByEmail(EMAIL)).thenReturn(Optional.of(user));
//        when(mockDao.createVerificationRequest(USER_ID))
//                .thenReturn(Optional.of(new VerifyRequestModel(user, LocalDateTime.now())));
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
//    @Test(expected = InvalidRequestId.class)
//    public void testVerifyUserExpiredRequest() {
//        // Arrange
//        User user = new User(EMAIL, PASSWORD, FIRSTNAME, LASTNAME, LANGUAGE, false, false);
//
//        LocalDateTime expiredTime = LocalDateTime.now().minusDays(2);
//        VerifyRequestModel expiredRequest = new VerifyRequestModel(user, expiredTime);
//
//        when(mockDao.getVerificationRequest(REQUEST_ID)).thenReturn(Optional.of(expiredRequest));
//
//        // Act
//        //userService.verifyUser(REQUEST_ID, );
//    }
//
//
//    @Test
//    public void testIsTokenValidTrue() {
//        // Arrange
//        User user = new User(EMAIL, PASSWORD, FIRSTNAME, LASTNAME, LANGUAGE, false, false);
//        user.setuId(USER_ID);
//
//        // Make sure it’s well within the valid timeframe (not expired)
//        LocalDateTime justCreated = LocalDateTime.now().plusHours(10);
//        VerifyRequestModel validRequest = new VerifyRequestModel(user, justCreated);
//        validRequest.setRequestId(REQUEST_ID);
//
//        when(mockDao.getVerificationRequest(REQUEST_ID)).thenReturn(Optional.of(validRequest));
//
//        // Act
//        boolean result = userService.isTokenValid(REQUEST_ID);
//
//        // Assert
//        assertTrue(result);
//    }
//}
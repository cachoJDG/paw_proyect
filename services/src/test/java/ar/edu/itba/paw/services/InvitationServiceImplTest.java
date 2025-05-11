//package ar.edu.itba.paw.services;
//
//import ar.edu.itba.paw.interfaces.UserService;
//import ar.edu.itba.paw.interfaces.SessionService;
//import ar.edu.itba.paw.interfaces.MailService;
//import ar.edu.itba.paw.interfaces.exceptions.SessionFullException;
//import ar.edu.itba.paw.interfaces.exceptions.UserNotFoundException;
//import ar.edu.itba.paw.models.Session;
//import ar.edu.itba.paw.models.Sports;
//import ar.edu.itba.paw.models.User;
//import org.junit.Before;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.MockitoJUnitRunner;
//import org.mockito.stubbing.Answer;
//
//import java.util.Locale;
//import java.util.Optional;
//import java.util.UUID;
//
//import static org.junit.Assert.*;
//import static org.mockito.ArgumentMatchers.*;
//import static org.mockito.Mockito.doAnswer;
//import static org.mockito.Mockito.mock;
//import static org.mockito.Mockito.when;
//
//@RunWith(MockitoJUnitRunner.class)
//public class InvitationServiceImplTest {
//
//    @InjectMocks
//    private InvitationServiceImpl invitationService;
//
//    @Mock private UserService userService;
//    @Mock private SessionService sessionService;
//    @Mock private MailService mailService;
//
//    private static final long SESSION_ID = 1L;
//    private static final String EMAIL = "test@example.com";
//    private static final String CREATOR_EMAIL = "creator@example.com";
//    private static final String GROUP_NAME = "TestGroup";
//    private static final int MAX_PLAYERS = 2;
//    private static final int CURRENT_PLAYERS = 1;
//    private static final String LOCATION = "TestLocation";
//    private static final String SPORT_STR = Sports.FOOTBALL.toString();
//
//    // Flags for mail invocations
//    private boolean newUserMailSent;
//    private boolean existingUserMailSent;
//    private String mailEmail;
//    private String mailCreator;
//    private String mailGroup;
//    private UUID mailUserId;
//    private long mailSessionId;
//    private Locale mailLocale;
//    private String mailSport;
//    private String mailLocation;
//    private int mailMaxPlayers;
//
//    private Session sessionMock;
//
//    @Before
//    public void setUp() {
//        // Arrange common stubs
//        sessionMock = mock(Session.class);
//        when(sessionService.findSessionById(SESSION_ID)).thenReturn(sessionMock);
//        when(sessionMock.getMax_players()).thenReturn(MAX_PLAYERS);
//        when(sessionMock.getCurrent_players()).thenReturn(CURRENT_PLAYERS);
//        when(sessionMock.getGroupName()).thenReturn(GROUP_NAME);
//        when(sessionMock.getLocation()).thenReturn(LOCATION);
//        when(sessionMock.getSport()).thenReturn(Sports.FOOTBALL);
//
//        User creatorMock = mock(User.class);
//        when(sessionService.getSessionCreator(SESSION_ID)).thenReturn(creatorMock);
//        when(creatorMock.getMail()).thenReturn(CREATOR_EMAIL);
//
//        // Reset mail flags
//        newUserMailSent = false;
//        existingUserMailSent = false;
//
//        // Stub new-user mail
//        doAnswer((Answer<Void>) invocation -> {
//            newUserMailSent = true;
//            mailEmail = invocation.getArgument(0);
//            mailCreator = invocation.getArgument(1);
//            mailGroup = invocation.getArgument(2);
//            mailUserId = invocation.getArgument(3);
//            mailSessionId = invocation.getArgument(4);
//            mailLocale = invocation.getArgument(5);
//            return null;
//        }).when(mailService).sendNewUserInvitationEmail(
//                anyString(), anyString(), anyString(), any(UUID.class), anyLong(), any(Locale.class));
//
//        // Stub existing-user mail
//        doAnswer((Answer<Void>) invocation -> {
//            existingUserMailSent = true;
//            mailEmail = invocation.getArgument(0);
//            mailCreator = invocation.getArgument(1);
//            mailGroup = invocation.getArgument(2);
//            mailSport = invocation.getArgument(3);
//            mailLocation = invocation.getArgument(4);
//            mailMaxPlayers = invocation.getArgument(5);
//            mailSessionId = invocation.getArgument(6);
//            mailLocale = invocation.getArgument(7);
//            return null;
//        }).when(mailService).sendExistingUserInvitationEmail(
//                anyString(), anyString(), anyString(), anyString(), anyString(), anyInt(), anyLong(), any(Locale.class)
//        );
//    }
//
//    @Test(expected = SessionFullException.class)
//    public void testInviteNewUser_SessionFull() {
//        // Arrange
//        when(sessionMock.getCurrent_players()).thenReturn(MAX_PLAYERS);
//        // Act
//        invitationService.inviteNewUser(SESSION_ID, EMAIL);
//        // Assert by exception
//    }
//
//    @Test
//    public void testInviteNewUser_NewUser_Success() {
//        // Arrange
//        when(userService.findByUsernameOptional(EMAIL)).thenReturn(Optional.empty());
//        User newUser = mock(User.class);
//        UUID newId = UUID.randomUUID();
//        when(newUser.getU_id()).thenReturn(newId);
//        when(userService.createInvitedUser(EMAIL)).thenReturn(newUser);
//        when(sessionService.joinSessionByEmail(EMAIL, SESSION_ID)).thenReturn(true);
//
//        // Act
//        invitationService.inviteNewUser(SESSION_ID, EMAIL);
//
//        // Assert
//        assertTrue(newUserMailSent);
//        assertFalse(existingUserMailSent);
//        assertEquals(EMAIL, mailEmail);
//        assertEquals(CREATOR_EMAIL, mailCreator);
//        assertEquals(GROUP_NAME, mailGroup);
//        assertEquals(newId, mailUserId);
//        assertEquals(SESSION_ID, mailSessionId);
//        assertNotNull(mailLocale);
//    }
//
//    @Test(expected = UserNotFoundException.class)
//    public void testInviteNewUser_NewUser_JoinFails() {
//        // Arrange
//        when(userService.findByUsernameOptional(EMAIL)).thenReturn(Optional.empty());
//        User newUser = mock(User.class);
//        when(userService.createInvitedUser(EMAIL)).thenReturn(newUser);
//        when(sessionService.joinSessionByEmail(EMAIL, SESSION_ID)).thenReturn(false);
//        // Act
//        invitationService.inviteNewUser(SESSION_ID, EMAIL);
//        // Assert by exception UserNotFoundException
//    }
//
//    @Test
//    public void testInviteNewUser_ExistingGuest_Success() {
//        // Arrange
//        User guest = mock(User.class);
//        UUID guestId = UUID.randomUUID();
//        when(userService.findByUsernameOptional(EMAIL)).thenReturn(Optional.of(guest));
//        when(guest.isGuest()).thenReturn(true);
//        when(guest.getU_id()).thenReturn(guestId);
//        when(sessionService.joinSessionByEmail(EMAIL, SESSION_ID)).thenReturn(true);
//
//        // Act
//        invitationService.inviteNewUser(SESSION_ID, EMAIL);
//
//        // Assert
//        assertTrue(newUserMailSent);
//        assertEquals(guestId, mailUserId);
//    }
//
//    @Test
//    public void testInviteNewUser_ExistingGuest_JoinFails() {
//        // Arrange
//        User guest = mock(User.class);
//        when(userService.findByUsernameOptional(EMAIL)).thenReturn(Optional.of(guest));
//        when(guest.isGuest()).thenReturn(true);
//        when(sessionService.joinSessionByEmail(EMAIL, SESSION_ID)).thenReturn(false);
//
//        // Act
//        invitationService.inviteNewUser(SESSION_ID, EMAIL);
//
//        // Assert no mail
//        assertFalse(newUserMailSent);
//    }
//
//    @Test
//    public void testInviteNewUser_AlreadyJoined() {
//        // Arrange
//        User user = mock(User.class);
//        UUID uid = UUID.randomUUID();
//        when(userService.findByUsernameOptional(EMAIL)).thenReturn(Optional.of(user));
//        when(user.isGuest()).thenReturn(false);
//        when(user.getU_id()).thenReturn(uid);
//        when(sessionService.isUserJoinedInSession(uid, SESSION_ID)).thenReturn(true);
//
//        // Act
//        invitationService.inviteNewUser(SESSION_ID, EMAIL);
//
//        // Assert no mail
//        assertFalse(newUserMailSent);
//        assertFalse(existingUserMailSent);
//    }
//
//    @Test
//    public void testInviteNewUser_ExistingRegisteredUser_NotJoined() {
//        // Arrange
//        User user = mock(User.class);
//        UUID uid = UUID.randomUUID();
//        when(userService.findByUsernameOptional(EMAIL)).thenReturn(Optional.of(user));
//        when(user.isGuest()).thenReturn(false);
//        when(user.getU_id()).thenReturn(uid);
//        when(sessionService.isUserJoinedInSession(uid, SESSION_ID)).thenReturn(false);
//        when(userService.getLanguage(uid)).thenReturn("es");
//
//        // Act
//        invitationService.inviteNewUser(SESSION_ID, EMAIL);
//
//        // Assert
//        assertTrue(existingUserMailSent);
//        assertEquals(EMAIL, mailEmail);
//        assertEquals(CREATOR_EMAIL, mailCreator);
//        assertEquals(GROUP_NAME, mailGroup);
//        assertEquals(SPORT_STR, mailSport);
//        assertEquals(LOCATION, mailLocation);
//        assertEquals(MAX_PLAYERS, mailMaxPlayers);
//        assertEquals(SESSION_ID, mailSessionId);
//        assertNotNull(mailLocale);
//    }
//}

//package ar.edu.itba.paw.services;
//
//import ar.edu.itba.paw.interfaces.MailService;
//import ar.edu.itba.paw.interfaces.UserService;
//import ar.edu.itba.paw.interfaces.exceptions.notfound.UserNotFoundException;
//import ar.edu.itba.paw.interfaces.exceptions.notfound.SessionNotFoundException;
//
//import ar.edu.itba.paw.models.Sports;
//import ar.edu.itba.paw.models.User;
//import ar.edu.itba.paw.models.session.Session;
//import ar.edu.itba.paw.models.session.SessionDetails;
//import ar.edu.itba.paw.persistenceinterface.SessionDao;
//import ar.edu.itba.paw.persistenceinterface.UserDao;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.MockitoJUnitRunner;
//import org.mockito.stubbing.Answer;
//
//import java.time.LocalDate;
//import java.util.Locale;
//import java.util.NoSuchElementException;
//import java.util.Optional;
//import java.util.UUID;
//
//import static org.junit.Assert.*;
//import static org.mockito.ArgumentMatchers.*;
//import static org.mockito.Mockito.*;
//
//@RunWith(MockitoJUnitRunner.class)
//public class SessionServiceImplTest {
//
//    @InjectMocks
//    private SessionServiceImpl sessionService;
//
//    @Mock private SessionDao sessionDao;
//    @Mock private UserDao userDao;
//    @Mock private UserService userService;
//    @Mock private MailService mailService;
//
//    private static final long SESSION_ID = 1L;
//    private static final UUID USER_ID = UUID.randomUUID();
//    private static final UUID CREATOR_ID = UUID.randomUUID();
//    private static final String EMAIL = "user@example.com";
//    private static final String CREATOR_EMAIL = "creator@example.com";
//    private static final int MAX_PLAYERS = 2;
//    private static final User creator= new User(CREATOR_EMAIL,"password", "first", "last", "en", false,false);
//    private static final Session DUMMY_SESSION = new Session(Sports.FOOTBALL,creator,"desc", "loc", LocalDate.now(),MAX_PLAYERS,"group", false);
//
//
//    // Flags for mail invocation
//    private boolean mailSent;
//    private String mailToCreator;
//    private String mailToNew;
//
//
////    @Test
////    public void testJoinSessionByEmail_Success() {
////        // Arrange
////        // Stub user lookup
////        User user = new User(EMAIL, "pwd", "first", "last", "en", false, false);
////        user.setuId(USER_ID);
////        creator.setuId(CREATOR_ID);
////        when(userService.findUserByUsername(EMAIL)).thenReturn(user);
////
////        // Stub joinSession path: not joined yet
////        when(sessionDao.isUserJoinedInSession(USER_ID, SESSION_ID)).thenReturn(false);
////        when(sessionDao.findSessionById(SESSION_ID)).thenReturn(Optional.of(DUMMY_SESSION));
////        when(sessionDao.countParticipants(SESSION_ID)).thenReturn(1);
////        when(sessionDao.getSessionCreator(SESSION_ID)).thenReturn(Optional.of(new User(CREATOR_EMAIL, "pwd", "first", "last", "en", false, false)));
////        when(userDao.findById(USER_ID)).thenReturn(Optional.of(user));
////        when(sessionDao.joinSession(USER_ID, SESSION_ID)).thenReturn(true);
////
////        // Stub mail inside this test only
////        doAnswer((Answer<Void>) inv -> {
////            mailSent = true;
////            mailToCreator = inv.getArgument(0);
////            mailToNew = inv.getArgument(1);
////
////            return null;
////        }).when(mailService).sendNewMemberEmail(
////                anyString(), anyString(), anyString(), anyString(), anyLong(), any(Locale.class)
////        );
////
////        // Act
////        boolean result = sessionService.joinSessionByEmail(EMAIL, SESSION_ID);
////
////        // Assert
////        assertTrue(result);
////        assertTrue(mailSent);
////        assertEquals(CREATOR_EMAIL, mailToCreator);
////        assertEquals(EMAIL, mailToNew);
////    }
//
//    @Test(expected = UserNotFoundException.class)
//    public void testJoinSessionByEmail_UserNotFound() {
//        // Arrange
//        when(userService.findUserByUsername(EMAIL)).thenThrow(new UserNotFoundException("no user"));
//
//        // Act
//        sessionService.joinSessionByEmail(EMAIL, SESSION_ID);
//    }
//
////    @Test
////    public void testJoinSession_AlreadyJoined() {
////        // Arrange
////        when(sessionDao.isUserJoinedInSession(USER_ID, SESSION_ID)).thenReturn(true);
////
////        // Act
////        boolean result = sessionService.joinSession(USER_ID, SESSION_ID);
////
////        // Assert
////        assertFalse(result);
////    }
//
////    @Test(expected = SessionNotFoundException.class)
////    public void testJoinSession_SessionNotFound() {
////        // Arrange
////        when(sessionDao.isUserJoinedInSession(USER_ID, SESSION_ID)).thenReturn(false);
////        when(sessionDao.findSessionById(SESSION_ID)).thenReturn(Optional.empty());
////
////        // Act
////        sessionService.joinSession(USER_ID, SESSION_ID);
////    }
//
////    @Test(expected = SessionFullException.class)
////    public void testJoinSession_SessionFull() {
////        // Arrange
////        when(sessionDao.isUserJoinedInSession(USER_ID, SESSION_ID)).thenReturn(false);
////        when(sessionDao.findSessionById(SESSION_ID)).thenReturn(Optional.of(DUMMY_SESSION));
////        when(sessionDao.countParticipants(SESSION_ID)).thenReturn(MAX_PLAYERS);
////
////        // Act
////        sessionService.joinSession(USER_ID, SESSION_ID);
////    }
//
////    @Test(expected = UserNotFoundException.class)
////    public void testJoinSession_CreatorNotFound() {
////        // Arrange
////        when(sessionDao.isUserJoinedInSession(USER_ID, SESSION_ID)).thenReturn(false);
////        when(sessionDao.findSessionById(SESSION_ID)).thenReturn(Optional.of(DUMMY_SESSION));
////        when(sessionDao.countParticipants(SESSION_ID)).thenReturn(1);
////        when(sessionDao.getSessionCreator(SESSION_ID)).thenReturn(Optional.empty());
////
////        // Act
////        sessionService.joinSession(USER_ID, SESSION_ID);
////    }
//
////    @Test(expected = UserNotFoundException.class)
////    public void testJoinSession_UserNotFound() {
////        // Arrange
////        when(sessionDao.isUserJoinedInSession(USER_ID, SESSION_ID)).thenReturn(false);
////        when(sessionDao.findSessionById(SESSION_ID)).thenReturn(Optional.of(DUMMY_SESSION));
////        when(sessionDao.countParticipants(SESSION_ID)).thenReturn(1);
////        when(sessionDao.getSessionCreator(SESSION_ID)).thenReturn(Optional.of(new User(CREATOR_EMAIL, "pwd", "first", "last", "en", false, false)));
////        when(userDao.findById(USER_ID)).thenReturn(Optional.empty());
////
////        // Act
////        sessionService.joinSession(USER_ID, SESSION_ID);
////    }
//
////    @Test
////    public void testJoinSession_SameCreator_NoMail() {
////        // Arrange
////        when(sessionDao.findSessionById(SESSION_ID)).thenReturn(Optional.of(DUMMY_SESSION));
////        when(sessionDao.countParticipants(SESSION_ID)).thenReturn(1);
////        User creator = new User(CREATOR_EMAIL, "pwd", "first", "last", "en", false, false);
////        when(sessionDao.getSessionCreator(SESSION_ID)).thenReturn(Optional.of(creator));
////        when(userDao.findById(CREATOR_ID)).thenReturn(Optional.of(creator));
////        when(sessionDao.joinSession(CREATOR_ID, SESSION_ID)).thenReturn(true);
////
////        // Act
////        boolean result = sessionService.joinSession(CREATOR_ID, SESSION_ID);
////
////        // Assert
////        assertTrue(result);
////        assertFalse(mailSent);
////    }
//
//    @Test
//    public void testIsUserJoinedInSession() {
//        // Arrange
//        when(sessionDao.isUserJoinedInSession(USER_ID, SESSION_ID)).thenReturn(true);
//
//        // Act
//        boolean joined = sessionService.isUserJoinedInSession(USER_ID, SESSION_ID);
//
//        // Assert
//        assertTrue(joined);
//    }
//
//    // Read-only methods delegate to DAO; no asserts beyond no exception
//
//    @Test
//    public void testCreateSession_Success() {
//        // Arrange
//        Session session =new Session(Sports.FOOTBALL,creator,"desc", "loc", LocalDate.now(),MAX_PLAYERS,"group", false);
//        when(sessionDao.create(eq(CREATOR_ID), eq("desc"), eq("loc"), eq(Sports.FOOTBALL), eq(MAX_PLAYERS), eq("group"), eq(false)))
//                .thenReturn(Optional.of(session));
//
//        // Act
//        Session result = sessionService.createSession(CREATOR_ID, "desc", "loc", Sports.FOOTBALL, MAX_PLAYERS, "group", false);
//
//        // Assert
//        assertEquals(session, result);
//    }
//
//    @Test(expected = NoSuchElementException.class)
//    public void testCreateSession_Failure() {
//        // Arrange
//        when(sessionDao.create(any(), anyString(), anyString(), any(), anyInt(), anyString(), anyBoolean()))
//                .thenReturn(Optional.empty());
//
//        // Act
//        sessionService.createSession(CREATOR_ID, "desc", "loc", Sports.FOOTBALL, MAX_PLAYERS, "group", false);
//        // Assert by exception
//    }
//
//    @Test
//    public void testFindSessionById_Success() {
//        // Arrange
//        when(sessionDao.findSessionById(SESSION_ID)).thenReturn(Optional.of(DUMMY_SESSION));
//
//        // Act
//        Session result = sessionService.findSessionById(SESSION_ID);
//
//        // Assert
//        assertEquals(DUMMY_SESSION, result);
//    }
//
//    @Test(expected = SessionNotFoundException.class)
//    public void testFindSessionById_NotFound() {
//        // Arrange
//        when(sessionDao.findSessionById(SESSION_ID)).thenReturn(Optional.empty());
//
//        // Act
//        sessionService.findSessionById(SESSION_ID);
//    }
//
//    @Test
//    public void testFindSessionDetailsById_Success() {
//        // Arrange
//        SessionDetails details = mock(SessionDetails.class);
//        when(sessionDao.findSessionDetailsById(SESSION_ID)).thenReturn(Optional.of(details));
//
//        // Act
//        SessionDetails result = sessionService.findSessionDetailsById(SESSION_ID);
//
//        // Assert
//        assertSame(details, result);
//    }
//
//    @Test(expected = SessionNotFoundException.class)
//    public void testFindSessionDetailsById_NotFound() {
//        // Arrange
//        when(sessionDao.findSessionDetailsById(SESSION_ID)).thenReturn(Optional.empty());
//
//        // Act
//        sessionService.findSessionDetailsById(SESSION_ID);
//    }
//
//    @Test
//    public void testGetSessionCreator_Success() {
//        // Arrange
//        User creator = new User(CREATOR_EMAIL, "pwd", "first", "last", "en",false, false);
//        when(sessionDao.getSessionCreator(SESSION_ID)).thenReturn(Optional.of(creator));
//
//        // Act
//        User result = sessionService.getSessionCreator(SESSION_ID);
//
//        // Assert
//        assertEquals(creator, result);
//    }
//
//    @Test(expected = UserNotFoundException.class)
//    public void testGetSessionCreator_NotFound() {
//        // Arrange
//        when(sessionDao.getSessionCreator(SESSION_ID)).thenReturn(Optional.empty());
//
//        // Act
//        sessionService.getSessionCreator(SESSION_ID);
//    }
//
//    @Test
//    public void testGetSessionSport_Success() {
//        // Arrange
//        when(sessionDao.getSessionSport(SESSION_ID)).thenReturn(Sports.FOOTBALL);
//
//        // Act
//        Sports sport = sessionService.getSessionSport(SESSION_ID);
//
//        // Assert
//        assertEquals(Sports.FOOTBALL, sport);
//    }
//
//    @Test(expected = SessionNotFoundException.class)
//    public void testGetSessionSport_NotFound() {
//        // Arrange
//        when(sessionDao.getSessionSport(SESSION_ID)).thenReturn(null);
//
//        // Act
//        sessionService.getSessionSport(SESSION_ID);
//    }
//
//    @Test
//    public void testGetSessionMaxPlayers_Success() {
//        // Arrange
//        when(sessionDao.getSessionMaxPlayers(SESSION_ID)).thenReturn(5);
//
//        // Act
//        int max = sessionService.getSessionMaxPlayers(SESSION_ID);
//
//        // Assert
//        assertEquals(5, max);
//    }
//
//    @Test(expected = SessionNotFoundException.class)
//    public void testGetSessionMaxPlayers_NotFound() {
//        // Arrange
//        when(sessionDao.getSessionMaxPlayers(SESSION_ID)).thenReturn(null);
//
//        // Act
//        sessionService.getSessionMaxPlayers(SESSION_ID);
//    }
//
//
//    @Test
//    public void testDeleteUserFromSession_Success() {
//        // Arrange
//        User user = new User(EMAIL,"pwd", "first", "last", "en",false, false);
//        User creator = new User(CREATOR_EMAIL, "pwd", "first", "last", "en",false, false);
//        when(userDao.findById(USER_ID)).thenReturn(Optional.of(user));
//        when(sessionDao.findSessionById(SESSION_ID)).thenReturn(Optional.of(DUMMY_SESSION));
//        when(sessionDao.getSessionCreator(SESSION_ID)).thenReturn(Optional.of(creator));
//        when(userDao.getLanguage(USER_ID)).thenReturn("es");
//        doAnswer((Answer<Void>) inv -> {
//            mailSent = true;
//            return null;
//        }).when(mailService).sendKickedOutEmail(anyString(), anyString(), anyString(), anyString(), any(Locale.class));
//
//        // Act
//        sessionService.deleteUserFromSession(USER_ID, SESSION_ID);
//
//        // Assert
//        assertTrue(mailSent);
//    }
//
//    @Test(expected = UserNotFoundException.class)
//    public void testDeleteUserFromSession_UserNotFound() {
//        // Arrange
//        when(userDao.findById(USER_ID)).thenReturn(Optional.empty());
//
//        // Act
//        sessionService.deleteUserFromSession(USER_ID, SESSION_ID);
//    }
//
//    @Test(expected = SessionNotFoundException.class)
//    public void testDeleteUserFromSession_SessionNotFound() {
//        // Arrange
//        User user = new User(EMAIL, "pwd", "first", "last", "en", false, false);
//        when(userDao.findById(USER_ID)).thenReturn(Optional.of(user));
//        when(sessionDao.findSessionById(SESSION_ID)).thenReturn(Optional.empty());
//
//        // Act
//        sessionService.deleteUserFromSession(USER_ID, SESSION_ID);
//    }
//
//    @Test(expected = UserNotFoundException.class)
//    public void testDeleteUserFromSession_CreatorNotFound() {
//        // Arrange
//        User user = new User(EMAIL, "pwd", "first", "last", "en", false, false);
//        when(userDao.findById(USER_ID)).thenReturn(Optional.of(user));
//        when(sessionDao.findSessionById(SESSION_ID)).thenReturn(Optional.of(DUMMY_SESSION));
//        when(sessionDao.getSessionCreator(SESSION_ID)).thenReturn(Optional.empty());
//
//        // Act
//        sessionService.deleteUserFromSession(USER_ID, SESSION_ID);
//    }
//}

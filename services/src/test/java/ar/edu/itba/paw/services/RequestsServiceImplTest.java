//package ar.edu.itba.paw.services;
//
//import ar.edu.itba.paw.interfaces.MailService;
//import ar.edu.itba.paw.interfaces.SessionService;
//import ar.edu.itba.paw.interfaces.exceptions.SessionNotFoundException;
//import ar.edu.itba.paw.interfaces.exceptions.SessionRequestNotExistsException;
//import ar.edu.itba.paw.models.Session;
//import ar.edu.itba.paw.models.User;
//import ar.edu.itba.paw.persistenceinterface.RequestsDao;
//import ar.edu.itba.paw.persistenceinterface.UserDao;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.Mockito;
//import org.mockito.junit.MockitoJUnitRunner;
//
//import java.util.List;
//import java.util.Locale;
//import java.util.Optional;
//import java.util.UUID;
//
//import static org.junit.Assert.*;
//
//@RunWith(MockitoJUnitRunner.class)
//public class RequestsServiceImplTest {
//
//    private static final long SESSION_ID = 1L;
//    private static final UUID USER_ID = UUID.randomUUID();
//    private static final UUID CREATOR_ID = UUID.randomUUID();
//    private static final String GROUP_NAME = "Test Group";
//    private static final String SPORT = "Football";
//    private static final String LOCATION = "Test Location";
//    private static final int MAX_PLAYERS = 10;
//
//    @InjectMocks
//    private RequestsServiceImpl requestsService;
//
//    @Mock
//    private RequestsDao requestsDaoMock;
//
//    @Mock
//    private UserDao userDaoMock;
//
//    @Mock
//    private SessionService sessionServiceMock;
//
//    @Mock
//    private MailService mailServiceMock;
//
//    @Test
//    public void testRequestJoinSuccess() {
//        // Arrange
//        User user = new User("user", USER_ID, null, "user@example.com", null, "en", 0, false, true);
//        User creator = new User("creator", CREATOR_ID, null, "creator@example.com", null, "en", 0, false, true);
//        Session session = new Session(CREATOR_ID, "Test Description", LOCATION, null, SESSION_ID, null, MAX_PLAYERS, 2, GROUP_NAME, false);
//        Mockito.when(sessionServiceMock.isUserJoinedInSession(USER_ID, SESSION_ID)).thenReturn(false);
//        Mockito.when(sessionServiceMock.getSessionCreator(SESSION_ID)).thenReturn(creator);
//        Mockito.when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        Mockito.when(userDaoMock.findById(USER_ID)).thenReturn(Optional.of(user));
//
//        // Act
//        requestsService.requestJoin(SESSION_ID, USER_ID);
//
//        // Assert: No exception means success (void method)
//    }
//
//    @Test
//    public void testRequestJoinAlreadyJoined() {
//        // Arrange
//        Mockito.when(sessionServiceMock.isUserJoinedInSession(USER_ID, SESSION_ID)).thenReturn(true);
//
//        // Act
//        requestsService.requestJoin(SESSION_ID, USER_ID);
//
//        // Assert: No exception means success (void method, early return)
//    }
//
//    @Test(expected = IllegalArgumentException.class)
//    public void testRequestJoinUserNotFound() {
//        // Arrange
//        User creator = new User("creator", CREATOR_ID, null, "creator@example.com", null, "en", 0, false, true);
//        Session session = new Session(CREATOR_ID, "Test Description", "Test Location", null, SESSION_ID, null, 10, 2, "Test Group", false);
//
//        Mockito.when(sessionServiceMock.isUserJoinedInSession(USER_ID, SESSION_ID)).thenReturn(false);
//        Mockito.when(sessionServiceMock.getSessionCreator(SESSION_ID)).thenReturn(creator);
//        Mockito.when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        Mockito.when(userDaoMock.findById(USER_ID)).thenReturn(Optional.empty());
//
//        // Act
//        requestsService.requestJoin(SESSION_ID, USER_ID);
//    }
//
//    @Test
//    public void testAcceptJoinSuccess() {
//        // Arrange
//        User user = new User("user", USER_ID, null, "user@example.com", null, "en", 0, false, true);
//        User creator = new User("creator", CREATOR_ID, null, "creator@example.com", null, "en", 0, false, true);
//        Session session = new Session(CREATOR_ID, "Test Description", LOCATION, null, SESSION_ID, null, MAX_PLAYERS, 2, GROUP_NAME, false);
//        Mockito.when(requestsDaoMock.findRequest(SESSION_ID, USER_ID)).thenReturn(SESSION_ID);
//        Mockito.when(sessionServiceMock.getSessionCreator(SESSION_ID)).thenReturn(creator);
//        Mockito.when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        Mockito.when(userDaoMock.findById(USER_ID)).thenReturn(Optional.of(user));
//        Mockito.when(sessionServiceMock.getSessionSport(SESSION_ID)).thenReturn(SPORT);
//        Mockito.when(sessionServiceMock.getSessionMaxPlayers(SESSION_ID)).thenReturn(MAX_PLAYERS);
//
//        // Act
//        requestsService.acceptJoin(SESSION_ID, USER_ID);
//
//        // Assert: No exception means success (void method)
//    }
//
//    @Test(expected = SessionRequestNotExistsException.class)
//    public void testAcceptJoinRequestNotFound() {
//        // Arrange
//        Mockito.when(requestsDaoMock.findRequest(SESSION_ID, USER_ID)).thenReturn(null);
//
//        // Act
//        requestsService.acceptJoin(SESSION_ID, USER_ID);
//    }
//
//    @Test(expected = IllegalArgumentException.class)
//    public void testAcceptJoinUserNotFound() {
//        // Arrange
//        User creator = new User("creator", CREATOR_ID, null, "creator@example.com", null, "en", 0, false, true);
//        Session session = new Session(CREATOR_ID, "Test Description", "Test Location", null, SESSION_ID, null, 10, 2, "Test Group", false);
//
//        Mockito.when(requestsDaoMock.findRequest(SESSION_ID, USER_ID)).thenReturn(SESSION_ID);
//        Mockito.when(sessionServiceMock.getSessionCreator(SESSION_ID)).thenReturn(creator);
//        Mockito.when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        Mockito.when(userDaoMock.findById(USER_ID)).thenReturn(Optional.empty());
//
//        // Act
//        requestsService.acceptJoin(SESSION_ID, USER_ID);
//    }
//
//    @Test
//    public void testRejectJoinSuccess() {
//        // Act
//        requestsService.rejectJoin(SESSION_ID, USER_ID);
//
//        // Assert: No exception means success (void method)
//    }
//
//    @Test
//    public void testGetRequests() {
//        // Arrange
//        List<User> expectedRequests = List.of(new User("user1", UUID.randomUUID(), null, "user1@example.com", null, "en", 0, false, true));
//        Mockito.when(requestsDaoMock.getRequests(SESSION_ID)).thenReturn(expectedRequests);
//
//        // Act
//        List<User> result = requestsService.getRequests(SESSION_ID);
//
//        // Assert
//        assertEquals(expectedRequests, result);
//    }
//
//    @Test
//    public void testFindRequestSuccess() {
//        // Arrange
//        Mockito.when(requestsDaoMock.findRequest(SESSION_ID, USER_ID)).thenReturn(SESSION_ID);
//
//        // Act
//        Long result = requestsService.findRequest(SESSION_ID, USER_ID);
//
//        // Assert
//        assertEquals(SESSION_ID, result.longValue());
//    }
//
//    @Test
//    public void testFindRequestNotFound() {
//        // Arrange
//        Mockito.when(requestsDaoMock.findRequest(SESSION_ID, USER_ID)).thenReturn(null);
//
//        // Act
//        Long result = requestsService.findRequest(SESSION_ID, USER_ID);
//
//        // Assert
//        assertNull(result);
//    }
//
//    @Test
//    public void testGetUserPendingSessionsIDs() {
//        // Arrange
//        List<Long> expectedSessions = List.of(SESSION_ID);
//        Mockito.when(requestsDaoMock.getUserPendingSessionRequests(USER_ID)).thenReturn(expectedSessions);
//
//        // Act
//        List<Long> result = requestsService.getUserPendingSessionsIDs(USER_ID);
//
//        // Assert
//        assertEquals(expectedSessions, result);
//    }
//}
//package ar.edu.itba.paw.services;
//
//import ar.edu.itba.paw.interfaces.MailService;
//import ar.edu.itba.paw.interfaces.SessionService;
//import ar.edu.itba.paw.interfaces.UserService;
//import ar.edu.itba.paw.interfaces.exceptions.conflict.ParticipantLimitExceededException;
//import ar.edu.itba.paw.interfaces.exceptions.notfound.EventNotFoundException;
//import ar.edu.itba.paw.interfaces.exceptions.notfound.SessionNotFoundException;
//import ar.edu.itba.paw.models.*;
//import ar.edu.itba.paw.models.event.*;
//import ar.edu.itba.paw.models.session.Session;
//import ar.edu.itba.paw.models.session.SessionFootballStats;
//import ar.edu.itba.paw.persistenceinterface.EventsDao;
//import ar.edu.itba.paw.persistenceinterface.SessionDao;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.MockitoJUnitRunner;
//
//import java.sql.Timestamp;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.util.*;
//
//import static org.junit.Assert.*;
//import static org.mockito.ArgumentMatchers.*;
//import static org.mockito.Mockito.*;
//
//@RunWith(MockitoJUnitRunner.class)
//public class EventsServiceImplTest {
//
//    @InjectMocks
//    private EventsServiceImpl eventsService;
//
//    @Mock
//    private EventsDao eventsDaoMock;
//
//    @Mock
//    private SessionService sessionServiceMock;
//
//    @Mock
//    private UserService userServiceMock;
//
//    @Mock
//    private MailService mailServiceMock;
//
//    @Mock
//    private SessionDao sessionDaoMock;
//
//    private static final long EVENT_ID = 1L;
//    private static final Long SESSION_ID = 1L;
//    private static final UUID USER_ID = UUID.randomUUID();
//    private static final UUID CREATOR_ID = UUID.randomUUID();
//    private static final String LOCATION = "Test Location";
//    private static final int MAX_PARTICIPANTS = 10;
//    private static final Timestamp EVENT_DATE = new Timestamp(System.currentTimeMillis());
//    private static final LocalDateTime SCHEDULED_AT = LocalDateTime.now();
//    private static final String GROUP_NAME = "Test Group";
//    private static final Sports SPORT = Sports.FOOTBALL;
//
//    // Helper to build a Session with preset ID and creator
//    private Session buildSession() {
//        User creator = new User("creator@example.com", "pw", "John", "Doe", "en", false, true);
//        creator.setuId(CREATOR_ID);
//        Session session = new Session(
//                SPORT,
//                creator,
//                "Test Description",
//                "Test Location",
//                LocalDate.now(),
//                MAX_PARTICIPANTS,
//                GROUP_NAME,
//                false
//        );
//        session.setsId(SESSION_ID);
//        return session;
//    }
//
//    // Helper for stats tests
//    private static List<UserWithEventStats<? extends EventStat>> getUserWithStats(UUID userId1, UUID userId2, long eventId) {
//        User user1 = new User(userId1);
//        User user2 = new User(userId2);
//        FootballEventStat stat1 = new FootballEventStat(eventId, userId1, 2, 1, 1, "yellow", 90);
//        FootballEventStat stat2 = new FootballEventStat(eventId, userId2, 1, 0, 2, null, 90);
//        return List.of(new UserWithEventStats<>(user1, stat1), new UserWithEventStats<>(user2, stat2));
//    }
//
//    private static List<UserWithEventStats<? extends EventStat>> getTennisUserWithStats(UUID userId1, UUID userId2, long eventId) {
//        User user1 = new User(userId1);
//        User user2 = new User(userId2);
//        TennisEventStat stat1 = new TennisEventStat(eventId, userId1, 6, 6, null, null, null, 3, 2, 1);
//        TennisEventStat stat2 = new TennisEventStat(eventId, userId2, 4, 2, null, null, null, 1, 4, 2);
//        return List.of(new UserWithEventStats<>(user1, stat1), new UserWithEventStats<>(user2, stat2));
//    }
//
//    @Test
//    public void testGetEventsJoinedByUserSuccess() {
//        when(sessionServiceMock.isUserJoinedInSession(USER_ID, SESSION_ID)).thenReturn(true);
//        Map<Long,Boolean> map = Map.of(EVENT_ID,true);
//        when(eventsDaoMock.getEventsJoinedByUserInSession(SESSION_ID, USER_ID)).thenReturn(map);
//        var res = eventsService.getEventsJoinedByUser(SESSION_ID, USER_ID);
//        assertEquals(map, res);
//    }
//
//    @Test
//    public void testGetEventsJoinedByUserNotJoined() {
//        when(sessionServiceMock.isUserJoinedInSession(USER_ID, SESSION_ID)).thenReturn(false);
//        var res = eventsService.getEventsJoinedByUser(SESSION_ID, USER_ID);
//        assertTrue(res.isEmpty());
//    }
//
//    @Test
//    public void testFindEventsBySessionIdSuccess() {
//        when(eventsDaoMock.findEventsBySessionId(SESSION_ID, 1, MAX_PARTICIPANTS))
//                .thenReturn(List.of(new Events(EVENT_ID)));
//        var res = eventsService.findEventsBySessionId(SESSION_ID, 1, MAX_PARTICIPANTS);
//        assertEquals(EVENT_ID, res.get(0).getEvId());
//    }
//
//    @Test
//    public void testFindEventsBySessionIdInvalidPage() {
//        when(eventsDaoMock.findEventsBySessionId(SESSION_ID, 0, MAX_PARTICIPANTS))
//                .thenReturn(List.of(new Events(EVENT_ID)));
//        var res = eventsService.findEventsBySessionId(SESSION_ID, 0, MAX_PARTICIPANTS);
//        assertEquals(EVENT_ID, res.get(0).getEvId());
//    }
//
//    @Test
//    public void testGetUpcomingEventsByUserIdSuccess() {
//        when(eventsDaoMock.getUpcomingEventsByUserId(USER_ID, 1, 5))
//                .thenReturn(List.of(new Events(EVENT_ID)));
//        var res = eventsService.getUpcomingEventsByUserId(USER_ID, 1, 5);
//        assertEquals(EVENT_ID, res.get(0).getEvId());
//    }
//
//    @Test
//    public void testGetPastEventsByUserIdSuccess() {
//        when(eventsDaoMock.getPastEventsByUserId(USER_ID, 1, 5))
//                .thenReturn(List.of(new Events(EVENT_ID)));
//        var res = eventsService.getPastEventsByUserId(USER_ID, 1, 5);
//        assertEquals(EVENT_ID, res.get(0).getEvId());
//    }
//
//    @Test
//    public void testGetUploadedEventsByUserIdSuccess() {
//        when(eventsDaoMock.getUploadedEventsByUserId(USER_ID, 1, 5))
//                .thenReturn(List.of(new Events(EVENT_ID)));
//        var res = eventsService.getUploadedEventsByUserId(USER_ID, 1, 5);
//        assertEquals(EVENT_ID, res.get(0).getEvId());
//    }
//
//    @Test(expected = NoSuchElementException.class)
//    public void testCreateEventsDaoReturnsEmpty() {
//        Session session = buildSession();
//        when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        when(eventsDaoMock.createEvents(eq(SESSION_ID), any(LocalDateTime.class), eq(LOCATION), eq(MAX_PARTICIPANTS), eq(0), eq(0L)))
//                .thenReturn(Optional.empty());
//        eventsService.createEvents(SESSION_ID, USER_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0);
//    }
//
//    @Test
//    public void testIsInEventTrue() {
//        Session session = buildSession();
//        when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        when(eventsDaoMock.isInEvent(EVENT_ID, USER_ID, SPORT)).thenReturn(true);
//        assertTrue(eventsService.isInEvent(EVENT_ID, USER_ID, SESSION_ID));
//    }
//
//    @Test
//    public void testIsInEventFalse() {
//        Session session = buildSession();
//        when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        when(eventsDaoMock.isInEvent(EVENT_ID, USER_ID, SPORT)).thenReturn(false);
//        assertFalse(eventsService.isInEvent(EVENT_ID, USER_ID, SESSION_ID));
//    }
//
//    @Test
//    public void testGetEventLocationSuccess() {
//        when(eventsDaoMock.getEventLocation(EVENT_ID)).thenReturn(LOCATION);
//        assertEquals(LOCATION, eventsService.getEventLocation(EVENT_ID));
//    }
//
//    @Test(expected = EventNotFoundException.class)
//    public void testGetEventLocationNotFound() {
//        when(eventsDaoMock.getEventLocation(EVENT_ID)).thenReturn(null);
//        eventsService.getEventLocation(EVENT_ID);
//    }
//
//    @Test
//    public void testIsValidEventTrue() {
//        Session session = buildSession();
//        Map<Integer,List<User>> teams = Map.of(1,List.of(new User(UUID.randomUUID())),
//                2,List.of(new User(UUID.randomUUID())));
//        when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        when(eventsDaoMock.getTeams(EVENT_ID, SPORT)).thenReturn(teams);
//        assertTrue(eventsService.isValidEvent(EVENT_ID, SESSION_ID));
//    }
//
//    @Test
//    public void testIsValidEventFalse() {
//        Session session = buildSession();
//        Map<Integer,List<User>> teams = Map.of(1,List.of(new User(UUID.randomUUID())));
//        when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        when(eventsDaoMock.getTeams(EVENT_ID, SPORT)).thenReturn(teams);
//        assertFalse(eventsService.isValidEvent(EVENT_ID, SESSION_ID));
//    }
//
//    @Test(expected = SessionNotFoundException.class)
//    public void testIsValidEventSessionNotFound() {
//        when(sessionServiceMock.findSessionById(SESSION_ID))
//                .thenThrow(new SessionNotFoundException("Session not found"));
//        eventsService.isValidEvent(EVENT_ID, SESSION_ID);
//    }
//
//    @Test
//    public void testAddUserToEventSuccess() {
//        Events event = new Events(EVENT_ID);
//        event.setMaxParticipants(2);
//        when(eventsDaoMock.isInEvent(EVENT_ID, USER_ID, SPORT)).thenReturn(false);
//        when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
//        eventsService.addUserToEvent(EVENT_ID, USER_ID, SPORT);
//    }
//
//    @Test(expected = ParticipantLimitExceededException.class)
//    public void testAddUserToEventLimitExceeded() {
//        Events event = new Events(EVENT_ID);
//        event.setMaxParticipants(1);
//        when(eventsDaoMock.isInEvent(EVENT_ID, USER_ID, SPORT)).thenReturn(false);
//        when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
//        when(eventsDaoMock.countParticipants(EVENT_ID)).thenReturn(1);
//        eventsService.addUserToEvent(EVENT_ID, USER_ID, SPORT);
//    }
//
//    @Test
//    public void testAddUserToEventAlreadyInEvent() {
//        when(eventsDaoMock.isInEvent(EVENT_ID, USER_ID, SPORT)).thenReturn(true);
//        eventsService.addUserToEvent(EVENT_ID, USER_ID, SPORT);
//    }
//
//    @Test
//    public void testDeleteSessionCascadesStatsAndJoins() {
//        // This test belongs to SessionService, skipped here
//    }
//
//    @Test
//    public void testGetEventStatsWithUserSuccess() {
//        Session session = buildSession();
//        var stats = getUserWithStats(USER_ID, UUID.randomUUID(), EVENT_ID);
//        when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        when(eventsDaoMock.getEventUsersWithStats(EVENT_ID, SPORT)).thenReturn(stats);
//        var res = eventsService.getEventStatsWithUser(EVENT_ID, SESSION_ID);
//        assertEquals(2, res.size());
//    }
//
//    @Test
//    public void testGetSessionFootballStatsByEventSuccess() {
//        Session session = buildSession();
//        User creator = new User("creator@example.com", "pw", "John", "Doe", "en", false, true);
//        creator.setuId(CREATOR_ID);
//        List<SessionFootballStats> stats = List.of(new SessionFootballStats(1L,1L,90L,0,0,session,creator,3,1,0.75,1));
//        when(eventsDaoMock.getSessionFootballStatsByEvent(EVENT_ID, SESSION_ID)).thenReturn(stats);
//        var res = eventsService.getSessionFootballStatsByEvent(EVENT_ID, SESSION_ID);
//        assertEquals(1, res.size());
//    }
//
//    @Test
//    public void testGetSportEventStatsWithUserSuccess() {
//        var stats = getUserWithStats(USER_ID, UUID.randomUUID(), EVENT_ID);
//        when(eventsDaoMock.getEventUsersWithStats(EVENT_ID, SPORT)).thenReturn(stats);
//        var res = eventsService.getSportEventStatsWithUser(EVENT_ID, SESSION_ID, SPORT);
//        assertEquals(2, res.size());
//    }
//
//    @Test
//    public void testGetFootballEventStatsWithUserSuccess() {
//        var stats = getUserWithStats(USER_ID, UUID.randomUUID(), EVENT_ID);
//        when(eventsDaoMock.getEventUsersWithStats(EVENT_ID, SPORT)).thenReturn(stats);
//        var res = eventsService.getFootballEventStatsWithUser(EVENT_ID, SESSION_ID);
//        assertEquals(2, res.size());
//    }
//
//    @Test
//    public void testGetTennisEventStatsWithUserSuccess() {
//        var stats = getTennisUserWithStats(USER_ID, UUID.randomUUID(), EVENT_ID);
//        when(eventsDaoMock.getEventUsersWithStats(EVENT_ID, Sports.TENNIS)).thenReturn(stats);
//        var res = eventsService.getTennisEventStatsWithUser(EVENT_ID, SESSION_ID);
//        assertEquals(2, res.size());
//    }
//
//    @Test
//    public void testGetTeamsSuccess() {
//        Session session = buildSession();
//        Map<Integer,List<User>> teamsMap = Map.of(1, List.of(new User("u@example.com",USER_ID.toString(),"First","Last","en",false,true)));
//        when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        when(eventsDaoMock.getTeams(EVENT_ID, SPORT)).thenReturn(teamsMap);
//        Teams res = eventsService.getTeams(EVENT_ID, SESSION_ID);
//        assertEquals(1, res.getTeams().get(1).size());
//    }
//}

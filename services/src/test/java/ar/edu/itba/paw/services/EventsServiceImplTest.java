//package ar.edu.itba.paw.services;
//
//import ar.edu.itba.paw.interfaces.MailService;
//import ar.edu.itba.paw.interfaces.SessionService;
//import ar.edu.itba.paw.interfaces.UserService;
//import ar.edu.itba.paw.interfaces.exceptions.*;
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
//import java.time.format.DateTimeFormatter;
//import java.util.*;
//
//import static org.junit.Assert.*;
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
//    private static final Long LOCATION = "Test Location";
//    private static final Long MAX_PARTICIPANTS = 10;
//    private static final LocalDateTime EVENT_DATE = new Timestamp(System.currentTimeMillis());
//    private static final LocalDateTime SCHEDULED_AT = LocalDateTime.now();
//    private static final String GROUP_NAME = "Test Group";
//    private static final Sports SPORT = Sports.FOOTBALL;
//
//    // Helper method to create UserWithEventStats list
//    private static List<UserWithEventStats<? extends EventStat>> getUserWithStats(UUID userId1, UUID userId2, long eventId) {
//        User user1 = new User("user1", userId1, null, null, null, null, 0L, false, true);
//        User user2 = new User("user2", userId2, null, null, null, null, 0L, false, true);
//
//        FootballEventStat stat1 = new FootballEventStat(eventId, userId1, 2, 1, 1, "yellow", 90);
//        FootballEventStat stat2 = new FootballEventStat(eventId, userId2, 1, 0, 2, null, 90);
//
//        return List.of(
//                new UserWithEventStats<>(user1, stat1),
//                new UserWithEventStats<>(user2, stat2)
//        );
//    }
//
//    // Helper method to create Tennis UserWithEventStats list
//    private static List<UserWithEventStats<? extends EventStat>> getTennisUserWithStats(UUID userId1, UUID userId2, long eventId) {
//        User user1 = new User("user1", userId1, null, null, null, null, 0L, false, true);
//        User user2 = new User("user2", userId2, null, null, null, null, 0L, false, true);
//
//        TennisEventStat stat1 = new TennisEventStat(eventId, userId1, 6, 6, null, null, null, 3, 2, 1);
//        TennisEventStat stat2 = new TennisEventStat(eventId, userId2, 4, 2, null, null, null, 1, 4, 2);
//
//        return List.of(
//                new UserWithEventStats<>(user1, stat1),
//                new UserWithEventStats<>(user2, stat2)
//        );
//    }
//
//    // Test getEventsJoinedByUserInSession
//    @Test
//    public void testGetEventsJoinedByUserSuccess() {
//        // Arrange
//        Map<Long, Boolean> events = new HashMap<>();
//        events.put(EVENT_ID, true);
//        when(sessionServiceMock.isUserJoinedInSession(USER_ID, SESSION_ID)).thenReturn(true);
//        when(eventsDaoMock.getEventsJoinedByUserInSession(SESSION_ID, USER_ID)).thenReturn(events);
//
//        // Act
//        Map<Long, Boolean> result = eventsService.getEventsJoinedByUserInSession(SESSION_ID, USER_ID);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(1, result.size());
//        assertTrue(result.containsKey(EVENT_ID));
//        assertTrue(result.get(EVENT_ID));
//    }
//
//    @Test
//    public void testGetEventsJoinedByUserNotJoined() {
//        // Arrange
//        when(sessionServiceMock.isUserJoinedInSession(USER_ID, SESSION_ID)).thenReturn(false);
//
//        // Act
//        Map<Long, Boolean> result = eventsService.getEventsJoinedByUserInSession(SESSION_ID, USER_ID);
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.isEmpty());
//    }
//
//    // Test findEventsBySessionId
//    @Test
//    public void testFindEventsBySessionIdSuccess() {
//        // Arrange
//        int page = 1, pageSize = 10;
//        List<Events> events = List.of(new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 0, false, false, false));
//        when(eventsDaoMock.findEventsBySessionId(SESSION_ID, 0, pageSize)).thenReturn(events);
//
//        // Act
//        List<Events> result = eventsService.findEventsBySessionId(SESSION_ID, page, pageSize);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(1, result.size());
//        assertEquals(EVENT_ID, result.get(0).getEvId());
//    }
//
//    @Test
//    public void testFindEventsBySessionIdInvalidPage() {
//        // Arrange
//        int page = 0, pageSize = 10;
//        List<Events> events = List.of(new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 0, false, false, false));
//        when(eventsDaoMock.findEventsBySessionId(SESSION_ID, 0, pageSize)).thenReturn(events);
//
//        // Act
//        List<Events> result = eventsService.findEventsBySessionId(SESSION_ID, page, pageSize);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(1, result.size());
//        assertEquals(EVENT_ID, result.get(0).getEvId());
//    }
//
//    // Test getUpcomingEventsByUserId
//    @Test
//    public void testGetUpcomingEventsByUserIdSuccess() {
//        // Arrange
//        int page = 1, pageSize = 10;
//        List<Events> events = List.of(new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 0, false, false, false));
//        when(eventsDaoMock.getUpcomingEventsByUserId(USER_ID, page, pageSize)).thenReturn(events);
//
//        // Act
//        List<Events> result = eventsService.getUpcomingEventsByUserId(USER_ID, page, pageSize);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(1, result.size());
//        assertEquals(EVENT_ID, result.get(0).getEvId());
//    }
//
//    // Test getPastEventsByUserId
//    @Test
//    public void testGetPastEventsByUserIdSuccess() {
//        // Arrange
//        int page = 1, pageSize = 10;
//        List<Events> events = List.of(new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 0, false, false, false));
//        when(eventsDaoMock.getPastEventsByUserId(USER_ID, page, pageSize)).thenReturn(events);
//
//        // Act
//        List<Events> result = eventsService.getPastEventsByUserId(USER_ID, page, pageSize);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(1, result.size());
//        assertEquals(EVENT_ID, result.get(0).getEvId());
//    }
//
//    // Test getUploadedEventsByUserId
//    @Test
//    public void testGetUploadedEventsByUserIdSuccess() {
//        // Arrange
//        int page = 1, pageSize = 10;
//        List<Events> events = List.of(new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 0, false, false, false));
//        when(eventsDaoMock.getUploadedEventsByUserId(USER_ID, page, pageSize)).thenReturn(events);
//
//        // Act
//        List<Events> result = eventsService.getUploadedEventsByUserId(USER_ID, page, pageSize);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(1, result.size());
//        assertEquals(EVENT_ID, result.get(0).getEvId());
//    }
//
//    // Test findEventsBySessionIdAndFinished
//    @Test
//    public void testFindEventsBySessionIdAndFinishedSuccess() {
//        // Arrange
//        int page = 1, pageSize = 10;
//        boolean finished = true;
//        List<Events> events = List.of(new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 0, true, false, false));
//        when(eventsDaoMock.findEventsBySessionIdAndFinished(SESSION_ID, 0, pageSize, finished)).thenReturn(events);
//
//        // Act
//        List<Events> result = eventsService.findEventsBySessionIdAndFinished(SESSION_ID, page, pageSize, finished);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(1, result.size());
//        assertEquals(EVENT_ID, result.get(0).getEvId());
//    }
//
//    // Test createEvents
//    @Test
//    public void testCreateEventsSuccess() {
//        // Arrange
//        Long winner = 0;
//        Session session = new Session(CREATOR_ID, "Test Description", "Test Location", SPORT, SESSION_ID, LocalDate.now(), 10, 2, GROUP_NAME, false);
//        User user = new User("user", USER_ID, null, null, null, "en", 0L, false, true);
//        Events event = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, winner, 0, false, false, false);
//        when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        when(sessionServiceMock.getSesionParticipants(SESSION_ID)).thenReturn(List.of(user));
//        when(userServiceMock.getLanguage(USER_ID)).thenReturn("en");
//        when(eventsDaoMock.createEvents(SESSION_ID, EVENT_DATE, LOCATION, MAX_PARTICIPANTS, winner, 0)).thenReturn(Optional.of(event));
//        when(eventsDaoMock.isInEvent(EVENT_ID, USER_ID, SPORT)).thenReturn(false);
//        when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
//        when(eventsDaoMock.countParticipants(EVENT_ID)).thenReturn(0);
//
//        // Act
//        Events result = eventsService.createEvents(SESSION_ID, USER_ID, EVENT_DATE, LOCATION, MAX_PARTICIPANTS, winner);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(EVENT_ID, result.getEvId());
//    }
//
//    @Test(expected = NoSuchElementException.class)
//    public void testCreateEventsDaoReturnsEmpty() {
//        // Arrange
//        Long winner = 0;
//        Session session = new Session(CREATOR_ID, "Test Description", "Test Location", SPORT, SESSION_ID, LocalDate.now(), 10, 2, GROUP_NAME, false);
//        when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        when(eventsDaoMock.createEvents(SESSION_ID, EVENT_DATE, LOCATION, MAX_PARTICIPANTS, winner, 0)).thenReturn(Optional.empty());
//
//        // Act
//        eventsService.createEvents(SESSION_ID, USER_ID, EVENT_DATE, LOCATION, MAX_PARTICIPANTS, winner);
//    }
//
//    // Test isInEvent
//    @Test
//    public void testIsInEventTrue() {
//        // Arrange
//        Session session = new Session(CREATOR_ID, "Test Description", "Test Location", SPORT, SESSION_ID, LocalDate.now(), 10, 2, GROUP_NAME, false);
//        when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        when(eventsDaoMock.isInEvent(EVENT_ID, USER_ID, SPORT)).thenReturn(true);
//
//        // Act
//        boolean result = eventsService.isInEvent(EVENT_ID, USER_ID, SESSION_ID);
//
//        // Assert
//        assertTrue(result);
//    }
//
//    @Test
//    public void testIsInEventFalse() {
//        // Arrange
//        Session session = new Session(CREATOR_ID, "Test Description", "Test Location", SPORT, SESSION_ID, LocalDate.now(), 10, 2, GROUP_NAME, false);
//        when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        when(eventsDaoMock.isInEvent(EVENT_ID, USER_ID, SPORT)).thenReturn(false);
//
//        // Act
//        boolean result = eventsService.isInEvent(EVENT_ID, USER_ID, SESSION_ID);
//
//        // Assert
//        assertFalse(result);
//    }
//
//    // Test getEventLocation
//    @Test
//    public void testGetEventLocationSuccess() {
//        // Arrange
//        when(eventsDaoMock.getEventLocation(EVENT_ID)).thenReturn(LOCATION);
//
//        // Act
//        Long result = eventsService.getEventLocation(EVENT_ID);
//
//        // Assert
//        assertEquals(LOCATION, result);
//    }
//
//    @Test(expected = EventNotFoundException.class)
//    public void testGetEventLocationNotFound() {
//        // Arrange
//        when(eventsDaoMock.getEventLocation(EVENT_ID)).thenReturn(null);
//
//        // Act
//        eventsService.getEventLocation(EVENT_ID);
//    }
//
//    @Test
//    public void testIsValidEventTrue() {
//        // Arrange
//        Session session = new Session(CREATOR_ID, "Test Description", "Test Location", SPORT, SESSION_ID, LocalDate.now(), 10, 2, GROUP_NAME, false);
//        Map<Integer, List<User>> teams = new HashMap<>();
//        teams.put(1, List.of(new User("user1", UUID.randomUUID(), null, null, null, null, 0L, false, true)));
//        teams.put(2, List.of(new User("user2", UUID.randomUUID(), null, null, null, null, 0L, false, true)));
//        when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        when(eventsDaoMock.getTeams(EVENT_ID, SPORT)).thenReturn(teams);
//
//        // Act
//        boolean result = eventsService.isValidEvent(EVENT_ID, SESSION_ID);
//
//        // Assert
//        assertTrue(result);
//    }
//
//    @Test
//    public void testIsValidEventFalse() {
//        // Arrange
//        Session session = new Session(CREATOR_ID, "Test Description", "Test Location", SPORT, SESSION_ID, LocalDate.now(), 10, 2, GROUP_NAME, false);
//        Map<Integer, List<User>> teams = new HashMap<>();
//        teams.put(1, List.of(new User("user1", UUID.randomUUID(), null, null, null, null, 0L, false, true)));
//        when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        when(eventsDaoMock.getTeams(EVENT_ID, SPORT)).thenReturn(teams);
//
//        // Act
//        boolean result = eventsService.isValidEvent(EVENT_ID, SESSION_ID);
//
//        // Assert
//        assertFalse(result);
//    }
//
//    @Test(expected = SessionNotFoundException.class)
//    public void testIsValidEventSessionNotFound() {
//        // Arrange
//        when(sessionServiceMock.findSessionById(SESSION_ID)).thenThrow(new SessionNotFoundException("Session not found"));
//
//        // Act
//        eventsService.isValidEvent(EVENT_ID, SESSION_ID);
//    }
//
//    @Test
//    public void testAddUserToEventSuccess() {
//        // Arrange
//        Events event = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 0, false, false, false);
//        when(eventsDaoMock.isInEvent(EVENT_ID, USER_ID, SPORT)).thenReturn(false);
//        when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
//        when(eventsDaoMock.countParticipants(EVENT_ID)).thenReturn(1);
//
//        // Act
//        eventsService.addUserToEvent(EVENT_ID, USER_ID, SPORT);
//
//        // Assert: Expect no exception
//    }
//
//    @Test
//    public void testAddUserToEventAlreadyInEvent() {
//        // Arrange
//        when(eventsDaoMock.isInEvent(EVENT_ID, USER_ID, SPORT)).thenReturn(true);
//
//        // Act
//        eventsService.addUserToEvent(EVENT_ID, USER_ID, SPORT);
//
//        // Assert: Expect no exception
//    }
//
//    @Test(expected = EventNotFoundException.class)
//    public void testAddUserToEventNotFound() {
//        // Arrange
//        when(eventsDaoMock.isInEvent(EVENT_ID, USER_ID, SPORT)).thenReturn(false);
//        when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.empty());
//
//        // Act
//        eventsService.addUserToEvent(EVENT_ID, USER_ID, SPORT);
//    }
//
//    @Test(expected = ParticipantLimitExceededException.class)
//    public void testAddUserToEventLimitExceeded() {
//        // Arrange
//        Events event = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, MAX_PARTICIPANTS, false, false, false);
//        when(eventsDaoMock.isInEvent(EVENT_ID, USER_ID, SPORT)).thenReturn(false);
//        when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
//        when(eventsDaoMock.countParticipants(EVENT_ID)).thenReturn(MAX_PARTICIPANTS);
//
//        // Act
//        eventsService.addUserToEvent(EVENT_ID, USER_ID, SPORT);
//    }
//
//    // Test addUserListToEvent
//    @Test
//    public void testAddUserListToEventSuccess() {
//        // Arrange
//        List<UUID> userIds = List.of(USER_ID, UUID.randomUUID());
//        Session session = new Session(CREATOR_ID, "Test Description", "Test Location", SPORT, SESSION_ID, LocalDate.now(), 10, 2, GROUP_NAME, false);
//        Events event = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 0, false, false, false);
//        when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        when(eventsDaoMock.isInEvent(eq(EVENT_ID), any(UUID.class), eq(SPORT))).thenReturn(false);
//        when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
//        when(eventsDaoMock.countParticipants(EVENT_ID)).thenReturn(0);
//
//        // Act
//        eventsService.addUserListToEvent(EVENT_ID, userIds, SESSION_ID);
//
//        // Assert: Expect no exception
//    }
//
//    // Test addParticipantsToEvent
//    @Test
//    public void testAddParticipantsToEventSuccess() {
//        // Arrange
//        List<UUID> userIds = List.of(USER_ID, UUID.randomUUID());
//        Events event = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 0, false, false, false);
//        when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
//        when(eventsDaoMock.isInEvent(eq(EVENT_ID), any(UUID.class), eq(SPORT))).thenReturn(false);
//        when(eventsDaoMock.countParticipants(EVENT_ID)).thenReturn(0);
//
//        // Act
//        eventsService.addParticipantsToEvent(EVENT_ID, userIds, SPORT);
//
//        // Assert: Expect no exception, as success is implied by no throw
//    }
//
//    @Test(expected = EventNotFoundException.class)
//    public void testAddParticipantsToEventNotFound() {
//        // Arrange
//        List<UUID> userIds = List.of(USER_ID);
//        when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.empty());
//
//        // Act
//        eventsService.addParticipantsToEvent(EVENT_ID, userIds, SPORT);
//    }
//
//    @Test(expected = ParticipantLimitExceededException.class)
//    public void testAddParticipantsToEventLimitExceeded() {
//        // Arrange
//        List<UUID> userIds = List.of(USER_ID, UUID.randomUUID());
//        Events event = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, 1, 0, 1, false, false, false);
//        when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
//
//        // Act
//        eventsService.addParticipantsToEvent(EVENT_ID, userIds, SPORT);
//    }
//
//    @Test
//    public void testAddUserToEventWithSessionIdSuccess() {
//        // Arrange
//        Session session = new Session(CREATOR_ID, "Test Description", "Test Location", SPORT, SESSION_ID, LocalDate.now(), 10, 2, GROUP_NAME, false);
//        Events event = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 0, false, false, false);
//        when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        when(eventsDaoMock.isInEvent(EVENT_ID, USER_ID, SPORT)).thenReturn(false);
//        when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
//        when(eventsDaoMock.countParticipants(EVENT_ID)).thenReturn(0);
//
//        // Act
//        eventsService.addUserToEvent(EVENT_ID, SESSION_ID, USER_ID);
//
//        // Assert: Expect no exception
//    }
//
//    // Test saveFootballPlayerStats (single stat)
//    @Test
//    public void testSaveFootballPlayerStatsSuccess() {
//        // Arrange
//        User user = new User("user", USER_ID, null, null, null, "en", 0L, false, true);
//        Events event = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 5, false, false, false);
//        when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
//        when(userServiceMock.findByIdOptional(USER_ID)).thenReturn(Optional.of(user));
//        when(userServiceMock.getLanguage(USER_ID)).thenReturn("en");
//        when(eventsDaoMock.getEventDate(EVENT_ID)).thenReturn(EVENT_DATE);
//
//        // Act
//        eventsService.saveFootballPlayerStats(EVENT_ID, SESSION_ID, USER_ID, 2, 1, 1, "yellow", 90);
//
//        // Assert: Expect no exception
//    }
//
//    @Test(expected = EventNotFoundException.class)
//    public void testSaveFootballPlayerStatsEventNotFound() {
//        // Arrange
//        when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.empty());
//
//        // Act
//        eventsService.saveFootballPlayerStats(EVENT_ID, SESSION_ID, USER_ID, 2, 1, 1, "yellow", 90);
//    }
//
//    @Test
//    public void testSaveFootballPlayerStatsUserNotFound() {
//        // Arrange
//        Events event = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 5, false, false, false);
//        when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
//        when(userServiceMock.findByIdOptional(USER_ID)).thenReturn(Optional.empty());
//
//        // Act
//        eventsService.saveFootballPlayerStats(EVENT_ID, SESSION_ID, USER_ID, 2, 1, 1, "yellow", 90);
//
//        // Assert: Expect no exception
//    }
//
//    // Test saveTennisPlayerStats (list)
//    @Test
//    public void testSaveTennisPlayerStatsListSuccess() {
//        // Arrange
//        List<TennisEventStat> stats = List.of(new TennisEventStat(EVENT_ID, USER_ID, 6, 6, null, null, null, 3, 2, 1));
//        int winTeam = 1;
//        User user = new User("user", USER_ID, null, null, null, "en", 0L, false, true);
//        Events event = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 5, false, true, false);
//        when(userServiceMock.findByIdOptional(USER_ID)).thenReturn(Optional.of(user));
//        when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
//        when(eventsDaoMock.getEventLocation(EVENT_ID)).thenReturn(LOCATION);
//        when(eventsDaoMock.countParticipants(EVENT_ID)).thenReturn(5);
//        when(eventsDaoMock.getEventDate(EVENT_ID)).thenReturn(EVENT_DATE);
//        when(userServiceMock.getLanguage(USER_ID)).thenReturn("en");
//
//        // Act
//        eventsService.saveTennisPlayerStats(EVENT_ID, SESSION_ID, stats, winTeam);
//
//        // Assert: Expect no exception
//    }
//
//    // Test saveTennisPlayerStats (single stat)
//    @Test
//    public void testSaveTennisPlayerStatsSuccess() {
//        // Arrange
//        User user = new User("user", USER_ID, null, null, null, "en", 0L, false, true);
//        Events event = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 5, false, false, false);
//        when(userServiceMock.findByIdOptional(USER_ID)).thenReturn(Optional.of(user));
//        when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
//        when(eventsDaoMock.getEventLocation(EVENT_ID)).thenReturn(LOCATION);
//        when(eventsDaoMock.countParticipants(EVENT_ID)).thenReturn(5);
//        when(eventsDaoMock.getEventDate(EVENT_ID)).thenReturn(EVENT_DATE);
//        when(userServiceMock.getLanguage(USER_ID)).thenReturn("en");
//
//        // Act
//        eventsService.saveTennisPlayerStats(EVENT_ID, SESSION_ID, USER_ID, 3, 6, 6, null, null, null, 2, 1);
//
//        // Assert: Expect no exception
//    }
//
//    @Test(expected = EventNotFoundException.class)
//    public void testSaveTennisPlayerStatsEventNotFound() {
//        // Arrange
//        // 1) Stub de userService para que devuelva un usuario válido
//        User fakeUser = new User("u@example.com", USER_ID, "pw", "First", "Last", "en", 0L, false, true);
//        when(userServiceMock.findByIdOptional(USER_ID)).thenReturn(Optional.of(fakeUser));
//
//        // 2) Stub de eventsDao para que NO encuentre el evento
//        when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.empty());
//
//        // Act
//        eventsService.saveTennisPlayerStats(EVENT_ID, SESSION_ID, USER_ID, 3, 6, 6, null, null, null, 2, 1);
//    }
//
//    @Test
//    public void testSaveTennisPlayerStatsUserNotFound() {
//        // Arrange
//        Events event = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 5, false, false, false);
//        when(userServiceMock.findByIdOptional(USER_ID)).thenReturn(Optional.empty());
//
//        // Act
//        eventsService.saveTennisPlayerStats(EVENT_ID, SESSION_ID, USER_ID, 3, 6, 6, null, null, null, 2, 1);
//
//        // Assert: Expect no exception
//    }
//
//    // Test saveWinningTeam
//    @Test
//    public void testSaveWinningTeamSuccess() {
//        // Arrange
//        int winner = 1;
//
//        // Act
//        eventsService.saveWinningTeam(EVENT_ID, winner);
//
//        // Assert: Expect no exception
//    }
//
//    // Test getEventDetails
//    @Test
//    public void testGetEventDetailsSuccess() {
//        // Arrange
//        Events event = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 0, false, false, false);
//        when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
//
//        // Act
//        Events result = eventsService.getEventDetails(EVENT_ID);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(EVENT_ID, result.getEvId());
//    }
//
//    @Test(expected = EventNotFoundException.class)
//    public void testGetEventDetailsNotFound() {
//        // Arrange
//        when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.empty());
//
//        // Act
//        eventsService.getEventDetails(EVENT_ID);
//    }
//
//    // Test saveTeams
//    @Test
//    public void testSaveTeamsSuccess() {
//        // Arrange
//        Map<Integer, List<UUID>> teams = new HashMap<>();
//        teams.put(1, List.of(USER_ID));
//        teams.put(2, List.of(UUID.randomUUID()));
//        Events event = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 0, true, false, false);
//        Session session = new Session(CREATOR_ID, "Test Description", "Test Location", SPORT, SESSION_ID, LocalDate.now(), 10, 2, GROUP_NAME, false);
//        when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
//
//        // Act
//        eventsService.saveTeams(EVENT_ID, SESSION_ID, teams);
//
//        // Assert: Expect no exception
//    }
//
//    @Test(expected = EventNotFoundException.class)
//    public void testSaveTeamsEventNotFound() {
//        // Arrange
//        Map<Integer, List<UUID>> teams = new HashMap<>();
//
//        Session fakeSession = mock(Session.class);
//        when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(fakeSession);
//        when(fakeSession.getSport()).thenReturn(Sports.FOOTBALL);
//
//        when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.empty());
//
//        eventsService.saveTeams(EVENT_ID, SESSION_ID, teams);
//    }
//
//    // Test getTeams
//    @Test
//    public void testGetTeamsSuccess() {
//        // Arrange
//        Session session = new Session(CREATOR_ID, "Test Description", "Test Location", SPORT, SESSION_ID, LocalDate.now(), 10, 2, GROUP_NAME, false);
//        Map<Integer, List<User>> teamsMap = new HashMap<>();
//        teamsMap.put(1, List.of(new User("user1", USER_ID, null, null, null, null, 0L, false, true)));
//        when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        when(eventsDaoMock.getTeams(EVENT_ID, SPORT)).thenReturn(teamsMap);
//
//        // Act
//        Teams result = eventsService.getTeams(EVENT_ID, SESSION_ID);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(1, result.getTeams().get(1).size());
//        assertEquals(USER_ID, result.getTeams().get(1).getFirst().getuId());
//    }
//
//    // Test getEventStatsWithUser
//    @Test
//    public void testGetEventStatsWithUserSuccess() {
//        // Arrange
//        Session session = new Session(CREATOR_ID, "Test Description", "Test Location", SPORT, SESSION_ID, LocalDate.now(), 10, 2, GROUP_NAME, false);
//        List<UserWithEventStats<? extends EventStat>> stats = getUserWithStats(USER_ID, UUID.randomUUID(), EVENT_ID);
//        when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        when(eventsDaoMock.getEventUsersWithStats(EVENT_ID, SPORT)).thenReturn(stats);
//
//        // Act
//        List<UserWithEventStats<? extends EventStat>> result = eventsService.getEventStatsWithUser(EVENT_ID, SESSION_ID);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(2, result.size());
//        assertEquals(USER_ID, result.get(0).getUser().getuId());
//    }
//
//    // Test getSessionFootballStatsByEvent
//    @Test
//    public void testGetSessionFootballStatsByEventSuccess() {
//        // Arrange
//        UUID userId = UUID.randomUUID();
//        long sessionId = 42L;
//        List<SessionFootballStats> stats = List.of(
//                new SessionFootballStats(2L, 1L, 90L, 0, 0, sessionId, userId, 3, 1, 0.75, 1)
//        );
//        when(eventsDaoMock.getSessionFootballStatsByEvent(EVENT_ID)).thenReturn(stats);
//
//        // Act
//        List<SessionFootballStats> result = eventsService.getSessionFootballStatsByEvent(EVENT_ID);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(1, result.size());
//    }
//
//    // Test getSportEventStatsWithUser
//    @Test
//    public void testGetSportEventStatsWithUserSuccess() {
//        // Arrange
//        List<UserWithEventStats<? extends EventStat>> stats = getUserWithStats(USER_ID, UUID.randomUUID(), EVENT_ID);
//        when(eventsDaoMock.getEventUsersWithStats(EVENT_ID, SPORT)).thenReturn(stats);
//
//        // Act
//        List<UserWithEventStats<FootballEventStat>> result = eventsService.getSportEventStatsWithUser(EVENT_ID, SESSION_ID, SPORT);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(2, result.size());
//        assertEquals(USER_ID, result.getFirst().getUser().getuId());
//    }
//
//    // Test getFootballEventStatsWithUser
//    @Test
//    public void testGetFootballEventStatsWithUserSuccess() {
//        // Arrange
//        List<UserWithEventStats<? extends EventStat>> stats = getUserWithStats(USER_ID, UUID.randomUUID(), EVENT_ID);
//        when(eventsDaoMock.getEventUsersWithStats(EVENT_ID, Sports.FOOTBALL)).thenReturn(stats);
//
//        // Act
//        List<UserWithEventStats<FootballEventStat>> result = eventsService.getFootballEventStatsWithUser(EVENT_ID, SESSION_ID);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(2, result.size());
//        assertEquals(USER_ID, result.get(0).getUser().getuId());
//    }
//
//    // Test getTennisEventStatsWithUser
//    @Test
//    public void testGetTennisEventStatsWithUserSuccess() {
//        // Arrange
//        List<UserWithEventStats<? extends EventStat>> stats = getTennisUserWithStats(USER_ID, UUID.randomUUID(), EVENT_ID);
//        when(eventsDaoMock.getEventUsersWithStats(EVENT_ID, Sports.TENNIS)).thenReturn(stats);
//
//        // Act
//        List<UserWithEventStats<TennisEventStat>> result = eventsService.getTennisEventStatsWithUser(EVENT_ID, SESSION_ID);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(2, result.size());
//        assertEquals(USER_ID, result.getFirst().getUser().getuId());
//    }
//
//    // Test getTeamsWithStats
//    @Test
//    public void testGetTeamsWithStatsSuccess() {
//        // Arrange
//        List<UserWithEventStats<? extends EventStat>> stats = getUserWithStats(USER_ID, UUID.randomUUID(), EVENT_ID);
//        when(eventsDaoMock.getEventUsersWithStats(EVENT_ID, SPORT)).thenReturn(stats);
//
//        // Act
//        TeamsWithStats result = eventsService.getTeamsWithStats(EVENT_ID, SPORT);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(2, result.getTeamsWithStats().size());
//        assertEquals(1, result.getTeam(1).size());
//        assertEquals(1, result.getTeam(2).size());
//        assertEquals(USER_ID, result.getTeam(1).getFirst().getUser().getuId());
//    }
//
//    // Test saveFootballPlayerStats (list)
//    @Test
//    public void testSaveFootballPlayerStatsListSuccess() {
//        // Arrange
//        List<FootballEventStat> stats = List.of(new FootballEventStat(EVENT_ID, USER_ID, 2, 1, 1, "yellow", 90));
//        int winTeam = 1;
//        User user = new User("user", USER_ID, null, null, null, "en", 0L, false, true);
//        Events event = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 5, false, true, false);
//        when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
//        when(userServiceMock.findByIdOptional(USER_ID)).thenReturn(Optional.of(user));
//        when(userServiceMock.getLanguage(USER_ID)).thenReturn("en");
//        when(eventsDaoMock.getEventDate(EVENT_ID)).thenReturn(EVENT_DATE);
//
//        // Act
//        eventsService.saveFootballPlayerStats(EVENT_ID, SESSION_ID, stats, winTeam);
//
//        // Assert: Expect no exception
//    }
//
//    // Test setAlreadyUploaded
//    @Test
//    public void testSetAlreadyUploadedSuccess() {
//        // Arrange
//        // Act
//        eventsService.setAlreadyUploaded(EVENT_ID);
//
//        // Assert: Expect no exception,
//    }
//
//    // Test duplicateEvent
//    @Test
//    public void testDuplicateEventSuccess() {
//        // Arrange
//        Events existingEvent = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 0, false, false, false);
//        Events newEvent = new Events(2L, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 0, false, false, false);
//        Session session = new Session(CREATOR_ID, "Test Description", "Test Location", SPORT, SESSION_ID, LocalDate.now(), 10, 2, GROUP_NAME, false);
//        User user = new User("user", USER_ID, null, null, null, "en", 0L, false, true);
//        when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(existingEvent));
//        when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        when(sessionServiceMock.getSesionParticipants(SESSION_ID)).thenReturn(List.of(user));
//        when(userServiceMock.getLanguage(USER_ID)).thenReturn("en");
//        when(eventsDaoMock.createEvents(SESSION_ID, EVENT_DATE, LOCATION, MAX_PARTICIPANTS, 0, 0)).thenReturn(Optional.of(newEvent));
//        when(eventsDaoMock.isInEvent(2L, USER_ID, SPORT)).thenReturn(false);
//        when(eventsDaoMock.getEvent(2L)).thenReturn(Optional.of(newEvent));
//        when(eventsDaoMock.countParticipants(2L)).thenReturn(0);
//
//        // Act
//        eventsService.duplicateEvent(EVENT_ID, EVENT_DATE, SESSION_ID, USER_ID);
//
//        // Assert: Expect no exception,
//    }
//
//    @Test(expected = EventNotFoundException.class)
//    public void testDuplicateEventNotFound() {
//        // Arrange
//        when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.empty());
//
//        // Act
//        eventsService.duplicateEvent(EVENT_ID, EVENT_DATE, SESSION_ID, USER_ID);
//    }
//
//    // Test editEvent
//    @Test
//    public void testEditEventSuccess() {
//        // Arrange
//        Session session = new Session(CREATOR_ID, "Test Description", "Test Location", SPORT, SESSION_ID, LocalDate.now(), 10, 2, GROUP_NAME, false);
//        User creator = new User("creator", CREATOR_ID, null, null, null, "en", 0L, false, true);
//        User participant = new User("user", USER_ID, null, null, null, "en", 0L, false, true);
//        when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        when(sessionDaoMock.getSessionCreator(SESSION_ID)).thenReturn(Optional.of(creator));
//        when(eventsDaoMock.getEventParticipants(EVENT_ID, SESSION_ID, SPORT)).thenReturn(List.of(participant));
//        when(userServiceMock.getLanguage(USER_ID)).thenReturn("en");
//
//        // Act
//        eventsService.editEvent(EVENT_ID, SESSION_ID, EVENT_DATE, LOCATION, MAX_PARTICIPANTS);
//
//        // Assert: Expect no exception
//    }
//
//    @Test(expected = UserNotFoundException.class)
//    public void testEditEventCreatorNotFound() {
//        // Arrange
//        Session session = new Session(CREATOR_ID, "Test Description", "Test Location", SPORT, SESSION_ID, LocalDate.now(), 10, 2, GROUP_NAME, false);
//        when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        when(sessionDaoMock.getSessionCreator(SESSION_ID)).thenReturn(Optional.empty());
//
//        // Act
//        eventsService.editEvent(EVENT_ID, SESSION_ID, EVENT_DATE, LOCATION, MAX_PARTICIPANTS);
//    }
//
//    // Test cancelEvent
//    @Test
//    public void testCancelEventSuccess() {
//        // Arrange
//        Session session = new Session(CREATOR_ID, "Test Description", "Test Location", SPORT, SESSION_ID, LocalDate.now(), 10, 2, GROUP_NAME, false);
//        User participant = new User("user", USER_ID, null, null, null, "en", 0L, false, true);
//        when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        when(eventsDaoMock.getEventParticipants(EVENT_ID, SESSION_ID, SPORT)).thenReturn(List.of(participant));
//        when(eventsDaoMock.getEventLocation(EVENT_ID)).thenReturn(LOCATION);
//        when(eventsDaoMock.getEventDate(EVENT_ID)).thenReturn(EVENT_DATE);
//        when(userServiceMock.getLanguage(USER_ID)).thenReturn("en");
//
//        // Act
//        eventsService.cancelEvent(SESSION_ID, EVENT_ID);
//
//        // Assert: Expect no exception
//    }
//
//    // Test finishScheduledEvents
//    @Test
//    public void testFinishScheduledEventsSuccess() {
//        // Arrange
//        // Act
//        eventsService.finishScheduledEvents();
//
//        // Assert: Expect no exception
//    }
//
//    // Test finishEvent
//    @Test
//    public void testFinishEventValidSuccess() {
//        // Arrange
//        Session session = new Session(CREATOR_ID, "Test Description", "Test Location", SPORT, SESSION_ID, LocalDate.now(), 10, 2, GROUP_NAME, false);
//        Map<Integer, List<User>> teams = new HashMap<>();
//        teams.put(1, List.of(new User("user1", UUID.randomUUID(), null, null, null, null, 0L, false, true)));
//        teams.put(2, List.of(new User("user2", UUID.randomUUID(), null, null, null, null, 0L, false, true)));
//        when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        when(eventsDaoMock.getTeams(EVENT_ID, SPORT)).thenReturn(teams);
//
//        // Act
//        eventsService.finishEvent(SESSION_ID, EVENT_ID);
//
//        // Assert: Expect no exception
//    }
//
//    @Test
//    public void testFinishEventInvalid() {
//        // Arrange
//        Session session = new Session(CREATOR_ID, "Test Description", "Test Location", SPORT, SESSION_ID, LocalDate.now(), 10, 2, GROUP_NAME, false);
//        Map<Integer, List<User>> teams = new HashMap<>();
//        teams.put(1, List.of(new User("user1", UUID.randomUUID(), null, null, null, null, 0L, false, true)));
//        when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        when(eventsDaoMock.getTeams(EVENT_ID, SPORT)).thenReturn(teams);
//
//        // Act
//        eventsService.finishEvent(SESSION_ID, EVENT_ID);
//
//        // Assert: Expect no exception
//    }
//}
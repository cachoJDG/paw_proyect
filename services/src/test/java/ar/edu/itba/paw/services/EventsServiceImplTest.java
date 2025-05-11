//package ar.edu.itba.paw.services;
//
//import ar.edu.itba.paw.interfaces.SessionService;
//import ar.edu.itba.paw.interfaces.UserService;
//import ar.edu.itba.paw.interfaces.exceptions.EventNotFoundException;
//import ar.edu.itba.paw.interfaces.exceptions.ParticipantLimitExceededException;
//import ar.edu.itba.paw.interfaces.exceptions.SessionNotFoundException;
//import ar.edu.itba.paw.interfaces.exceptions.UserNotFoundException;
//import ar.edu.itba.paw.models.*;
//import ar.edu.itba.paw.persistenceinterface.EventsDao;
//import ar.edu.itba.paw.persistenceinterface.SessionDao;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.Mockito;
//import org.mockito.junit.MockitoJUnitRunner;
//
//import java.sql.Timestamp;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//import java.util.*;
//
//import static org.junit.Assert.*;
//
//@RunWith(MockitoJUnitRunner.class)
//public class EventsServiceImplTest {
//
//    private static final long EVENT_ID = 1L;
//    private static final long SESSION_ID = 1L;
//    private static final UUID USER_ID = UUID.randomUUID();
//    private static final UUID CREATOR_ID = UUID.randomUUID();
//    private static final String LOCATION = "Test Location";
//    private static final int MAX_PARTICIPANTS = 4;
//    private static final String SCHEDULED_AT = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
//    private static final Sports SPORT = Sports.FOOTBALL;
//
//    @InjectMocks
//    private EventsServiceImpl eventsService;
//
//    @Mock
//    private EventsDao eventsDaoMock;
//
//    @Mock
//    private SessionDao sessionDaoMock;
//
//    @Mock
//    private SessionService sessionServiceMock;
//
//    @Mock
//    private UserService userServiceMock;
//
//    // Simple Tests
//
//    @Test
//    public void testGetEventLocationSuccess() {
//        // Arrange
//        Mockito.when(eventsDaoMock.getEventLocation(EVENT_ID)).thenReturn(LOCATION);
//
//        // Act
//        String result = eventsService.getEventLocation(EVENT_ID);
//
//        // Assert
//        assertEquals(LOCATION, result);
//    }
//
//    @Test(expected = EventNotFoundException.class)
//    public void testGetEventLocationNotFound() {
//        // Arrange
//        Mockito.when(eventsDaoMock.getEventLocation(EVENT_ID)).thenReturn(null);
//
//        // Act
//        eventsService.getEventLocation(EVENT_ID);
//    }
//
//    @Test
//    public void testGetPlayersJoined() {
//        // Arrange
//        int expectedCount = 5;
//        Mockito.when(eventsDaoMock.getPlayersJoined(SESSION_ID)).thenReturn(expectedCount);
//
//        // Act
//        int result = eventsService.getPlayersJoined(SESSION_ID);
//
//        // Assert
//        assertEquals(expectedCount, result);
//    }
//
//    @Test
//    public void testIsInEventTrue() {
//        // Arrange
//        Session session = new Session(CREATOR_ID, "Test Description", LOCATION, SPORT, SESSION_ID, LocalDate.now(), MAX_PARTICIPANTS, 2, "Test Group", false);
//        Mockito.when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        Mockito.when(eventsDaoMock.isInEvent(EVENT_ID, USER_ID, SPORT)).thenReturn(true);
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
//        Session session = new Session(CREATOR_ID, "Test Description", LOCATION, SPORT, SESSION_ID, LocalDate.now(), MAX_PARTICIPANTS, 2, "Test Group", false);
//        Mockito.when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        Mockito.when(eventsDaoMock.isInEvent(EVENT_ID, USER_ID, SPORT)).thenReturn(false);
//
//        // Act
//        boolean result = eventsService.isInEvent(EVENT_ID, USER_ID, SESSION_ID);
//
//        // Assert
//        assertFalse(result);
//    }
//
//    @Test
//    public void testGetEventsJoinedByUserWhenJoined() {
//        // Arrange
//        Map<Long, Boolean> expectedEvents = new HashMap<>();
//        expectedEvents.put(EVENT_ID, true);
//        Mockito.when(sessionServiceMock.isUserJoinedInSession(USER_ID, SESSION_ID)).thenReturn(true);
//        Mockito.when(eventsDaoMock.getEventsJoinedByUser(SESSION_ID, USER_ID)).thenReturn(expectedEvents);
//
//        // Act
//        Map<Long, Boolean> result = eventsService.getEventsJoinedByUser(SESSION_ID, USER_ID);
//
//        // Assert
//        assertEquals(expectedEvents, result);
//    }
//
//    @Test
//    public void testGetEventsJoinedByUserWhenNotJoined() {
//        // Arrange
//        Mockito.when(sessionServiceMock.isUserJoinedInSession(USER_ID, SESSION_ID)).thenReturn(false);
//
//        // Act
//        Map<Long, Boolean> result = eventsService.getEventsJoinedByUser(SESSION_ID, USER_ID);
//
//        // Assert
//        assertTrue(result.isEmpty());
//    }
//
//    @Test
//    public void testFindEventsBySessionId() {
//        // Arrange
//        int page = 1;
//        int pageSize = 10;
//        List<Events> expectedEvents = List.of(new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 2, false, false, false));
//        Mockito.when(eventsDaoMock.findEventsBySessionId(SESSION_ID, 0, pageSize)).thenReturn(expectedEvents);
//
//        // Act
//        List<Events> result = eventsService.findEventsBySessionId(SESSION_ID, page, pageSize);
//
//        // Assert
//        assertEquals(expectedEvents, result);
//    }
//
//    @Test
//    public void testGetUpcomingEventsByUserId() {
//        // Arrange
//        int page = 1;
//        int pageSize = 10;
//        List<Events> expectedEvents = List.of(new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 2, false, false, false));
//        Mockito.when(eventsDaoMock.getUpcomingEventsByUserId(USER_ID, page, pageSize)).thenReturn(expectedEvents);
//
//        // Act
//        List<Events> result = eventsService.getUpcomingEventsByUserId(USER_ID, page, pageSize);
//
//        // Assert
//        assertEquals(expectedEvents, result);
//    }
//
//    @Test
//    public void testGetPastEventsByUserId() {
//        // Arrange
//        int page = 1;
//        int pageSize = 10;
//        List<Events> expectedEvents = List.of(new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 2, false, false, false));
//        Mockito.when(eventsDaoMock.getPastEventsByUserId(USER_ID, page, pageSize)).thenReturn(expectedEvents);
//
//        // Act
//        List<Events> result = eventsService.getPastEventsByUserId(USER_ID, page, pageSize);
//
//        // Assert
//        assertEquals(expectedEvents, result);
//    }
//
//    @Test
//    public void testGetUploadedEventsByUserId() {
//        // Arrange
//        int page = 1;
//        int pageSize = 10;
//        List<Events> expectedEvents = List.of(new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 2, false, false, false));
//        Mockito.when(eventsDaoMock.getUploadedEventsByUserId(USER_ID, page, pageSize)).thenReturn(expectedEvents);
//
//        // Act
//        List<Events> result = eventsService.getUploadedEventsByUserId(USER_ID, page, pageSize);
//
//        // Assert
//        assertEquals(expectedEvents, result);
//    }
//
//    @Test
//    public void testFindEventsBySessionIdAndFinished() {
//        // Arrange
//        int page = 1;
//        int pageSize = 10;
//        boolean finished = true;
//        List<Events> expectedEvents = List.of(new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 2, true, false, false));
//        Mockito.when(eventsDaoMock.findEventsBySessionIdAndFinished(SESSION_ID, 0, pageSize, finished)).thenReturn(expectedEvents);
//
//        // Act
//        List<Events> result = eventsService.findEventsBySessionIdAndFinished(SESSION_ID, page, pageSize, finished);
//
//        // Assert
//        assertEquals(expectedEvents, result);
//    }
//
//    @Test
//    public void testGetEventDetailsSuccess() {
//        // Arrange
//        Events event = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 2, false, false, false);
//        Mockito.when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
//
//        // Act
//        Events result = eventsService.getEventDetails(EVENT_ID);
//
//        // Assert
//        assertEquals(event, result);
//    }
//
//    @Test(expected = EventNotFoundException.class)
//    public void testGetEventDetailsNotFound() {
//        // Arrange
//        Mockito.when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.empty());
//
//        // Act
//        eventsService.getEventDetails(EVENT_ID);
//    }
//
////    @Test
////    public void testGetTeams() {
////        // Arrange
////        Session session = new Session(CREATOR_ID, "Test Description", LOCATION, SPORT, SESSION_ID, LocalDate.now(), MAX_PARTICIPANTS, 2, "Test Group", false);
////        Map<Integer, List<User>> teamsMap = new HashMap<>();
////        teamsMap.put(1, List.of(new User("user1", UUID.randomUUID(), null, null, null, "en", 0, false, true)));
////        teamsMap.put(2, List.of(new User("user2", UUID.randomUUID(), null, null, null, "en", 0, false, true)));
////        Teams expectedTeams = new Teams(teamsMap);
////        Mockito.when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
////        Mockito.when(eventsDaoMock.getTeams(EVENT_ID, SPORT)).thenReturn(teamsMap);
////
////        // Act
////        Teams result = eventsService.getTeams(EVENT_ID, SESSION_ID);
////
////        // Assert
////        assertEquals(expectedTeams.getTeamsWithStats(), result.getTeamsWithStats());
////    }
//
//    @Test
//    public void testGetEventStatsWithUser() {
//        // Arrange
//        Session session = new Session(CREATOR_ID, "Test Description", LOCATION, SPORT, SESSION_ID, LocalDate.now(), MAX_PARTICIPANTS, 2, "Test Group", false);
//        List<UserWithStats<? extends EventStat>> expectedStats = List.of(
//                new UserWithStats<>(new User("user1", UUID.randomUUID(), null, null, null, "en", 0, false, true),
//                        new FootballEventStat(EVENT_ID, UUID.randomUUID(), 2, 1, 1, "yellow", 90)));
//        Mockito.when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        Mockito.when(eventsDaoMock.getEventUsersWithStats(EVENT_ID, SPORT)).thenReturn(expectedStats);
//
//        // Act
//        List<UserWithStats<? extends EventStat>> result = eventsService.getEventStatsWithUser(EVENT_ID, SESSION_ID);
//
//        // Assert
//        assertEquals(expectedStats, result);
//    }
//
////    @Test
////    public void testGetSessionFootballStatsByEvent() {
////        // Arrange
////        List<SessionFootballStats> expectedStats = List.of(new SessionFootballStats());
////        Mockito.when(eventsDaoMock.getSessionFootballStatsByEvent(EVENT_ID)).thenReturn(expectedStats);
////
////        // Act
////        List<SessionFootballStats> result = eventsService.getSessionFootballStatsByEvent(EVENT_ID);
////
////        // Assert
////        assertEquals(expectedStats, result);
////    }
//
//    @Test
//    public void testGetTennisData() {
//        // Arrange
//        List<TennisEventStat> expectedStats = List.of(new TennisEventStat(EVENT_ID, USER_ID, 6, 6, null, null, null, 3, 2, 1));
//        Mockito.when(eventsDaoMock.getTennisInfo(EVENT_ID)).thenReturn(expectedStats);
//
//        // Act
//        List<TennisEventStat> result = eventsService.getTennisData(EVENT_ID);
//
//        // Assert
//        assertEquals(expectedStats, result);
//    }
//
//    @Test
//    public void testGetSportEventStatsWithUser() {
//        // Arrange
//        Session session = new Session(CREATOR_ID, "Test Description", LOCATION, Sports.FOOTBALL, SESSION_ID, LocalDate.now(), MAX_PARTICIPANTS, 2, "Test Group", false);
//        UUID userId1 = UUID.randomUUID();
//        UUID userId2 = UUID.randomUUID();
//        List<UserWithStats<? extends EventStat>> allStats = List.of(
//                new UserWithStats<>(new User("user1", userId1, null, null, null, "en", 0, false, true),
//                        new FootballEventStat(EVENT_ID, userId1, 2, 1, 1, "yellow", 90)),
//                new UserWithStats<>(new User("user2", userId2, null, null, null, "en", 0, false, true),
//                        new FootballEventStat(EVENT_ID, userId2, 1, 2, 2, null, 80))
//        );
//        Mockito.when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        Mockito.when(eventsDaoMock.getEventUsersWithStats(EVENT_ID, Sports.FOOTBALL)).thenReturn(allStats);
//
//        // Act
//        List<UserWithStats<FootballEventStat>> result = eventsService.getSportEventStatsWithUser(EVENT_ID, SESSION_ID, Sports.FOOTBALL);
//
//        // Assert
//        assertEquals(2, result.size());
//        assertEquals(userId1, result.get(0).getUser().getU_id());
//        assertEquals(2, result.get(0).getEvent().getGoals());
//        assertEquals(userId2, result.get(1).getUser().getU_id());
//        assertEquals(1, result.get(1).getEvent().getGoals());
//    }
//
//    @Test
//    public void testGetFootballEventStatsWithUser() {
//        // Arrange
//        Session session = new Session(CREATOR_ID, "Test Description", LOCATION, Sports.FOOTBALL, SESSION_ID, LocalDate.now(), MAX_PARTICIPANTS, 2, "Test Group", false);
//        List<UserWithStats<? extends EventStat>> allStats = List.of(
//                new UserWithStats<>(new User("user1", UUID.randomUUID(), null, null, null, "en", 0, false, true),
//                        new FootballEventStat(EVENT_ID, UUID.randomUUID(), 2, 1, 1, "yellow", 90)));
//        Mockito.when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        Mockito.when(eventsDaoMock.getEventUsersWithStats(EVENT_ID, Sports.FOOTBALL)).thenReturn(allStats);
//
//        // Act
//        List<UserWithStats<FootballEventStat>> result = eventsService.getFootballEventStatsWithUser(EVENT_ID, SESSION_ID);
//
//        // Assert
//        assertEquals(1, result.size());
//    }
//
//    @Test
//    public void testGetTennisEventStatsWithUser() {
//        // Arrange
//        Session session = new Session(CREATOR_ID, "Test Description", LOCATION, Sports.TENNIS, SESSION_ID, LocalDate.now(), MAX_PARTICIPANTS, 2, "Test Group", false);
//        List<UserWithStats<? extends EventStat>> allStats = List.of(
//                new UserWithStats<>(new User("user1", UUID.randomUUID(), null, null, null, "en", 0, false, true),
//                        new TennisEventStat(EVENT_ID, UUID.randomUUID(), 6, 6, null, null, null, 3, 2, 1)));
//        Mockito.when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        Mockito.when(eventsDaoMock.getEventUsersWithStats(EVENT_ID, Sports.TENNIS)).thenReturn(allStats);
//
//        // Act
//        List<UserWithStats<TennisEventStat>> result = eventsService.getTennisEventStatsWithUser(EVENT_ID, SESSION_ID);
//
//        // Assert
//        assertEquals(1, result.size());
//    }
//
//    @Test
//    public void testGetTeamsWithStats() {
//        // Arrange
//        UUID userId1 = UUID.randomUUID();
//        UUID userId2 = UUID.randomUUID();
//        List<UserWithStats<? extends EventStat>> stats = getUserWithStats(userId1, userId2, EVENT_ID);
//        Mockito.when(eventsDaoMock.getEventUsersWithStats(EVENT_ID, Sports.FOOTBALL)).thenReturn(stats);
//
//        // Act
//        TeamsWithStats result = eventsService.getTeamsWithStats(EVENT_ID, Sports.FOOTBALL);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(2, result.getTeamsWithStats().size());
//        assertTrue(result.getTeamsWithStats().containsKey(1));
//        assertTrue(result.getTeamsWithStats().containsKey(2));
//        assertEquals(1, result.getTeam(1).size());
//        assertEquals(1, result.getTeam(2).size());
//        assertEquals(userId1, result.getTeam(1).get(0).getUser().getU_id());
//        assertEquals(userId2, result.getTeam(2).get(0).getUser().getU_id());
//    }
//
//    @Test
//    public void testGetTeamsWithStatsWithSessionId() {
//        // Arrange
//        Session session = new Session(CREATOR_ID, "Test Description", LOCATION, Sports.FOOTBALL, SESSION_ID, LocalDate.now(), MAX_PARTICIPANTS, 2, "Test Group", false);
//        UUID userId1 = UUID.randomUUID();
//        UUID userId2 = UUID.randomUUID();
//        List<UserWithStats<? extends EventStat>> stats = getUserWithStats(userId1, userId2, EVENT_ID);
//        Mockito.when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        Mockito.when(eventsDaoMock.getEventUsersWithStats(EVENT_ID, Sports.FOOTBALL)).thenReturn(stats);
//
//        // Act
//        TeamsWithStats result = eventsService.getTeamsWithStats(EVENT_ID, SESSION_ID);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(2, result.getTeamsWithStats().size());
//        assertTrue(result.getTeamsWithStats().containsKey(1));
//        assertTrue(result.getTeamsWithStats().containsKey(2));
//    }
//
//    // Complex Tests
//
//    @Test
//    public void testIsValidEventTrue() {
//        // Arrange
//        Session session = new Session(CREATOR_ID, "Test Description", LOCATION, SPORT, SESSION_ID, LocalDate.now(), MAX_PARTICIPANTS, 2, "Test Group", false);
//        Map<Integer, List<User>> teams = new HashMap<>();
//        teams.put(1, List.of(new User("user1", UUID.randomUUID(), null, null, null, "en", 0, false, true)));
//        teams.put(2, List.of(new User("user2", UUID.randomUUID(), null, null, null, "en", 0, false, true)));
//        Mockito.when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        Mockito.when(eventsDaoMock.getTeams(EVENT_ID, SPORT)).thenReturn(teams);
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
//        Session session = new Session(CREATOR_ID, "Test Description", LOCATION, SPORT, SESSION_ID, LocalDate.now(), MAX_PARTICIPANTS, 2, "Test Group", false);
//        Map<Integer, List<User>> teams = new HashMap<>();
//        teams.put(1, List.of(new User("user1", UUID.randomUUID(), null, null, null, "en", 0, false, true),
//                new User("user2", UUID.randomUUID(), null, null, null, "en", 0, false, true)));
//        teams.put(2, Collections.emptyList());
//        Mockito.when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        Mockito.when(eventsDaoMock.getTeams(EVENT_ID, SPORT)).thenReturn(teams);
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
//        Mockito.when(sessionServiceMock.findSessionById(SESSION_ID)).thenThrow(new SessionNotFoundException("Session not found"));
//
//        // Act
//        eventsService.isValidEvent(EVENT_ID, SESSION_ID);
//    }
//
//    @Test
//    public void testAddUserToEventSuccess() {
//        // Arrange
//        Events event = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 1, false, false, false);
//        Mockito.when(eventsDaoMock.isInEvent(EVENT_ID, USER_ID)).thenReturn(false);
//        Mockito.when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
//        Mockito.when(eventsDaoMock.countParticipants(EVENT_ID)).thenReturn(1);
//
//        // Act
//        eventsService.addUserToEvent(EVENT_ID, USER_ID, SPORT);
//
//        // Assert: No exception means success (void method)
//    }
//
//    @Test(expected = EventNotFoundException.class)
//    public void testAddUserToEventNotFound() {
//        // Arrange
//        Mockito.when(eventsDaoMock.isInEvent(EVENT_ID, USER_ID)).thenReturn(false);
//        Mockito.when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.empty());
//
//        // Act
//        eventsService.addUserToEvent(EVENT_ID, USER_ID, SPORT);
//    }
//
//    @Test(expected = ParticipantLimitExceededException.class)
//    public void testAddUserToEventLimitExceeded() {
//        // Arrange
//        Events event = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, MAX_PARTICIPANTS, false, false, false);
//        Mockito.when(eventsDaoMock.isInEvent(EVENT_ID, USER_ID)).thenReturn(false);
//        Mockito.when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
//        Mockito.when(eventsDaoMock.countParticipants(EVENT_ID)).thenReturn(MAX_PARTICIPANTS);
//
//        // Act
//        eventsService.addUserToEvent(EVENT_ID, USER_ID, SPORT);
//    }
//
//    @Test
//    public void testAddUserListToEventSuccess() {
//        // Arrange
//        List<UUID> userIds = List.of(USER_ID, UUID.randomUUID());
//        Events event = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 1, false, false, false);
//        Mockito.when(eventsDaoMock.isInEvent(EVENT_ID, Mockito.any(UUID.class))).thenReturn(false);
//        Mockito.when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
//        Mockito.when(eventsDaoMock.countParticipants(EVENT_ID)).thenReturn(1);
//
//        // Act
//        eventsService.addUserListToEvent(EVENT_ID, userIds, SPORT);
//
//        // Assert: No exception means success (void method)
//    }
//
//    @Test
//    public void testAddParticipantsToEventSuccess() {
//        // Arrange
//        List<UUID> userIds = List.of(USER_ID, UUID.randomUUID());
//        Events event = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 1, false, false, false);
//        Mockito.when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
//        Mockito.when(eventsDaoMock.isInEvent(EVENT_ID, Mockito.any(UUID.class))).thenReturn(false);
//        Mockito.when(eventsDaoMock.countParticipants(EVENT_ID)).thenReturn(1);
//
//        // Act
//        eventsService.addParticipantsToEvent(EVENT_ID, userIds, SPORT);
//
//        // Assert: No exception means success (void method)
//    }
//
//    @Test(expected = ParticipantLimitExceededException.class)
//    public void testAddParticipantsToEventLimitExceeded() {
//        // Arrange
//        List<UUID> userIds = List.of(USER_ID, UUID.randomUUID());
//        Events event = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, 1, 0, 1, false, false, false);
//        Mockito.when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
//
//        // Act
//        eventsService.addParticipantsToEvent(EVENT_ID, userIds, SPORT);
//    }
//
//    @Test
//    public void testAddUserToEventWithSessionId() {
//        // Arrange
//        Session session = new Session(CREATOR_ID, "Test Description", LOCATION, SPORT, SESSION_ID, LocalDate.now(), MAX_PARTICIPANTS, 2, "Test Group", false);
//        Events event = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 1, false, false, false);
//        Mockito.when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        Mockito.when(eventsDaoMock.isInEvent(EVENT_ID, USER_ID)).thenReturn(false);
//        Mockito.when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
//        Mockito.when(eventsDaoMock.countParticipants(EVENT_ID)).thenReturn(1);
//
//        // Act
//        eventsService.addUserToEvent(EVENT_ID, SESSION_ID, USER_ID);
//
//        // Assert: No exception means success (void method)
//    }
//
//    @Test
//    public void testSaveWinningTeam() {
//        // Arrange
//        int winner = 1;
//
//        // Act
//        eventsService.saveWinningTeam(EVENT_ID, winner);
//
//        // Assert: No exception means success (void method)
//    }
//
//    @Test
//    public void testSetAlreadyUploaded() {
//        // Act
//        eventsService.setAlreadyUploaded(EVENT_ID);
//
//        // Assert: No exception means success (void method)
//    }
//
//    @Test
//    public void testSaveTeamsSuccess() {
//        // Arrange
//        Session session = new Session(CREATOR_ID, "Test Description", LOCATION, SPORT, SESSION_ID, LocalDate.now(), MAX_PARTICIPANTS, 2, "Test Group", false);
//        Events event = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 2, false, false, false);
//        Map<Integer, List<UUID>> teams = new HashMap<>();
//        teams.put(1, List.of(UUID.randomUUID()));
//        teams.put(2, List.of(UUID.randomUUID()));
//        Mockito.when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        Mockito.when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
//
//        // Act
//        eventsService.saveTeams(EVENT_ID, SESSION_ID, teams);
//
//        // Assert: No exception means success (void method)
//    }
//
//    @Test(expected = EventNotFoundException.class)
//    public void testSaveTeamsEventNotFound() {
//        // Arrange
//        Session session = new Session(CREATOR_ID, "Test Description", LOCATION, SPORT, SESSION_ID, LocalDate.now(), MAX_PARTICIPANTS, 2, "Test Group", false);
//        Map<Integer, List<UUID>> teams = new HashMap<>();
//        Mockito.when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        Mockito.when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.empty());
//
//        // Act
//        eventsService.saveTeams(EVENT_ID, SESSION_ID, teams);
//    }
//
//    @Test
//    public void testSaveFootballPlayerStatsSingleSuccess() {
//        // Arrange
//        User user = new User("user", USER_ID, null, null, null, "en", 0, false, true);
//        Events event = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 2, false, false, false);
//        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
//        Mockito.when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
//        Mockito.when(userServiceMock.findByIdOptional(USER_ID)).thenReturn(Optional.of(user));
//        Mockito.when(userServiceMock.getLanguage(USER_ID)).thenReturn("en");
//        Mockito.when(eventsDaoMock.getEventDate(EVENT_ID)).thenReturn(eventDate);
//        Mockito.when(eventsDaoMock.countParticipants(EVENT_ID)).thenReturn(2);
//
//        // Act
//        eventsService.saveFootballPlayerStats(EVENT_ID, SESSION_ID, USER_ID, 2, 1, 1, "yellow", 90);
//
//        // Assert: No exception means success (void method)
//    }
//
//    @Test(expected = EventNotFoundException.class)
//    public void testSaveFootballPlayerStatsSingleEventNotFound() {
//        // Arrange
//        Mockito.when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.empty());
//
//        // Act
//        eventsService.saveFootballPlayerStats(EVENT_ID, SESSION_ID, USER_ID, 2, 1, 1, "yellow", 90);
//    }
//
//    @Test
//    public void testSaveFootballPlayerStatsListSuccess() {
//        // Arrange
//        UUID userId1 = UUID.randomUUID();
//        UUID userId2 = UUID.randomUUID();
//        List<FootballEventStat> stats = List.of(
//                new FootballEventStat(EVENT_ID, userId1, 2, 1, 1, "yellow", 90),
//                new FootballEventStat(EVENT_ID, userId2, 1, 0, 2, null, 90)
//        );
//        Events event = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 2, false, false, false);
//        User user1 = new User("user1", userId1, null, null, null, "en", 0, false, true);
//        User user2 = new User("user2", userId2, null, null, null, "en", 0, false, true);
//        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
//        Mockito.when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
//        Mockito.when(userServiceMock.findByIdOptional(userId1)).thenReturn(Optional.of(user1));
//        Mockito.when(userServiceMock.findByIdOptional(userId2)).thenReturn(Optional.of(user2));
//        Mockito.when(userServiceMock.getLanguage(Mockito.any(UUID.class))).thenReturn("en");
//        Mockito.when(eventsDaoMock.getEventDate(EVENT_ID)).thenReturn(eventDate);
//        Mockito.when(eventsDaoMock.countParticipants(EVENT_ID)).thenReturn(2);
//
//        // Act
//        eventsService.saveFootballPlayerStats(EVENT_ID, SESSION_ID, stats, 1);
//
//        // Assert: No exception means success (void method)
//    }
//
//    @Test
//    public void testSaveTennisPlayerStatsSingleSuccess() {
//        // Arrange
//        User user = new User("user", USER_ID, null, null, null, "en", 0, false, true);
//        Events event = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 1, false, false, false);
//        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
//        Mockito.when(userServiceMock.findByIdOptional(USER_ID)).thenReturn(Optional.of(user));
//        Mockito.when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
//        Mockito.when(userServiceMock.getLanguage(USER_ID)).thenReturn("en");
//        Mockito.when(eventsDaoMock.getEventLocation(EVENT_ID)).thenReturn(LOCATION);
//        Mockito.when(eventsDaoMock.countParticipants(EVENT_ID)).thenReturn(1);
//        Mockito.when(eventsDaoMock.getEventDate(EVENT_ID)).thenReturn(eventDate);
//
//        // Act
//        eventsService.saveTennisPlayerStats(EVENT_ID, SESSION_ID, USER_ID, 3, 6, 6, null, null, null, 2, 1);
//
//        // Assert: No exception means success (void method)
//    }
//
//    @Test(expected = EventNotFoundException.class)
//    public void testSaveTennisPlayerStatsSingleEventNotFound() {
//        // Arrange
//        User user = new User("user", USER_ID, null, null, null, "en", 0, false, true);
//        Mockito.when(userServiceMock.findByIdOptional(USER_ID)).thenReturn(Optional.of(user));
//        Mockito.when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.empty());
//
//        // Act
//        eventsService.saveTennisPlayerStats(EVENT_ID, SESSION_ID, USER_ID, 3, 6, 6, null, null, null, 2, 1);
//    }
//
//    @Test
//    public void testSaveTennisPlayerStatsListSuccess() {
//        // Arrange
//        UUID userId1 = UUID.randomUUID();
//        UUID userId2 = UUID.randomUUID();
//        List<TennisEventStat> stats = List.of(
//                new TennisEventStat(EVENT_ID, userId1, 6, 6, null, null, null, 3, 2, 1),
//                new TennisEventStat(EVENT_ID, userId2, 4, 2, null, null, null, 1, 4, 2)
//        );
//        Events event = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 2, false, false, false);
//        User user1 = new User("user1", userId1, null, null, null, "en", 0, false, true);
//        User user2 = new User("user2", userId2, null, null, null, "en", 0, false, true);
//        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
//        Mockito.when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
//        Mockito.when(userServiceMock.findByIdOptional(userId1)).thenReturn(Optional.of(user1));
//        Mockito.when(userServiceMock.findByIdOptional(userId2)).thenReturn(Optional.of(user2));
//        Mockito.when(userServiceMock.getLanguage(Mockito.any(UUID.class))).thenReturn("en");
//        Mockito.when(eventsDaoMock.getEventLocation(EVENT_ID)).thenReturn(LOCATION);
//        Mockito.when(eventsDaoMock.countParticipants(EVENT_ID)).thenReturn(2);
//        Mockito.when(eventsDaoMock.getEventDate(EVENT_ID)).thenReturn(eventDate);
//
//        // Act
//        eventsService.saveTennisPlayerStats(EVENT_ID, SESSION_ID, stats, 1);
//
//        // Assert: No exception means success (void method)
//    }
//
//    @Test
//    public void testSaveTennisPlayerStatsWithListsSuccess() {
//        // Arrange
//        UUID userId1 = UUID.randomUUID();
//        UUID userId2 = UUID.randomUUID();
//        List<String> userIds = List.of(userId1.toString(), userId2.toString());
//        List<Integer> set1GamesWon = List.of(6, 4);
//        List<Integer> set2GamesWon = List.of(6, 2);
//        List<Integer> set3GamesWon = Arrays.asList(null, null);
//        List<Integer> set4GamesWon = Arrays.asList(null, null);
//        List<Integer> set5GamesWon = Arrays.asList(null, null);
//        List<Integer> aces = List.of(3, 1);
//        List<Integer> doubleFaults = List.of(2, 4);
//        List<Integer> teams = List.of(1, 2);
//        User user1 = new User("user1", userId1, null, null, null, "en", 0, false, true);
//        User user2 = new User("user2", userId2, null, null, null, "en", 0, false, true);
//        List<UserWithStats<? extends EventStat>> statsList = List.of(
//                new UserWithStats<>(user1, new TennisEventStat(EVENT_ID, user1.getU_id(), 6, 6, null, null, null, 3, 2, 1)),
//                new UserWithStats<>(user2, new TennisEventStat(EVENT_ID, user2.getU_id(), 4, 2, null, null, null, 1, 4, 2))
//        );
//        Map<Integer, List<UserWithStats<? extends EventStat>>> teamsMap = new HashMap<>();
//        teamsMap.put(1, List.of(statsList.get(0)));
//        teamsMap.put(2, List.of(statsList.get(1)));
//        Mockito.when(eventsDaoMock.getEventUsersWithStats(EVENT_ID, Sports.TENNIS)).thenReturn(statsList);
//        Mockito.when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 2, false, false, false)));
//        Mockito.when(userServiceMock.findByIdOptional(Mockito.any(UUID.class))).thenReturn(Optional.of(user1)).thenReturn(Optional.of(user2));
//        Mockito.when(userServiceMock.getLanguage(Mockito.any(UUID.class))).thenReturn("en");
//        Mockito.when(eventsDaoMock.getEventLocation(EVENT_ID)).thenReturn(LOCATION);
//        Mockito.when(eventsDaoMock.countParticipants(EVENT_ID)).thenReturn(2);
//        Mockito.when(eventsDaoMock.getEventDate(EVENT_ID)).thenReturn(Timestamp.valueOf(LocalDateTime.now()));
//
//        // Act
//        eventsService.saveTennisPlayerStats(EVENT_ID, userIds, set1GamesWon, set2GamesWon, set3GamesWon, set4GamesWon, set5GamesWon, aces, doubleFaults, teams);
//
//        // Assert: No exception means success (void method)
//    }
//
//    @Test
//    public void testCreateEventsSuccess() {
//        // Arrange
//        int winner = 0;
//        Session session = new Session(CREATOR_ID, "Test Description", LOCATION, SPORT, SESSION_ID, LocalDate.now(), MAX_PARTICIPANTS, 2, "Test Group", false);
//        Events expectedEvent = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, winner, 1, false, false, false);
//        User user = new User("user", CREATOR_ID, null, null, null, "en", 0, false, true);
//        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
//        Mockito.when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        Mockito.when(sessionServiceMock.getSesionParticipants(SESSION_ID)).thenReturn(List.of(user));
//        Mockito.when(userServiceMock.getLanguage(CREATOR_ID)).thenReturn("en");
//        Mockito.when(eventsDaoMock.createEvents(SESSION_ID, eventDate, LOCATION, MAX_PARTICIPANTS, winner, 0)).thenReturn(Optional.of(expectedEvent));
//        Mockito.when(eventsDaoMock.isInEvent(EVENT_ID, CREATOR_ID)).thenReturn(false);
//        Mockito.when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(expectedEvent));
//        Mockito.when(eventsDaoMock.countParticipants(EVENT_ID)).thenReturn(0);
//
//        // Act
//        Events result = eventsService.createEvents(SESSION_ID, CREATOR_ID, eventDate, LOCATION, MAX_PARTICIPANTS, winner);
//
//        // Assert
//        assertEquals(expectedEvent, result);
//    }
//
//    @Test
//    public void testDuplicateEventSuccess() {
//        // Arrange
//        Events originalEvent = new Events(EVENT_ID, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 2, false, false, false);
//        Events newEvent = new Events(EVENT_ID + 1, SESSION_ID, SCHEDULED_AT, LOCATION, MAX_PARTICIPANTS, 0, 1, false, false, false);
//        Session session = new Session(CREATOR_ID, "Test Description", LOCATION, SPORT, SESSION_ID, LocalDate.now(), MAX_PARTICIPANTS, 2, "Test Group", false);
//        User user = new User("user", CREATOR_ID, null, null, null, "en", 0, false, true);
//        Timestamp scheduledAt = Timestamp.valueOf(LocalDateTime.now());
//        Mockito.when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.of(originalEvent));
//        Mockito.when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        Mockito.when(sessionServiceMock.getSesionParticipants(SESSION_ID)).thenReturn(List.of(user));
//        Mockito.when(userServiceMock.getLanguage(CREATOR_ID)).thenReturn("en");
//        Mockito.when(eventsDaoMock.createEvents(SESSION_ID, scheduledAt, LOCATION, MAX_PARTICIPANTS, 0, 0)).thenReturn(Optional.of(newEvent));
//        Mockito.when(eventsDaoMock.isInEvent(newEvent.getEv_id(), CREATOR_ID)).thenReturn(false);
//        Mockito.when(eventsDaoMock.getEvent(newEvent.getEv_id())).thenReturn(Optional.of(newEvent));
//        Mockito.when(eventsDaoMock.countParticipants(newEvent.getEv_id())).thenReturn(0);
//
//        // Act
//        eventsService.duplicateEvent(EVENT_ID, scheduledAt, SESSION_ID, CREATOR_ID);
//
//        // Assert: No exception means success (void method)
//    }
//
//    @Test(expected = EventNotFoundException.class)
//    public void testDuplicateEventNotFound() {
//        // Arrange
//        Timestamp scheduledAt = Timestamp.valueOf(LocalDateTime.now());
//        Mockito.when(eventsDaoMock.getEvent(EVENT_ID)).thenReturn(Optional.empty());
//
//        // Act
//        eventsService.duplicateEvent(EVENT_ID, scheduledAt, SESSION_ID, CREATOR_ID);
//    }
//
//    @Test
//    public void testEditEventSuccess() {
//        // Arrange
//        Session session = new Session(CREATOR_ID, "Test Description", LOCATION, SPORT, SESSION_ID, LocalDate.now(), MAX_PARTICIPANTS, 2, "Test Group", false);
//        User creator = new User("creator", CREATOR_ID, null, null, null, "en", 0, false, true);
//        List<User> participants = List.of(new User("user", USER_ID, null, null, null, "en", 0, false, true));
//        Timestamp scheduledAt = Timestamp.valueOf(LocalDateTime.now());
//        Mockito.when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        Mockito.when(sessionDaoMock.getSessionCreator(SESSION_ID)).thenReturn(Optional.of(creator));
//        Mockito.when(eventsDaoMock.getEventParticipants(EVENT_ID, SESSION_ID, SPORT)).thenReturn(participants);
//        Mockito.when(userServiceMock.getLanguage(USER_ID)).thenReturn("en");
//
//        // Act
//        eventsService.editEvent(EVENT_ID, SESSION_ID, scheduledAt, LOCATION, MAX_PARTICIPANTS);
//
//        // Assert: No exception means success (void method)
//    }
//
//    @Test(expected = UserNotFoundException.class)
//    public void testEditEventCreatorNotFound() {
//        // Arrange
//        Session session = new Session(CREATOR_ID, "Test Description", LOCATION, SPORT, SESSION_ID, LocalDate.now(), MAX_PARTICIPANTS, 2, "Test Group", false);
//        Timestamp scheduledAt = Timestamp.valueOf(LocalDateTime.now());
//        Mockito.when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        Mockito.when(sessionDaoMock.getSessionCreator(SESSION_ID)).thenReturn(Optional.empty());
//
//        // Act
//        eventsService.editEvent(EVENT_ID, SESSION_ID, scheduledAt, LOCATION, MAX_PARTICIPANTS);
//    }
//
//    @Test
//    public void testCancelEventSuccess() {
//        // Arrange
//        Session session = new Session(CREATOR_ID, "Test Description", LOCATION, SPORT, SESSION_ID, LocalDate.now(), MAX_PARTICIPANTS, 2, "Test Group", false);
//        List<User> participants = List.of(new User("user", USER_ID, null, null, null, "en", 0, false, true));
//        Timestamp eventDate = Timestamp.valueOf(LocalDateTime.now());
//        Mockito.when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        Mockito.when(eventsDaoMock.getEventLocation(EVENT_ID)).thenReturn(LOCATION);
//        Mockito.when(eventsDaoMock.getEventDate(EVENT_ID)).thenReturn(eventDate);
//        Mockito.when(eventsDaoMock.getEventParticipants(EVENT_ID, SESSION_ID, SPORT)).thenReturn(participants);
//        Mockito.when(userServiceMock.getLanguage(USER_ID)).thenReturn("en");
//
//        // Act
//        eventsService.cancelEvent(SESSION_ID, EVENT_ID);
//
//        // Assert: No exception means success (void method)
//    }
//
//    @Test
//    public void testFinishScheduledEvents() {
//        // Act
//        eventsService.finishScheduledEvents();
//
//        // Assert: No exception means success (void method)
//    }
//
//    @Test
//    public void testFinishEventValid() {
//        // Arrange
//        Session session = new Session(CREATOR_ID, "Test Description", LOCATION, SPORT, SESSION_ID, LocalDate.now(), MAX_PARTICIPANTS, 2, "Test Group", false);
//        Map<Integer, List<User>> teams = new HashMap<>();
//        teams.put(1, List.of(new User("user1", UUID.randomUUID(), null, null, null, "en", 0, false, true)));
//        teams.put(2, List.of(new User("user2", UUID.randomUUID(), null, null, null, "en", 0, false, true)));
//        Mockito.when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        Mockito.when(eventsDaoMock.getTeams(EVENT_ID, SPORT)).thenReturn(teams);
//
//        // Act
//        eventsService.finishEvent(SESSION_ID, EVENT_ID);
//
//        // Assert: No exception means success (void method)
//    }
//
//    @Test
//    public void testFinishEventInvalid() {
//        // Arrange
//        Session session = new Session(CREATOR_ID, "Test Description", LOCATION, SPORT, SESSION_ID, LocalDate.now(), MAX_PARTICIPANTS, 2, "Test Group", false);
//        Map<Integer, List<User>> teams = new HashMap<>();
//        teams.put(1, List.of(new User("user1", UUID.randomUUID(), null, null, null, "en", 0, false, true)));
//        teams.put(2, Collections.emptyList());
//        Mockito.when(sessionServiceMock.findSessionById(SESSION_ID)).thenReturn(session);
//        Mockito.when(eventsDaoMock.getTeams(EVENT_ID, SPORT)).thenReturn(teams);
//
//        // Act
//        eventsService.finishEvent(SESSION_ID, EVENT_ID);
//
//        // Assert: No exception means success (void method, sets invalid flag)
//    }
//
//    private static List<UserWithStats<? extends EventStat>> getUserWithStats(UUID userId1, UUID userId2, long eventId) {
//        User user1 = new User("user1", userId1, null, null, null, "en", 0, false, true);
//        User user2 = new User("user2", userId2, null, null, null, "en", 0, false, true);
//        FootballEventStat stat1 = new FootballEventStat(eventId, userId1, 2, 1, 1, "yellow", 90);
//        FootballEventStat stat2 = new FootballEventStat(eventId, userId2, 1, 0, 2, null, 90);
//        return List.of(
//                new UserWithStats<>(user1, stat1),
//                new UserWithStats<>(user2, stat2)
//        );
//    }
//}
//package ar.edu.itba.paw.services;
//
//import ar.edu.itba.paw.interfaces.SessionService;
//import ar.edu.itba.paw.interfaces.UserService;
//import ar.edu.itba.paw.interfaces.exceptions.SessionNotFoundException;
//import ar.edu.itba.paw.models.*;
//import ar.edu.itba.paw.models.event.EventStat;
//import ar.edu.itba.paw.models.event.FootballEventStat;
//import ar.edu.itba.paw.models.event.TennisEventStat;
//import ar.edu.itba.paw.models.event.UserWithEventStats;
//import ar.edu.itba.paw.models.session.Session;
//import ar.edu.itba.paw.persistenceinterface.EventsDao;
//
//import org.junit.Assert;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.Mockito;
//import org.mockito.junit.MockitoJUnitRunner;
//
//import java.time.LocalDate;
//import java.util.*;
//
//@RunWith(MockitoJUnitRunner.class)
//public class EventsServiceImplTest {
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
//    @Test
//    public void testGetTeamsWithStats() {
//        // 1. SETUP
//        long eventId = 1;
//        Sports sports = Sports.FOOTBALL;
//
//        UUID userId1 = UUID.randomUUID();
//        UUID userId2 = UUID.randomUUID();
//
//        List<UserWithEventStats<? extends EventStat>> stats = getUserWithStats(userId1, userId2, eventId);
//
//        Mockito.when(eventsDaoMock.getEventUsersWithStats(eventId, sports)).thenReturn(stats);
//
//        // 2. Execute
//        TeamsWithStats map = eventsService.getTeamsWithStats(eventId, sports);
//
//        // 3. Assert
//        Assert.assertNotNull(map);
//        Assert.assertEquals(2, map.getTeamsWithStats().size());
//        Assert.assertTrue(map.getTeamsWithStats().containsKey(1));
//        Assert.assertTrue(map.getTeamsWithStats().containsKey(2));
//        Assert.assertEquals(1, map.getTeam(1).size());
//        Assert.assertEquals(1, map.getTeam(2).size());
//        Assert.assertEquals(userId1, map.getTeam(1).getFirst().getUser().getuId());
//        Assert.assertEquals(userId2, map.getTeam(2).getFirst().getUser().getuId());
//    }
//
//    private static List<UserWithEventStats<? extends EventStat>> getUserWithStats(UUID userId1, UUID userId2, long eventId) {
//        User user1 = new User("user1", userId1, null, null, null, null,  0,false,true);
//        User user2 = new User("user2", userId2, null, null, null, null,  0,false,true);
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
//
////    @Test
////    public void testBuildTeamAssignment() {
////        // 1. SETUP
////        long eventId = 1;
////        UUID userId = UUID.randomUUID();
////        Sports sports = Sports.FOOTBALL;
////
////        User user1 = new User("user1", UUID.randomUUID(), null, null, null, null, null, null, 0);
////        User user2 = new User("user2", UUID.randomUUID(), null, null, null, null, null, null, 0);
////        User user3 = new User("user3", UUID.randomUUID(), null, null, null, null, null, null, 0);
////        User user4 = new User("user4", UUID.randomUUID(), null, null, null, null, null, null, 0);
////
////        Map<Integer, List<User>> teams = new HashMap<>();
////        teams.put(1, List.of(user1, user4));
////        teams.put(2, List.of(user2));
////        teams.put(0, List.of(user3));
////
////        Mockito.when(eventsDaoMock.getTeams(eventId, sports)).thenReturn(teams);
////
////        // 2. Execute
////        TeamAssignment result = eventsService.buildTeamAssignment(eventId, ses);
////
////        // 3. Assert
////        Assert.assertNotNull(result);
////        Assert.assertEquals(user1, result.getTeam1().getFirst());
////        Assert.assertEquals(user2, result.getTeam2().getFirst());
////        Assert.assertEquals(user3, result.getUnassigned().getFirst());
////        Assert.assertEquals(user4, result.getTeam1().get(1));
////    }
//
//    @Test
//    public void testIsValidEventTrue() {
//        // 1. SETUP
//        long eventId = 1;
//        long sessionId = 1;
//
//
//        UUID creatorId = UUID.randomUUID();
//        Session session = new Session(creatorId, "Test Description", "Test Location",
//                Sports.FOOTBALL, sessionId, LocalDate.now(), 10, 2, "Test Group",false);
//
//        Mockito.when(sessionServiceMock.findSessionById(sessionId)).thenReturn(session);
//
//        Map<Integer, List<User>> teams = new HashMap<>();
//        teams.put(1, List.of(new User("user1", UUID.randomUUID(), null, null, null, null,  0,false,true)));
//        teams.put(2, List.of(new User("user2", UUID.randomUUID(), null, null, null, null,  0,false,true)));
//
//        Mockito.when(eventsDaoMock.getTeams(eventId, Sports.FOOTBALL)).thenReturn(teams);
//
//        // 2. Execute
//        boolean result = eventsService.isValidEvent(eventId, sessionId);
//
//        // 3. Assert
//        Assert.assertTrue(result);
//    }
//    @Test
//    public void testIsValidEventFalse(){
//        // 1. SETUP
//        long eventId = 1;
//        long sessionId = 1;
//
//
//        UUID creatorId = UUID.randomUUID();
//        Session session = new Session(creatorId, "Test Description", "Test Location",
//                Sports.FOOTBALL, sessionId, LocalDate.now(), 10, 2, "Test Group",false);
//
//        Mockito.when(sessionServiceMock.findSessionById(sessionId)).thenReturn(session);
//
//        Map<Integer, List<User>> teams = new HashMap<>();
//        teams.put(1, List.of(new User("user1", UUID.randomUUID(), null, null, null, null,
//                         0,false,true),
//                                new User("user2", UUID.randomUUID(), null, null,
//                                        null, null,  0,false,true)));
//
//        Mockito.when(eventsDaoMock.getTeams(eventId, Sports.FOOTBALL)).thenReturn(teams);
//
//        // 2. Execute
//        boolean result = eventsService.isValidEvent(eventId, sessionId);
//
//        // 3. Assert
//        Assert.assertFalse(result);
//    }
//
//    /// Esto es para que el test PASE si te tira una illegalArgumentException.
//    /// Si no tira nada, falla
//    @Test(expected = SessionNotFoundException.class)
//    public void testIsValidEventSessionNotFound() {
//        // 1. SETUP
//        long eventId = 1;
//        long sessionId = 1;
//
//
//        /// TODO capaz rompi esto
//        Mockito.when(sessionServiceMock.findSessionById(sessionId))
//                .thenReturn(null);
//
//        // 2. Execute - should throw SessionNotFoundException
//        eventsService.isValidEvent(eventId, sessionId);
//    }
//
//    @Test
//    public void testSaveTennisPlayerStats() {
//        // 1. SETUP
//        long eventId = 1;
//
//
//        UUID userId1 = UUID.randomUUID();
//        UUID userId2 = UUID.randomUUID();
//        List<UserWithEventStats<? extends EventStat>> statsList = getWithStats(userId1, userId2, eventId);
//        Mockito.when(eventsDaoMock.getEventUsersWithStats(eventId, Sports.TENNIS)).thenReturn(statsList);
//
//
//        //parametros que recibe el metodo de service
//        List<String> userIds = Arrays.asList(userId1.toString(), userId2.toString());
//        List<Integer> set1GamesWon = Arrays.asList(6, 4);
//        List<Integer> set2GamesWon = Arrays.asList(6, 2);
//        List<Integer> set3GamesWon = Arrays.asList(null, null);
//        List<Integer> set4GamesWon = Arrays.asList(null, null);
//        List<Integer> set5GamesWon = Arrays.asList(null, null);
//        List<Integer> aces = Arrays.asList(3, 1);
//        List<Integer> doubleFaults = Arrays.asList(2, 4);
//        List<Integer> teamsList = Arrays.asList(1, 2);
//
//        // LLamo al metodo
//        eventsService.saveTennisPlayerStats(eventId, userIds, set1GamesWon, set2GamesWon,
//                set3GamesWon, set4GamesWon, set5GamesWon, aces, doubleFaults, teamsList);
//
//        // 3. Assert
//
//
//        /// Mockito.verify
//        //Mockito.verify se fija que en el metodo que estoy testeando, efectivamente
//        //se llamo al metodo saveTennisPlayerStats del dao con los argumentos que espero que use.
//        //pensa que esto es un metodo del service. yo puedo ver que llame la funcion del dao que tenia que llamar.
//        //si el dao dsp las guarda bien o no, no es problema mio
//
//        Mockito.verify(eventsDaoMock).saveTennisPlayerStats(
//                Mockito.eq(eventId),
//                Mockito.eq(userId1),
//                Mockito.eq(6),
//                Mockito.eq(6),
//                Mockito.isNull(),
//                Mockito.isNull(),
//                Mockito.isNull(),
//                Mockito.eq(3),
//                Mockito.eq(2),
//                Mockito.eq(1)
//        );
//
//        // Verify team 2 player stats were saved
//        Mockito.verify(eventsDaoMock).saveTennisPlayerStats(
//                Mockito.eq(eventId),
//                Mockito.eq(userId2),
//                Mockito.eq(4),
//                Mockito.eq(2),
//                Mockito.isNull(),
//                Mockito.isNull(),
//                Mockito.isNull(),
//                Mockito.eq(1),
//                Mockito.eq(4),
//                Mockito.eq(2)
//        );
//
//        // Verify winner was saved (team 1 won both sets)
//        Mockito.verify(eventsDaoMock).saveWinningTeam(eventId, 1);
//    }
//
//    private static List<UserWithEventStats<? extends EventStat>> getWithStats(UUID userId1, UUID userId2, long eventId) {
//        User user1 = new User("user1", userId1, null, null, null, null,  0,false,true);
//        User user2 = new User("user2", userId2, null, null, null, null,  0,false,true);
//
//        TennisEventStat stat1 = new TennisEventStat(eventId, userId1, 6, 6, null, null, null, 3, 2, 1);
//        TennisEventStat stat2 = new TennisEventStat(eventId, userId2, 4, 2, null, null, null, 1, 4, 2);
//
//        // Create a list of users with stats that the DAO would return
//        return List.of(
//                new UserWithEventStats<>(user1, stat1),
//                new UserWithEventStats<>(user2, stat2)
//        );
//    }
//
//
//    @Test
//    public void testGetSportEventStatsWithUser() {
//        // 1. SETUP
//        long eventId = 1;
//        long sessionId = 1;
//        Sports sports = Sports.FOOTBALL;
//
//        UUID userId1 = UUID.randomUUID();
//        UUID userId2 = UUID.randomUUID();
//
//        List<UserWithEventStats<? extends EventStat>> allStats = List.of(
//                new UserWithEventStats<>(new User("user1", userId1, null, null, null, null,  0,false,true),
//                        new FootballEventStat(eventId, userId1, 2, 1, 1, "yellow", 90)),
//                new UserWithEventStats<>(new User("user2", userId2, null, null, null, null,  0,false,true),
//                        new FootballEventStat(eventId, userId2, 1, 2, 2, null, 80))
//        );
//
//        Mockito.when(eventsDaoMock.getEventUsersWithStats(eventId, sports)).thenReturn(allStats);
//
//        // 2. Execute
//        List<UserWithEventStats<FootballEventStat>> result =
//                eventsService.getSportEventStatsWithUser(eventId, sessionId, sports);
//
//        // 3. Assert
//        Assert.assertNotNull(result);
//        Assert.assertEquals(2, result.size());
//        Assert.assertEquals(userId1, result.get(0).getUser().getuId());
//        Assert.assertEquals(2, result.get(0).getEvent().getGoals());
//        Assert.assertEquals(userId2, result.get(1).getUser().getuId());
//        Assert.assertEquals(1, result.get(1).getEvent().getGoals());
//    }
//}
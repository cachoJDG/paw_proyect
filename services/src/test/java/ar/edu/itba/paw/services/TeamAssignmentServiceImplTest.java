package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.EventsService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.models.session.SessionDetails;
import ar.edu.itba.paw.models.session.SessionFootballStats;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.junit.Assert.*;

@RunWith(MockitoJUnitRunner.class)
public class TeamAssignmentServiceImplTest {

    private static final long EVENT_ID = 1L;
    private static final long SESSION_ID = 1L;

    @Mock
    private SessionService sessionServiceMock;

    @Mock
    private EventsService eventServiceMock;

    @InjectMocks
    private TeamAssignmentServiceImpl teamAssignmentService;

    // Test para buildBase con equipos predefinidos
    @Test
    public void testBuildBase() {
        // Arrange
        User user1 = new User("user1@gmail.com","pwd","user1","user1", "en", false, true);
        user1.setuId(UUID.randomUUID());
        User user2 = new User("user2@gmail.com","pwd","user2","user2", "en", false, true);
        user2.setuId(UUID.randomUUID());
        User user3 = new User("user3@gmail.com","pwd","user3","user3", "en", false, true);
        user3.setuId(UUID.randomUUID());

        Teams teams = Mockito.mock(Teams.class);
        Mockito.when(teams.getTeam(1)).thenReturn(List.of(user1));
        Mockito.when(teams.getTeam(2)).thenReturn(List.of(user2));
        Mockito.when(teams.getTeam(0)).thenReturn(List.of(user3));

        Session session = Mockito.mock(Session.class);
        User creator = Mockito.mock(User.class);
        SessionDetails sessionDetails = new SessionDetails(session, creator);

        Mockito.when(eventServiceMock.getTeams(EVENT_ID, SESSION_ID)).thenReturn(teams);
        Mockito.when(sessionServiceMock.findSessionDetailsById(SESSION_ID)).thenReturn(sessionDetails);

        // Act
        TeamAssignment result = teamAssignmentService.buildBase(EVENT_ID, SESSION_ID);

        // Assert
        assertEquals(List.of(user1), result.getTeam1());
        assertEquals(List.of(user2), result.getTeam2());
        assertEquals(List.of(user3), result.getUnassigned());
    }

    // Test para buildBase cuando algunos equipos son null
    @Test
    public void testBuildBaseWithNullTeams() {
        // Arrange
        User user2 = new User("user2@gmail.com","pwd","user2","user2", "en", false, true);
        user2.setuId(UUID.randomUUID());
        Teams teams = Mockito.mock(Teams.class);
        Mockito.when(teams.getTeam(1)).thenReturn(null);
        Mockito.when(teams.getTeam(2)).thenReturn(List.of(user2));
        Mockito.when(teams.getTeam(0)).thenReturn(null);

        Session session = Mockito.mock(Session.class);
        User creator = Mockito.mock(User.class);
        SessionDetails sessionDetails = new SessionDetails(session, creator);

        Mockito.when(eventServiceMock.getTeams(EVENT_ID, SESSION_ID)).thenReturn(teams);
        Mockito.when(sessionServiceMock.findSessionDetailsById(SESSION_ID)).thenReturn(sessionDetails);

        // Act
        TeamAssignment result = teamAssignmentService.buildBase(EVENT_ID, SESSION_ID);

        // Assert
        assertTrue(result.getTeam1().isEmpty());
        assertEquals(List.of(user2), result.getTeam2());
        assertTrue(result.getUnassigned().isEmpty());
    }

    // Test para buildFull con tres jugadores (caso impar)
//    @Test
//    public void testBuildFull() {
//        // Arrange
//        User user1 = new User("user1@gmail.com","pwd","user1","user1", "en", false, true);
//        user1.setuId(UUID.randomUUID());
//        User user2 = new User("user2@gmail.com","pwd","user2","user2", "en", false, true);
//        user2.setuId(UUID.randomUUID());
//        User user3 = new User("user3@gmail.com","pwd","user3","user3", "en", false, true);
//        user3.setuId(UUID.randomUUID());
//
//        Teams teams = Mockito.mock(Teams.class);
//        Mockito.when(teams.getTeam(1)).thenReturn(Collections.emptyList());
//        Mockito.when(teams.getTeam(2)).thenReturn(Collections.emptyList());
//        Mockito.when(teams.getTeam(0)).thenReturn(List.of(user1, user2, user3));
//
//        Session session = Mockito.mock(Session.class);
//        User creator = Mockito.mock(User.class);
//        SessionDetails sessionDetails = new SessionDetails(session, creator);
//
//        Mockito.when(eventServiceMock.getTeams(EVENT_ID, SESSION_ID)).thenReturn(teams);
//        Mockito.when(sessionServiceMock.findSessionDetailsById(SESSION_ID)).thenReturn(sessionDetails);
//
//        // Mock SessionFootballStats using the real model class
//        SessionFootballStats stats1 = Mockito.mock(ar.edu.itba.paw.models.session.SessionFootballStats.class);
//        SessionFootballStats stats2 = Mockito.mock(ar.edu.itba.paw.models.session.SessionFootballStats.class);
//        SessionFootballStats stats3 = Mockito.mock(ar.edu.itba.paw.models.session.SessionFootballStats.class);
//
//        Mockito.when(stats1.getUser().getuId()).thenReturn(user1.getuId());
//        Mockito.when(stats1.getSkillScore()).thenReturn(10.0);
//        Mockito.when(stats2.getUser().getuId()).thenReturn(user2.getuId());
//        Mockito.when(stats2.getSkillScore()).thenReturn(8.0);
//        Mockito.when(stats3.getUser().getuId()).thenReturn(user3.getuId());
//        Mockito.when(stats3.getSkillScore()).thenReturn(6.0);
//
//        List<SessionFootballStats> stats = List.of(stats1, stats2, stats3);
//        Mockito.doReturn(stats).when(eventServiceMock).getSessionFootballStatsByEvent(EVENT_ID, SESSION_ID);
//
//        // Act
//        TeamAssignment result = teamAssignmentService.buildFull(EVENT_ID, SESSION_ID);
//
//        // Assert
//        assertEquals(List.of(user1), result.getTeam1());
//        assertEquals(List.of(user2), result.getTeam2());
//        assertEquals(List.of(user3), result.getUnassigned());
//    }

    // Test para getSessionParticipantsNotInMatch con un participante no asignado
    @Test
    public void testGetSessionParticipantsNotInMatch() {
        // Arrange
        User user1 = new User("user1@gmail.com","pwd","user1","user1", "en", false, true);
        user1.setuId(UUID.randomUUID());
        User user2 = new User("user2@gmail.com","pwd","user2","user2", "en", false, true);
        user2.setuId(UUID.randomUUID());
        User user3 = new User("user3@gmail.com","pwd","user3","user3", "en", false, true);
        user3.setuId(UUID.randomUUID());
        User user4 = new User("user4@gmail.com","pwd","user4","user4", "en", false, true);
        user4.setuId(UUID.randomUUID());

        List<User> participants = List.of(user1, user2, user3, user4);

        Teams teams = Mockito.mock(Teams.class);
        Mockito.when(teams.getTeam(1)).thenReturn(List.of(user1));
        Mockito.when(teams.getTeam(2)).thenReturn(List.of(user2));
        Mockito.when(teams.getTeam(0)).thenReturn(List.of(user3));

        Session session = Mockito.mock(Session.class);
        User creator = Mockito.mock(User.class);
        SessionDetails sessionDetails = new SessionDetails(session, creator);

        Mockito.when(sessionServiceMock.getSesionParticipants(SESSION_ID)).thenReturn(participants);
        Mockito.when(eventServiceMock.getTeams(EVENT_ID, SESSION_ID)).thenReturn(teams);
        Mockito.when(sessionServiceMock.findSessionDetailsById(SESSION_ID)).thenReturn(sessionDetails);

        // Act
        List<User> result = teamAssignmentService.getSessionParticipantsNotInMatch(SESSION_ID, EVENT_ID);

        // Assert
        assertEquals(List.of(user4), result);
    }

    // Test para getSessionParticipantsNotInMatch cuando todos están asignados
    @Test
    public void testGetSessionParticipantsNotInMatchAllAssigned() {
        // Arrange
        User user1 = new User("user1@gmail.com","pwd","user1","user1", "en", false, true);
        user1.setuId(UUID.randomUUID());
        User user2 = new User("user2@gmail.com","pwd","user2","user2", "en", false, true);
        user2.setuId(UUID.randomUUID());

        List<User> participants = List.of(user1, user2);

        Teams teams = Mockito.mock(Teams.class);
        Mockito.when(teams.getTeam(1)).thenReturn(List.of(user1));
        Mockito.when(teams.getTeam(2)).thenReturn(List.of(user2));
        Mockito.when(teams.getTeam(0)).thenReturn(Collections.emptyList());

        Session session = Mockito.mock(Session.class);
        User creator = Mockito.mock(User.class);
        SessionDetails sessionDetails = new SessionDetails(session, creator);

        Mockito.when(sessionServiceMock.getSesionParticipants(SESSION_ID)).thenReturn(participants);
        Mockito.when(eventServiceMock.getTeams(EVENT_ID, SESSION_ID)).thenReturn(teams);
        Mockito.when(sessionServiceMock.findSessionDetailsById(SESSION_ID)).thenReturn(sessionDetails);

        // Act
        List<User> result = teamAssignmentService.getSessionParticipantsNotInMatch(SESSION_ID, EVENT_ID);

        // Assert
        assertTrue(result.isEmpty());
    }

    // Test para getSessionParticipantsNotInMatch sin participantes
    @Test
    public void testGetSessionParticipantsNotInMatchNoParticipants() {
        // Arrange
        List<User> participants = Collections.emptyList();

        Teams teams = Mockito.mock(Teams.class);
        Mockito.when(teams.getTeam(1)).thenReturn(Collections.emptyList());
        Mockito.when(teams.getTeam(2)).thenReturn(Collections.emptyList());
        Mockito.when(teams.getTeam(0)).thenReturn(Collections.emptyList());

        Session session = Mockito.mock(Session.class);
        User creator = Mockito.mock(User.class);
        SessionDetails sessionDetails = new SessionDetails(session, creator);

        Mockito.when(sessionServiceMock.getSesionParticipants(SESSION_ID)).thenReturn(participants);
        Mockito.when(eventServiceMock.getTeams(EVENT_ID, SESSION_ID)).thenReturn(teams);
        Mockito.when(sessionServiceMock.findSessionDetailsById(SESSION_ID)).thenReturn(sessionDetails);

        // Act
        List<User> result = teamAssignmentService.getSessionParticipantsNotInMatch(SESSION_ID, EVENT_ID);

        // Assert
        assertTrue(result.isEmpty());
    }
}
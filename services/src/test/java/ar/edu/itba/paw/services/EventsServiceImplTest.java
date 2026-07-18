package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.interfaces.exceptions.conflict.ParticipantLimitExceededException;
import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.event.Events;
import ar.edu.itba.paw.models.event.FootballScore;
import ar.edu.itba.paw.models.event.TeamAssignmentNew;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.persistenceinterface.EventsDao;
import ar.edu.itba.paw.persistenceinterface.SessionDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class EventsServiceImplTest {
    private static final long EVENT_ID = 10L;
    private static final long SESSION_ID = 20L;

    @Mock private EventsDao eventsDao;
    @Mock private SessionDao sessionDao;
    @Mock private SessionService sessionService;
    @Mock private UserService userService;
    @Mock private MailService mailService;

    private EventsServiceImpl service;

    @Before
    public void setUp() {
        service = new EventsServiceImpl(eventsDao, sessionDao, userService, sessionService, mailService);
    }

    @Test
    public void getEventScoreReturnsNullForAnUnfinishedEvent() {
        Session session = session(Sports.FOOTBALL);
        Events event = event(session, false);
        when(sessionService.findSessionById(SESSION_ID)).thenReturn(session);
        when(eventsDao.getEvent(EVENT_ID)).thenReturn(Optional.of(event));

        assertNull(service.getEventScore(EVENT_ID, SESSION_ID));
        verify(eventsDao, never()).getFootballEventResult(EVENT_ID);
    }

    @Test
    public void getEventScoreReturnsTheScoreForAFinishedFootballEvent() {
        Session session = session(Sports.FOOTBALL);
        Events event = event(session, true);
        FootballScore score = new FootballScore(EVENT_ID, 2, 1);
        when(sessionService.findSessionById(SESSION_ID)).thenReturn(session);
        when(eventsDao.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
        when(eventsDao.getFootballEventResult(EVENT_ID)).thenReturn(Optional.of(score));

        assertSame(score, service.getEventScore(EVENT_ID, SESSION_ID));
    }

    @Test(expected = ParticipantLimitExceededException.class)
    public void addUserToEventRejectsAFullEvent() {
        Events event = event(session(Sports.TENNIS), false);
        event.setMaxParticipants(2);
        UUID userId = UUID.randomUUID();
        when(eventsDao.isInEvent(EVENT_ID, userId, Sports.TENNIS)).thenReturn(false);
        when(eventsDao.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
        when(eventsDao.countParticipants(EVENT_ID)).thenReturn(2);

        service.addUserToEvent(EVENT_ID, userId, Sports.TENNIS);

        verify(eventsDao, never()).addUserToEvent(anyLong(), any(UUID.class), any(Sports.class));
    }

    @Test
    public void addUserToEventDoesNotDuplicateAnExistingParticipant() {
        UUID userId = UUID.randomUUID();
        when(eventsDao.isInEvent(EVENT_ID, userId, Sports.FOOTBALL)).thenReturn(true);

        service.addUserToEvent(EVENT_ID, userId, Sports.FOOTBALL);

        verify(eventsDao, never()).getEvent(EVENT_ID);
        verify(eventsDao, never()).addUserToEvent(anyLong(), any(UUID.class), any(Sports.class));
    }

    @Test
    public void getTeamsFlattensDaoTeamsIntoAssignments() {
        Session session = session(Sports.FOOTBALL);
        Events event = event(session, false);
        User first = user("first@example.com");
        User second = user("second@example.com");
        when(eventsDao.getEvent(EVENT_ID)).thenReturn(Optional.of(event));
        when(eventsDao.getTeams(EVENT_ID, Sports.FOOTBALL))
                .thenReturn(Map.of(1, List.of(first), 2, List.of(second)));

        List<TeamAssignmentNew> result = service.getTeams(EVENT_ID);

        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(team -> team.getUserId().equals(first.getuId()) && team.getTeamNumber() == 1));
        assertTrue(result.stream().anyMatch(team -> team.getUserId().equals(second.getuId()) && team.getTeamNumber() == 2));
    }

    @Test
    public void finishEventMarksInvalidEventsAndDoesNotFinishThem() {
        Session session = session(Sports.FOOTBALL);
        when(sessionService.findSessionById(SESSION_ID)).thenReturn(session);
        when(eventsDao.getTeams(EVENT_ID, Sports.FOOTBALL)).thenReturn(Map.of(1, List.of(user("only@example.com"))));

        assertFalse(service.finishEvent(SESSION_ID, EVENT_ID));

        verify(eventsDao).setInvalidEvent(EVENT_ID, true);
        verify(eventsDao, never()).finishEvent(SESSION_ID, EVENT_ID);
    }

    @Test
    public void finishEventFinishesEventsWithBothTeamsAssigned() {
        Session session = session(Sports.TENNIS);
        when(sessionService.findSessionById(SESSION_ID)).thenReturn(session);
        when(eventsDao.getTeams(EVENT_ID, Sports.TENNIS))
                .thenReturn(Map.of(1, List.of(user("one@example.com")), 2, List.of(user("two@example.com"))));

        assertTrue(service.finishEvent(SESSION_ID, EVENT_ID));

        verify(eventsDao).finishEvent(SESSION_ID, EVENT_ID);
        verify(eventsDao, never()).setInvalidEvent(EVENT_ID, true);
    }

    private static Session session(Sports sport) {
        User creator = user("creator@example.com");
        Session session = new Session(sport, creator, "description", null, LocalDate.now(), 4, "group", false);
        session.setsId(SESSION_ID);
        return session;
    }

    private static Events event(Session session, boolean finished) {
        Events event = new Events(session, null, "court", 4, 0, finished, false, false);
        event.setEvId(EVENT_ID);
        return event;
    }

    private static User user(String email) {
        User user = new User(email, "password", "first", "last", "en", false, true);
        user.setuId(UUID.randomUUID());
        return user;
    }
}

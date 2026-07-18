package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.ImageService;
import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.interfaces.exceptions.badrequest.InvalidStatusException;
import ar.edu.itba.paw.interfaces.exceptions.conflict.LessThanCurrentParticipantsException;
import ar.edu.itba.paw.interfaces.exceptions.conflict.UserAlreadyInSessionException;
import ar.edu.itba.paw.interfaces.exceptions.notfound.ImageNotFoundException;
import ar.edu.itba.paw.models.Location;
import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.session.Participation;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.persistenceinterface.SessionDao;
import ar.edu.itba.paw.persistenceinterface.UserDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class SessionServiceImplTest {
    private static final long SESSION_ID = 4L;

    @Mock private SessionDao sessionDao;
    @Mock private UserDao userDao;
    @Mock private UserService userService;
    @Mock private MailService mailService;
    @Mock private ImageService imageService;

    private SessionServiceImpl service;

    @Before
    public void setUp() {
        service = new SessionServiceImpl(sessionDao, userService, userDao, mailService, imageService);
    }

    @Test
    public void createSessionAutomaticallyJoinsItsCreator() {
        UUID creatorId = UUID.randomUUID();
        Session session = session(user("creator@example.com"));
        Participation participation = mock(Participation.class);
        when(sessionDao.create(creatorId, "description", Location.PALERMO, Sports.FOOTBALL, 6, "group", false))
                .thenReturn(Optional.of(session));
        when(sessionDao.isUserJoinedInSession(creatorId, SESSION_ID)).thenReturn(false);
        when(sessionDao.findSessionById(SESSION_ID)).thenReturn(Optional.of(session));
        when(sessionDao.getSessionCreator(SESSION_ID)).thenReturn(Optional.of(session.getCreator()));
        User creator = session.getCreator();
        creator.setuId(creatorId);
        when(userDao.findById(creatorId)).thenReturn(Optional.of(creator));
        when(sessionDao.joinSession(creatorId, SESSION_ID)).thenReturn(participation);

        assertSame(session, service.createSession(creatorId, "description", Location.PALERMO, Sports.FOOTBALL, 6, "group", false));
        verify(sessionDao).joinSession(creatorId, SESSION_ID);
    }

    @Test(expected = UserAlreadyInSessionException.class)
    public void joinSessionRejectsExistingParticipants() {
        UUID userId = UUID.randomUUID();
        when(sessionDao.isUserJoinedInSession(userId, SESSION_ID)).thenReturn(true);

        service.joinSession(userId, SESSION_ID);
    }

    @Test
    public void joinSessionNotifiesTheCreatorAboutANewMember() {
        User creator = user("creator@example.com");
        User newMember = user("member@example.com");
        Session session = session(creator);
        Participation participation = mock(Participation.class);
        when(sessionDao.isUserJoinedInSession(newMember.getuId(), SESSION_ID)).thenReturn(false);
        when(sessionDao.findSessionById(SESSION_ID)).thenReturn(Optional.of(session));
        when(sessionDao.getSessionCreator(SESSION_ID)).thenReturn(Optional.of(creator));
        when(userDao.findById(newMember.getuId())).thenReturn(Optional.of(newMember));
        when(sessionDao.joinSession(newMember.getuId(), SESSION_ID)).thenReturn(participation);

        assertSame(participation, service.joinSession(newMember.getuId(), SESSION_ID));
        verify(mailService).sendNewMemberEmail(eq(creator.getMail()), eq(newMember.getMail()), eq("group"), eq(Location.PALERMO.getDisplayName()), eq(SESSION_ID), any());
    }

    @Test(expected = InvalidStatusException.class)
    public void getSessionParticipationsRejectsUnknownStatuses() {
        when(sessionDao.findSessionById(SESSION_ID)).thenReturn(Optional.of(session(user("creator@example.com"))));

        service.getSessionParticipations(SESSION_ID, "UNKNOWN");
    }

    @Test(expected = ImageNotFoundException.class)
    public void updateSessionRejectsAnUnknownImage() {
        when(sessionDao.findSessionById(SESSION_ID)).thenReturn(Optional.of(session(user("creator@example.com"))));
        when(imageService.exists(99L)).thenReturn(false);

        service.updateSession(SESSION_ID, null, null, null, null, 99L);
    }

    @Test(expected = LessThanCurrentParticipantsException.class)
    public void updateSessionCannotSetCapacityBelowCurrentParticipants() {
        Session session = session(user("creator@example.com"));
        session.setParticipations(java.util.Set.of());
        when(sessionDao.findSessionById(SESSION_ID)).thenReturn(Optional.of(session));

        service.updateSession(SESSION_ID, null, null, -1, null, null);
    }

    @Test(expected = AccessDeniedException.class)
    public void anonymousUsersCannotUseUserSpecificSessionFilters() {
        service.getFilteredSessionsWithPage(null, null, null, null, null, UUID.randomUUID(), null, null, null, false, null, null, 1, 10);
    }

    private static Session session(User creator) {
        Session session = new Session(Sports.FOOTBALL, creator, "description", Location.PALERMO, LocalDate.now(), 6, "group", false);
        session.setsId(SESSION_ID);
        return session;
    }

    private static User user(String email) {
        User user = new User(email, "password", "first", "last", "en", false, true);
        user.setuId(UUID.randomUUID());
        return user;
    }
}

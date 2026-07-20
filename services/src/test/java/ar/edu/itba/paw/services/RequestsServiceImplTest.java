package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.exceptions.badrequest.InvalidFriendFilters;
import ar.edu.itba.paw.interfaces.exceptions.badrequest.InvalidSenderId;
import ar.edu.itba.paw.interfaces.exceptions.conflict.UserAlreadyInSessionException;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.friends.Friendship;
import ar.edu.itba.paw.models.friends.FriendshipStatus;
import ar.edu.itba.paw.models.session.Participation;
import ar.edu.itba.paw.models.session.ParticipationStatus;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.persistenceinterface.RequestsDao;
import ar.edu.itba.paw.persistenceinterface.UserDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class RequestsServiceImplTest {
    private static final long SESSION_ID = 7L;
    private static final long FRIENDSHIP_ID = 9L;

    @Mock private RequestsDao requestsDao;
    @Mock private UserDao userDao;
    @Mock private SessionService sessionService;
    @Mock private MailService mailService;

    private RequestsServiceImpl service;

    @Before
    public void setUp() {
        service = new RequestsServiceImpl(requestsDao, userDao, sessionService, mailService);
    }

    @Test(expected = UserAlreadyInSessionException.class)
    public void requestJoinRejectsUsersWhoAlreadyBelongToTheSession() {
        Session session = session(false);
        User user = user("member@example.com", false);
        when(sessionService.isUserJoinedInSession(user.getuId(), SESSION_ID)).thenReturn(true);

        service.requestJoin(session, user);

        verify(requestsDao, never()).requestJoin(any(Session.class), any(User.class));
    }

    @Test
    public void joinSessionImmediatelyJoinsPublicSessions() {
        Session session = session(false);
        UUID userId = UUID.randomUUID();
        Participation participation = mock(Participation.class);
        when(sessionService.findByIdOptional(SESSION_ID)).thenReturn(Optional.of(session));
        when(sessionService.countParticipants(SESSION_ID)).thenReturn(1);
        when(sessionService.joinSession(userId, SESSION_ID)).thenReturn(participation);

        assertSame(participation, service.joinSession(SESSION_ID, userId));
        verify(requestsDao, never()).requestJoin(any(Session.class), any(User.class));
    }

    @Test(expected = InvalidFriendFilters.class)
    public void getFriendshipsRequiresASenderOrReceiverFilter() {
        service.getFriendships(null, null, null, null, null, null, 1, 10);
    }

    @Test(expected = InvalidSenderId.class)
    public void sendFriendRequestRejectsAnImpersonatedSender() {
        service.sendFriendRequest(UUID.randomUUID(), "receiver@example.com", UUID.randomUUID());
    }

    @Test
    public void sendFriendRequestCreatesARequestWhenThereIsNoExistingRelationship() {
        UUID senderId = UUID.randomUUID();
        User sender = user("sender@example.com", false);
        sender.setuId(senderId);
        User receiver = user("receiver@example.com", false);
        Friendship friendship = new Friendship(sender, receiver, FriendshipStatus.PENDING);
        when(userDao.findById(senderId)).thenReturn(Optional.of(sender));
        when(userDao.findByEmail(receiver.getMail())).thenReturn(Optional.of(receiver));
        when(requestsDao.existsFriendRequestOrFriendship(senderId, receiver.getuId())).thenReturn(false);
        when(requestsDao.existsFriendRequest(receiver.getuId(), senderId)).thenReturn(false);
        when(requestsDao.sendFriendRequest(senderId, receiver.getuId())).thenReturn(friendship);

        assertSame(friendship, service.sendFriendRequest(senderId, receiver.getMail(), senderId));
        verify(mailService).sendFriendRequestEmail(eq(receiver.getMail()), eq(sender.getMail()), eq(receiver.getuId()), any());
    }

    @Test
    public void cancelFriendshipRemovesAnAcceptedRelationship() {
        User user = user("user@example.com", false);
        User friend = user("friend@example.com", false);
        Friendship friendship = new Friendship(user, friend, FriendshipStatus.ACCEPTED);
        when(requestsDao.getFriendship(FRIENDSHIP_ID)).thenReturn(Optional.of(friendship));

        service.cancelFriendship(user.getuId(), FRIENDSHIP_ID);

        verify(requestsDao).removeFriend(user.getuId(), friend.getuId());
    }

    @Test
    public void acceptFriendRequestAcceptsOnlyTheRequestRecipient() {
        User requester = user("requester@example.com", false);
        User recipient = user("recipient@example.com", false);
        Friendship friendship = new Friendship(requester, recipient, FriendshipStatus.PENDING);
        when(requestsDao.getFriendship(FRIENDSHIP_ID)).thenReturn(Optional.of(friendship));

        service.acceptFriendRequest(recipient.getuId(), FRIENDSHIP_ID);

        verify(requestsDao).acceptFriendRequest(recipient.getuId(), requester.getuId());
    }

    @Test
    public void acceptFriendRequestIsTransactional() throws NoSuchMethodException {
        Method method = RequestsServiceImpl.class.getMethod("acceptFriendRequest", UUID.class, long.class);

        assertNotNull(method.getAnnotation(Transactional.class));
    }

    @Test
    public void invitedUserCanHandleTheirOwnInvitation() {
        User owner = user("owner@example.com", false);
        User invited = user("invited@example.com", false);
        Participation existing = new Participation(session(true), invited, ParticipationStatus.INVITED);
        Participation accepted = new Participation(session(true), invited, ParticipationStatus.ACCEPTED);
        when(requestsDao.findParticipation(SESSION_ID, invited.getuId())).thenReturn(Optional.of(existing));
        when(sessionService.getSessionCreator(SESSION_ID)).thenReturn(owner);
        when(requestsDao.handleParticipation(SESSION_ID, invited.getuId(), ParticipationStatus.ACCEPTED))
                .thenReturn(Optional.of(accepted));

        assertSame(accepted, service.handleParticipation(SESSION_ID, invited.getuId(), ParticipationStatus.ACCEPTED, invited.getuId()));
    }

    private static Session session(boolean isPrivate) {
        Session session = new Session(null, user("owner@example.com", false), "description", null, LocalDate.now(), 4, "group", isPrivate);
        session.setsId(SESSION_ID);
        return session;
    }

    private static User user(String email, boolean guest) {
        User user = new User(email, "password", "first", "last", "en", guest, true);
        user.setuId(UUID.randomUUID());
        return user;
    }
}

package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.friends.Friendship;
import ar.edu.itba.paw.models.session.Participation;
import ar.edu.itba.paw.models.session.ParticipationStatus;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.persistenceinterface.RequestsDao;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.Assert.*;

public class RequestDaoJpaTest extends AbstractJpaTest {
    @Autowired private RequestsDao requestsDao;

    @Test
    public void requestJoinCreatesAndUpdatesParticipationStatus() {
        User creator = persistUser("creator@example.com");
        User requester = persistUser("requester@example.com");
        Session session = persistSession(creator, Sports.FOOTBALL);
        flushAndClear();

        Participation pending = requestsDao.requestJoin(session, requester);
        flushAndClear();
        assertEquals(ParticipationStatus.PENDING, requestsDao.findParticipation(session.getsId(), requester.getuId()).orElseThrow().getStatus());

        Participation accepted = requestsDao.handleParticipation(session.getsId(), requester.getuId(), ParticipationStatus.ACCEPTED).orElseThrow();
        assertEquals(pending.getId(), accepted.getId());
        assertEquals(ParticipationStatus.ACCEPTED, accepted.getStatus());
    }

    @Test
    public void sendInvitationCreatesAnInvitedParticipation() {
        User creator = persistUser("creator@example.com");
        User invited = persistUser("invited@example.com");
        Session session = persistSession(creator, Sports.TENNIS);
        flushAndClear();

        Participation invitation = requestsDao.sendInvitationToSession(session.getsId(), invited.getuId()).orElseThrow();
        flushAndClear();

        assertEquals(ParticipationStatus.INVITED, invitation.getStatus());
        assertEquals(ParticipationStatus.INVITED, requestsDao.findParticipation(session.getsId(), invited.getuId()).orElseThrow().getStatus());
    }

    @Test
    public void friendRequestsCanBeCreatedDetectedAndRejected() {
        User sender = persistUser("sender@example.com");
        User receiver = persistUser("receiver@example.com");
        flushAndClear();

        Friendship request = requestsDao.sendFriendRequest(sender.getuId(), receiver.getuId());
        flushAndClear();
        assertTrue(requestsDao.existsFriendRequest(sender.getuId(), receiver.getuId()));
        assertTrue(requestsDao.existsFriendRequestOrFriendship(sender.getuId(), receiver.getuId()));

        requestsDao.rejectFriendRequest(sender.getuId(), receiver.getuId());
        flushAndClear();
        assertFalse(requestsDao.existsFriendRequest(sender.getuId(), receiver.getuId()));
    }
}

package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.friends.Friendship;
import ar.edu.itba.paw.models.friends.FriendshipStatus;
import ar.edu.itba.paw.models.session.Participation;
import ar.edu.itba.paw.models.session.ParticipationStatus;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.persistenceinterface.RequestsDao;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.Assert.*;

public class RequestDaoJpaTest extends AbstractJpaTest {

    @Autowired
    private RequestsDao requestsDao;

    @Test
    public void testRequestJoin() {
        // Arrange
        User creator = persistUser("creator@example.com");
        User requester = persistUser("requester@example.com");
        Session session = persistSession(creator, Sports.FOOTBALL);
        flushAndClear();

        // Act
        Participation pending = requestsDao.requestJoin(session, requester);
        flushAndClear();

        // Assert
        Participation found = em.find(Participation.class, pending.getId());
        assertNotNull(found);
        assertEquals(ParticipationStatus.PENDING, found.getStatus());
    }

    @Test
    public void testHandleParticipation() {
        // Arrange
        User creator = persistUser("creator@example.com");
        User requester = persistUser("requester@example.com");
        Session session = persistSession(creator, Sports.FOOTBALL);
        Participation pendingParticipation = new Participation(session, requester, ParticipationStatus.PENDING);
        em.persist(pendingParticipation);
        flushAndClear();

        // Act
        requestsDao.handleParticipation(session.getsId(), requester.getuId(), ParticipationStatus.ACCEPTED);
        flushAndClear();

        // Assert
        Participation found = em.find(Participation.class, pendingParticipation.getId());
        assertEquals(ParticipationStatus.ACCEPTED, found.getStatus());
    }

    @Test
    public void testSendInvitationToSession() {
        // Arrange
        User creator = persistUser("creator@example.com");
        User invited = persistUser("invited@example.com");
        Session session = persistSession(creator, Sports.TENNIS);
        flushAndClear();

        // Act
        Participation invitation = requestsDao.sendInvitationToSession(session.getsId(), invited.getuId()).orElseThrow();
        flushAndClear();

        // Assert
        Participation found = em.find(Participation.class, invitation.getId());
        assertNotNull(found);
        assertEquals(ParticipationStatus.INVITED, found.getStatus());
    }

    @Test
    public void testSendFriendRequest() {
        // Arrange
        User sender = persistUser("sender@example.com");
        User receiver = persistUser("receiver@example.com");
        flushAndClear();

        // Act
        requestsDao.sendFriendRequest(sender.getuId(), receiver.getuId());
        flushAndClear();

        // Assert
        long count = em.createQuery("SELECT count(f) FROM Friendship f", Long.class).getSingleResult();
        assertEquals(1L, count);
    }

    @Test
    public void testExistsFriendRequest() {
        // Arrange
        User sender = persistUser("sender@example.com");
        User receiver = persistUser("receiver@example.com");
        Friendship fr = new Friendship(sender, receiver, FriendshipStatus.PENDING);
        em.persist(fr);
        flushAndClear();

        // Act
        boolean exists = requestsDao.existsFriendRequest(sender.getuId(), receiver.getuId());

        // Assert
        assertTrue(exists);
    }

    @Test
    public void testExistsFriendRequestOrFriendship() {
        // Arrange
        User sender = persistUser("sender@example.com");
        User receiver = persistUser("receiver@example.com");
        Friendship fr = new Friendship(sender, receiver, FriendshipStatus.PENDING);
        em.persist(fr);
        flushAndClear();

        // Act
        boolean exists = requestsDao.existsFriendRequestOrFriendship(sender.getuId(), receiver.getuId());

        // Assert
        assertTrue(exists);
    }

    @Test
    public void testRejectFriendRequest() {
        // Arrange
        User sender = persistUser("sender@example.com");
        User receiver = persistUser("receiver@example.com");
        Friendship fr = new Friendship(sender, receiver, FriendshipStatus.PENDING);
        em.persist(fr);
        flushAndClear();

        // Act
        requestsDao.rejectFriendRequest(sender.getuId(), receiver.getuId());
        flushAndClear();

        // Assert
        long count = em.createQuery("SELECT count(f) FROM Friendship f", Long.class).getSingleResult();
        assertEquals(0L, count);
    }
}
package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.Location;
import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.session.Participation;
import ar.edu.itba.paw.models.session.ParticipationStatus;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.persistenceinterface.SessionDao;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;

public class SessionDaoJpaTest extends AbstractJpaTest {

    @Autowired
    private SessionDao sessionDao;

    @Test
    public void testCreate() {
        // Arrange
        User creator = persistUser("creator@example.com");

        // Act
        Session created = sessionDao.create(creator.getuId(), "description", Location.PALERMO, Sports.FOOTBALL, 6, "group", true).orElseThrow();
        flushAndClear();

        // Assert: Use EntityManager to strictly verify the persistence
        Session found = em.find(Session.class, created.getsId());
        assertNotNull(found);
        assertEquals(creator.getuId(), found.getCreator().getuId());
        assertEquals(Sports.FOOTBALL, found.getSport());
        assertTrue(found.isPrivate());
    }

    @Test
    public void testFindSessionByIdFound() {
        // Arrange
        User creator = persistUser("creator@example.com");
        Session session = persistSession(creator, Sports.FOOTBALL);
        flushAndClear();

        // Act
        Optional<Session> found = sessionDao.findSessionById(session.getsId());

        // Assert
        assertTrue(found.isPresent());
        assertEquals(session.getsId(), found.get().getsId());
    }

    @Test
    public void testFindSessionByIdReturnsEmptyForAnUnknownSession() {
        // Act
        Optional<Session> found = sessionDao.findSessionById(999L);

        // Assert
        assertFalse(found.isPresent());
    }

    @Test
    public void testJoinSession() {
        // Arrange
        User creator = persistUser("creator@example.com");
        User member = persistUser("member@example.com");
        Session session = persistSession(creator, Sports.TENNIS);
        flushAndClear();

        // Act
        Participation participation = sessionDao.joinSession(member.getuId(), session.getsId());
        flushAndClear();

        // Assert: Verify directly against the database context
        Participation found = em.find(Participation.class, participation.getId());
        assertNotNull(found);
        assertEquals(ParticipationStatus.ACCEPTED, found.getStatus());
        assertEquals(member.getuId(), found.getUser().getuId());
        assertEquals(session.getsId(), found.getSession().getsId());
    }

    @Test
    public void testIsUserJoinedInSession() {
        // Arrange
        User creator = persistUser("creator@example.com");
        User member = persistUser("member@example.com");
        Session session = persistSession(creator, Sports.TENNIS);

        Participation participation = new Participation(session, member, ParticipationStatus.ACCEPTED);
        em.persist(participation);
        flushAndClear();

        // Act
        boolean isJoined = sessionDao.isUserJoinedInSession(member.getuId(), session.getsId());

        // Assert
        assertTrue(isJoined);
    }

    @Test
    public void testGetSessionParticipations() {
        // Arrange
        User creator = persistUser("creator@example.com");
        User member = persistUser("member@example.com");
        Session session = persistSession(creator, Sports.TENNIS);
        Participation participation = new Participation(session, member, ParticipationStatus.ACCEPTED);
        em.persist(participation);
        flushAndClear();

        // Act
        List<Participation> participations = sessionDao.getSessionParticipations(session.getsId(), "accepted");

        // Assert
        assertEquals(1, participations.size());
        assertEquals(member.getuId(), participations.getFirst().getUser().getuId());
    }

    @Test
    public void testUpdateSession() {
        // Arrange
        User creator = persistUser("creator@example.com");
        Session session = persistSession(creator, Sports.FOOTBALL);

        Image image = new Image();
        image.setContent(new byte[] {1});
        image.setImageType("image/png");
        em.persist(image);
        flushAndClear();

        // Act
        Session updated = sessionDao.updateSession(session.getsId(), "updated", Location.BELGRANO, 10, "renamed", image.getImageId());
        flushAndClear();

        // Assert: Use EntityManager to strictly verify changes
        Session found = em.find(Session.class, session.getsId());
        assertEquals("updated", found.getDescription());
        assertEquals(Location.BELGRANO, found.getLocation());
        assertEquals(10, found.getMaxPlayers());
        assertEquals("renamed", found.getGroupName());
        assertNotNull(found.getImage());
        assertEquals(image.getImageId(), found.getImage().getImageId());
    }
}
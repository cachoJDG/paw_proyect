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

import java.util.Optional;

import static org.junit.Assert.*;

public class SessionDaoJpaTest extends AbstractJpaTest {
    @Autowired private SessionDao sessionDao;

    @Test
    public void createPersistsSessionDetailsAndCreator() {
        User creator = persistUser("creator@example.com");
        Session created = sessionDao.create(creator.getuId(), "description", Location.PALERMO, Sports.FOOTBALL, 6, "group", true).orElseThrow();
        flushAndClear();

        Session found = sessionDao.findSessionById(created.getsId()).orElseThrow();
        assertEquals(creator.getuId(), found.getCreator().getuId());
        assertEquals(Sports.FOOTBALL, found.getSport());
        assertTrue(found.isPrivate());
    }

    @Test
    public void joinSessionCreatesAnAcceptedParticipation() {
        User creator = persistUser("creator@example.com");
        User member = persistUser("member@example.com");
        Session session = persistSession(creator, Sports.TENNIS);
        flushAndClear();

        Participation participation = sessionDao.joinSession(member.getuId(), session.getsId());
        flushAndClear();

        assertEquals(ParticipationStatus.ACCEPTED, participation.getStatus());
        assertTrue(sessionDao.isUserJoinedInSession(member.getuId(), session.getsId()));
        assertEquals(1, sessionDao.getSessionParticipations(session.getsId(), "accepted").size());
    }

    @Test
    public void updateSessionChangesOnlyTheProvidedFields() {
        User creator = persistUser("creator@example.com");
        Session session = persistSession(creator, Sports.FOOTBALL);
        Image image = new Image();
        image.setContent(new byte[] {1});
        image.setImageType("image/png");
        em.persist(image);
        flushAndClear();

        Session updated = sessionDao.updateSession(session.getsId(), "updated", Location.BELGRANO, 10, "renamed", image.getImageId());
        flushAndClear();

        Session found = sessionDao.findSessionById(updated.getsId()).orElseThrow();
        assertEquals("updated", found.getDescription());
        assertEquals(Location.BELGRANO, found.getLocation());
        assertEquals(10, found.getMaxPlayers());
        assertEquals("renamed", found.getGroupName());
        assertEquals(image.getImageId(), found.getImage().getImageId());
    }

    @Test
    public void findSessionByIdReturnsEmptyForAnUnknownSession() {
        assertFalse(sessionDao.findSessionById(999L).isPresent());
    }
}

package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.event.*;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.persistenceinterface.EventsDao;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class EventsDaoJpaTest extends AbstractJpaTest {

    @Autowired
    private EventsDao eventsDao;

    @Test
    public void testCreateEvents() {
        // Arrange
        User creator = persistUser("creator@example.com");
        Session session = persistSession(creator, Sports.FOOTBALL);

        // Act
        Events created = eventsDao.createEvents(session.getsId(), LocalDateTime.now().plusDays(1), "pitch", 10, 0, 0L).orElseThrow();
        flushAndClear();

        // Assert: Use EntityManager directly instead of DAO to read
        Events found = em.find(Events.class, created.getEvId());
        assertNotNull(found);
        assertEquals(session.getsId(), found.getSession().getsId());
        assertEquals("pitch", found.getLocation());
        assertEquals(10, found.getMaxParticipants());
    }

    @Test
    public void testGetEvent() {
        // Arrange
        User creator = persistUser("creator@example.com");
        Session session = persistSession(creator, Sports.FOOTBALL);
        Events event = persistEvent(session, false);
        flushAndClear();

        // Act
        Events found = eventsDao.getEvent(event.getEvId()).orElseThrow();

        // Assert
        assertEquals(event.getEvId(), found.getEvId());
        assertEquals(session.getsId(), found.getSession().getsId());
    }

    @Test
    public void testAddUserToEvent() {
        // Arrange
        User creator = persistUser("creator@example.com");
        Session session = persistSession(creator, Sports.FOOTBALL);
        Events event = persistEvent(session, false);
        flushAndClear();

        // Act
        eventsDao.addUserToEvent(event.getEvId(), creator.getuId(), Sports.FOOTBALL);
        flushAndClear();

        // Assert
        assertTrue(em.find(Events.class, event.getEvId()).getParticipants().stream()
                .anyMatch(participant -> participant.getuId().equals(creator.getuId())));
    }

    @Test
    public void testCountParticipants() {
        // Arrange
        User creator = persistUser("creator@example.com");
        Session session = persistSession(creator, Sports.FOOTBALL);
        Events event = persistEvent(session, false);
        FootballEventStat fstat = new FootballEventStat(em.find(Events.class,event.getEvId()), em.getReference(User.class,creator.getuId()), 0, 0, 0, "none", 0);
        em.persist(fstat);
        flushAndClear();

        // Act
        long count = eventsDao.countParticipants(event.getEvId());

        // Assert
        assertEquals(1, count);
    }

    @Test
    public void testSaveAndGetTeams() {
        // Arrange
        User creator = persistUser("creator@example.com");
        User opponent = persistUser("opponent@example.com");
        Session session = persistSession(creator, Sports.FOOTBALL);
        Events event = persistEvent(session, false);
        FootballEventStat fstat = new FootballEventStat(em.find(Events.class,event.getEvId()), em.getReference(User.class,creator.getuId()), 0, 0, 0, "none", 0);
        em.persist(fstat);
        FootballEventStat fstat2 = new FootballEventStat(em.find(Events.class,event.getEvId()), em.getReference(User.class,opponent.getuId()), 0, 0, 0, "none", 0);
        em.persist(fstat2);
//        eventsDao.addUserToEvent(event.getEvId(), creator.getuId(), Sports.FOOTBALL);
//        eventsDao.addUserToEvent(event.getEvId(), opponent.getuId(), Sports.FOOTBALL);
        flushAndClear();

        // Act
        eventsDao.saveTeams(event.getEvId(), Map.of(1, List.of(creator.getuId()), 2, List.of(opponent.getuId())), Sports.FOOTBALL);
        flushAndClear();

    }

    @Test
    public void testSaveFootballPlayerStatsAndGetResult() {
        // Arrange
        User creator = persistUser("creator@example.com");
        User opponent = persistUser("opponent@example.com");
        Session session = persistSession(creator, Sports.FOOTBALL);
        Events event = persistEvent(session, false);
        FootballEventStat fstat = new FootballEventStat(em.find(Events.class,event.getEvId()), em.getReference(User.class,creator.getuId()), 0, 0, 1, "none", 0);
        em.persist(fstat);
        FootballEventStat fstat2 = new FootballEventStat(em.find(Events.class,event.getEvId()), em.getReference(User.class,opponent.getuId()), 0, 0, 2, "none", 0);
        em.persist(fstat2);
        flushAndClear();

        // Act
        eventsDao.saveFootballPlayerStats(event.getEvId(), creator.getuId(), 3, 1, 1, "none", 90);
        eventsDao.saveFootballPlayerStats(event.getEvId(), opponent.getuId(), 1, 0, 2, "none", 90);
        flushAndClear();

        // Assert
        FootballScore score = eventsDao.getFootballEventResult(event.getEvId()).orElseThrow();
        assertEquals(3, score.getScoreTeam1());
        assertEquals(1, score.getScoreTeam2());
    }

    @Test
    public void testEditEvent() {
        // Arrange
        User creator = persistUser("creator@example.com");
        Events event = persistEvent(persistSession(creator, Sports.TENNIS), false);
        LocalDateTime scheduledAt = LocalDateTime.now().plusDays(2);
        flushAndClear();

        // Act
        eventsDao.editEvent(event.getEvId(), scheduledAt, "new court", 6, true);
        flushAndClear();

        // Assert: Use EntityManager to strictly verify changes
        Events updated = em.find(Events.class, event.getEvId());
        assertEquals("new court", updated.getLocation());
        assertEquals(6, updated.getMaxParticipants());
        assertTrue(updated.isFinished());
    }

    @Test
    public void testSetAlreadyUploaded() {
        // Arrange
        User creator = persistUser("creator@example.com");
        Events event = persistEvent(persistSession(creator, Sports.TENNIS), false);
        flushAndClear();

        // Act
        eventsDao.setAlreadyUploaded(event.getEvId());
        flushAndClear();

        // Assert
        Events updated = em.find(Events.class, event.getEvId());
        assertTrue(updated.isAlreadyUploaded());
    }

    @Test
    public void testSetInvalidEvent() {
        // Arrange
        User creator = persistUser("creator@example.com");
        Events event = persistEvent(persistSession(creator, Sports.TENNIS), false);
        flushAndClear();

        // Act
        eventsDao.setInvalidEvent(event.getEvId(), true);
        flushAndClear();

        // Assert
        Events updated = em.find(Events.class, event.getEvId());
        assertTrue(updated.isInvalid());
    }

    @Test
    public void testSaveWinningTeam() {
        // Arrange
        User creator = persistUser("creator@example.com");
        Events event = persistEvent(persistSession(creator, Sports.TENNIS), false);
        flushAndClear();

        // Act
        eventsDao.saveWinningTeam(event.getEvId(), 2);
        flushAndClear();

        // Assert
        Events updated = em.find(Events.class, event.getEvId());
        assertEquals(2, updated.getWinTeam());
    }
}
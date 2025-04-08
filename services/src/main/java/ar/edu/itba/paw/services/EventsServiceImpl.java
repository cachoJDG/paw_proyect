package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.EventsService;
import ar.edu.itba.paw.models.Events;
import ar.edu.itba.paw.models.Football_Event;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.persistenceinterface.EventsDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class EventsServiceImpl implements EventsService {
    private final EventsDao eventsDao;

    @Autowired
    public EventsServiceImpl(final EventsDao eventsDao) {
        this.eventsDao = eventsDao;
    }
        @Override
        public List<Events> findEventsBySessionId(long sessionId) {
            return eventsDao.findEventsBySessionId(sessionId);
        }

    @Override
    public Optional<Events> createEvents(long sessionId, Timestamp eventDate, String eventLocation, int maxAttendees, int winner) {
        return eventsDao.createEvents(sessionId, eventDate, eventLocation, maxAttendees, winner);
    }

    @Override
    public boolean isInEvent(long eventId, long userId) {
        return eventsDao.isInEvent(eventId, userId);
    }

    @Override
    public Integer getPlayersJoined(long sessionId) {
        return eventsDao.getPlayersJoined(sessionId);
    }

    @Override
    public void addUserToEvent(long eventId, long uId) {
        eventsDao.addUserToEvent(eventId, uId);
    }

    @Override
    public List<String> peopleInEvent(long eventId) {
        return eventsDao.peopleInEvent(eventId);
    }
    @Override
    public void savePlayerStats(long eventId, long userId, int goals, int assists, int teams, String card_status, int minutes_played) {
        eventsDao.savePlayerStats(eventId, userId, goals, assists, teams, card_status, minutes_played);
    }
    @Override
    public boolean saveTeams(UUID eventId, List<List<User>> teams) {
        return eventsDao.saveTeams(eventId, teams);
    }
    @Override
    public List<Football_Event> getAlldata(long eventId) {
        return eventsDao.getAlldata(eventId);
    }

    public Map<Integer, List<User>> getTeams(long eventId) {
        // Convert the long ID to a UUID
        UUID eventUuid = generateUuidFromLong(eventId);
        return eventsDao.getTeams(eventUuid);
    }

    /**
     * Converts a long ID to a deterministic UUID
     */
    private UUID generateUuidFromLong(long id) {
        // Create a deterministic UUID based on the long ID
        return UUID.nameUUIDFromBytes(String.valueOf(id).getBytes());
    }
}

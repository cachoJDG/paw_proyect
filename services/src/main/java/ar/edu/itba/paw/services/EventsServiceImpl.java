package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.EventsService;
import ar.edu.itba.paw.models.Events;
import ar.edu.itba.paw.persistenceinterface.EventsDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.List;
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
        public List<Events> findEventsBySessionId(UUID sessionId) {
            return eventsDao.findEventsBySessionId(sessionId);
        }

    @Override
    public Optional<Events> createEvents(UUID sessionId, Timestamp eventDate, String eventLocation, int maxAttendees, int winner) {
        return eventsDao.createEvents(sessionId, eventDate, eventLocation, maxAttendees, winner);
    }

}

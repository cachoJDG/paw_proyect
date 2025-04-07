package ar.edu.itba.paw.persistenceinterface;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import ar.edu.itba.paw.models.Events;

public interface EventsDao {
    Optional<Events> createEvents(UUID sessionId, Timestamp eventDate, String eventLocation, int maxAttendees, int winner);

    List<Events> findEventsBySessionId(UUID sessionId);
}

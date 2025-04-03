package ar.edu.itba.paw.persistenceinterface;

import java.util.Optional;
import ar.edu.itba.paw.models.Events;

public interface EventsDao {
    Optional<Events> createEvents(long sessionId, String eventDate, String eventLocation, int maxAttendees, int winner);

    Optional<Events> findEventsBySessionId(long sessionId);
}

package ar.edu.itba.paw.persistenceinterface;

import java.util.List;
import java.util.Optional;
import ar.edu.itba.paw.models.Events;

public interface EventsDao {
    Optional<Events> createEvents(long sessionId, String eventDate, String eventLocation, int maxAttendees, int winner);

    List<Events> findEventsBySessionId(long sessionId);
}

package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Events;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


public interface EventsService {

    List<Events> findEventsBySessionId(UUID sessionId);

    Optional<Events> createEvents(UUID sessionId, Timestamp eventDate, String eventLocation, int maxAttendees, int winner);
}



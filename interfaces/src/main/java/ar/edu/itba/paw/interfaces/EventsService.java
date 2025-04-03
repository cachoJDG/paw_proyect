package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Events;

import java.util.Optional;

public interface EventsService {

    Optional<Events> findEventsBySessionId(long sessionId);
}



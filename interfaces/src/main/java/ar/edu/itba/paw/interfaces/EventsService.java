package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Events;

import java.util.List;
import java.util.Optional;

public interface EventsService {

    List<Events> findEventsBySessionId(long sessionId);
}



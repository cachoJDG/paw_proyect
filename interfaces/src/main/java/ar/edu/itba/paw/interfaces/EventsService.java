package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Events;
import ar.edu.itba.paw.models.Football_Event;
import ar.edu.itba.paw.models.User;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface EventsService {

    List<Events> findEventsBySessionId(long sessionId);

    Optional<Events> createEvents(long sessionId, Timestamp eventDate, String eventLocation, int maxAttendees, int winner);

    boolean isInEvent(long eventId, long userId);

    Integer getPlayersJoined(long sessionId);

    void addUserToEvent(long eventId, long uId);

    List<String> peopleInEvent(long eventId);

    boolean saveTeams(UUID eventId, List<List<User>> teams);

    Map<Integer, List<User>> getTeams(long eventId);

    List<Football_Event> getAlldata(long eventId);

    void savePlayerStats(long eventId,long userId, int goals, int assists, int teams, String card_status, int minutes_played);
}


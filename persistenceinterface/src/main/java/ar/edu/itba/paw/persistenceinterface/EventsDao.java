package ar.edu.itba.paw.persistenceinterface;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import ar.edu.itba.paw.models.Events;
import ar.edu.itba.paw.models.User;

public interface EventsDao {
    Optional<Events> createEvents(long sessionId, Timestamp eventDate, String eventLocation, int maxAttendees, int winner);

    List<Events> findEventsBySessionId(long sessionId);

    boolean isInEvent(long eventId, long userId);

    Integer getPlayersJoined(long sessionId);

    void addUserToEvent(long eventId, long uId);

    List<String> peopleInEvent(long eventId);

    boolean saveTeams(long eventId, Map<Integer,List<Long>> teams);

    Map<Integer, List<User>> getTeams(long eventId);
}

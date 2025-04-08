package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Events;
import ar.edu.itba.paw.models.User;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

public interface EventsService {

    List<Events> findEventsBySessionId(long sessionId);

    Optional<Events> createEvents(long sessionId, Timestamp eventDate, String eventLocation, int maxAttendees, int winner);

    boolean isInEvent(long eventId, long userId);

    Integer getPlayersJoined(long sessionId);

    void addUserToEvent(long eventId, long uId);

    List<String> peopleInEvent(long eventId);

    <T> boolean saveTeams(long eventId, List<T> teams, Function<List<T>, Map<Integer,List<Long>>> mapper);

    //<T> boolean saveTeams(long eventId, List<T> teams, Function<T,Integer> mapper);
    Map<Integer, List<User>> getTeams(long eventId);
}



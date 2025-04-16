package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Events;
import ar.edu.itba.paw.models.Football_Event;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserWithStats;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

public interface EventsService {

    List<Events> findEventsBySessionId(long sessionId);

    Optional<Events> createEvents(long sessionId, Timestamp eventDate, String eventLocation, int maxAttendees, int winner);

    boolean isInEvent(long eventId, UUID userId);

    Integer getPlayersJoined(long sessionId);

    void addUserToEvent(long eventId, UUID uId);

    List<String> peopleInEvent(long eventId);

    <T> boolean saveTeams(long eventId, List<T> teams, Function<List<T>, Map<Integer,List<UUID>>> mapper);

    //<T> boolean saveTeams(long eventId, List<T> teams, Function<T,Integer> mapper);
    Map<Integer, List<User>> getTeams(long eventId);

    List<UserWithStats> getAlldata(long eventId);

    Map<Integer, List<UserWithStats>> getTeamsWithStats(long eventId);

    void savePlayerStats(long eventId,UUID userId, int goals, int assists, int teams, String card_status, int minutes_played);

    void saveWinningTeam(long eventId, int winner);

    Optional<Events> getEventDetails(long eventId);
}


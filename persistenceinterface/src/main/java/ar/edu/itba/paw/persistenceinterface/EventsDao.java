package ar.edu.itba.paw.persistenceinterface;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import ar.edu.itba.paw.models.Events;
import ar.edu.itba.paw.models.TennisEventStat;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserWithStats;

public interface EventsDao {
    Optional<Events> createEvents(long sessionId, Timestamp eventDate, String eventLocation, int maxAttendees, int winner, int participants);

    List<Events> findEventsBySessionId(long sessionId);

    boolean isInEvent(long eventId, UUID userId);

    Integer getPlayersJoined(long sessionId);

    void addUserToEvent(long eventId, UUID uId);

    void addUserToTennisEvent(long eventId, UUID uId);

    List<String> peopleInEvent(long eventId);

    Optional<Events> getEvent(long eventId);

    boolean saveTeams(long eventId, Map<Integer,List<UUID>> teams);

    boolean saveTennisTeams(long eventId, Map<Integer,List<UUID>> teams);

    void saveTennisStats(long eventId, UUID userId, Integer set1, Integer set2, Integer set3, Integer set4, Integer set5, int aces, int doubleFaults, int team);

    Map<Integer, List<User>> getTeams(long eventId);

    Map<Integer,List<User>> getTeamsTennis(long eventId);

    List<UserWithStats> getAlldata(long eventId);

    void savePlayerStats(long eventId,UUID userId, int goals, int assists, int teams, String card_status, int minutes_played);

    boolean isInTennisEvent(long eventId, UUID userId);

    void saveWinningTeam(long eventId, int winner);

    Map<Long, Boolean> getEventsJoinedByUser(long sessionId, UUID uId);

    List<TennisEventStat> getTennisInfo(long eventId);
}

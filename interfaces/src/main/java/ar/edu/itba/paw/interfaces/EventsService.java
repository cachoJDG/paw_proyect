package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.*;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;


public interface EventsService {

    List<Events> findEventsBySessionId(long sessionId, int page, int pageSize);

    List<Events> findEventsBySessionIdAndFinished(long sessionId, int page, int pageSize, boolean finished);

//    Map<String,List<Events>> getAllEventsByUserId(UUID userId);

    public List<Events> getUpcomingEventsByUserId(UUID u, int page, int pageSize);

    public List<Events> getPastEventsByUserId(UUID u, int page, int pageSize);

    List<Events> getUploadedEventsByUserId(UUID u, int page, int pageSize);

    Optional<Events> createEvents(long sessionId,UUID creator, Timestamp eventDate, String eventLocation, int maxAttendees, int winner);

    boolean isInEvent(long eventId, UUID userId);

    void addParticipantsToEvent(long eventId, List<UUID> uIds, Sports sport);

    Integer getPlayersJoined(long sessionId);

    String getEventLocation(long eventId);

    boolean isValidEvent(long eventId, long sessionId);

    void addUserToEvent(long eventId, UUID uId, Sports sports);


    void addUserToEvent(long eventId, long sessionId, UUID uId);

    List<String> peopleInEvent(long eventId);

    <T> void saveTeams(long eventId, List<T> teams, Function<List<T>, Map<Integer,List<UUID>>> mapper, Sports sports);

    //<T> boolean saveTeams(long eventId, List<T> teams, Function<T,Integer> mapper);
    Map<Integer, List<User>> getTeams(long eventId);

    Map<Integer, List<User>> getTeams(long eventId, long sessionId);

    List<UserWithStats<? extends EventStat>> getEventStatsWithUser(long eventId, long sessionId);

    List<SessionFootballStats> getSessionFootballStatsByEvent(long eventId);

    <T extends EventStat> List<UserWithStats<T>> getSportEventStatsWithUser(long eventId, long sessionId, Sports sports);

    List<UserWithStats<FootballEventStat>> getFootballEventStatsWithUser(long eventId, long sessionId);

    List<UserWithStats<TennisEventStat>> getTennisEventStatsWithUser(long eventId, long sessionId);

    <T extends EventStat> List<UserWithStats<T>> getSportEventStatsWithUser(long eventId, long sessionId);

    Map<Integer, List<UserWithStats<? extends EventStat>>> getTeamsWithStats(long eventId, Sports sports);

    Map<Integer, List<UserWithStats<? extends EventStat>>> getTeamsWithStats(long eventId, long sessionId);

    void saveFootballPlayerStats(long eventId, long sessionId, UUID userId, int goals, int assists, int teams, String card_status, int minutes_played);

    void saveTennisPlayerStats(long eventId, long sessionId, List<TennisEventStat> stats, int winTeam);

    // Este es transactional
    void saveFootballPlayerStats(long eventId, long sessionId, List<FootballEventStat> stats, int winTeam);

    void saveTennisPlayerStats(long evId, long sessionId, UUID userId, int aces, Integer set1GamesWon, Integer set2GamesWon, Integer set3GamesWon, Integer set4GamesWon, Integer set5GamesWon, int doubleFaults, int team);

    void saveWinningTeam(long eventId, int winner);

    Optional<Events> getEventDetails(long eventId);

    Map<Long,Boolean> getEventsJoinedByUser(long sessionId, UUID uId);
    List<TennisEventStat> getTennisData(long eventId);

    void duplicateEvent(long eventId, Timestamp scheduledAtAsTimestamp, long sessionId, UUID userId);

    void editEvent(long eventId, Timestamp scheduledAtAsTimestamp, String location, int maxParticipants);

    void cancelEvent(long sessionId,long eventId);

    void finishScheduledEvents();

    void setAlreadyUploaded(long eventId);

    void finishEvent(long sessionId, long eventId);
}


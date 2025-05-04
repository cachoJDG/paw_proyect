package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.*;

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

    <T extends EventStat> List<UserWithStats<T>> getSportEventStatsWithUser(long eventId, long sessionId, Sports sports);

    List<UserWithStats<FootballEventStat>> getFootballEventStatsWithUser(long eventId, long sessionId);

    List<UserWithStats<TennisEventStat>> getTennisEventStatsWithUser(long eventId, long sessionId);

    <T extends EventStat> List<UserWithStats<T>> getSportEventStatsWithUser(long eventId, long sessionId);

    Map<Integer, List<UserWithStats<? extends EventStat>>> getTeamsWithStats(long eventId, Sports sports);

    void savePlayerStats(long eventId,UUID userId, int goals, int assists, int teams, String card_status, int minutes_played);

    void saveTennisPlayerStats(long eventId,
                               List<String> userIds,
                               List<Integer> set1GamesWon,
                               List<Integer> set2GamesWon,
                               List<Integer> set3GamesWon,
                               List<Integer> set4GamesWon,
                               List<Integer> set5GamesWon,
                               List<Integer> aces,
                               List<Integer> doubleFaults,
                               List<Integer> teams);
//    void saveFootballPlayerStats(long eventId,
//                               List<String> userIds,
//                               List<Integer> goals,
//                               List<Integer> assists,
//                               List<String> card_status,
//                               List<Integer> minutes_played,
//                               List<Integer> teams);
    void saveFootballPlayerStats(long eventId,List<FootballEventStat> stats, int i);

    void saveWinningTeam(long eventId, int winner);

    Optional<Events> getEventDetails(long eventId);

    TeamAssignment buildTeamAssignment(long eventId, UUID currentUserId, Sports sports);

    TeamAssignment buildTeamAssignmentWithTeams(long eventId, UUID currentUserId, Sports sports);

    Map<Long,Boolean> getEventsJoinedByUser(long sessionId, UUID uId);
    List<TennisEventStat> getTennisData(long eventId);

    void duplicateEvent(long eventId, Timestamp scheduledAtAsTimestamp, long sessionId, UUID userId);

    void editEvent(long eventId, Timestamp scheduledAtAsTimestamp, String location, int maxParticipants);

    void cancelEvent(long sessionId,long eventId);

    void finishScheduledEvents();

    void setAlreadyUploaded(long eventId);

    void finishEvent(long sessionId, long eventId);
}


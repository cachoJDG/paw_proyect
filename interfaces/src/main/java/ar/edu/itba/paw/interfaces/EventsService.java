package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.event.*;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.models.session.SessionFootballStats;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;


public interface EventsService {


    PaginatedResult<EventsWithScore> getFilteredEventsWithPage(UUID eventId, Long sessionId, UUID joinedBy, String startDate, String endDate, int page, int pageSize);









    List<Events> findEventsBySessionId(long sessionId, int page, int pageSize);

    Session findSessionByEventId(long eventId);

    EventScore getEventScore(long eventId, long sessionId);

    List<EventsWithScore> findFinishedEventsWithScoreBySessionId(long sessionId, int page, int pageSize);

    List<Events> findEventsBySessionIdAndFinished(long sessionId, int page, int pageSize, boolean finished);


    List<Events> getUpcomingEventsByUserId(UUID u, int page, int pageSize);

    List<Events> getPastEventsByUserId(UUID u, int page, int pageSize);

    List<Events> getUploadedEventsByUserId(UUID u, int page, int pageSize);

    Events createEvents(Long sessionId, UUID creator, LocalDateTime eventDate, String eventLocation, int maxAttendees, Integer winner);

    boolean isInEvent(long eventId, UUID userId, long sessionId);

    void addParticipantsToEvent(long eventId, List<UUID> uIds, Sports sport);


    String getEventLocation(long eventId);

    boolean isValidEvent(long eventId, long sessionId);

    void addUserToEvent(long eventId, UUID uId, Sports sports);

    boolean addUserListToEvent(long eventId, List<UUID> uIds, UUID currentUserId);




    void addUserToEvent(long eventId, long sessionId, UUID uId);

    void addUserToEvent(long eventId, UUID uId);

    //TODO Deprecated
    void saveTeams(long eventId,long sessionId, Map<Integer,List<UUID>> teams);

    void saveTeams(long eventId, List<TeamAssignmentNew> teams);

    Teams getTeams(long eventId, long sessionId);

    List<TeamAssignmentNew> getTeams(long eventId);

    List<UserWithEventStats<? extends EventStat>> getEventStatsWithUser(long eventId, long sessionId);


    List<UserWithEventStats<? extends EventStat>> getEventStatsWithUser(long eventId);

    List<SessionFootballStats> getSessionFootballStatsByEvent(long eventId, long sessionId);

    <T extends EventStat> List<UserWithEventStats<T>> getSportEventStatsWithUser(long eventId, long sessionId, Sports sports);

    List<UserWithEventStats<FootballEventStat>> getFootballEventStatsWithUser(long eventId, long sessionId);

    List<UserWithEventStats<TennisEventStat>> getTennisEventStatsWithUser(long eventId, long sessionId);

    <T extends EventStat> List<UserWithEventStats<T>> getSportEventStatsWithUser(long eventId, long sessionId);

    TeamsWithStats getTeamsWithStats(long eventId, Sports sports);

    TeamsWithStats getTeamsWithStats(long eventId, long sessionId);

    void saveFootballPlayerStats(long eventId, long sessionId, UUID userId, int goals, int assists, int teams, String card_status, int minutes_played);

    void saveTennisPlayerStats(long eventId, long sessionId, List<TennisEventStat> stats, int winTeam);

    // Este es transactional
    void saveFootballPlayerStats(long eventId, long sessionId, List<FootballEventStat> stats, int winTeam);

    void saveTennisPlayerStats(long evId, long sessionId, UUID userId, int aces, Integer set1GamesWon, Integer set2GamesWon, Integer set3GamesWon, Integer set4GamesWon, Integer set5GamesWon, int doubleFaults, int team);

    void saveWinningTeam(long eventId, int winner);

    Events getEventDetails(long eventId);

    Map<Long,Boolean> getEventsJoinedByUser(long sessionId, UUID uId);


    void duplicateEvent(long eventId, LocalDateTime scheduledAtAsTimestamp, Long sessionId, UUID userId);

    Events editEvent(long eventId, long sessionId, LocalDateTime scheduledAtAsTimestamp, String location, Integer maxParticipants, Boolean hasFinished);

    @Transactional
    void cancelEvent(long eventId);

    void cancelEvent(long sessionId, long eventId);

    void finishScheduledEvents();

    void setAlreadyUploaded(long eventId);

    boolean finishEvent(long sessionId, long eventId);
}


package ar.edu.itba.paw.persistenceinterface;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.event.*;
import ar.edu.itba.paw.models.session.SessionFootballStats;

public interface EventsDao {
    Optional<Events> createEvents(long sessionId, Timestamp eventDate, String eventLocation, int maxAttendees, int winner, int participants);

    List<Events> findEventsBySessionId(long sessionId, int page, int pageSize);

    public List<Events> getUpcomingEventsByUserId(UUID u, int page, int pageSize);

    public List<Events> getPastEventsByUserId(UUID u, int page, int pageSize);

    List<Events> getUploadedEventsByUserId(UUID u, int page, int pageSize);

    List<Events> findEventsBySessionIdAndFinished(long sessionId, int page, int pageSize, boolean finished);

    boolean isInEvent(long eventId, UUID userId, Sports sports);

    boolean isInEvent(long eventId, UUID userId);

    Integer getPlayersJoined(long sessionId);

    int countParticipants(long eventId);

    String getEventLocation(long eventId);

    void addUserToEvent(long eventId, UUID userId, Sports sports);

    void addUserToEvent(long eventId, UUID uId);

    void addUserToTennisEvent(long eventId, UUID uId);

    List<User> getEventParticipants(long eventId, long sessionId, Sports sports);

    Timestamp getEventDate(long eventId);

    Optional<Events> getEvent(long eventId);

    void saveTeams(long eventId, Map<Integer, List<UUID>> teams, Sports sports);

    void saveTennisPlayerStats(long eventId, UUID userId, Integer set1, Integer set2, Integer set3, Integer set4, Integer set5, int aces, int doubleFaults, int team);

    Map<Integer, List<User>> getTeams(long eventId);

    Map<Integer, List<User>> getTeams(long eventId, Sports sports);

    Map<Integer, List<User>> getTeamsTennis(long eventId);

    List<UserWithEventStats<? extends EventStat>> getEventUsersWithStats(long eventId, Sports sports);

    List<SessionFootballStats> getSessionFootballStatsByEvent(long eventId);


    List<UserWithEventStats<FootballEventStat>> getFootballEventUsersWithStats(long eventId);

    List<UserWithEventStats<TennisEventStat>> getTennisEventUsersWithStats(long eventId);

    List<UserWithEventStats<EventStat>> getEventStatsWithUsers(long eventId, Sports sports);

    void saveFootballPlayerStats(long eventId, UUID userId, int goals, int assists, int teams, String card_status, int minutes_played);

    boolean isInTennisEvent(long eventId, UUID userId);

    void saveWinningTeam(long eventId, int winner);

    Map<Long, Boolean> getEventsJoinedByUser(long sessionId, UUID uId);

    List<TennisEventStat> getTennisInfo(long eventId);

    void editEvent(long eventId, Timestamp scheduledAtAsTimestamp, String location, int maxParticipants);

    void cancelEvent(long sessionId, long eventId);

    void finishScheduledEvents();

    void finishEvent(long sessionId, long eventId);

    void setAlreadyUploaded(long eventId);


    void setInvalidEvent(long eventId,boolean value);
}

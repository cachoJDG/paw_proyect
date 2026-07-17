package ar.edu.itba.paw.persistenceinterface;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.event.*;
import ar.edu.itba.paw.models.session.SessionFootballStats;

public interface EventsDao {
    Optional<Events> createEvents(Long sessionId, LocalDateTime eventDate, String eventLocation, int maxAttendees, int winner, Long participants);

    boolean isInEvent(long eventId, UUID userId, Sports sports);

    int countParticipants(long eventId);

    String getEventLocation(long eventId);

    void addUserToEvent(long eventId, UUID userId, Sports sports);

    List<User> getEventParticipants(long eventId, long sessionId, Sports sports);

    LocalDateTime getEventDate(long eventId);

    Optional<Events> getEvent(long eventId);

    void saveTeams(long eventId, Map<Integer, List<UUID>> teams, Sports sports);

    void saveTennisPlayerStats(long eventId, UUID userId, Integer set1, Integer set2, Integer set3, Integer set4, Integer set5, int aces, int doubleFaults, int team);

    Map<Integer, List<User>> getTeams(long eventId, Sports sports);

    List<UserWithEventStats<? extends EventStat>> getEventUsersWithStats(long eventId, Sports sports);

    void saveFootballPlayerStats(long eventId, UUID userId, int goals, int assists, int teams, String card_status, int minutes_played);

    void saveWinningTeam(long eventId, int winner);

    Events editEvent(long eventId, LocalDateTime scheduledAt, String location, int maxParticipants, boolean hasFinished);

    void cancelEvent(long sessionId, long eventId);

    List<Events> getScheduledEventsToFinish();

    void finishEvent(long sessionId, long eventId);

    void setAlreadyUploaded(long eventId);

    void setInvalidEvent(long eventId,boolean value);

    Optional<FootballScore> getFootballEventResult(long eventId);

    Optional<TennisScore> getTennisEventResult(long eventId);

    PaginatedResult<Events> getFilteredEventsWithPage(Long eventId, Long sessionId, UUID joinedBy, String startDate, String endDate, Boolean finished, int page, int pageSize);
}

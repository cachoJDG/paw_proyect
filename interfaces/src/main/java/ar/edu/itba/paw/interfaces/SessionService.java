package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.*;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SessionService {
     Optional<Session> createSession(
            UUID creator_ID, String description,
            String location, Sports sport, int max_players, String groupName
    );

    Optional<Session> createSession(
            UUID creator_ID, String description,
            String location, String sport, int max_players, String groupName
    );

     Optional<Session> createSession(
            String username, String description,
            String location, Sports sport,  int max_players
    );

    Optional<Session> findSessionById(long id);

    List<SessionDetails> getAllSession();

    Optional<SessionDetails> findSessionDetailsById(long id);

    boolean joinSession(UUID userId, long sessionId);

    boolean joinSessionByEmail(String email, long sessionId);

    boolean isUserJoinedInSession(UUID userId, long sessionId);

    List<Long> getUserSessionsIDs(UUID userId);

    String getSessionSport(long sessionId);

    int getSessionMaxPlayers(long sessionId);

    List<User> getSesionParticipants(long sessionId);

    List<User> getSessionParticipantsNotInMatch(long sessionId, long eventId);

    User getSessionCreator(long sessionId);

    List<SessionStats> getSessionStats(long sessionId);

     List<UserWithSessionStats<SessionStats>> getSessionStatsWithUser(long sessionId);

    List<SessionDetails> getFilteredSessions(String location, String groupName, String startDate, String endDate, UUID loggedUserId, boolean joinedGroup, boolean myGroup, int page, int pageSize);

    void deleteSession(long sessionId);
}

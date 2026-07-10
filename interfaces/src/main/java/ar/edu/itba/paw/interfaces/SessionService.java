package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.session.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface SessionService {

    Session createSession(UUID creator_ID,
                          String description,
                          Location location,
                          Sports sport,
                          Integer max_players,
                          String groupName,
                          boolean isPrivate);

    Session findSessionById(long id);

    Optional<Session> findByIdOptional(long id);

    int countParticipants(long sessionId);

    SessionDetails findSessionDetailsById(long id);

    Participation joinSession(UUID userId, long sessionIdm);

    Participation joinSessionByEmail(String email, long sessionId);

    boolean isUserJoinedInSession(UUID userId, long sessionId);

    Map<Session, List<User>> getJoinedSessionsByAUserWithCurrentUserFriends(
            String location,
            String groupName,
            String startDate,
            String endDate,
            UUID aUserId,
            UUID loggedUserId,
            boolean joinedGroup,
            boolean myGroup,
            boolean isPrivate,
            boolean withFriends,
            Sports sport,
            int page,
            int pageSize
    );

    List<Long> getUserSessionsIDs(UUID userId);

    Sports getSessionSport(long sessionId);

    int getSessionMaxPlayers(long sessionId);

    List<User> getSesionParticipants(long sessionId);

    List<Participation> getSessionParticipations(long sessionId, String status);

    Participation getSessionParticipation(long sessionId, UUID userId);

    User getSessionCreator(long sessionId);

    List<SessionStats> getSessionStats(long sessionId);

    List<UserWithSessionStats<SessionStats>> getSessionStatsWithUser(long sessionId);

    //Todo eliminar cuando se implemente el endpoint de sessions con paginacion
    List<Session> getFilteredSessions(
            String location,
            String groupName,
            String startDate,
            String endDate,
            UUID loggedUserId,
            boolean joinedGroup,
            boolean myGroup,
            boolean isPrivate,
            boolean withFriends,
            Sports sport,
            int page,
            int pageSize
    );

    PaginatedResult<Session> getFilteredSessionsWithPage(
            Location location,
            String groupName,
            String startDate,
            String endDate,
            UUID loggedUserId,
            UUID joinedBy,
            UUID ownedBy,
            UUID withRequestsFrom,
            UUID withInvitationsTo,
            boolean isPrivate,
            UUID friendsOf,
            Sports sport,
            int page,
            int pageSize
    );


    Map<Session, List<User>> getFilteredSessionsWithFriends(
            String location,
            String groupName,
            String startDate,
            String endDate,
            UUID loggedUserId,
            boolean joinedGroup,
            boolean myGroup,
            boolean isPrivate,
            boolean withFriends,
            Sports sport,
            int page,
            int pageSize
    );

    long countFilteredSessions(
            String location,
            String groupName,
            String startDate,
            String endDate,
            UUID loggedUserId,
            boolean joinedGroup,
            boolean myGroup,
            boolean isPrivate,
            Sports sport,
            boolean withFriends);

    void deleteSession(long sessionId);

    void deleteUserFromSession(UUID userId, long sessionId);

    void removeParticipant(UUID actorId, UUID targetUserId, long sessionId);

    Session updateSession(long sessionId, String description, Location location, Integer maxPlayers, String groupName, Long imageId);

    List<User> getFriendsInSession(UUID userId, long sessionId);

    void exitSession(UUID uuid, long sessionId);

    Integer getNumberOfMatchesPlayedLastMonth(long sessionId);

    List<User> getUserFriendsNotInSessionNorInvited(UUID userId, long sessionId, int page, int pageSize);

}

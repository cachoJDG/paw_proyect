package ar.edu.itba.paw.persistenceinterface;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.session.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SessionDao {

        Optional<SessionDetails> findSessionDetailsById(long id);

        Optional<Session> findSessionById(long id);

        Optional<Session> create(UUID creatorId, String description, Location location, Sports sport, int maxPlayers,
                        String groupName, boolean isPrivate);


        int countParticipants(long sessionId);

        int countFilteredSessions(String location, String groupName, String startDate, String endDate,
                        UUID loggedUserId,
                        boolean joinedGroup, Sports sport, boolean myGroup, boolean isPrivate, boolean withFriends);

        Optional<User> getSessionCreator(long sessionId);

        Sports getSessionSport(long sessionId);

        Integer getSessionMaxPlayers(long sessionId);

        Participation joinSession(UUID userId, long sessionId);

        boolean isUserJoinedInSession(UUID userId, long sessionId);

        List<Long> getUserSessionsIDs(UUID userId);

        List<User> getSesionParticipants(long sessionId);

        List<Participation> getSessionParticipations(long sessionId, String status);

        Optional<Participation> getSessionParticipation(long sessionId, UUID userId);

        List<SessionStats> getSessionStats(long sessionId, Sports sport);

        List<UserWithSessionStats<SessionStats>> getSessionStatsWithUser(long sessionId, Sports sport);

//        Integer getNumberOfMatchesPlayedLastMonth(long sessionId);

        List<Session> getFilteredSessions(String location, String groupName, String startDate, String endDate,
                        UUID loggedUserId, boolean joinedGroup, boolean myGroup, boolean isPrivate,boolean withFriends, Sports sport,
                        int page,
                        int pagesize);

        PaginatedResult<Session> getFilteredSessionsWithPage(Location location, String groupName, String startDate, String endDate,
                        UUID loggedUserId, UUID joinedBy, UUID ownedBy,UUID withRequestsFrom,UUID withInvitationsTo, boolean isPrivate, UUID friendsOf, Sports sport,
                        int page,
                        int pagesize);

        void deleteSession(long sessionId);

        boolean deleteUserFromSession(UUID userId, long sessionId);

        Session updateSession(long sessionId, String description, Location location, Integer max_players, String groupName, Long imageId);

        List<User> getUserFriendsNotInSessionNorInvited(UUID userId, long sessionId, int page, int pageSize);
}


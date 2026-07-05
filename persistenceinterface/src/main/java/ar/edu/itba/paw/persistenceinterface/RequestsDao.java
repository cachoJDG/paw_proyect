package ar.edu.itba.paw.persistenceinterface;

import ar.edu.itba.paw.models.PaginatedResult;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.friends.Friendship;
import ar.edu.itba.paw.models.friends.FriendshipStatus;
import ar.edu.itba.paw.models.session.Participation;
import ar.edu.itba.paw.models.session.ParticipationStatus;
import ar.edu.itba.paw.models.session.Session;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RequestsDao {

    Participation requestJoin(Session session, User user);

    Optional<Participation> rejectJoinRequest(long sessionId, UUID userId);

    Optional<Participation> cleanUpRequest(long sessionId, UUID userId);

    Optional<Participation> acceptSessionRequest(long sessionId, UUID userId);

    Optional<Participation> handleParticipation(long sessionId, UUID userId, ParticipationStatus status);

    List<User> getRequests(long sessionId);

    boolean findRequest(long sessionId, UUID userId);

    Optional<Participation> findParticipation(long sessionId, UUID userId);

    List<Long> getUserPendingSessionRequests(UUID uId);

    boolean createInvitation(long sessionId, UUID userId);

    Optional<Participation> sendInvitationToSession(long sessionId, UUID userId);

    boolean acceptInvitation(long sessionId, UUID userId);

    boolean deleteInvitation(long sessionId, UUID userId);

    Friendship sendFriendRequest(UUID sender, UUID receiver);

    Optional<Friendship> getFriendship(long friendshipId);

    List<Friendship> getFriendRequests(UUID uId, int page, int pageSize);

    List<Friendship> getSentFriendRequests(UUID uId, int page, int pageSize);

    Optional<Friendship> getFriendship(UUID userId, UUID friendId);

    void cancelFriendRequest(UUID userId, UUID friendId);

    void rejectFriendRequest(UUID userId, UUID friendId);

    void acceptFriendRequest(UUID userId, UUID friendId);

    void removeFriend(UUID userId, UUID friendId);

    boolean existsFriendRequestOrFriendship(UUID sender, UUID receiver);

    boolean existsFriendRequest(UUID senderId, UUID receiverId);

    boolean existsFriendship(UUID senderId, UUID receiverId);

    List<User> getSessionInvitations(long sessionId, int page, int pageSize);

    Optional<User> getInvitationBySessionIdAndUserId(long sessionId, UUID userId);

    PaginatedResult<Friendship> getFriendships(FriendshipStatus status,Long id, UUID sentBy, UUID sentTo, String sentByMail, String sentToMail, int page, int pageSize);
}

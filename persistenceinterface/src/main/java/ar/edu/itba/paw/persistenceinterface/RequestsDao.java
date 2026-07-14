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

    Optional<Participation> handleParticipation(long sessionId, UUID userId, ParticipationStatus status);

    List<User> getRequests(long sessionId);

    Optional<Participation> findParticipation(long sessionId, UUID userId);

    List<Long> getUserPendingSessionRequests(UUID uId);

    Optional<Participation> sendInvitationToSession(long sessionId, UUID userId);

    Friendship sendFriendRequest(UUID sender, UUID receiver);

    Optional<Friendship> getFriendship(long friendshipId);

    void rejectFriendRequest(UUID userId, UUID friendId);

    void acceptFriendRequest(UUID userId, UUID friendId);

    void removeFriend(UUID userId, UUID friendId);

    boolean existsFriendRequestOrFriendship(UUID sender, UUID receiver);

    boolean existsFriendRequest(UUID senderId, UUID receiverId);

    boolean existsFriendship(UUID senderId, UUID receiverId);


    PaginatedResult<Friendship> getFriendships(FriendshipStatus status,Long id, UUID sentBy, UUID sentTo, String sentByMail, String sentToMail, int page, int pageSize);
}

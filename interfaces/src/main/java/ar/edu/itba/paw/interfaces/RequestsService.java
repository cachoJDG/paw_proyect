package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.PaginatedResult;
import ar.edu.itba.paw.models.User;

import ar.edu.itba.paw.models.friends.Friendship;
import ar.edu.itba.paw.models.friends.FriendshipStatus;
import ar.edu.itba.paw.models.session.JoinSessionResult;
import ar.edu.itba.paw.models.session.Participation;
import ar.edu.itba.paw.models.session.ParticipationStatus;
import ar.edu.itba.paw.models.session.Session;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RequestsService {

    Participation requestJoin(Session session, User user);
    Participation handleParticipation(long sessionId, UUID userId, ParticipationStatus status, UUID loggedUser);
    List<User> getRequests(long sessionId);
    Friendship sendFriendRequest(UUID sender, String receiver);
    Optional<Participation> findParticipation(long sessionId, UUID userId);
    List<Long> getUserPendingSessionsIDs(UUID uId);
    PaginatedResult<Friendship> getFriendships(FriendshipStatus status,Long id, UUID sentBy, UUID sentTo, String sentByMail, String sentToMail, int page, int pageSize);
    boolean cancelFriendship(UUID userOrFriendId, long friendshipId);
    boolean acceptFriendRequest(UUID userId, long requestId);
    Participation joinSession(long sessionId, UUID userID);
    Participation inviteToSession(long sessionId, String email);

    }

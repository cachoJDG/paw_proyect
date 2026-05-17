package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.PaginatedResult;
import ar.edu.itba.paw.models.User;

import ar.edu.itba.paw.models.friends.Friendship;
import ar.edu.itba.paw.models.friends.FriendshipStatus;
import ar.edu.itba.paw.models.session.JoinSessionResult;
import ar.edu.itba.paw.models.session.Participation;
import ar.edu.itba.paw.models.session.Session;

import java.util.List;
import java.util.UUID;

public interface RequestsService {

    Participation requestJoin(Session session, User user);

    void acceptJoin(long sessionId, UUID userId);

    void rejectJoin(long sessionId, UUID userId);

    List<User> getRequests(long sessionId);

    Friendship sendFriendRequest(UUID sender, String receiver);

    boolean findRequest(long sessionId, UUID userId);

    List<Long> getUserPendingSessionsIDs(UUID uId);

    PaginatedResult<Friendship> getFriendships(FriendshipStatus status,Long id, UUID sentBy, UUID sentTo, String sentByMail, String sentToMail, int page, int pageSize);

    List<Friendship> getSentFriendRequests(UUID uId, int page, int pageSize);


    boolean cancelFriendship(UUID userOrFriendId, long friendshipId);

    boolean cancelFriendship(UUID userId, UUID friendId);


    //TODO borrar
    void cancelFriendRequest(UUID userId, UUID friendId);

    //TODO borrar
    void rejectFriendRequest(UUID userId, UUID friendId);

    void acceptFriendRequest(UUID userId, UUID friendId);

    boolean acceptFriendRequest(UUID userId, long requestId);

    void removeFriend(UUID userId, UUID friendId);

    Participation joinSession(long sessionId, UUID userID);

    List<JoinSessionResult> getParticipantsWithStatus(long sessionId, String status);

    }

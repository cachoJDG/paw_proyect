package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.friends.FriendRequest;
import ar.edu.itba.paw.models.session.JoinSessionResult;
import ar.edu.itba.paw.models.session.ParticipantStatus;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface RequestsService {

    void requestJoin(long sessionId, UUID userId);

    void acceptJoin(long sessionId, UUID userId);

    void rejectJoin(long sessionId, UUID userId);

    List<User> getRequests(long sessionId);

    void sendFriendRequest(UUID sender, String receiver);

    Long findRequest(long sessionId, UUID userId);

    List<Long> getUserPendingSessionsIDs(UUID uId);

    List<FriendRequest> getFriendRequests(UUID uId, int page, int pageSize);

    List<FriendRequest> getSentFriendRequests(UUID uId, int page, int pageSize);

    void cancelFriendRequest(UUID userId, UUID friendId);

    void rejectFriendRequest(UUID userId, UUID friendId);

    void acceptFriendRequest(UUID userId, UUID friendId);

    void removeFriend(UUID userId, UUID friendId);

    JoinSessionResult joinSession(long sessionId, UUID userID);

    List<JoinSessionResult> getParticipantsWithStatus(long sessionId, String status);

    }

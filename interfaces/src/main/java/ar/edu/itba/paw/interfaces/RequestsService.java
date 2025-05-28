package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.User;

import java.util.List;
import java.util.UUID;

public interface RequestsService {

    void requestJoin(long sessionId, UUID userId);

    void acceptJoin(long sessionId, UUID userId);

    void rejectJoin(long sessionId, UUID userId);

    List<User> getRequests(long sessionId);

    void sendFriendRequest(UUID sender, String receiver);

    Long findRequest(long sessionId, UUID userId);

    List<Long> getUserPendingSessionsIDs(UUID uId);

    List<User> getFriendRequests(UUID uId);

    List<User> getSentFriendRequests(UUID uId);

    void cancelFriendRequest(UUID userId, UUID friendId);

    void rejectFriendRequest(UUID userId, UUID friendId);

    void acceptFriendRequest(UUID userId, UUID friendId);

    void removeFriend(UUID userId, UUID friendId);

}

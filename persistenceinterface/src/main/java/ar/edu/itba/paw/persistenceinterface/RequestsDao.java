package ar.edu.itba.paw.persistenceinterface;

import ar.edu.itba.paw.models.User;

import java.util.List;
import java.util.UUID;

public interface RequestsDao {

    void requestJoin(long sessionId, UUID userId);

    void handleRequest(long sessionId, UUID userId);

    List<User> getRequests(long sessionId);

    List<Long> getUserPendingSessionRequests(UUID uId);
}

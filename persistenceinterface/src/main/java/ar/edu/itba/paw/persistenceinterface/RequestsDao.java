package ar.edu.itba.paw.persistenceinterface;

import ar.edu.itba.paw.models.User;

import java.util.List;
import java.util.UUID;

public interface RequestsDao {

    void requestJoin(long sessionId, UUID userId);

    void cleanUpRequest(long sessionId, UUID userId);

    List<User> getRequests(long sessionId);

    Long findRequest(long sessionId, UUID userId);

    List<Long> getUserPendingSessionRequests(UUID uId);
}

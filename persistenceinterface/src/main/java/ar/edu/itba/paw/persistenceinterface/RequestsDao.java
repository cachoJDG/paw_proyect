package ar.edu.itba.paw.persistenceinterface;

import java.util.UUID;

public interface RequestsDao {

    void requestJoin(long sessionId, UUID userId);

    void handleRequest(long sessionId, UUID userId);
}

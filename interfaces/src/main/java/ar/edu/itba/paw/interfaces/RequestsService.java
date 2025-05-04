package ar.edu.itba.paw.interfaces;

import java.util.UUID;

public interface RequestsService {

    void requestJoin(long sessionId, UUID userId);

    void acceptJoin(long sessionId, UUID userId);


}

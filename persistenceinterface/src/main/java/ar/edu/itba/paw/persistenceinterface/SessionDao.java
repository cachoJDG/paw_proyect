package ar.edu.itba.paw.persistenceinterface;

import ar.edu.itba.paw.models.Session;
import ar.edu.itba.paw.models.SessionDetails;
import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SessionDao {
    Optional<SessionDetails> findSessionDetailsById(long id);

    Optional<Session> findSessionById(long id);

    Optional<Session> create(UUID creatorId, String description, String location, Sports sport, short maxPlayers);

    List<SessionDetails> getAllSession();

    User getSessionCreator(long sessionId);

    boolean joinSession(UUID userId, long sessionId);

    boolean isUserJoinedInSession(UUID userId, long sessionId);

    List<Long> getUserSessionsIDs(UUID userId);

    List<User> getSesionParticipants(long sessionId);
}

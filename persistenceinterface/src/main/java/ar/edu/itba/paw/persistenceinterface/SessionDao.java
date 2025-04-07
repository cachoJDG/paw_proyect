package ar.edu.itba.paw.persistenceinterface;

import ar.edu.itba.paw.models.Session;
import ar.edu.itba.paw.models.SessionDetails;
import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SessionDao {
    Optional<SessionDetails> findSessionDetailsById(UUID id);

    Optional<Session> findSessionById(UUID id);

    Optional<Session> create(UUID creatorId, String description, String location, Sports sport, short maxPlayers);

    List<SessionDetails> getAllSession();

    User getSessionCreator(UUID sessionId);

    boolean joinSession(UUID userId, UUID sessionId);

    boolean isUserJoinedInSession(UUID userId, UUID sessionId);

    List<UUID> getUserSessionsIDs(UUID userId);

    List<User> getSesionParticipants(UUID sessionId);
}

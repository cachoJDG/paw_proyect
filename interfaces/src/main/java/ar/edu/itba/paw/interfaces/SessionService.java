package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Session;
import ar.edu.itba.paw.models.SessionDetails;
import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SessionService {
     Optional<Session> createSession(
            UUID creator_ID, String description,
            String location, Sports sport, short max_players
    );

    Optional<Session> createSession(
            UUID creator_ID, String description,
            String location, String sport, short max_players
    );

     Optional<Session> createSession(
            String username, String description,
            String location, Sports sport,  short max_players
    );

    Optional<Session> findSessionById(UUID id);

    List<SessionDetails> getAllSession();

    Optional<SessionDetails> findSessionDetailsById(UUID id);

    boolean joinSession(UUID userId, UUID sessionId);

    boolean isUserJoinedInSession(UUID userId, UUID sessionId);

    List<UUID> getUserSessionsIDs(UUID userId);

    List<User> getSesionParticipants(UUID sessionId);

    User getSessionCreator(UUID sessionId);
}

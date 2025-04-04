package ar.edu.itba.paw.persistenceinterface;

import ar.edu.itba.paw.models.Session;
import ar.edu.itba.paw.models.SessionDetails;
import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;

import java.util.List;
import java.util.Optional;

public interface SessionDao {
    Optional<SessionDetails> findSessionDetailsById(long id);

    Optional<Session> findSessionById(long id);

    Optional<Session> create(long creatorId, String description, String location, Sports sport, short maxPlayers);

    List<SessionDetails> getAllSession();

    User getSessionCreator(long sessionId);

    boolean joinSession(long userId, long sessionId);

    boolean isUserJoinedInSession(long userId, long sessionId);

    List<Long> getUserSessionsIDs(long userId);

    List<User> getSesionParticipants(long sessionId);
}

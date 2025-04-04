package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Session;
import ar.edu.itba.paw.models.SessionDetails;
import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;

import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface SessionService {
     Optional<Session> createSession(
            long creator_ID, String description,
            String location, Sports sport, short max_players
    );

    Optional<Session> createSession(
            long creator_ID, String description,
            String location, String sport, short max_players
    );

     Optional<Session> createSession(
            String username, String description,
            String location, Sports sport,  short max_players
    );

    Optional<Session> findSessionById(long id);

    List<SessionDetails> getAllSession();

    Optional<SessionDetails> findSessionDetailsById(long id);

    boolean joinSession(long userId, long sessionId);

    boolean isUserJoinedInSession(long userId, long sessionId);

    List<Long> getUserSessionsIDs(long userId);

    List<User> getSesionParticipants(long sessionId);

    User getSessionCreator(long sessionId);
}

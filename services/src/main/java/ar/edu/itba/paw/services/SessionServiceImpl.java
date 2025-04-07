package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.SessionService;

import ar.edu.itba.paw.models.Session;
import ar.edu.itba.paw.models.SessionDetails;
import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.persistenceinterface.SessionDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class SessionServiceImpl implements SessionService {

    private final SessionDao sessionDao;
    private final UserServiceImpl userService;

    @Autowired
    public SessionServiceImpl(final SessionDao sessionDao, final UserServiceImpl userService) {
        this.sessionDao = sessionDao;
        this.userService = userService;
    }

    @Override
    public Optional<Session> createSession(UUID creator_ID, String description, String location, Sports sport, short max_players) {
        return sessionDao.create(creator_ID, description, location, sport, max_players);
    }

    @Override
    public Optional<Session> createSession(UUID creator_ID, String description, String location, String sport, short max_players) {
        return sessionDao.create(creator_ID, description, location, Sports.valueOf(sport), max_players);
    }

    @Override
    public Optional<Session> createSession(String username, String description, String location, Sports sport, short max_players) {
//        Optional<User> creator = userService.findUserByUsername(username);
//        if(creator.isEmpty()){
//            creator = userService.createUser(username);
//
//            if(creator.isEmpty()){
//                return Optional.empty();
//            }
//        }
//
//        return createSession(creator.get().getU_id(), description, location, sport, max_players);
        return Optional.empty();
    }

    @Override
    public Optional<Session> findSessionById(UUID id) {
        return sessionDao.findSessionById(id);
    }

    @Override
    public Optional<SessionDetails> findSessionDetailsById(UUID id) {
        return sessionDao.findSessionDetailsById(id);
    }

    @Override
    public boolean joinSession(UUID userId, UUID sessionId) {

        if (isUserJoinedInSession(userId, sessionId)) {
            return false;
        }

        return sessionDao.joinSession(userId, sessionId);
    }

    @Override
    public boolean isUserJoinedInSession(UUID userId, UUID sessionId) {
        return sessionDao.isUserJoinedInSession(userId, sessionId);
    }

    @Override
    public List<UUID> getUserSessionsIDs(UUID userId) {
        return sessionDao.getUserSessionsIDs(userId);
    }

    @Override
    public List<User> getSesionParticipants(UUID sessionId) {
        return sessionDao.getSesionParticipants(sessionId);
    }

    @Override
    public List<SessionDetails> getAllSession() {
        return sessionDao.getAllSession();
    }

    @Override
    public User getSessionCreator(UUID sessionId) {
        return sessionDao.getSessionCreator(sessionId);
    }
}
package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.SessionService;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.persistenceinterface.SessionDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class SessionServiceImpl implements SessionService {

    private final SessionDao sessionDao;
    private final UserServiceImpl userService;
    private static final Logger LOGGER = LoggerFactory.getLogger(SessionServiceImpl.class);

    @Autowired
    public SessionServiceImpl(final SessionDao sessionDao, final UserServiceImpl userService) {
        this.sessionDao = sessionDao;
        this.userService = userService;
    }

    @Override
    public Optional<Session> createSession(UUID creator_ID, String description, String location, Sports sport, int max_players, String groupName) {
        return sessionDao.create(creator_ID, description, location, sport, max_players, groupName);
    }

    @Override
    public Optional<Session> createSession(UUID creator_ID, String description, String location, String sport, int max_players, String groupName) {
        return sessionDao.create(creator_ID, description, location, Sports.valueOf(sport), max_players,groupName);
    }

    @Override
    public Optional<Session> createSession(String username, String description, String location, Sports sport, int max_players) {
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
    public Optional<Session> findSessionById(long id) {
        return sessionDao.findSessionById(id);
    }

    @Override
    public Optional<SessionDetails> findSessionDetailsById(long id) {
        return sessionDao.findSessionDetailsById(id);
    }

    @Override
    public boolean joinSession(UUID userId, long sessionId) {

        if (isUserJoinedInSession(userId, sessionId)) {
            return false;
        }

        return sessionDao.joinSession(userId, sessionId);
    }

    @Override
    public boolean isUserJoinedInSession(UUID userId, long sessionId) {
        return sessionDao.isUserJoinedInSession(userId, sessionId);
    }

    @Override
    public List<Long> getUserSessionsIDs(UUID userId) {
        return sessionDao.getUserSessionsIDs(userId);
    }

    @Override
    public List<User> getSesionParticipants(long sessionId) {
        return sessionDao.getSesionParticipants(sessionId);
    }

    @Override
    public List<SessionDetails> getAllSession() {
        return sessionDao.getAllSession();
    }

    @Override
    public User getSessionCreator(long sessionId) {
        return sessionDao.getSessionCreator(sessionId);
    }

    @Override
    public List<SessionStats> getSessionStats(long sessionId) {
        return sessionDao.getSessionStats(sessionId);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends SessionStats> List<UserWithSessionStats<T>> getSessionStatsWithUser(long sessionId) {
        Sports sport = sessionDao.findSessionById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Sesión no encontrada"))
                .getSport();

        if (sport == Sports.FOOTBALL) {
            List<UserWithSessionStats<T>> l = (List) sessionDao.getSessionFootballStatsWithUser(sessionId);
            LOGGER.debug("FUTBOL STATS: {}", l);
            return l;
        } else {
            List<UserWithSessionStats<T>> l =(List) sessionDao.getSessionTennisStatsWithUser(sessionId);
            LOGGER.debug("TENNIS STATS: {}", l);
            return l;
        }
    }

    @Override
    public List<SessionDetails> getFilteredSessions(String location, String groupName, String startDate, String endDate, UUID loggedUserId, boolean joinedGroup, boolean myGroup) {

        if (loggedUserId == null) {
            joinedGroup = false;
            myGroup = false;
        }

        return sessionDao.getFilteredSessions(location, groupName, startDate, endDate, loggedUserId, joinedGroup, myGroup);
    }

//    @Override
//    public List<UserWithSessionFootballStats> getSessionFootballStatsWithUser(long sessionId) {
////        return sessionDao.getSessionFootballStatsWithUser(sessionId);
//        return null;
//    }
}
package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.*;

import ar.edu.itba.paw.interfaces.exceptions.SessionNotFoundException;
import ar.edu.itba.paw.interfaces.exceptions.UserNotFoundException;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.models.session.SessionDetails;
import ar.edu.itba.paw.models.session.SessionStats;
import ar.edu.itba.paw.models.session.UserWithSessionStats;
import ar.edu.itba.paw.persistenceinterface.SessionDao;
import ar.edu.itba.paw.persistenceinterface.UserDao;
import ar.edu.itba.paw.interfaces.exceptions.SessionFullException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class SessionServiceImpl implements SessionService {

    private final SessionDao sessionDao;
    private final UserDao userDao;
    private final UserService userService;
    private final MailService mailService;

    private static final Logger LOGGER = LoggerFactory.getLogger(SessionServiceImpl.class);

    @Autowired
    public SessionServiceImpl(final SessionDao sessionDao, @Lazy final UserService userService, final UserDao userDao,
            final MailService mailService) {
        this.sessionDao = sessionDao;
        this.userDao = userDao;
        this.userService = userService;
        this.mailService = mailService;

    }

    @Override
    @Transactional
    public boolean joinSessionByEmail(String email, long sessionId) {
        // 1) Busco el usuario por email
        User u = userService.findUserByUsername(email);

        // 2) Delego al joinSession existente
        return joinSession(u.getuId(), sessionId);
    }

    @Override
    @Transactional
    public Session createSession(UUID creatorId, String description, String location, String sport, Integer maxPlayers,
            String groupName, boolean isPrivate) {
        return sessionDao
                .create(creatorId, description, location, Sports.valueOf(sport), maxPlayers, groupName, isPrivate)
                .orElseThrow();
    }

    @Override
    @Transactional(readOnly = true)
    public Session findSessionById(long id) {
        return findByIdOptional(id).orElseThrow(() -> new SessionNotFoundException("Session not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Session> findByIdOptional(long id) {
        return sessionDao.findSessionById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public SessionDetails findSessionDetailsById(long id) {
        return sessionDao.findSessionDetailsById(id)
                .orElseThrow(() -> new SessionNotFoundException("Session not found"));
    }

    private void sendMailToCreator(long sessionId, User creator, User newMember, Session session) {
        Locale locale = Locale.forLanguageTag(creator.getuLanguage());
        String sessionCreatorMail = creator.getMail();
        String groupName = session.getGroupName();
        String location = session.getLocation();
        String newMemberMail = newMember.getMail();
        try {
            mailService.sendNewMemberEmail(sessionCreatorMail, newMemberMail, groupName, location, sessionId, locale);
        } catch (Exception e) {
            LOGGER.error("Error sending email to session creator: {}", e.getMessage());
        }
    }

    @Override
    @Transactional
    public boolean joinSession(UUID userId, long sessionId) {

        LOGGER.info("Joining session {} with user {}", sessionId, userId);
        if (isUserJoinedInSession(userId, sessionId)) {
            return false;
        }

        // 2) Compruebo el máximo de jugadores
        Session session = sessionDao.findSessionById(sessionId)
                .orElseThrow(() -> new SessionNotFoundException("SESSION NOT FOUND"));

        int currentCount = sessionDao.countParticipants(sessionId);
        if (currentCount >= session.getMaxPlayers()) {
            LOGGER.warn("Session {} is full", sessionId);
            throw new SessionFullException("The Session Is Full");
        }

        User sessionCreator = sessionDao.getSessionCreator(sessionId)
                .orElseThrow(() -> new UserNotFoundException("Creator not found"));
        User newMember = userDao.findById(userId).orElseThrow(() -> new UserNotFoundException("User not found"));

        if (!Objects.equals(sessionCreator.getMail(), newMember.getMail())) {
            sendMailToCreator(sessionId, sessionCreator, newMember, session);
        }
        return sessionDao.joinSession(userId, sessionId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isUserJoinedInSession(UUID userId, long sessionId) {
        return sessionDao.isUserJoinedInSession(userId, sessionId);
    }



    @Override
    @Transactional(readOnly = true)
    public List<Long> getUserSessionsIDs(UUID userId) {
        return sessionDao.getUserSessionsIDs(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getSesionParticipants(long sessionId) {
        return sessionDao.getSesionParticipants(sessionId);
    }

    @Override
    @Transactional(readOnly = true)
    public int countParticipants(long sessionId) {
        return sessionDao.countParticipants(sessionId);
    }

    @Override
    @Transactional(readOnly = true)
    public User getSessionCreator(long sessionId) {
        return sessionDao.getSessionCreator(sessionId)
                .orElseThrow(() -> new UserNotFoundException("Session not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public String getSessionSport(long sessionId) {
        String sport = sessionDao.getSessionSport(sessionId);
        if (sport == null) {
            throw new SessionNotFoundException("Session not found");
        }
        return sport;
    }

    @Override
    @Transactional(readOnly = true)
    public int getSessionMaxPlayers(long sessionId) {
        Integer i = sessionDao.getSessionMaxPlayers(sessionId);
        if (i == null) {
            throw new SessionNotFoundException("Session not found");
        }
        return i;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SessionStats> getSessionStats(long sessionId) {
        Sports s = sessionDao.findSessionById(sessionId)
                .orElseThrow(() -> new SessionNotFoundException("SESSION NOT FOUND" + sessionId))
                .getSport();
        return sessionDao.getSessionStats(sessionId, s);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserWithSessionStats<SessionStats>> getSessionStatsWithUser(long sessionId) {
        Sports sport = sessionDao.findSessionById(sessionId)
                .orElseThrow(() -> new SessionNotFoundException("SESSION NOT FOUND" + sessionId))
                .getSport();
        return sessionDao.getSessionStatsWithUser(sessionId, sport);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Session> getFilteredSessions(String location, String groupName, String startDate, String endDate,
            UUID loggedUserId, boolean joinedGroup, boolean myGroup, boolean isPrivate,boolean withFriends, String sport, int page,
            int pageSize) {

        if (loggedUserId == null) {
            joinedGroup = false;
            myGroup = false;
        }

        int pageIndex = Math.max(page, 1) - 1;

        return sessionDao.getFilteredSessions(location, groupName, startDate, endDate, loggedUserId, joinedGroup,
                myGroup, isPrivate, withFriends,sport, pageIndex, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Session,List<User>> getFilteredSessionsWithFriends(String location, String groupName, String startDate, String endDate,
                                                                  UUID loggedUserId, boolean joinedGroup, boolean myGroup, boolean isPrivate, boolean withFriends, String sport, int page,
                                                                  int pageSize)
    {
        List<Session> filteredSessions = getFilteredSessions(location, groupName, startDate, endDate, loggedUserId,
                joinedGroup, myGroup, isPrivate, withFriends, sport, page, pageSize);

        Map<Session, List<User>> sessionsWithFriends = new HashMap<>();
        for (Session session : filteredSessions) {
            List<User> friendsInSession = getFriendsInSession(loggedUserId, session.getsId());
            sessionsWithFriends.put(session, friendsInSession);
        }
        return sessionsWithFriends;
    }
    @Transactional(readOnly = true)
    @Override
    public Map<Session, List<User>> getJoinedSessionsByAUserWithCurrentUserFriends(String location, String groupName, String startDate, String endDate, UUID aUserId,
                                                                                   UUID loggedUserId, boolean joinedGroup, boolean myGroup, boolean isPrivate, boolean withFriends, String sport, int page,
                                                                                   int pageSize) {
        List<Session> filteredSessions = getFilteredSessions(location, groupName, startDate, endDate, aUserId,
                joinedGroup, myGroup, isPrivate, withFriends, sport, page, pageSize);
        Map<Session, List<User>> sessionsWithFriends = new HashMap<>();
        for (Session session : filteredSessions) {
            List<User> friendsInSession = getFriendsInSession(loggedUserId, session.getsId());
            sessionsWithFriends.put(session, friendsInSession);
        }
        return sessionsWithFriends;
    }

    @Override
    @Transactional(readOnly = true)
    public long countFilteredSessions(String location, String groupName, String startDate, String endDate,
            UUID loggedUserId, boolean joinedGroup, boolean myGroup, boolean isPrivate, String sport, boolean withFriends) {
        return sessionDao.countFilteredSessions(location, groupName, startDate, endDate, loggedUserId, joinedGroup,
                sport, myGroup, isPrivate, withFriends);
    }

    @Override
    @Transactional
    public void deleteSession(long sessionId) {
        LOGGER.info("SESSION BEING DELETED WITH ID {}", sessionId);
        sessionDao.deleteSession(sessionId);
    }

    private void sendMailToKickedMember(UUID userId, long sessionId) {
        String kickedMember = userDao.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("USER NOT FOUND")).getMail();
        Session session = sessionDao.findSessionById(sessionId)
                .orElseThrow(() -> new SessionNotFoundException("SESSION NOT FOUND"));
        String groupName = session.getGroupName();
        String groupCreator = sessionDao.getSessionCreator(sessionId)
                .orElseThrow(() -> new UserNotFoundException("CREATOR NOT FOUND")).getMail();
        String location = session.getLocation();

        String userLanguage = userDao.getLanguage(userId);
        Locale locale = Locale.forLanguageTag(userLanguage);
        try {
            mailService.sendKickedOutEmail(kickedMember, groupCreator, groupName, location, locale);
        } catch (Exception e) {
            LOGGER.error("Error sending email to kicked member: {}", e.getMessage());
        }
    }

    @Override
    @Transactional
    public void deleteUserFromSession(UUID userId, long sessionId) {
        LOGGER.info("USER {} BEING DELETED FROM SESSION WITH ID {}", userId, sessionId);
        sendMailToKickedMember(userId, sessionId);
        sessionDao.deleteUserFromSession(userId, sessionId);
    }

    @Override
    @Transactional
    public void updateSession(long sessionId, String description, String location, int maxPlayers, String groupName) {

        if (findByIdOptional(sessionId).isEmpty()) {
            throw new SessionNotFoundException("SESSION NOT FOUND");
        }
        sessionDao.updateSession(sessionId, description, location, maxPlayers, groupName);
    }

    @Override
    public void exitSession(UUID uuid, long sessionId) {
        sessionDao.deleteUserFromSession(uuid, sessionId);
        LOGGER.info("USER {} BEING EXITING SESSION WITH ID {}", uuid, sessionId);
    }

    @Override
    public Integer getNumberOfMatchesPlayedLastMonth(long sessionId) {
        Session s = sessionDao.findSessionById(sessionId)
                .orElseThrow(() -> new SessionNotFoundException("SESSION NOT FOUND"));
        return (int) s.getEvents().stream()
                .filter(event -> event.getScheduledAt().isAfter(LocalDateTime.now().minusMonths(1)))
                .count();
    }

    @Override
    public List<User> getUserFriendsNotInSessionNorInvited(UUID userId, long sessionId, int page, int pageSize) {
        return sessionDao.getUserFriendsNotInSessionNorInvited(userId, sessionId, page, 3);
    }

    //TODO NO SE SI ESTO DE RESOLVER TODO ASI EN EL SERVICIO ESTÁ BIEN... MEDIO CHANCHO
    /// TODO PREGUNTAR yo la verdad quiero saber que tan bien esta, en el servicio agarro el objeto session del dao
    /// y de ese objeto session agarro todo el resto, xq hibernate me deja hacerlo y no tengo que volver a llamar al dao
    /// no se que tan bien este eso o si es mejor llamar al dao de nuevo.
    ///
    /// TODO: no sé si sería mejor no llamar a getFriends para no tener que pasar estos parámetros así o hacer una función a parte nativa qu
    /// me traiga directamente los amigos en la sesión, pero no sé si es mejor o peor que esto.
    /// Esos parámetros que le paso son como para decirle "No me pagines"
    @Override
    public List<User> getFriendsInSession(UUID userId, long sessionId) {
        User user = userDao.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("USER NOT FOUND"));
        List<User> friends = userDao.getFriends(userId, 1, Integer.MAX_VALUE);
        List<User> friendsInSession = new ArrayList<>();
        for (User friend : friends) {
            if (isUserJoinedInSession(friend.getuId(), sessionId)) {
                friendsInSession.add(friend);
            }
        }
        return friendsInSession;
    }
}
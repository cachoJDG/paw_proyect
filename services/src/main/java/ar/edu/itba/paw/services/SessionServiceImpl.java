package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.*;

import ar.edu.itba.paw.interfaces.exceptions.SessionNotFoundException;
import ar.edu.itba.paw.interfaces.exceptions.UserNotFoundException;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.persistenceinterface.SessionDao;
import ar.edu.itba.paw.persistenceinterface.UserDao;
import ar.edu.itba.paw.interfaces.exceptions.SessionFullException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class SessionServiceImpl implements SessionService {

    private final SessionDao sessionDao;
    private final UserDao userDao;
    private final UserService userService;

    private final MailService mailService;
//    private final TeamAssignmentServiceImpl builder;

    private static final Logger LOGGER = LoggerFactory.getLogger(SessionServiceImpl.class);

    @Autowired
    public SessionServiceImpl(final SessionDao sessionDao, @Lazy final UserService userService, final UserDao userDao, final MailService mailService) {
        this.sessionDao = sessionDao;
        this.userDao = userDao;
        this.userService = userService;

        this.mailService = mailService;
//        this.builder = builder;
    }


    @Override
    @Transactional
    public boolean joinSessionByEmail(String email, long sessionId) {
        // 1) Busco el usuario por email
        User u = userService.findUserByUsername(email);

        // 2) Delego al joinSession existente
        return joinSession(u.getU_id(), sessionId);
    }


    @Override
    public Session createSession(UUID creator_ID, String description, String location, String sport, Integer max_players, String groupName, boolean isPrivate) {
        return sessionDao.create(creator_ID, description, location, Sports.valueOf(sport),max_players,groupName, isPrivate).orElseThrow();
    }



    @Override
    public Session findSessionById(long id) {
        return findByIdOptional(id).orElseThrow(() -> new SessionNotFoundException("Session not found"));
    }

    @Override
    public Optional<Session> findByIdOptional(long id) {
        return  sessionDao.findSessionById(id);
    }

    @Override
    public SessionDetails findSessionDetailsById(long id) {
        return sessionDao.findSessionDetailsById(id).orElseThrow(() -> new SessionNotFoundException("Session not found"));
    }

    @Override
    public boolean joinSession(UUID userId, long sessionId) {

        LOGGER.info("Joining session {} with user {}", sessionId, userId);

        if (isUserJoinedInSession(userId, sessionId)) {
            return false;
        }


        // 2) Compruebo el máximo de jugadores
        Session session = sessionDao.findSessionById(sessionId).orElseThrow(() -> new SessionNotFoundException("SESSION NOT FOUND"));

        int currentCount = sessionDao.countParticipants(sessionId);
        if (currentCount >= session.getMax_players()) {
            LOGGER.warn("Session {} is full", sessionId);
            throw new SessionFullException("The Session Is Full");
        }

        User sessionCreator = sessionDao.getSessionCreator(sessionId).orElseThrow(() -> new UserNotFoundException("Creator not found"));
        User newMember = userDao.findById(userId).orElseThrow(() -> new UserNotFoundException("User not found"));

        if (!Objects.equals(sessionCreator.getMail(), newMember.getMail())) {
            String userLanguage = userDao.getLanguage(userId);
            Locale locale = Locale.forLanguageTag(userLanguage);

            String sessionCreatorMail = sessionCreator.getMail();
            String groupName = session.getGroupName();
            String location = session.getLocation();
            String newMemberMail = newMember.getMail();

            mailService.sendNewMemberEmail(sessionCreatorMail, newMemberMail, groupName, location, sessionId, locale);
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
        return Optional.ofNullable(sessionDao.getSesionParticipants(sessionId))
                .orElse(Collections.emptyList());
    }

//    @Override
//    public List<User> getSessionParticipantsNotInMatch(long sessionId,
//                                                       long eventId) {
//        TeamAssignment base = builder.buildBase(eventId, sessionId);
//        Set<User> assigned = new HashSet<>();
//        assigned.addAll(base.getTeam1());
//        assigned.addAll(base.getTeam2());
//        assigned.addAll(base.getUnassigned());
//
//        return getSesionParticipants(sessionId).stream()
//                .filter(u -> !assigned.contains(u))
//                .collect(Collectors.toList());
//    }


    @Override
    public List<SessionDetails> getAllSession() {
        return sessionDao.getAllSession();
    }

    @Override
    public int countParticipants(long sessionId) {
        return sessionDao.countParticipants(sessionId);
    }

    @Override
    public User getSessionCreator(long sessionId) {
        return sessionDao.getSessionCreator(sessionId).orElseThrow(() -> new UserNotFoundException("Session not found"));
    }

    @Override
    public String getSessionSport(long sessionId) {
        String sport = sessionDao.getSessionSport(sessionId);
        if(sport == null){
            throw new SessionNotFoundException("Session not found");
        }
        return sport;
    }

    @Override
    public int getSessionMaxPlayers(long sessionId) {
        Integer i =sessionDao.getSessionMaxPlayers(sessionId);
        if(i == null){
            throw new SessionNotFoundException("Session not found");
        }
        return i;
    }

    @Override
    public List<SessionStats> getSessionStats(long sessionId) {
        Sports s = sessionDao.findSessionById(sessionId)
                .orElseThrow(() -> new SessionNotFoundException("SESSION NOT FOUND" + sessionId))
                .getSport();
        return sessionDao.getSessionStats(sessionId,s);
    }

    @Override
    public List<UserWithSessionStats<SessionStats>> getSessionStatsWithUser(long sessionId) {
        Sports sport = sessionDao.findSessionById(sessionId)
                .orElseThrow(() -> new SessionNotFoundException("SESSION NOT FOUND" + sessionId))
                .getSport();
        return sessionDao.getSessionStatsWithUser(sessionId,sport);
    }

    @Override
    public List<SessionDetails> getFilteredSessions(String location, String groupName, String startDate, String endDate, UUID loggedUserId, boolean joinedGroup, boolean myGroup, boolean isPrivate,String sport,int page, int pageSize) {

        if (loggedUserId == null) {
            joinedGroup = false;
            myGroup = false;
        }

        int pageIndex = Math.max(page, 1) - 1;

        return sessionDao.getFilteredSessions(location, groupName, startDate, endDate, loggedUserId, joinedGroup, myGroup,isPrivate,sport, pageIndex, pageSize);
    }

    @Override
    public long countFilteredSessions(String location, String groupName, String startDate, String endDate, UUID loggedUserId, boolean joinedGroup, boolean myGroup, boolean isPrivate, String sport) {
        return sessionDao.countFilteredSessions(location, groupName, startDate, endDate, loggedUserId, joinedGroup,sport ,myGroup,isPrivate);
    }

//    @Override
//    public List<UserWithSessionFootballStats> getSessionFootballStatsWithUser(long sessionId) {
////        return sessionDao.getSessionFootballStatsWithUser(sessionId);
//        return null;
//    }

    @Override
    public void deleteSession(long sessionId) {
        LOGGER.info("SESSION BEING DELETED WITH ID {}", sessionId);
        sessionDao.deleteSession(sessionId);
    }

    @Override
    @Transactional
    public void deleteUserFromSession(UUID userId, long sessionId) {
        String kickedMember = userDao.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("USER NOT FOUND")).getMail();
        Session session = sessionDao.findSessionById(sessionId)
                .orElseThrow(() -> new SessionNotFoundException("SESSION NOT FOUND"));
        String groupName = session.getGroupName();
        String groupCreator = sessionDao.getSessionCreator(sessionId).orElseThrow(() -> new UserNotFoundException("CREATOR NOT FOUND")).getMail();
        String location = session.getLocation();

        String userLanguage = userDao.getLanguage(userId);
        Locale locale = Locale.forLanguageTag(userLanguage);

        mailService.sendKickedOutEmail(kickedMember, groupCreator, groupName, location, locale);
        LOGGER.info("USER {} BEING DELETED FROM SESSION WITH ID {}", userId, sessionId);
        sessionDao.deleteUserFromSession(userId, sessionId);
    }




}
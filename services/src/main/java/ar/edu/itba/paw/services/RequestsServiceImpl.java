package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.interfaces.RequestsService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.exceptions.SessionNotFoundException;
import ar.edu.itba.paw.models.Session;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.persistenceinterface.RequestsDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ar.edu.itba.paw.persistenceinterface.SessionDao;
import ar.edu.itba.paw.persistenceinterface.UserDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.UUID;


@Service
public class RequestsServiceImpl implements RequestsService {

    final private RequestsDao requestsDao;
    final private UserDao userDao;
    final private SessionService sessionService;
    final private MailService mailService;
    private static final Logger LOGGER = LoggerFactory.getLogger(RequestsServiceImpl.class);

    @Autowired
    public RequestsServiceImpl(RequestsDao requestsDao, UserDao userDao,
                               SessionService sessionService, MailService mailService) {
        this.requestsDao = requestsDao;
        this.userDao = userDao;
        this.sessionService = sessionService;
        this.mailService = mailService;
    }

    @Override
    public void requestJoin(long sessionId, UUID userId) {
        LOGGER.info("Processing join request for session {} from user {}", sessionId, userId);
        User creator = sessionService.getSessionCreator(sessionId);
        String creatorMail = creator.getMail();
        Session session = sessionService.findSessionById(sessionId)
                .orElseThrow(() -> new SessionNotFoundException("SESSION NOT FOUND"));
        String groupName = session.getGroupName();

        User user = userDao.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        String userMail = user.getMail();
        Locale locale = Locale.forLanguageTag(creator.getU_language());
        mailService.sendSessionRequestEmail(creatorMail, groupName, userMail, sessionId, locale);
        requestsDao.requestJoin(sessionId, userId);
        LOGGER.info("Join request for session {} from user {} saved successfully", sessionId, userId);

    }

    //TODO alguna excepción si no existe la request?
    @Override
    public void acceptJoin(long sessionId, UUID userId) {
        LOGGER.info("Accepting join request for session {} from user {}", sessionId, userId);
        sessionService.joinSession(userId,sessionId);
        /// TODO MANDALE MAIL AL userId
        sessionService.joinSession(userId, sessionId);
        User creator = sessionService.getSessionCreator(sessionId);
        String creatorMail = creator.getMail();
        Session session = sessionService.findSessionById(sessionId)
                .orElseThrow(() -> new SessionNotFoundException("SESSION NOT FOUND"));
        String groupName = session.getGroupName();

        User user = userDao.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        String userMail = user.getMail();

        String sport = sessionService.getSessionSport(sessionId);
        String location = sessionService.findSessionById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"))
                .getLocation();
        int maxPlayers = sessionService.getSessionMaxPlayers(sessionId);
        Locale locale = Locale.forLanguageTag(user.getU_language());
        mailService.sendAcceptedRequestEmail(userMail, groupName, creatorMail, sport, location, maxPlayers, sessionId, locale);

        requestsDao.handleRequest(sessionId, userId);
        LOGGER.info("Join request for session {} from user {} marked as handled", sessionId, userId);
    }

    @Override
    public void rejectJoin(long sessionId, UUID userId) {
        /// SI QUERES MANDA MAIL SINO NO
        LOGGER.info("Rejecting join request for session {} from user {}", sessionId, userId);
        requestsDao.handleRequest(sessionId, userId);
        LOGGER.info("Join request for session {} from user {} marked as rejected", sessionId, userId);

    }

    @Override
    public List<User> getRequests(long sessionId) {
        return requestsDao.getRequests(sessionId);
    }

    @Override
    public List<Long> getUserPendingSessionsIDs(UUID uId) {
        return requestsDao.getUserPendingSessionRequests(uId);
    }
}

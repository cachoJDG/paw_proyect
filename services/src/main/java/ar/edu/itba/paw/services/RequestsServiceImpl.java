package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.interfaces.RequestsService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.exceptions.SessionNotFoundException;
import ar.edu.itba.paw.models.Session;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.persistenceinterface.RequestsDao;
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
    }

    @Override
    public void acceptJoin(long sessionId, UUID userId) {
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
    }

    @Override
    public void rejectJoin(long sessionId, UUID userId) {
        /// SI QUERES MANDA MAIL SINO NO
        requestsDao.handleRequest(sessionId, userId);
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

package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.RequestsService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.persistenceinterface.RequestsDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;


@Service
public class RequestsServiceImpl implements RequestsService {

    private static final Logger LOGGER = LoggerFactory.getLogger(RequestsServiceImpl.class);


    private RequestsDao requestsDao;
    private SessionService sessionService;

    @Autowired
    public RequestsServiceImpl(RequestsDao requestsDao, SessionService sessionService) {
        this.requestsDao = requestsDao;
        this.sessionService = sessionService;
    }

    @Override
    public void requestJoin(long sessionId, UUID userId) {
        LOGGER.info("Processing join request for session {} from user {}", sessionId, userId);
        User creator = sessionService.getSessionCreator(sessionId);
        /// TODO MANDALE MAIL
        requestsDao.requestJoin(sessionId, userId);
        LOGGER.info("Join request for session {} from user {} saved successfully", sessionId, userId);

    }

    //TODO alguna excepción si no existe la request?
    @Override
    public void acceptJoin(long sessionId, UUID userId) {
        LOGGER.info("Accepting join request for session {} from user {}", sessionId, userId);
        sessionService.joinSession(userId,sessionId);
        /// TODO MANDALE MAIL AL userId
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

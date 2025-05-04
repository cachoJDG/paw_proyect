package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.RequestsService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.persistenceinterface.RequestsDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;


@Service
public class RequestsServiceImpl implements RequestsService {

    private RequestsDao requestsDao;
    private SessionService sessionService;

    @Autowired
    public RequestsServiceImpl(RequestsDao requestsDao, SessionService sessionService) {
        this.requestsDao = requestsDao;
        this.sessionService = sessionService;
    }

    @Override
    public void requestJoin(long sessionId, UUID userId) {
        User creator = sessionService.getSessionCreator(sessionId);
        /// TODO MANDALE MAIL
        requestsDao.requestJoin(sessionId, userId);
    }

    @Override
    public void acceptJoin(long sessionId, UUID userId) {
        sessionService.joinSession(userId,sessionId);
        /// TODO MANDALE MAIL AL userId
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

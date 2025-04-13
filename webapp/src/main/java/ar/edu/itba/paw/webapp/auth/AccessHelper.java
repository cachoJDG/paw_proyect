package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AccessHelper {


    private final SessionService sessionService;

    @Autowired
    public AccessHelper(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    public boolean isSessionCreator(UUID userId, long sessionId) {
        System.out.println("IS SESSION CREATOR UID: " + userId + " SESSION ID:" + sessionId);
        return sessionService.getSessionCreator(sessionId).getU_id().equals(userId);
    }
}

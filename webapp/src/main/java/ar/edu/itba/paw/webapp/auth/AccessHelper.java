package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.models.Session;
import ar.edu.itba.paw.webapp.utils.Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class AccessHelper {


    private final SessionService sessionService;

    @Autowired
    public AccessHelper(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    public boolean isSessionCreator(long sessionId) {
        Optional<PawAuthUser> user = Utils.getOptionalLoggedUser();
        return user.filter(pawAuthUser -> isSessionCreator(pawAuthUser, sessionId)).isPresent();
    }
    public boolean isSessionCreator(PawAuthUser user, long sessionId) {
        return sessionService.getSessionCreator(sessionId).getU_id().equals(user.getU_id());
    }

    public boolean canAccessSession(long sessionId) {
        Optional<Session> s = sessionService.findSessionById(sessionId);

        /// SI la session no existe, te dejo pasar y va a tirar un 404 o el service te va a tirar una excepcion controlada
        /// pero no creo que sea responsabilidad de spring security manejar eso
        if(s.isEmpty() || !s.get().getIsPrivate()){
            return true;
        }

        Optional<PawAuthUser> user = Utils.getOptionalLoggedUser();
        return user.filter(pawAuthUser -> sessionService.isUserJoinedInSession(pawAuthUser.getU_id(), sessionId)).isPresent();
    }
}

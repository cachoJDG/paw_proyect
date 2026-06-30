package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.EventsService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.models.event.Events;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.webapp.utils.Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class AccessHelper {


    private final SessionService sessionService;
    private final EventsService eventsService;

    @Autowired
    public AccessHelper(SessionService sessionService, EventsService eventsService) {
        this.sessionService = sessionService;
        this.eventsService = eventsService;
    }

    public boolean isSessionCreator(long sessionId) {
        Optional<PawAuthUser> user = Utils.getOptionalLoggedUser();
        return user.filter(pawAuthUser -> isSessionCreator(pawAuthUser, sessionId)).isPresent();
    }
    public boolean isSessionCreator(PawAuthUser user, long sessionId) {
        return sessionService.getSessionCreator(sessionId).getuId().equals(user.getU_id());
    }


    public boolean isEventCreator(long eventId) {
        Optional<PawAuthUser> user = Utils.getOptionalLoggedUser();
        Session s = eventsService.getEventDetails(eventId).getSession();
        return user.filter(pawAuthUser -> s.getCreator().getuId().equals(pawAuthUser.getU_id())).isPresent();
    }


    public boolean isNotCreator(long sessionId) {
        return !isSessionCreator(sessionId);
    }

    public boolean canSubmitStats(long eventId, long sessionId) {
        if(!isSessionCreator(sessionId)) {
            return false;
        }
        return eventsService.isValidEvent(eventId, sessionId);
    }

    public boolean isYourId(UUID userId){
        Optional<PawAuthUser> user = Utils.getOptionalLoggedUser();
        return user.filter(pawAuthUser -> pawAuthUser.getU_id().equals(userId)).isPresent();
    }

    public boolean canAccessFriendship(
                                       UUID sentBy, UUID sentTo,
                                       String sentByMail, String sentToMail) {
        Optional<PawAuthUser> user = Utils.getOptionalLoggedUser();
        if(user.isEmpty()){
            return false;
        }
        UUID userId = user.get().getU_id();
        String userMail = user.get().getUsername();


        if(sentBy == null && sentTo == null && sentByMail == null && sentToMail == null) {
            //tira bad request en el recurso
            return true;
        }
        return userId.equals(sentBy) || userId.equals(sentTo) || userMail.equals(sentByMail) || userMail.equals(sentToMail);


    }

    public boolean canAccessSession(long sessionId) {
        Optional<Session> s = sessionService.findByIdOptional(sessionId);

        /// SI la session no existe, te dejo pasar y va a tirar un 404 o el service te va a tirar una excepcion controlada
        /// pero no creo que sea responsabilidad de spring security manejar eso
        if(s.isEmpty() || !s.get().getIsPrivate()){
            return true;
        }

        Optional<PawAuthUser> user = Utils.getOptionalLoggedUser();
        return user.filter(pawAuthUser -> sessionService.isUserJoinedInSession(pawAuthUser.getU_id(), sessionId)).isPresent();
    }

    //returns true if user has joined the corresponding session and can join the event
    public boolean canJoinEvent(long eventId) {
        Optional<PawAuthUser> user = Utils.getOptionalLoggedUser();
        if(user.isEmpty()){
            return false;
        }
        Session s = eventsService.getEventDetails(eventId).getSession();
        if(s == null){
            return false;
        }
        return sessionService.isUserJoinedInSession(user.get().getU_id(), s.getsId());
       // return s.filter(session -> user.filter(pawAuthUser -> sessionService.isUserJoinedInSession(pawAuthUser.getU_id(), session.getsId())).isPresent()).isPresent();
    }

    public boolean canAccessEvent(long eventId) {
        Events e = eventsService.getEventDetails(eventId);

        return canAccessSession(e.getSession().getsId());
    }

    public boolean isProfileOwner(UUID profileId) {
        Optional<PawAuthUser> user = Utils.getOptionalLoggedUser();
        return user.filter(pawAuthUser -> pawAuthUser.getU_id().equals(profileId)).isPresent();
    }
    public boolean isInSession(long sessionId) {
        Optional<Session> s = sessionService.findByIdOptional(sessionId);
        if(s.isEmpty()){
            return false;
        }
        Optional<PawAuthUser> user = Utils.getOptionalLoggedUser();
        return user.filter(pawAuthUser -> sessionService.isUserJoinedInSession(pawAuthUser.getU_id(), sessionId)).isPresent();
    }

}

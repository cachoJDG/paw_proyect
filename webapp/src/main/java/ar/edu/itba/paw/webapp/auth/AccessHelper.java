package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.EventsService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.RequestsService;
import ar.edu.itba.paw.models.PaginatedResult;
import ar.edu.itba.paw.models.event.Events;
import ar.edu.itba.paw.models.friends.Friendship;
import ar.edu.itba.paw.models.friends.FriendshipStatus;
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
    private final RequestsService requestsService;

    @Autowired
    public AccessHelper(SessionService sessionService, EventsService eventsService, RequestsService requestsService) {
        this.sessionService = sessionService;
        this.eventsService = eventsService;
        this.requestsService = requestsService;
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
            return true;
        }
        return userId.equals(sentBy) || userId.equals(sentTo) || userMail.equals(sentByMail) || userMail.equals(sentToMail);


    }

    public boolean canAccessSession(long sessionId) {
        Optional<Session> s = sessionService.findByIdOptional(sessionId);
        if(s.isEmpty() || !s.get().getIsPrivate()){
            return true;
        }

        Optional<PawAuthUser> user = Utils.getOptionalLoggedUser();
        return user.filter(pawAuthUser -> sessionService.isUserJoinedInSession(pawAuthUser.getU_id(), sessionId)).isPresent();
    }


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
    }

    public boolean canAccessEvent(long eventId) {
        Events e = eventsService.getEventDetails(eventId);

        return canAccessSession(e.getSession().getsId());
    }

    public boolean isProfileOwner(UUID profileId) {
        Optional<PawAuthUser> user = Utils.getOptionalLoggedUser();
        return user.filter(pawAuthUser -> pawAuthUser.getU_id().equals(profileId)).isPresent();
    }

    public boolean isProfileOwnerOrFriend(UUID profileId) {
        Optional<PawAuthUser> user = Utils.getOptionalLoggedUser();
        if (user.isEmpty()) {
            return false;
        }
        UUID loggedUserId = user.get().getU_id();
        if (loggedUserId.equals(profileId)) {
            return true;
        }
        try {
            PaginatedResult<Friendship> friendships = requestsService.getFriendships(
                    FriendshipStatus.ACCEPTED, null, loggedUserId, profileId, null, null, 1, 1
            );
            return !friendships.results().isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

}

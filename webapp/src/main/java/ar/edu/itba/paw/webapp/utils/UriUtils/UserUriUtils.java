package ar.edu.itba.paw.webapp.utils.UriUtils;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.UUID;

public class UserUriUtils extends UriUtils {
    public static final String USERS = API_PATH + "/users";
    private UserUriUtils() {
        super();
    }
    public static URI getUserUri(UriInfo uriInfo, UUID id) {
        return uriInfo.getBaseUriBuilder()
                .path(USERS)
                .path(String.valueOf(id))
                .build();
    }

    public static URI getUserStatsUri(UriInfo uriInfo, UUID userId) {
        return uriInfo.getBaseUriBuilder()
                .path(USERS)
                .path(String.valueOf(userId))
                .path("stats")
                .build();
    }

    public static URI getParticipantsInSessionUri(UriInfo uriInfo, long sessionId) {
        return uriInfo.getBaseUriBuilder()
                .path(USERS)
                .queryParam("joinedInSessionId", sessionId)
                .build();
    }

    public static URI getUserFriendsUri(UriInfo uriInfo, UUID userId) {
        return uriInfo.getBaseUriBuilder()
                .path(USERS)
                .queryParam("friendsWith", userId)
                .build();
    }

    public static URI getChangePasswordUri(UriInfo uriInfo, UUID userId) {
        return uriInfo.getBaseUriBuilder()
                .path(USERS)
                .path(String.valueOf(userId))
                .path("password")
                .build();
    }

    public static URI getEventParticipants(UriInfo uriInfo, long eventId) {
        return uriInfo.getBaseUriBuilder()
                .path(USERS)
                .queryParam("joinedInEventId", String.valueOf(eventId))
                .build();
    }



}
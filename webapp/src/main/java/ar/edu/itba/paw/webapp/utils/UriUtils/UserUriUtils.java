package ar.edu.itba.paw.webapp.utils.UriUtils;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.UUID;

public class UserUriUtils extends UriUtils {
    public static final String USERS = API_PATH + "/users";
    public static final String FRIEND_REQUESTS = API_PATH + USERS + "/friend-requests";

    private UserUriUtils() {
        super();
    }
    public static URI getUserUri(UriInfo uriInfo, UUID id) {
        return uriInfo.getBaseUriBuilder()
                .path(USERS)
                .path(String.valueOf(id))
                .build();
    }

    public static URI getFootballUserStatsUri(UriInfo uriInfo, UUID userId) {
        return uriInfo.getBaseUriBuilder()
                .path(USERS)
                .path(String.valueOf(userId))
                .path("footballStats")
                .build();
    }

    public static URI getTennisUserStatsUri(UriInfo uriInfo, UUID userId) {
        return uriInfo.getBaseUriBuilder()
                .path(USERS)
                .path(String.valueOf(userId))
                .path("tennisStats")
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
                .queryParam("friendsWithUserId", userId)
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

    public static URI getFriendRequestsUri(UriInfo uriInfo, long requestId) {
        return uriInfo.getBaseUriBuilder()
                .path(FRIEND_REQUESTS)
                .path(String.valueOf(requestId))
                .build();

    }



}
package ar.edu.itba.paw.webapp.utils.UriUtils;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.UUID;

import static ar.edu.itba.paw.webapp.utils.UriUtils.UserUriUtils.USERS;

public class SessionUriUtils extends UriUtils {
    public static final String SESSIONS = API_PATH + "/sessions";
    private SessionUriUtils() {
        super();
    }

    public static URI getSessionUri(UriInfo uriInfo, long id) {
        return uriInfo.getBaseUriBuilder()
                .path(SESSIONS)
                .path(String.valueOf(id))
                .build();
    }

    public static URI getSessionEventsUri(UriInfo uriInfo, long id) {
        return uriInfo.getBaseUriBuilder()
                .path(SESSIONS)
                .path(String.valueOf(id))
                .path("events")
                .build();
    }

    public static URI getSessionParticipantsUri(UriInfo uriInfo, long id) {
        return uriInfo.getBaseUriBuilder()
                .path(SESSIONS)
                .path(String.valueOf(id))
                .path("participants")
                .build();
    }

    public static URI getUsersJoinedInSessionUri(UriInfo uriInfo, long sessionId) {
        return uriInfo.getBaseUriBuilder()
                .path(USERS)
                .queryParam("joinedInSessionId", sessionId)
                .build();
    }

    public static URI getParticipantUri(UriInfo uriInfo, long sessionId, UUID userId) {
        return uriInfo.getBaseUriBuilder()
                .path(SESSIONS)
                .path(String.valueOf(sessionId))
                .path("participants")
                .path(userId.toString())
                .build();
    }

    public static URI getSportStatsUri(UriInfo uriInfo, long sessionId, String sportName) {
        return uriInfo.getBaseUriBuilder()
                .path(SESSIONS)
                .path(String.valueOf(sessionId))
                .path(sportName.toLowerCase() + "-stats")
                .build();
    }

    public static URI getSessionsByCreatorUri(UriInfo uriInfo, UUID userId) {
        return uriInfo.getBaseUriBuilder()
                .path(SESSIONS)
                .queryParam("createdBy",userId)
                .build();
    }

    public static URI getSessionsJoinedByUserUri(UriInfo uriInfo, UUID userId) {
        return uriInfo.getBaseUriBuilder()
                .path(SESSIONS)
                .queryParam("joinedBy",userId)
                .build();
    }

    public static URI getSessionImageUri(UriInfo uriInfo, long sessionId){
        return uriInfo.getBaseUriBuilder()
                .path(SESSIONS)
                .path(String.valueOf(sessionId))
                .path("image")
                .build();
    }
}

package ar.edu.itba.paw.webapp.utils;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.UUID;

public class UriUtils {

    // Constantes de paths
    public static final String API_PATH = "/api";
    public static final String SESSIONS = API_PATH + "/sessions";
    public static final String USERS = API_PATH + "/users";

    private UriUtils() {
        throw new AssertionError();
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

    public static URI getUserUri(UriInfo uriInfo, UUID id) {
        return uriInfo.getBaseUriBuilder()
                .path(USERS)
                .path(String.valueOf(id))
                .build();
    }

    public static URI getSportStatsUri(UriInfo uriInfo, long sessionId, String sportName) {
        return uriInfo.getBaseUriBuilder()
                .path(SESSIONS)
                .path(String.valueOf(sessionId))
                .path(sportName.toLowerCase() + "-stats")
                .build();
    }
}
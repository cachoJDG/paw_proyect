package ar.edu.itba.paw.webapp.utils.UriUtils;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.UUID;

import static ar.edu.itba.paw.webapp.utils.UriUtils.SessionUriUtils.SESSIONS;
import static ar.edu.itba.paw.webapp.utils.UriUtils.UserUriUtils.USERS;

public class ImageUriUtils extends UriUtils {
    public static final String IMAGES = "/images";
    private ImageUriUtils() {
        super();
    }

    public static URI getUserImageUri(UriInfo uriInfo, UUID uuid) {
        return uriInfo.getBaseUriBuilder()
                .path(USERS)
                .path(String.valueOf(uuid))
                .path("image")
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

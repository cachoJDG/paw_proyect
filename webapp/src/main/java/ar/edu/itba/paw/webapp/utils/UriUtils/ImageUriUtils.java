package ar.edu.itba.paw.webapp.utils.UriUtils;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.UUID;

import static ar.edu.itba.paw.webapp.utils.UriUtils.SessionUriUtils.SESSIONS;
import static ar.edu.itba.paw.webapp.utils.UriUtils.UserUriUtils.USERS;

public class ImageUriUtils extends UriUtils {
    public static final String IMAGES = API_PATH + "/images";
    private ImageUriUtils() {
        super();
    }

    public static URI getImageUri(UriInfo uriInfo, long imageId) {
        return uriInfo.getBaseUriBuilder()
                .path(IMAGES)
                .path(String.valueOf(imageId))
                .build();
    }
}

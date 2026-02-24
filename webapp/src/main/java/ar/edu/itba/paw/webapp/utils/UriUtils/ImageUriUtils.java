package ar.edu.itba.paw.webapp.utils.UriUtils;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.UUID;

public class ImageUriUtils extends UriUtils {
    public static final String IMAGES = API_PATH + "/images";
    private ImageUriUtils() {
        super();
    }

    public static URI getUserImageUri(UriInfo uriInfo, UUID uuid) {
        return uriInfo.getBaseUriBuilder()
                .path(IMAGES)
                .path(String.valueOf(uuid))
                .build();
    }
}

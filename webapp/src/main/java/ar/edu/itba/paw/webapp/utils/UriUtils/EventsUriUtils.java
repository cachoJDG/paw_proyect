package ar.edu.itba.paw.webapp.utils.UriUtils;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.UUID;

public class EventsUriUtils extends UriUtils{

    public static final String EVENTS = API_PATH + "/events";
    protected EventsUriUtils() {
        super();
    }

    public static URI getEventUri(UriInfo uriInfo, long id) {
        return uriInfo.getBaseUriBuilder()
                .path(EVENTS)
                .path(String.valueOf(id))
                .build();
    }

    public static URI getEventsJoinedByUserUri(UriInfo uriInfo, UUID userId) {
        return uriInfo.getBaseUriBuilder()
                .path(EVENTS)
                .queryParam("joinedBy",userId)
                .build();
    }





    // /users?joinedInEvent={eventId}


}

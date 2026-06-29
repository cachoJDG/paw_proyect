package ar.edu.itba.paw.webapp.utils.UriUtils;

import javax.ws.rs.core.UriInfo;
import java.net.URI;

public class EventStatsUriUtils extends EventsUriUtils{

    public static final String EVENT_STATS = "/stats";
    private EventStatsUriUtils() {
        super();
    }

    public static URI getStatsUri(UriInfo uriInfo, long id) {
        return uriInfo.getBaseUriBuilder()
                .path(EVENTS)
                .path(String.valueOf(id))
                .path(EVENT_STATS)
                .build();
    }
}

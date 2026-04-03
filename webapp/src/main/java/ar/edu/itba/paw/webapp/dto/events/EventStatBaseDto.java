package ar.edu.itba.paw.webapp.dto.events;

import ar.edu.itba.paw.models.event.EventStat;
import ar.edu.itba.paw.models.event.UserWithEventStats;
import ar.edu.itba.paw.webapp.utils.UriUtils.UserUriUtils;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class EventStatBaseDto {
    private final Map<String, URI> links = new HashMap<>();
    private String userMail;
    private EventStatDetailDto stats;

    public EventStatBaseDto() {

    }

    public static Function<UserWithEventStats<? extends EventStat>, EventStatBaseDto> mapper(final UriInfo uriInfo) {
        return uws -> fromUserWithEventStat(uws, uriInfo);
    }

    public static EventStatBaseDto fromUserWithEventStat(
            final UserWithEventStats<? extends EventStat> userWithStats,
            final UriInfo uriInfo
    ) {
        final EventStatBaseDto dto = new EventStatBaseDto();
        if (userWithStats == null) return dto;

        dto.userMail = userWithStats.getUser().getMail();
        dto.stats = EventStatDetailDto.fromEventStat(userWithStats.getEventStat(), userWithStats.getEventStat().getSports());
        dto.links.put("user", UserUriUtils.getUserUri(uriInfo, userWithStats.getUser().getuId()));

        return dto;
    }
}

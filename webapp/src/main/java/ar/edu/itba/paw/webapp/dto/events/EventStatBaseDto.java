package ar.edu.itba.paw.webapp.dto.events;

import ar.edu.itba.paw.models.event.EventStat;
import ar.edu.itba.paw.models.event.UserWithEventStats;
import ar.edu.itba.paw.webapp.utils.UriUtils.UserUriUtils;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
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

    //TODO: ¿Está bien devolver el puntero a la lista o debería devolver una copia?
    public Map<String, URI> getLinks() {
        return links;
        //return new HashMap<>(links); // Devuelve una copia para evitar modificaciones externas
    }
    public String getUserMail() {
        return userMail;
    }
    public EventStatDetailDto getStats() {
        return stats;
    }
    public void setUserMail(String userMail) {
        this.userMail = userMail;
    }
    public void setStats(EventStatDetailDto stats) {
        this.stats = stats;
    }
    public void setLinks(Map<String, URI> links) {
        this.links.clear();
        this.links.putAll(links);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof EventStatBaseDto that)) return false;
        return Objects.equals(getLinks(), that.getLinks()) && Objects.equals(getUserMail(), that.getUserMail()) && Objects.equals(getStats(), that.getStats());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getLinks(), getUserMail(), getStats());
    }
}

package ar.edu.itba.paw.webapp.dto.sessions;

import ar.edu.itba.paw.models.event.EventStat;
import ar.edu.itba.paw.models.event.UserWithEventStats;
import ar.edu.itba.paw.models.session.SessionStats;
import ar.edu.itba.paw.models.session.UserWithSessionStats;
import ar.edu.itba.paw.webapp.dto.events.EventStatBaseDto;
import ar.edu.itba.paw.webapp.dto.events.EventStatDetailDto;
import ar.edu.itba.paw.webapp.utils.UriUtils.UserUriUtils;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

public class SessionStatBaseDto {
    private final Map<String, URI> links = new HashMap<>();
    private String userMail;
    private SessionStatDetailDto stats;

    public SessionStatBaseDto() {
    }

    public static Function<UserWithSessionStats<SessionStats>, SessionStatBaseDto> mapper(final UriInfo uriInfo) {
        return uws -> fromUserWithSessionStat(uws, uriInfo);
    }

    public static SessionStatBaseDto fromUserWithSessionStat(
            final UserWithSessionStats<SessionStats> userWithStats,
            final UriInfo uriInfo
    ) {
        final SessionStatBaseDto dto = new SessionStatBaseDto();
        if (userWithStats == null) return dto;

        dto.userMail = userWithStats.getUser().getMail();
        dto.stats = SessionStatDetailDto.fromSessionStat(userWithStats.getSessionStats(), userWithStats.getSessionStats().getSports());
        dto.links.put("user", UserUriUtils.getUserUri(uriInfo, userWithStats.getUser().getuId()));

        return dto;
    }

    public Map<String, URI> getLinks() {
        return links;
    }

    public String getUserMail() {
        return userMail;
    }

    public void setUserMail(String userMail) {
        this.userMail = userMail;
    }

    public SessionStatDetailDto getStats() {
        return stats;
    }

    public void setStats(SessionStatDetailDto stats) {
        this.stats = stats;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof SessionStatBaseDto that)) return false;
        return Objects.equals(getLinks(), that.getLinks()) && Objects.equals(getUserMail(), that.getUserMail()) && Objects.equals(getStats(), that.getStats());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getLinks(), getUserMail(), getStats());
    }
}

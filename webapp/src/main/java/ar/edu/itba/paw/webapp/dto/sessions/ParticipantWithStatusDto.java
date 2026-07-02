package ar.edu.itba.paw.webapp.dto.sessions;

import ar.edu.itba.paw.models.session.JoinSessionResult;
import ar.edu.itba.paw.models.session.ParticipationStatus;
import ar.edu.itba.paw.webapp.utils.UriUtils.UserUriUtils;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

public class ParticipantWithStatusDto {
    private ParticipationStatus status;
    private Map<String, URI> links = new HashMap<>();

    public ParticipantWithStatusDto() {
    }

    public static Function<JoinSessionResult, ParticipantWithStatusDto> mapper(final UriInfo uriInfo, long sessionId) {
        return user -> fromJoinSessionResult(user, uriInfo, sessionId);
    }

    public static ParticipantWithStatusDto fromJoinSessionResult(JoinSessionResult participant, UriInfo uriInfo, long sessionId) {
        ParticipantWithStatusDto dto = new ParticipantWithStatusDto();

        dto.status = participant.getType();
        dto.links.put("self", UserUriUtils.getUserUri(uriInfo, participant.getUser().getuId()));
        return dto;
    }

    public ParticipationStatus getStatus() {
        return status;
    }

    public void setStatus(ParticipationStatus status) {
        this.status = status;
    }

    public Map<String, URI> getLinks() {
        return links;
    }

    public void setLinks(Map<String, URI> links) {
        this.links = links;
    }


    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ParticipantWithStatusDto that)) return false;
        return getStatus() == that.getStatus() && Objects.equals(getLinks(), that.getLinks());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getStatus(), getLinks());
    }
}

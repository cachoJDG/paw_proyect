package ar.edu.itba.paw.webapp.dto.sessions;

import ar.edu.itba.paw.models.session.JoinSessionResult;
import ar.edu.itba.paw.models.session.Participation;
import ar.edu.itba.paw.models.session.ParticipationStatus;
import ar.edu.itba.paw.webapp.utils.UriUtils.SessionUriUtils;
import ar.edu.itba.paw.webapp.utils.UriUtils.UserUriUtils;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;

public class ParticipantDto {

    // --- Datos del Recurso ---
    private UUID userId;
    // Si quisiera devolver esto también debería cambiar lo que devuelve el joinSession?
    private String email;

    private ParticipationStatus joinType;

    private boolean isGuest;

    private Map<String, URI> links = new HashMap<>();

    // Constructor vacío necesario para la serialización JSON (Jackson/Jersey)
    public ParticipantDto() {
    }

    public static Function<Participation, ParticipantDto> mapper(final UriInfo uriInfo) {
        return participation -> fromParticipation(participation, uriInfo);
    }

    public static ParticipantDto fromParticipation(Participation participant, UriInfo uriInfo) {
        final ParticipantDto dto = new ParticipantDto();

        long sessionId = participant.getSession().getsId();
        dto.userId = participant.getUser().getuId();
        dto.email = participant.getUser().getMail();
        dto.isGuest = participant.getUser().isGuest();

        //Todo: esto es para tener un /session/{sessionId}/participants/{userId} como para el DELETE, ¿Está bien?
        //Es como "esta participacion"
        dto.links.put("user", UserUriUtils.getUserUri(uriInfo, participant.getUser().getuId()));
        dto.links.put("session", SessionUriUtils.getSessionUri(uriInfo, sessionId));
        dto.links.put("self", SessionUriUtils.getParticipantUri(uriInfo, sessionId, participant.getUser().getuId()));
        dto.joinType = participant.getStatus();

        return dto;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getEmail() {return email;}

    public void setEmail(String email) {this.email = email;}

    public ParticipationStatus getJoinType() {
        return joinType;
    }

    public void setJoinType(ParticipationStatus joinType) {
        this.joinType = joinType;
    }

    public Map<String, URI> getLinks() {
        return links;
    }

    public void setLinks(Map<String, URI> links) {
        this.links = links;
    }

    public boolean isGuest() {
        return isGuest;
    }

    public void setGuest(boolean isGuest) {
        this.isGuest = isGuest;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ParticipantDto that)) return false;
        return Objects.equals(getUserId(), that.getUserId()) && Objects.equals(getEmail(), that.getEmail()) && getJoinType() == that.getJoinType() && Objects.equals(getLinks(), that.getLinks()) && isGuest() == that.isGuest();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getUserId(), getEmail(), getJoinType(), getLinks(), isGuest());
    }
}
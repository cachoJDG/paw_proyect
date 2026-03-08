package ar.edu.itba.paw.webapp.dto.sessions;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.session.JoinSessionResult;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.webapp.utils.UriUtils.SessionUriUtils;
import ar.edu.itba.paw.webapp.utils.UriUtils.UserUriUtils;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

public class ParticipantDto {

    // --- Datos del Recurso ---
    private UUID userId;
    // Si quisiera devolver esto también debería cambiar lo que devuelve el joinSession?
    private String email;

    private JoinSessionResult.Type joinType;

    private Map<String, URI> links = new HashMap<>();

    // Constructor vacío necesario para la serialización JSON (Jackson/Jersey)
    public ParticipantDto() {
    }

    public static Function<JoinSessionResult, ParticipantDto> mapper(final UriInfo uriInfo, long sessionId) {
        return user -> fromJoinSessionResult(user, uriInfo, sessionId);
    }

    public static ParticipantDto fromJoinSessionResult(JoinSessionResult participant, UriInfo uriInfo, long sessionId) {
        final ParticipantDto dto = new ParticipantDto();

        dto.userId = participant.getUser().getuId();
        dto.email = participant.getUser().getMail();

        //Todo: esto es para tener un /session/{sessionId}/participants/{userId} como para el DELETE, ¿Está bien?
        //Es como "esta participacion"
        dto.links.put("self", SessionUriUtils.getParticipantUri(uriInfo, sessionId, participant.getUser().getuId()));
        dto.links.put("user", UserUriUtils.getUserUri(uriInfo, participant.getUser().getuId()));
        dto.links.put("session", SessionUriUtils.getSessionUri(uriInfo, sessionId));

        dto.joinType = participant.getType();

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

    public JoinSessionResult.Type getJoinType() {
        return joinType;
    }

    public void setJoinType(JoinSessionResult.Type joinType) {
        this.joinType = joinType;
    }

    public Map<String, URI> getLinks() {
        return links;
    }

    public void setLinks(Map<String, URI> links) {
        this.links = links;
    }


}
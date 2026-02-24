package ar.edu.itba.paw.webapp.dto.sessions;

import ar.edu.itba.paw.models.session.Session;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.time.LocalDate;
import java.util.function.Function;

import ar.edu.itba.paw.webapp.utils.UriUtils.SessionUriUtils;
import ar.edu.itba.paw.webapp.utils.UriUtils.UserUriUtils;

public class SessionDto extends SessionSummaryDto {
    private LocalDate dateCreated; // String ISO-8601

    // El creador como link aparte para separarlo de los links de navegación.
    //TODO: ¿Correcto? Sino no se me ocurría como cachear
    // ya que este link puede cambiar si se cambia el creador por ejemplo, los otros links no.

    //TODO: Sino por ahí se puede usar un LinkedHashMap para mantener el orden de los links y poner el creator primero, pero no se si es necesario
    //REVISAR CON LA BANDA.
    private URI creator;

    public SessionDto() {

    }

    public static Function<Session, SessionSummaryDto> mapper(final UriInfo uriInfo) {
        return session -> fromSession(session, uriInfo);
    }

    public static SessionDto fromSession(Session session, UriInfo uriInfo) {
        final SessionDto dto = getSessionDto(session);

        if (session.getDateCreated() != null) {
            dto.dateCreated = session.getDateCreated();
        }

        if (session.getCreator() != null) {
            dto.creator = UserUriUtils.getUserUri(uriInfo, session.getCreator().getuId());
        }

        dto.getLinks().put("events", SessionUriUtils.getSessionEventsUri(uriInfo, session.getsId()));
        dto.getLinks().put("participants", SessionUriUtils.getSessionParticipantsUri(uriInfo, session.getsId()));

        if (session.getSport() != null) {
            dto.getLinks().put("stats", SessionUriUtils.getSportStatsUri(uriInfo, session.getsId(), session.getSport().name()));
        }

        return dto;
    }

    private static SessionDto getSessionDto(Session session) {
        final SessionDto dto = new SessionDto();

        dto.setId(session.getsId());
        dto.setGroupName(session.getGroupName());
        dto.setDescription(session.getDescription());
        dto.setLocation(session.getLocation());
        dto.setSport(session.getSport() != null ? session.getSport().name() : null);
        dto.setMaxPlayers(session.getMaxPlayers());
        dto.setPrivate(session.getIsPrivate());

        dto.setCurrentPlayers(session.getParticipants().size()); //TODO revisar si esto no manda muchas queries por atrás
        return dto;
    }

    public LocalDate getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(LocalDate dateCreated) {
        this.dateCreated = dateCreated;
    }

    public URI getCreator() {
        return creator;
    }

    public void setCreator(URI creator) {
        this.creator = creator;
    }



}
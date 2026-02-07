package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.session.Session;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.webapp.utils.UriUtils;

public class SessionDto {
    private Long id;
    private String groupName;
    private String description;
    private String location;
    private String sport;      // String para desacoplar del Enum interno
    private int maxPlayers;
    private int currentPlayers;
    private LocalDate dateCreated; // String ISO-8601
    private boolean isPrivate;

    // El creador como link aparte para separarlo de los links de navegación.
    //TODO: ¿Correcto? Sino no se me ocurría como cachear
    // ya que este link puede cambiar si se cambia el creador por ejemplo, los otros links no.

    //TODO: Sino por ahí se puede usar un LinkedHashMap para mantener el orden de los links y poner el creator primero, pero no se si es necesario
    //REVISAR CON LA BANDA.
    private URI creator;

    private Map<String, URI> links = new HashMap<>();

    public SessionDto() {

    }

    public static Function<Session, SessionDto> mapper(final UriInfo uriInfo) {
        return session -> fromSession(session, uriInfo);
    }

    public static SessionDto fromSession(Session session, UriInfo uriInfo) {
        final SessionDto dto = new SessionDto();

        dto.id = session.getsId();
        dto.description = session.getDescription();
        dto.location = session.getLocation();
        dto.sport = (session.getSport() != null) ? session.getSport().name() : null;
        dto.maxPlayers = session.getMaxPlayers();
        dto.isPrivate = session.getIsPrivate();
        dto.groupName = session.getGroupName();

        dto.currentPlayers = session.getParticipants().size(); //TODO revisar si esto no manda muchas queries por atrás

        if (session.getDateCreated() != null) {
            dto.dateCreated = session.getDateCreated();
        }

        if (session.getCreator() != null) {
            dto.creator = UriUtils.getUserUri(uriInfo, session.getCreator().getuId());
        }

        dto.links.put("self", UriUtils.getSessionUri(uriInfo, session.getsId()));
        dto.links.put("events", UriUtils.getSessionEventsUri(uriInfo, session.getsId()));

        dto.links.put("participants", UriUtils.getSessionParticipantsUri(uriInfo, session.getsId()));
        if (session.getSport() != null) {
            dto.links.put("stats", UriUtils.getSportStatsUri(uriInfo, session.getsId(), session.getSport().name()));
        }
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getSport() {
        return sport;
    }

    public void setSport(String sport) {
        this.sport = sport;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public void setMaxPlayers(int maxPlayers) {
        this.maxPlayers = maxPlayers;
    }

    public int getCurrentPlayers() {
        return currentPlayers;
    }

    public void setCurrentPlayers(int currentPlayers) {
        this.currentPlayers = currentPlayers;
    }

    public LocalDate getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(LocalDate dateCreated) {
        this.dateCreated = dateCreated;
    }

    public boolean isPrivate() {
        return isPrivate;
    }

    public void setPrivate(boolean isPrivate) {
        this.isPrivate = isPrivate;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public Map<String, URI> getLinks() {
        return links;
    }

    public void setLinks(Map<String, URI> links) {
        this.links = links;
    }

    public URI getCreator() {
        return creator;
    }

    public void setCreator(URI creator) {
        this.creator = creator;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof SessionDto that)) return false;
        return maxPlayers == that.maxPlayers && currentPlayers == that.currentPlayers && isPrivate == that.isPrivate && Objects.equals(id, that.id) && Objects.equals(groupName, that.groupName) && Objects.equals(description, that.description) && Objects.equals(location, that.location) && Objects.equals(sport, that.sport) && Objects.equals(dateCreated, that.dateCreated) && Objects.equals(creator, that.creator);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, groupName, description, location, sport, maxPlayers, currentPlayers, dateCreated, isPrivate, creator);
    }
}
package ar.edu.itba.paw.webapp.dto.sessions;

import ar.edu.itba.paw.models.Location;
import ar.edu.itba.paw.models.session.Session;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

import ar.edu.itba.paw.webapp.utils.UriUtils.ImageUriUtils;
import ar.edu.itba.paw.webapp.utils.UriUtils.SessionUriUtils;

public class SessionSummaryDto {
    private Long id;
    private String groupName;
    private String description;
    private String location;
    private String sport; // String para desacoplar del Enum interno
    private int maxPlayers;
    private int currentPlayers;
    private boolean isPrivate;

    private Map<String, URI> links = new HashMap<>();

    public SessionSummaryDto() {

    }

    public static Function<Session, SessionSummaryDto> mapper(final UriInfo uriInfo) {
        return session -> fromSession(session, uriInfo);
    }

    protected static void populate(SessionSummaryDto dto, Session session, UriInfo uriInfo) {
        dto.setId(session.getsId());
        dto.setDescription(session.getDescription());
        dto.setLocation(session.getLocation().getDisplayName());
        dto.setSport((session.getSport() != null) ? session.getSport().name() : null);
        dto.setMaxPlayers(session.getMaxPlayers());
        dto.setPrivate(session.getIsPrivate());
        dto.setGroupName(session.getGroupName());
        dto.setCurrentPlayers(session.getCurrentPlayers());
        dto.getLinks().put("self", SessionUriUtils.getSessionUri(uriInfo, session.getsId()));
        if(session.getImage() != null) {
            dto.getLinks().put("image", ImageUriUtils.getImageUri(uriInfo, session.getImage().getImageId()));
        }
    }

    public static SessionSummaryDto fromSession(Session session, UriInfo uriInfo) {
        final SessionSummaryDto dto = new SessionSummaryDto();
        populate(dto, session, uriInfo);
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

    //TODO: ¿Está bien devolver el puntero a la lista o debería devolver una copia?
    public Map<String, URI> getLinks() {
        return links;
        // return new HashMap<>(links);
    }

    public void setLinks(Map<String, URI> links) {
        this.links = links;
    }

    public int getCurrentPlayers() {
        return currentPlayers;
    }

    public void setCurrentPlayers(int currentPlayers) {
        this.currentPlayers = currentPlayers;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SessionSummaryDto that)) return false;

        return maxPlayers == that.maxPlayers &&
                currentPlayers == that.currentPlayers &&
                isPrivate == that.isPrivate &&
                Objects.equals(id, that.id) &&
                Objects.equals(groupName, that.groupName) &&
                Objects.equals(description, that.description) &&
                Objects.equals(location, that.location) &&
                Objects.equals(sport, that.sport);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, groupName, description, location, sport, maxPlayers, currentPlayers, isPrivate);
    }
}
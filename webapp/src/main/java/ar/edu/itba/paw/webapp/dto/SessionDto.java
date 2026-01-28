package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.session.Session;
import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;

import ar.edu.itba.paw.models.Sports;

public class SessionDto {
    private Long id;
    private String description;
    private String location;
    private String sport;      // String para desacoplar del Enum interno
    private int maxPlayers;
    private int currentPlayers;
    private LocalDate dateCreated; // String ISO-8601
    private boolean isPrivate;

    // --- LINKS (HATEOAS) ---
    private URI self;
    private URI events;
    private URI creator;
    private URI participants;
    private URI stats;

    // Constructor vacío para Jackson
    public SessionDto() {}

    // Factory Method
    public static SessionDto fromSession(Session session, UriInfo uriInfo) {
        final SessionDto dto = new SessionDto();

        dto.id = session.getsId();
        dto.description = session.getDescription();
        dto.location = session.getLocation();

        dto.sport = (session.getSport() != null) ? session.getSport().name() : null;

        dto.maxPlayers = session.getMaxPlayers();
        dto.currentPlayers = session.getParticipants().size(); // Ojo con LazyInit acá
        dto.isPrivate = session.getIsPrivate();

        if (session.getDateCreated() != null) {
            dto.dateCreated = session.getDateCreated();
        }

        //Construcción de Links (HATEOAS)
        final String sessionBaseUri = uriInfo.getBaseUriBuilder()
                .path("sessions")
                .path(String.valueOf(session.getsId()))
                .build()
                .toString();

        // Link: self -> http://localhost:8080/api/sessions/1
        dto.self = URI.create(sessionBaseUri);

        // Link: events -> http://localhost:8080/api/sessions/1/events
        dto.events = URI.create(sessionBaseUri + "/events");

        // Link: participants -> http://localhost:8080/api/sessions/1/participants
        dto.participants = URI.create(sessionBaseUri + "/participants");

        // Link: creator -> http://localhost:8080/api/users/10
        if (session.getCreator() != null) {
            dto.creator = uriInfo.getBaseUriBuilder()
                    .path("users")
                    .path(String.valueOf(session.getCreator().getuId()))
                    .build();
        }

        // Dependiendo del deporte, el link apunta a un recurso distinto
        if (Sports.FOOTBALL.equals(session.getSport())) {
            // .../sessions/1/football-stats
            dto.stats = URI.create(sessionBaseUri + "/football-stats");
        } else if (Sports.TENNIS.equals(session.getSport())) {
            // .../sessions/1/tennis-stats
            dto.stats = URI.create(sessionBaseUri + "/tennis-stats");
        }
        return dto;
    }

    // Getters y Setters (Necesarios para que Jackson genere el JSON)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getSport() { return sport; }
    public void setSport(String sport) { this.sport = sport; }

    public int getMaxPlayers() { return maxPlayers; }
    public void setMaxPlayers(int maxPlayers) { this.maxPlayers = maxPlayers; }

    public int getCurrentPlayers() { return currentPlayers; }
    public void setCurrentPlayers(int currentPlayers) { this.currentPlayers = currentPlayers; }

    public LocalDate getDateCreated() { return dateCreated; }
    public void setDateCreated(LocalDate dateCreated) { this.dateCreated = dateCreated; }

    public boolean isPrivate() { return isPrivate; }
    public void setPrivate(boolean isPrivate) { this.isPrivate = isPrivate; }

    public URI getSelf() { return self; }
    public void setSelf(URI self) { this.self = self; }

    public URI getEvents() { return events; }
    public void setEvents(URI events) { this.events = events; }

    public URI getCreator() { return creator; }
    public void setCreator(URI creator) { this.creator = creator; }

    public URI getParticipants() { return participants; }
    public void setParticipants(URI participants) { this.participants = participants; }

    public URI getStats() {
        return stats;
    }
    public void setStats(URI stats) {
        this.stats = stats;
    }
}
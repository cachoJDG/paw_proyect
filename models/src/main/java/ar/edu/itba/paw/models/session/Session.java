package ar.edu.itba.paw.models.session;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.event.Events;
import org.hibernate.annotations.Formula;

import javax.persistence.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "sport_session")
public class Session implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY) porque no le pongo esto y listo
    @SequenceGenerator(name = "session_seq_gen", sequenceName = "sport_session_s_id_seq", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "session_seq_gen")
    @Column(name = "s_id")
    private long sId;

    @Enumerated(EnumType.STRING)
    @Column(name = "sport", length = 50, nullable = false)
    private Sports sport;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "creator_id")
    private User creator;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "max_participants")
    private int maxPlayers;

    @Column(name = "date_created", nullable = false, updatable = false)
    private LocalDate dateCreated;

//    @Enumerated(EnumType.STRING) TODO agregar esto
    @Column(name="location", length=100)
    private String location;

    @Column(name = "group_name", length = 50)
    private String groupName;

    @Column(name = "is_private", nullable = false)
    private boolean isPrivate;

    @OneToOne
    @JoinColumn(name = "image_id", referencedColumnName = "image_id")
    private Image image;


//    // TODO preguntar si es correcto hacer esto
//    @ManyToMany
//    @JoinTable(
//            name = "users_per_session",
//            joinColumns = @JoinColumn(name = "s_id"),
//            inverseJoinColumns = @JoinColumn(name = "u_id")
//    )
//    private Set<User> participants = new HashSet<>();
    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Participation> participations = new HashSet<>();

    //TODO Revisar si esto está bien. La idea es evitar hacer un participants.size().
    @Formula("(SELECT count(*) FROM users_per_session p WHERE p.s_id = s_id AND p.status = 'ACCEPTED')")
    private int currentsParticipants;

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "s_id", nullable = false)
    private Set<SessionInvitation> invitations = new HashSet<>();

    /// MUY IMPORTANTE. este oneToMany tiene que ser si o si pegarle a la clase concreta, no se
    /// puede hacer uno solo para la abstracta que agarre a las 2 concretas.
    /// Y MUY IMPORTANTE el mappedBy TIENE QUE SER EL NOMBRE DE LA VARIABLE JAVA DE LA CLASE HIJA
    /// NO DE LA BASE DE DATOS.

    @OneToMany(orphanRemoval = true, mappedBy = "session", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private Set<Events> events;


    /// OrpahnRemoval = true hace que hibernate
    /// marque a la tabla hija (session_football_stats o session_tennis_stats)
    /// y que las intente borrar si su padre (session) deja de existir. esto explota xq son vistas y si intento
    /// escribirles explota
    @OneToMany(orphanRemoval = false,mappedBy = "session", fetch = FetchType.LAZY,cascade = CascadeType.DETACH)
    private Set<SessionFootballStats> sessionFootballStats;

    @OneToMany(orphanRemoval = false,mappedBy = "session", fetch = FetchType.LAZY,cascade = CascadeType.DETACH)
    private Set<SessionTennisStats> sessionTennisStats;

    public Session() { }

    public Session(Sports sport,
                   User creator,
                   String description,
                   String location,
                   LocalDate dateCreated,
                   int maxPlayers,
                   String groupName,
                   boolean isPrivate) {
        this.sport       = sport;
        this.creator     = creator;
        this.description = description;
        this.location    = location;
        this.dateCreated = dateCreated;
        this.maxPlayers  = maxPlayers;
        this.groupName   = groupName;
        this.isPrivate   = isPrivate;
        this.currentsParticipants = 0;
    }


    public Long getsId()                 { return sId; }
    public Sports getSport()             { return sport; }
    public User getCreator()             { return creator; }
    public String getDescription()       { return description; }
    public String getLocation()          { return location; }
    public LocalDate getDateCreated(){ return dateCreated; }
    public int getMaxPlayers()           { return maxPlayers; }
    public int getCurrentPlayers()       { return currentsParticipants; }
//    public Set<User> getParticipants()   { return participants; }
    public Set<Participation> getParticipations() { return participations; }
    public String getGroupName()         { return groupName; }
    public boolean getIsPrivate()           { return isPrivate; }


    public void setsId(long sId) {
        this.sId = sId;
    }

    public void setSport(Sports sport) {
        this.sport = sport;
    }

    public void setCreator(User creator) {
        this.creator = creator;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setMaxPlayers(int maxPlayers) {
        this.maxPlayers = maxPlayers;
    }

    public void setDateCreated(LocalDate dateCreated) {
        this.dateCreated = dateCreated;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public void setPrivate(boolean aPrivate) {
        isPrivate = aPrivate;
    }

//    public void setParticipants(Set<User> participants) {
//        this.participants = participants;
//    }

    public void setParticipations(Set<Participation> participations) {
        this.participations = participations;
    }

    public Set<Events> getEvents() {
        return events;
    }

    public void setEvents(Set<Events> events) {
        this.events = events;
    }

    public Set<SessionFootballStats> getSessionFootballStats() {
        return sessionFootballStats;
    }

    public void setSessionFootballStats(Set<SessionFootballStats> sessionFootballStats) {
        this.sessionFootballStats = sessionFootballStats;
    }

    public Set<SessionTennisStats> getSessionTennisStats() {
        return sessionTennisStats;
    }

    public void setSessionTennisStats(Set<SessionTennisStats> sessionTennisStats) {
        this.sessionTennisStats = sessionTennisStats;
    }

    public Image getImage() {
        return image;
    }

    public void setImage(Image image) {
        this.image = image;
    }

    public Set<SessionInvitation> getInvitations() {
        return invitations;
    }

    public void setInvitations(Set<SessionInvitation> invitations) {
        this.invitations = invitations;
    }

    public boolean isPrivate() {
        return isPrivate;
    }

    /// TODO PREGUNTAR MAS GRANDE QUE UNA CASA
    public int getNumberOfMatchesPlayedLastMonth()
    {
        return (int) getEvents().stream()
                .filter(event -> event.getScheduledAt().isAfter(LocalDateTime.now().minusMonths(1)) && event.getScheduledAt().isBefore(LocalDateTime.now()))
                .count();
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Session session)) return false;
        return getsId().equals(session.getsId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getsId());
    }

    public String eTagHashCode(){
        int hash = Objects.hash(sId, sport, creator.getuId(), description, maxPlayers, dateCreated, location, groupName, isPrivate, currentsParticipants, image);
        return Integer.toHexString(hash);
    }
}

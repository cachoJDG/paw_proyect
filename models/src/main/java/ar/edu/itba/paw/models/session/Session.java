package ar.edu.itba.paw.models.session;

import ar.edu.itba.paw.models.Location;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.Sports;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "sport_session")
public class Session {

    /// TODO UNUSED
    private int currentPlayers;
    private  UUID creatorID;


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


    // TODO preguntar si es correcto hacer esto
    @ManyToMany
    @JoinTable(
            name = "users_per_session",
            joinColumns = @JoinColumn(name = "s_id"),
            inverseJoinColumns = @JoinColumn(name = "u_id")
    )
    private Set<User> participants = new HashSet<>();

    protected Session() { }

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
    }


    @Deprecated
    public Session(UUID creatorID, String description, String location, Sports sport, long sId, LocalDate dateCreated, int maxPlayers, int currentPlayers, String groupName, boolean isPrivate) {
        this.creatorID = creatorID;
        this.description = description;
        this.location = location;
        this.sport = sport;
        this.sId = sId;
        this.dateCreated = dateCreated;
        this.maxPlayers = maxPlayers;
        this.currentPlayers = currentPlayers;
        this.groupName = groupName;
        this.isPrivate = isPrivate;
    }

    public long getsId()                 { return sId; }
    public Sports getSport()             { return sport; }
    public User getCreator()             { return creator; }
    public String getDescription()       { return description; }
    public String getLocation()          { return location; }
    public LocalDate getDateCreated(){ return dateCreated; }
    public int getMaxPlayers()           { return maxPlayers; }
    public int getCurrentPlayers()       { return participants.size(); }
    public Set<User> getParticipants()   { return participants; }
    public String getGroupName()         { return groupName; }
    public boolean isPrivate()           { return isPrivate; }
}

package ar.edu.itba.paw.models.event;


import ar.edu.itba.paw.models.Location;
import ar.edu.itba.paw.models.session.Session;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "event_sport")
public class Events {



    @Id
    @SequenceGenerator(name = "event_seq_gen", sequenceName = "event_sport_ev_id_seq", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "event_seq_gen")
    @Column(name = "ev_id")
    private long evId;


    @ManyToOne(fetch = FetchType.LAZY , optional = false)
    @JoinColumn(name="s_id", nullable=false)
    private Session session;


    /// MUY IMPORTANTE. este oneToMany tiene que ser si o si pegarle a la clase concreta, no se
    /// puede hacer uno solo para la abstracta que agarre a las 2 concretas.
    /// Y MUY IMPORTANTE el mappedBy TIENE QUE SER EL NOMBRE DE LA VARIABLE JAVA DE LA CLASE HIJA
    /// NO DE LA BASE DE DATOS.
    @OneToMany(orphanRemoval = true,mappedBy = "event", fetch = FetchType.LAZY,cascade = CascadeType.ALL)

    private Set<FootballEventStat> footballEventStats;
    @OneToMany(orphanRemoval = true,mappedBy = "event", fetch = FetchType.LAZY,cascade = CascadeType.ALL)
    private Set<TennisEventStat> tennisEventStats;


    @Deprecated
    private long sId;


    @Column(name = "scheduled_at", nullable = false)
    private LocalDateTime scheduledAt;

    @Enumerated(EnumType.STRING)
    @Column(name="location", length=100)
    private  Location location;

    @Column(name = "max_participants")
    private  int maxParticipants;

    /// TODO hay que ver como lo calculo
    private  int participants;

    @Column(name = "win_team")
    private  int winTeam;
    // 1 = Win team 1, 2 = Win team 2

    @Column(name = "finished", nullable = false)
    private  boolean finished;

    @Column(name = "already_uploaded", nullable = false)
    private boolean alreadyUploaded;

    @Column(name = "invalid_event", nullable = false)
    private boolean invalid;


    public boolean isAlreadyUploaded() {
        return alreadyUploaded;
    }

    public long getEvId() {
        return evId;
    }
    public long getsId() {
        return sId;
    }
    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public String getLocation() {
        return location.toString();
    }

    public int getMaxParticipants() {
        return maxParticipants;
    }

    public int getWinTeam() {
        return winTeam;
    }

    public int getParticipants() {
        return participants;
    }

    public boolean isFinished() {
        return finished;
    }

    public boolean isInvalid() {
        return invalid;
    }

    public void setEvId(long evId) {
        this.evId = evId;
    }

    public void setsId(long sId) {
        this.sId = sId;
    }

    public void setScheduledAt(LocalDateTime scheduledAt) {
        this.scheduledAt = scheduledAt;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public void setMaxParticipants(int maxParticipants) {
        this.maxParticipants = maxParticipants;
    }

    public void setParticipants(int participants) {
        this.participants = participants;
    }

    public void setWinTeam(int winTeam) {
        this.winTeam = winTeam;
    }

    public void setFinished(boolean finished) {
        this.finished = finished;
    }

    public void setAlreadyUploaded(boolean alreadyUploaded) {
        this.alreadyUploaded = alreadyUploaded;
    }

    public void setInvalid(boolean invalid) {
        this.invalid = invalid;
    }

    public Session getSession() {
        return session;
    }

    public void setSession(Session session) {
        this.session = session;
    }

    Events(){

    }

    public Events(long sId, LocalDateTime scheduledAt, String location, int maxParticipants, int winTeam, int participants, boolean finished, boolean alreadyUploaded, boolean invalid) {
        this.sId = sId;
        this.scheduledAt = scheduledAt;
        this.location = Location.valueOf(location);
        this.maxParticipants = maxParticipants;
        this.winTeam = winTeam;
        this.participants = participants;
        this.finished = finished;
        this.invalid = invalid;
        this.alreadyUploaded = alreadyUploaded;
    }


    @Deprecated
    public Events(long evId, long sId, LocalDateTime scheduledAt, String location, int maxParticipants, int winTeam, int participants, boolean finished, boolean alreadyUploaded, boolean invalid) {
        this.evId = evId;
        this.sId = sId;
        this.scheduledAt = scheduledAt;
        this.location = Location.valueOf(location);
        this.maxParticipants = maxParticipants;
        this.winTeam = winTeam;
        this.participants = participants;
        this.finished = finished;
        this.invalid = invalid;
        this.alreadyUploaded = alreadyUploaded;
    }

    @Override
    public String toString() {
        return "Events{" +
                "ev_id=" + evId +
                ", s_id=" + sId +
                ", scheduled_at='" + scheduledAt + '\'' +
                ", location='" + location + '\'' +
                ", max_participants=" + maxParticipants +
                ", win_team=" + winTeam +
                ", participants=" + participants +
                ", finished=" + finished +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Events events)) return false;
        return getEvId() == events.getEvId();
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getEvId());
    }
}

package ar.edu.itba.paw.models.event;


import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.session.Session;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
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


    @Column(name="location", length=100)
    private String location;

    @Column(name = "max_participants")
    private Long maxParticipants;


    @Column(name = "win_team")
    private Long winTeam;
    // 1 = Win team 1, 2 = Win team 2

    @Column(name = "finished", nullable = false)
    private  boolean finished;

    @Column(name = "already_uploaded", nullable = false)
    private boolean alreadyUploaded;

    @Column(name = "invalid_event", nullable = false)
    private boolean invalid;


    /// Esto lo estoy poniendo transient xq no quiero que la base de datos
    /// me lo cargue o me lo guarde automaticamente. quiero que JPA lo ignore
    /// como lo tengo que calcular a partir de otras tabas, no hay una forma feliz de hacerlo.
    /// en todas las queries tengo que fetchearlo y guardarlo a mano.
    @Transient
    private Set<User> participants = new HashSet<>();

    public Set<User> getParticipants() {
        Set<User> users = new HashSet<>();
        if (footballEventStats != null) {
            footballEventStats.forEach(stat -> users.add(stat.getUser()));
        }
        if (tennisEventStats != null) {
            tennisEventStats.forEach(stat -> users.add(stat.getUser()));
        }
        return users;
    }

    public int getParticipantsCount() {
        return getParticipants().size();
    }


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
        return location;
    }

    public Long getMaxParticipants() {
        return maxParticipants;
    }

    public Long getWinTeam() {
        return winTeam;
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

    public void setLocation(String location) {
        this.location = location;
    }

    public void setMaxParticipants(Long maxParticipants) {
        this.maxParticipants = maxParticipants;
    }



    public void setWinTeam(Long winTeam) {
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

    public Events(long sId, LocalDateTime scheduledAt, String location, Long maxParticipants, Long winTeam, boolean finished, boolean alreadyUploaded, boolean invalid) {
        this.sId = sId;
        this.scheduledAt = scheduledAt;
        this.location = location;
        this.maxParticipants = maxParticipants;
        this.winTeam = winTeam;

        this.finished = finished;
        this.invalid = invalid;
        this.alreadyUploaded = alreadyUploaded;
    }


    @Deprecated
    public Events(long evId, long sId, LocalDateTime scheduledAt, Long location, Long maxParticipants, Long winTeam, Long participants, boolean finished, boolean alreadyUploaded, boolean invalid) {
        this.evId = evId;
        this.sId = sId;
        this.scheduledAt = scheduledAt;

        this.maxParticipants = maxParticipants;
        this.winTeam = winTeam;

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

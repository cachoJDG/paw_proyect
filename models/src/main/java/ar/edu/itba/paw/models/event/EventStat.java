package ar.edu.itba.paw.models.event;

import ar.edu.itba.paw.models.User;

import javax.persistence.*;
import java.util.Objects;
import java.util.UUID;


/// TODO capaz hay que usar JOINED
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@MappedSuperclass
@IdClass(EventStatId.class)
public abstract class EventStat {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @Column(name = "ev_id")
    private long evId;

    @Id
    @Column(name = "u_id", columnDefinition = "UUID")
    private UUID uId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ev_id", insertable = false, updatable = false)
    private Events event;


    /// Insertable y updatable en false porque no se puede modificar
    /// es para que no tenga conflictos con los de arriba que tocan los mismos campos
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "u_id", insertable = false, updatable = false)
    private User user;

    @Column(name = "team")
    private int team;

    protected EventStat(long evId, UUID uId, int team) {
        this.evId = evId;
        this.uId = uId;
        this.team = team;
    }

    EventStat() {

    }

    public void setEvId(long evId) {
        this.evId = evId;
    }

    public void setuId(UUID uId) {
        this.uId = uId;
    }

    public void setTeam(int team) {
        this.team = team;
    }

    @Override
    public String toString() {
        return "EventStat{" +
                "ev_id=" + evId +
                ", u_id=" + uId +
                ", team=" + team +
                '}';
    }

    public long getEvId() {
        return evId;
    }
    public UUID getuId() {
        return uId;
    }
    public int getTeam() {
        return team;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof EventStat eventStat)) return false;
        return getEvId() == eventStat.getEvId() && Objects.equals(getuId(), eventStat.getuId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getEvId(), getuId());
    }
}

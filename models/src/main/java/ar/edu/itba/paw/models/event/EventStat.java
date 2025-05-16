package ar.edu.itba.paw.models.event;

import javax.persistence.*;
import java.util.Objects;
import java.util.UUID;


/// TODO capaz hay que usar JOINED
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@MappedSuperclass
@IdClass(EventStatId.class)
public abstract class EventStat {




    @ManyToOne(fetch = FetchType.LAZY)
    @Column(name = "ev_id")
    @Id
    private long evId;

    @ManyToOne(fetch = FetchType.LAZY)
    @Column(name = "u_id")
    @Id
    private UUID uId;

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

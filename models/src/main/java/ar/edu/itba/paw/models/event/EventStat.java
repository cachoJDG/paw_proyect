package ar.edu.itba.paw.models.event;

import ar.edu.itba.paw.models.User;

import javax.persistence.*;
import java.util.Objects;
import java.util.UUID;


/// TODO capaz hay que usar JOINED
@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@IdClass(EventStatId.class)
public abstract class EventStat {

    @EmbeddedId
    private EventStatId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ev_id", insertable = false, updatable = false)
    @Id
    private Events event;


    /// Insertable y updatable en false porque no se puede modificar
    /// es para que no tenga conflictos con los de arriba que tocan los mismos campos

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "u_id", insertable = false, updatable = false)
    @Id
    private User user;

    @Column(name = "team")
    private int team;

    protected EventStat(Events evId, User uId, int team) {
        this.id    = new EventStatId(event.getEvId(), user.getuId());
        this.user = uId;
        this.event = evId;
        this.team = team;
    }

    public EventStatId getId() {
        return id;
    }

    EventStat() {

    }


    public void setTeam(int team) {
        this.team = team;
    }

    @Override
    public String toString() {
        return "EventStat{" +

                ", team=" + team +
                '}';
    }


    public int getTeam() {
        return team;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
        if (id == null) id = new EventStatId();
        id.setUserId(user.getuId());
    }

    public Events getEvent() {
        return event;
    }

    public void setEvent(Events event) {
        this.event = event;
        if (id == null) id = new EventStatId();
        id.setEvId(event.getEvId());
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof EventStat eventStat)) return false;
        return Objects.equals(getEvent(), eventStat.getEvent()) && Objects.equals(getUser(), eventStat.getUser());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getEvent(), getUser());
    }
}

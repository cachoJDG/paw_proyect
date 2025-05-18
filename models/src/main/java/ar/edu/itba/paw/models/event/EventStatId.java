package ar.edu.itba.paw.models.event;

import ar.edu.itba.paw.models.User;

import java.io.Serializable;
import java.util.Objects;


/// [Baeldung composite keys guide](https://www.baeldung.com/jpa-composite-primary-keys)
public class EventStatId implements Serializable {

    private long evId;

    private User uId;

    EventStatId() {}

    public EventStatId(final long evId, final User userId) {
        this.evId = evId;
        this.uId = userId;
    }

    public User getUId() {
        return uId;
    }

    public void setUId(User userId) {
        this.uId= userId;
    }

    public long getEvId() {
        return evId;
    }

    public void setEvId(long evId) {
        this.evId = evId;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof EventStatId that)) return false;
        return evId == that.evId && uId == that.uId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(evId,uId);
    }
}

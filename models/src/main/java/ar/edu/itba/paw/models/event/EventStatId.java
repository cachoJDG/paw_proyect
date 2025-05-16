package ar.edu.itba.paw.models.event;

import java.io.Serializable;
import java.util.Objects;






/// [Baeldung composite keys guide](https://www.baeldung.com/jpa-composite-primary-keys)
public class EventStatId implements Serializable {

    private long eventId;

    private long userId;

    EventStatId() {}

    public EventStatId(final long eventId, final long userId) {
        this.eventId = eventId;
        this.userId = userId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getEventId() {
        return eventId;
    }

    public void setEventId(long eventId) {
        this.eventId = eventId;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof EventStatId that)) return false;
        return eventId == that.eventId && userId == that.userId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(eventId, userId);
    }
}

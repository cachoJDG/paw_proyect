package ar.edu.itba.paw.models.event;

import java.util.Objects;

public abstract class EventScore {
    private final long eventId;

    protected EventScore(long eventId) {
        this.eventId = eventId;
    }

    public long getEventId() {
        return eventId;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof EventScore that)) return false;
        return getEventId() == that.getEventId();
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getEventId());
    }
}

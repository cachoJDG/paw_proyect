package ar.edu.itba.paw.models.event;

import ar.edu.itba.paw.models.Sports;

import java.util.Objects;

public class EventsWithScore {
    private final Events events;
    private final EventScore eventScore;
    private Sports sport;

    public EventsWithScore(final Events events, final EventScore eventScore) {
        this.events = events;
        this.eventScore = eventScore;
    }

    public EventsWithScore(final Events events, final EventScore eventScore, final Sports sport) {
        this(events, eventScore);
        this.sport = sport;
    }

    public Events getEvents() {
        return events;
    }

    public EventScore getEventScore() {
        return eventScore;
    }

    public Sports getSport() {
        return sport;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof EventsWithScore that)) return false;
        return Objects.equals(events, that.events);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(events);
    }


}

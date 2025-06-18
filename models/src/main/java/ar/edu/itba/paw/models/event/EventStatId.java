package ar.edu.itba.paw.models.event;

import ar.edu.itba.paw.models.User;

import java.io.Serializable;
import java.util.Objects;


/// [Baeldung composite keys guide](https://www.baeldung.com/jpa-composite-primary-keys)
public class EventStatId implements Serializable {

    private Events event;

    private User user;

    EventStatId() {}

    public EventStatId(final Events event, final User userId) {
        this.event = event;
        this.user = userId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Events getEvent() {
        return event;
    }

    public void setEvent(Events event) {
        this.event = event;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof EventStatId that)) return false;
        return Objects.equals(getEvent(), that.getEvent()) && Objects.equals(getUser(), that.getUser());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getEvent(), getUser());
    }
}

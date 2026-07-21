package ar.edu.itba.paw.models.event;

import ar.edu.itba.paw.models.User;

public class UserWithEventStats<T extends EventStat> {
    private User user;
    private T eventStat;
    public UserWithEventStats(User user, T eventStat) {

        this.user = user;
        this.eventStat = eventStat;

    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public T getEventStat() {
        return eventStat;
    }

    public void setEventStat(T eventStat) {
        this.eventStat = eventStat;
    }

    @Override
    public String toString() {
        return "UserWithEventStats{" +
                "user=" + user +
                ", event=" + eventStat +
                '}';
    }
}

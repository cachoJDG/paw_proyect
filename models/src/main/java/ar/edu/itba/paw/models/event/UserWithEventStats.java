package ar.edu.itba.paw.models.event;

import ar.edu.itba.paw.models.User;

public class UserWithEventStats<T extends EventStat> {
    private User user;
    private T event;




    public UserWithEventStats(User user, T event) {

        this.user = user;
        this.event = event;

    }

    public User getUser() {
        return user;
    }
    public void setUser(User user) {
        this.user = user;
    }
    public T getEvent() {
        return event;
    }
    public void setEvent(T event) {
        this.event = event;
    }



    @Override
    public String toString() {
        return "UserWithEventStats{" +
                "user=" + user +
                ", event=" + event +
                '}';
    }
}

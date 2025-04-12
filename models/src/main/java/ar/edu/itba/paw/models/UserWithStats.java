package ar.edu.itba.paw.models;

public class UserWithStats {
    private User user;
    private Football_Event event;

    public UserWithStats(User user, Football_Event event) {
        this.user = user;
        this.event = event;
    }
    public User getUser() {
        return user;
    }
    public void setUser(User user) {
        this.user = user;
    }
    public Football_Event getEvent() {
        return event;
    }
    public void setEvent(Football_Event event) {
        this.event = event;
    }
}

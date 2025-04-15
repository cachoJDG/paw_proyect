package ar.edu.itba.paw.models;

public class UserWithStats {
    private User user;
    private Football_Event event;
    private Tennis_Match match;

    public UserWithStats(User user, Football_Event event, Tennis_Match match) {
        this.user = user;
        this.event = event;
        this.match = match;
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
    public Tennis_Match getMatch() {
        return match;
    }
    public void setMatch(Tennis_Match match) {
        this.match = match;
    }
}

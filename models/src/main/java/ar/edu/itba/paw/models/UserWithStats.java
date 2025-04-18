package ar.edu.itba.paw.models;

public class UserWithStats {
    private User user;
    private Football_Event event;
    private boolean alreadyAdded;
    private Tennis_Match match;

    public UserWithStats(User user, Football_Event event,Tennis_Match match) {
        new UserWithStats(user, event, match, false);
    }

    public UserWithStats(User user, Football_Event event, Tennis_Match match, boolean alreadyAdded) {
        this.alreadyAdded = alreadyAdded;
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
    public boolean isAlreadyAdded() {return alreadyAdded;}
    public void setAlreadyAdded(boolean alreadyAdded) {this.alreadyAdded = alreadyAdded;}

    @Override
    public String toString() {
        return "UserWithStats{" +
                "user=" + user +
                ", event=" + event +
                ", alreadyAdded=" + alreadyAdded +
                '}';
    }
}

package ar.edu.itba.paw.models;

public class UserWithStats {
    private User user;
    private Football_Event event;
    private boolean alreadyAdded;

    public UserWithStats(User user, Football_Event event) {
        new UserWithStats(user, event, false);
    }

    public UserWithStats(User user, Football_Event event, boolean alreadyAdded) {
        this.alreadyAdded = alreadyAdded;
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

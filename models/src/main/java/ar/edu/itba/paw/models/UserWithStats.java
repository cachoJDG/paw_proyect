package ar.edu.itba.paw.models;

public class UserWithStats<T extends EventStat> {
    private User user;
    private T event;
    private boolean alreadyAdded;



    public UserWithStats(User user,T event, boolean alreadyAdded) {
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
    public T getEvent() {
        return event;
    }
    public void setEvent(T event) {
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

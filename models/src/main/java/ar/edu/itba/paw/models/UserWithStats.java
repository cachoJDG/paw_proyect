package ar.edu.itba.paw.models;

public class UserWithStats {
    private User user;
    private FootballEventStat event;
    private boolean alreadyAdded;
    private TennisEventStat match;


    public UserWithStats(User user, FootballEventStat event, TennisEventStat match, boolean alreadyAdded) {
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
    public FootballEventStat getEvent() {
        return event;
    }
    public void setEvent(FootballEventStat event) {
        this.event = event;
    }
    public TennisEventStat getMatch() {
        return match;
    }
    public void setMatch(TennisEventStat match) {
        this.match = match;
    }
    public boolean isAlreadyAdded() {return alreadyAdded;}
    public void setAlreadyAdded(boolean alreadyAdded) {this.alreadyAdded = alreadyAdded;}

    @Override
    public String toString() {
        return "UserWithStats{" +
                "user=" + user +
                ", event=" + event +
                ", match=" + match +
                ", alreadyAdded=" + alreadyAdded +
                '}';
    }
}

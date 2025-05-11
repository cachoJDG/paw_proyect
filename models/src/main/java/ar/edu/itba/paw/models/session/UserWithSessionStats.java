package ar.edu.itba.paw.models.session;

import ar.edu.itba.paw.models.User;

public class UserWithSessionStats<T extends SessionStats> {
    private User user;
    private T sessionStats;

    public UserWithSessionStats(User user, T sessionStats) {
        this.user = user;
        this.sessionStats = sessionStats;
    }
    public User getUser() {
        return user;
    }
    public void setUser(User user) {
        this.user = user;
    }
    public SessionStats getSessionStats() {
        return sessionStats;
    }
    public void setSessionStats(T sessionStats) {
        this.sessionStats = sessionStats;
    }
    @Override
    public String toString() {
        return "UserWithSessionStats{" +
                "user=" + user +
                ", sessionStats=" + sessionStats +
                '}';

    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserWithSessionStats that)) return false;

        if (!user.equals(that.user)) return false;
        return sessionStats.equals(that.sessionStats);
    }
}

package ar.edu.itba.paw.models.session;


import java.io.Serializable;
import java.util.Objects;

/// [Baeldung composite keys guide](https://www.baeldung.com/jpa-composite-primary-keys)
public class SessionStatsId implements Serializable {
    private long sessionId;
    private long userId;
    SessionStatsId() {}
    public SessionStatsId(final long sessionId, final long userId) {
        this.sessionId = sessionId;
        this.userId = userId;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof SessionStatsId that)) return false;
        return getSessionId() == that.getSessionId() && getUserId() == that.getUserId();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getSessionId(), getUserId());
    }

    public long getUserId() {
        return userId;
    }
    public void setUserId(long userId) {
        this.userId = userId;
    }
    public long getSessionId() {
        return sessionId;
    }
    public void setSessionId(long sessionId) {
        this.sessionId = sessionId;
    }
}

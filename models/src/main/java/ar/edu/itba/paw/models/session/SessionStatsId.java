package ar.edu.itba.paw.models.session;


import ar.edu.itba.paw.models.User;

import java.io.Serializable;
import java.util.Objects;

/// [Baeldung composite keys guide](https://www.baeldung.com/jpa-composite-primary-keys)
public class SessionStatsId implements Serializable {
    private Session session;
    private User user;
    SessionStatsId() {}
    public SessionStatsId(final Session session, final User user) {
        this.session = session;
        this.user = user;
    }

    public Session getSession() {
        return session;
    }

    public void setSession(Session session) {
        this.session = session;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof SessionStatsId that)) return false;
        return Objects.equals(getSession(), that.getSession()) && Objects.equals(getUser(), that.getUser());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getSession(), getUser());
    }
}

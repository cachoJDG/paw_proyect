package ar.edu.itba.paw.models;

import ar.edu.itba.paw.models.session.Session;

import java.io.Serializable;
import java.util.Objects;

public class SessionInvitationId implements Serializable {

    private Session session;
    private User user;

    public SessionInvitationId() {
    }

    public SessionInvitationId(Session session, User user) {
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
        if (!(o instanceof SessionInvitationId that)) return false;
        return Objects.equals(getSession(), that.getSession()) && Objects.equals(getUser(), that.getUser());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getSession(), getUser());
    }
}
package ar.edu.itba.paw.models;

import ar.edu.itba.paw.models.session.Session;

import javax.persistence.*;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "session_invitations")
@IdClass(SessionInvitationId.class)
public class SessionInvitation {



    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "s_id", insertable = false, updatable = false)
    @Id
    private Session session;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "u_id", insertable = false, updatable = false)
    @Id
    private User user;

    // Constructor vacío requerido por JPA
    public SessionInvitation() {
    }

    // Constructor con parámetros
    public SessionInvitation(Session session, User user) {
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
        if (!(o instanceof SessionInvitation that)) return false;
        return Objects.equals(getSession(), that.getSession()) && Objects.equals(getUser(), that.getUser());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getSession(), getUser());
    }

    @Override
    public String toString() {
        return "SessionInvitation{" +
                "session=" + session +
                ", user=" + user +
                '}';
    }
}
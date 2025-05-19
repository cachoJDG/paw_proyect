package ar.edu.itba.paw.models;

import ar.edu.itba.paw.models.session.Session;

import javax.persistence.*;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "session_invitations")
@IdClass(SessionInvitationId.class)
public class SessionInvitation {

    @Id
    @Column(name = "s_id")
    private long sId;

    @Id
    @Column(name = "u_id", columnDefinition = "UUID")
    private UUID uId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "s_id", insertable = false, updatable = false)
    private Session session;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "u_id", insertable = false, updatable = false)
    private User user;

    // Constructor vacío requerido por JPA
    public SessionInvitation() {
    }

    // Constructor con parámetros
    public SessionInvitation(long sId, UUID uId) {
        this.sId = sId;
        this.uId = uId;
    }

    public long getsId() {
        return sId;
    }

    public void setsId(long sId) {
        this.sId = sId;
    }

    public UUID getuId() {
        return uId;
    }

    public void setuId(UUID uId) {
        this.uId = uId;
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
        if (this == o) return true;
        if (!(o instanceof SessionInvitation that)) return false;
        return sId == that.sId && Objects.equals(uId, that.uId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sId, uId);
    }

    @Override
    public String toString() {
        return "SessionInvitation{" +
                "sId=" + sId +
                ", uId=" + uId +
                '}';
    }
}
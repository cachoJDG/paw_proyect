package ar.edu.itba.paw.models.friends;

import ar.edu.itba.paw.models.User;

import javax.persistence.*;

//TODO: Puede ser que todo esto lo haya resuelto muy pensando en como funcionaría con tablas de toda la vida.
// sin embargo, estoy un poco mareado en si no puedo directamente en la entidad User guardar por ejemplo una lista de amigos.
// Entiendo que en SQL vos no guardas listas en una columna pero veo que tenemos cosas como private Set<User> participants = new HashSet<>();
// en Session, con lo cual puede ser que se pueda resolver con algo de ese estilo...


//El "since" es un lindo chiche y eventualmente se podrán agregar algun campo más...
@Entity
@Table(name = "friendships")
@IdClass(FriendshipId.class)
public class Friendship {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "u_id", nullable = false)
    private User user;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "friend_id", referencedColumnName = "u_id", nullable = false)
    private User friend;

    @Column(name = "since", nullable = false)
    private java.time.LocalDateTime since = java.time.LocalDateTime.now();

    public Friendship() {}

    public Friendship(User user, User friend) {
        this.user = user;
        this.friend = friend;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public User getFriend() {
        return friend;
    }

    public void setFriend(User friend) {
        this.friend = friend;
    }

    public java.time.LocalDateTime getSince() {
        return since;
    }

    public void setSince(java.time.LocalDateTime since) {
        this.since = since;
    }
}


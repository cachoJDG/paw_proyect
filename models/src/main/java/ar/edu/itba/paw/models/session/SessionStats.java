package ar.edu.itba.paw.models.session;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.event.EventStatId;

import javax.persistence.*;
import java.util.Objects;
import java.util.UUID;




/// TODO PREGUNTAR no tengo idea si esto esta bien por el tema de las vistas SQL
/// SUPUESTAMENTE las usas felizmente como si fuera una tabla, pero no se como hacer
/// con la estrategia, si va o no va.
@MappedSuperclass
@IdClass(SessionStatsId.class)
public abstract class SessionStats {





    /// Insertable y updatable en false porque no se puede modificar
    /// es para que no tenga conflictos con los de arriba que tocan los mismos campos
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "u_id", insertable = false, updatable = false, foreignKey = @ForeignKey(name = "none"))
    @Id
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "s_id", insertable = false, updatable = false, foreignKey = @ForeignKey(name = "none"))
    @Id
    private Session session;


    @Column(name = "wins")
    private int wins;
    @Column(name = "defeats")
    private int defeats;
    @Column(name = "win_rate")
    private double winrate;
    @Column(name = "participations")
    private int participations;



    public SessionStats(Session sId, User uId, int wins, int defeats, double winrate, int participations) {

        this.wins = wins;
        this.defeats = defeats;
        this.winrate = winrate;
        this.participations = participations;
    }

    SessionStats() {}



    public void setWins(int wins) {
        this.wins = wins;
    }

    public void setDefeats(int defeats) {
        this.defeats = defeats;
    }

    public void setWinrate(double winrate) {
        this.winrate = winrate;
    }

    public void setParticipations(int participations) {
        this.participations = participations;
    }



    public int getWins() {
        return wins;
    }

    public int getDefeats() {
        return defeats;
    }

    public double getWinrate() {
        return winrate;
    }

    public int getParticipations() {
        return participations;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Session getSession() {
        return session;
    }

    public void setSession(Session session) {
        this.session = session;
    }

    @Override
    public String toString() {
        return "SessionStats{" +

                ", wins=" + wins +
                ", defeats=" + defeats +
                ", winrate=" + winrate +
                ", participations=" + participations +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof SessionStats that)) return false;
        return Objects.equals(getUser(), that.getUser()) && Objects.equals(getSession(), that.getSession());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getUser(), getSession());
    }
}

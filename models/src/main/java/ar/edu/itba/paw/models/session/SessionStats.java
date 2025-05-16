package ar.edu.itba.paw.models.session;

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

    @OneToMany(fetch = FetchType.LAZY)
    @Column(name = "s_id")
    @Id
    private long sId;

    @OneToOne(fetch = FetchType.LAZY)
    @Column(name = "u_id")
    @Id
    private UUID uId;

    @Column(name = "wins")
    private int wins;
    @Column(name = "defeats")
    private int defeats;
    @Column(name = "win_rate")
    private double winrate;
    @Column(name = "participations")
    private int participations;

    public SessionStats(long sId, UUID uId, int wins, int defeats, double winrate, int participations) {
        this.sId = sId;
        this.uId = uId;
        this.wins = wins;
        this.defeats = defeats;
        this.winrate = winrate;
        this.participations = participations;
    }

    SessionStats() {}

    public void setsId(long sId) {
        this.sId = sId;
    }

    public void setuId(UUID uId) {
        this.uId = uId;
    }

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

    public long getsId() {
        return sId;
    }


    public UUID getuId() {
        return uId;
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

    @Override
    public String toString() {
        return "SessionStats{" +
                "s_id=" + sId +
                ", u_id=" + uId +
                ", wins=" + wins +
                ", defeats=" + defeats +
                ", winrate=" + winrate +
                ", participations=" + participations +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SessionStats that)) return false;

        if(this.sId != that.sId) return false;
        return this.uId.equals(that.uId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uId, sId);
    }
}

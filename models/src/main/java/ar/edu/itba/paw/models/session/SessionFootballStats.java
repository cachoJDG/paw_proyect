package ar.edu.itba.paw.models.session;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.UUID;

import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Subselect;
import org.hibernate.annotations.Synchronize;


@Entity
@Immutable                // evita inserts/updates
@Subselect("SELECT * FROM sessionfootball_user_stats")
@Synchronize({"sport_session","user_accounts"})
public class SessionFootballStats extends SessionStats{

    // TODO preguntar si una vista tiene q ser asi porque el problema es que los setters no se donde van a setear tampoco porque es una vista
    @Column(name = "goals", updatable = false)
    private  long goals;
    @Column(name = "assists", updatable = false)
    private  long assists;
    @Column(name = "minutes_played", updatable = false)
    private  long minutesPlayed;
    @Column(name = "yellow_cards", updatable = false)
    private  int yellowCards;
    @Column(name = "red_cards", updatable = false)
    private int redCards;

    public SessionFootballStats(long goals, long assists, long minutesPlayed, int yellowCards, int redCards,
                                long sId, UUID uId, int wins, int defeats, double winrate, int participations) {
        super(sId, uId, wins, defeats, winrate, participations);
        this.goals = goals;
        this.assists = assists;
        this.minutesPlayed = minutesPlayed;
        this.yellowCards = yellowCards;
        this.redCards = redCards;
    }
    protected SessionFootballStats() {}

    @Override
    public String toString() {
        return super.toString() +"SessionFootballStats{" +
                "goals=" + goals +
                ", assists=" + assists +
                ", minutes_played=" + minutesPlayed +
                ", yellow_cards=" + yellowCards +
                ", red_cards=" + redCards +
                '}';
    }

    public double getSkillScore() {
        return getWinrate() * 0.8 +
                goals * 0.1 +
                assists * 0.05 -
                yellowCards * 0.5 -
                redCards * 1.5;
    }

    public void setGoals(long goals) {
        this.goals = goals;
    }

    public void setAssists(long assists) {
        this.assists = assists;
    }

    public void setMinutesPlayed(long minutesPlayed) {
        this.minutesPlayed = minutesPlayed;
    }

    public void setYellowCards(int yellowCards) {
        this.yellowCards = yellowCards;
    }

    public void setRedCards(int redCards) {
        this.redCards = redCards;
    }

    public long getGoals() {
        return goals;
    }

    public long getAssists() {
        return assists;
    }

    public long getMinutesPlayed() {
        return minutesPlayed;
    }

    public int getYellowCards() {
        return yellowCards;
    }

    public int getRedCards() {
        return redCards;
    }

}

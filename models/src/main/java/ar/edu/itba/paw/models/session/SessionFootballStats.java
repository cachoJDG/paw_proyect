package ar.edu.itba.paw.models.session;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "sessionfootball_user_stats")
public class SessionFootballStats extends SessionStats{

    @Column(name = "goals")
    private  long goals;
    @Column(name = "assists")
    private  long assists;
    @Column(name = "minutes_played")
    private  long minutesPlayed;
    @Column(name = "yellow_cards")
    private  int yellowCards;
    @Column(name = "red_cards")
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
    SessionFootballStats() {}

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

package ar.edu.itba.paw.models.session;

import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;
import org.hibernate.annotations.Immutable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.UUID;

@Entity
@Immutable
@Table(name = "sessionTennis_user_stats")
public class SessionTennisStats extends SessionStats {

    @Column(name = "games_won")
    private  int gamesWon;
    @Column(name = "sets_won")
    private  int setsWon;
    @Column(name = "games_lost")
    private  int gamesLost;
    @Column(name = "sets_lost")
    private  int setsLost;
    @Column(name = "aces")
    private  int aces;
    @Column(name = "double_faults")
    private int doubleFaults;

    public SessionTennisStats(int gamesWon, int gamesLost, int setsWon, int setsLost, int aces, int doubleFaults,
                              Session sId, User uId, int wins, int defeats, double winrate, int participations) {
        super(sId, uId, wins, defeats, winrate, participations);
        this.gamesWon = gamesWon;
        this.gamesLost = gamesLost;
        this.setsWon = setsWon;
        this.setsLost = setsLost;
        this.aces = aces;
        this.doubleFaults = doubleFaults;
    }

    SessionTennisStats() {
    }

    @Override
    public Sports getSports() {
        return Sports.TENNIS;
    }

    @Override
    public String toString() {
        return super.toString() + "SessionTennisStats{" +
                "gamesWon=" + gamesWon +
                ", setsWon=" + setsWon +
                ", gamesLost=" + gamesLost +
                ", setsLost=" + setsLost +
                ", aces=" + aces +
                ", doubleFaults=" + doubleFaults +
                '}';
    }

    public int getGamesWon() {
        return gamesWon;
    }

    public int getGamesLost() {
        return gamesLost;
    }

    public int getSetsWon() {
        return setsWon;
    }

    public int getSetsLost() {
        return setsLost;
    }
    public int getAces() {
        return aces;
    }
    public int getDoubleFaults() {
        return doubleFaults;
    }

    public void setGamesWon(int gamesWon) {
        this.gamesWon = gamesWon;
    }

    public void setSetsWon(int setsWon) {
        this.setsWon = setsWon;
    }

    public void setGamesLost(int gamesLost) {
        this.gamesLost = gamesLost;
    }

    public void setSetsLost(int setsLost) {
        this.setsLost = setsLost;
    }

    public void setAces(int aces) {
        this.aces = aces;
    }

    public void setDoubleFaults(int doubleFaults) {
        this.doubleFaults = doubleFaults;
    }
}

package ar.edu.itba.paw.models.profile;

import javax.persistence.Column;
import javax.persistence.Entity;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Subselect;
import org.hibernate.annotations.Synchronize;

@Immutable
@Entity
@Subselect("SELECT * FROM user_tennis_stats")
@Synchronize({"event_tennis_stats", "event_sport"})
public class ProfileTennisStats extends ProfileStats {

    @Column(name = "aces", updatable = false)
    private int aces;

    @Column(name = "double_faults", updatable = false)
    private int doubleFaults;

    @Column(name = "total_games_won", updatable = false)
    private int gamesWon;

    @Column(name = "total_games_lost", updatable = false)
    private int gamesLost;

    @Column(name = "total_sets_won", updatable = false)
    private int setsWon;

    @Column(name = "total_sets_lost", updatable = false)
    private int setsLost;

    protected ProfileTennisStats() {
    }

    public ProfileTennisStats(int totalMatches,
                              float winRate,
                              int wins,
                              int losses,
                              int aces,
                              int doubleFaults,
                              int gamesWon,
                              int gamesLost,
                              int setsWon,
                              int setsLost) {
        super(totalMatches, winRate, wins, losses);
        this.aces = aces;
        this.doubleFaults = doubleFaults;
        this.gamesWon = gamesWon;
        this.gamesLost = gamesLost;
        this.setsWon = setsWon;
        this.setsLost = setsLost;
    }

    public int getAces() {
        return aces;
    }

    public int getDoubleFaults() {
        return doubleFaults;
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
}

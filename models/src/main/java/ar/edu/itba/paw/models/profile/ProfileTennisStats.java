package ar.edu.itba.paw.models.profile;


import org.hibernate.annotations.Immutable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Objects;

@Immutable
@Table(name = "user_tennis_stats")
@Entity
public class ProfileTennisStats extends ProfileStats {

    @Column(name = "aces")
    private  int aces;
    @Column(name = "double_faults")
    private  int doubleFaults;
    @Column(name = "total_games_won")
    private int gamesWon;
    @Column(name = "total_games_lost")
    private int gamesLost;
    @Column(name = "total_sets_won")
    private int setsWon;
    @Column(name = "total_sets_lost")
    private int setsLost;

    ProfileTennisStats(){}


    public ProfileTennisStats(int totalMatches, float winRate, int wins, int losses, int aces, int doubleFaults, int gamesWon, int gamesLost, int setsWon, int setsLost) {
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

    public void setAces(int aces) {
        this.aces = aces;
    }

    public void setDoubleFaults(int doubleFaults) {
        this.doubleFaults = doubleFaults;
    }

    public void setGamesWon(int gamesWon) {
        this.gamesWon = gamesWon;
    }

    public void setGamesLost(int gamesLost) {
        this.gamesLost = gamesLost;
    }

    public void setSetsWon(int setsWon) {
        this.setsWon = setsWon;
    }

    public void setSetsLost(int setsLost) {
        this.setsLost = setsLost;
    }


    public  String eTagHashCode(){
        int hash = Objects.hash(getWinRate(), getWins(), getLosses(), getTotalMatches(), aces, doubleFaults, gamesWon, gamesLost, setsWon, setsLost);
        return Integer.toHexString(hash);
    }
}

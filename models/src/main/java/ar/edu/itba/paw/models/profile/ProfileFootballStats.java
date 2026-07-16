package ar.edu.itba.paw.models.profile;


import org.hibernate.annotations.Immutable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Objects;

@Immutable
@Table(name = "user_futbol_stats") //Puede ser SUBSELECT (select * from user_futbol_stats)
@Entity
public class ProfileFootballStats extends ProfileStats {


    @Column(name = "goals")
    private  int goals;
    @Column(name = "assists")
    private  int assists;
    @Column(name = "yellow_cards")
    private  int yellowCards;
    @Column(name = "red_cards")
    private  int redCards;
    @Column(name = "minutes_played")
    private  int minutesPlayed;

    public  ProfileFootballStats() {

    }


    public ProfileFootballStats(int totalMatches, float winRate, int wins, int losses, int goals, int assists, int yellowCards, int redCards, int minutesPlayed) {
        super(totalMatches, winRate, wins, losses);
        this.goals = goals;
        this.assists = assists;
        this.yellowCards = yellowCards;
        this.redCards = redCards;
        this.minutesPlayed = minutesPlayed;
    }

    public int getGoals() {
        return goals;
    }



    public int getAssists() {
        return assists;
    }

    public int getYellowCards() {
        return yellowCards;
    }

    public int getRedCards() {
        return redCards;
    }

    public int getMinutesPlayed() {
        return minutesPlayed;
    }

    public void setGoals(int goals) {
        this.goals = goals;
    }

    public void setAssists(int assists) {
        this.assists = assists;
    }

    public void setYellowCards(int yellowCards) {
        this.yellowCards = yellowCards;
    }

    public void setRedCards(int redCards) {
        this.redCards = redCards;
    }

    public void setMinutesPlayed(int minutesPlayed) {
        this.minutesPlayed = minutesPlayed;
    }


    //TODO JUAMBA esto espero este bien
    public  String eTagHashCode(){
        int hash = Objects.hash(getWinRate(), getWins(), getLosses(), getTotalMatches(), goals, assists, yellowCards, redCards, minutesPlayed);
        return Integer.toHexString(hash);
    }

}

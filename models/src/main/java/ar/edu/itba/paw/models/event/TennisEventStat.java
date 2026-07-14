package ar.edu.itba.paw.models.event;

import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "event_tennis_stats")
public class TennisEventStat extends EventStat {

    @Column(name = "set_1_games_won")
    private  Integer set1GamesWon;

    @Column(name = "set_2_games_won")
    private  Integer set2GamesWon;

    @Column(name = "set_3_games_won")
    private  Integer set3GamesWon;

    @Column(name = "set_4_games_won")
    private  Integer set4GamesWon;

    @Column(name = "set_5_games_won")
    private Integer set5GamesWon;

    @Column(name = "aces")
    private int aces;

    @Column(name = "double_faults")
    private  int doubleFaults;

    public TennisEventStat(){

    }
    public TennisEventStat(long evId, UUID uId, Integer set1GamesWon, Integer set2GamesWon, Integer set3GamesWon, Integer set4GamesWon, Integer set5GamesWon, int aces, int doubleFaults, int team) {

        this(
                new Events(evId),
                new User(uId),
                set1GamesWon,
                set2GamesWon,
                set3GamesWon,
                set4GamesWon,
                set5GamesWon,
                aces,
                doubleFaults,
                team
        );
    }

    public TennisEventStat(Events evId, User uId, Integer set1GamesWon, Integer set2GamesWon, Integer set3GamesWon, Integer set4GamesWon, Integer set5GamesWon, int aces, int doubleFaults, int team) {

        super(evId, uId, team);
        this.set1GamesWon = set1GamesWon;
        this.set2GamesWon = set2GamesWon;
        this.set3GamesWon = set3GamesWon;
        this.set4GamesWon = set4GamesWon;
        this.set5GamesWon = set5GamesWon;
        this.aces = aces;
        this.doubleFaults = doubleFaults;

    }

    @Override
    public Sports getSports() {
        return Sports.TENNIS;
    }


    public Integer getSet1GamesWon() {
        return set1GamesWon;
    }

    public Integer getSet2GamesWon() {
        return set2GamesWon;
    }

    public Integer getSet3GamesWon() {
        return set3GamesWon;
    }

    public Integer getSet4GamesWon() {
        return set4GamesWon;
    }

    public Integer getSet5GamesWon() {
        return set5GamesWon;
    }

    public int getAces() {
        return aces;
    }

    public int getDoubleFaults() {
        return doubleFaults;
    }


    public void setSet1GamesWon(Integer set1GamesWon) {
        this.set1GamesWon = set1GamesWon;
    }

    public void setSet2GamesWon(Integer set2GamesWon) {
        this.set2GamesWon = set2GamesWon;
    }

    public void setSet3GamesWon(Integer set3GamesWon) {
        this.set3GamesWon = set3GamesWon;
    }

    public void setSet4GamesWon(Integer set4GamesWon) {
        this.set4GamesWon = set4GamesWon;
    }

    public void setSet5GamesWon(Integer set5GamesWon) {
        this.set5GamesWon = set5GamesWon;
    }

    public void setAces(int aces) {
        this.aces = aces;
    }

    public void setDoubleFaults(int doubleFaults) {
        this.doubleFaults = doubleFaults;
    }

    @Override
    public String toString() {
        return "TennisEventStat{" +
                "set_1_games_won=" + set1GamesWon +
                ", set_2_games_won=" + set2GamesWon +
                ", set_3_games_won=" + set3GamesWon +
                ", set_4_games_won=" + set4GamesWon +
                ", set_5_games_won=" + set5GamesWon +
                ", aces=" + aces +
                ", double_faults=" + doubleFaults +
                '}';
    }
}

package ar.edu.itba.paw.models.event;

import java.util.UUID;

public class TennisEventStat extends EventStat {

    private final Integer set1GamesWon;
    private final Integer set2GamesWon;
    private final Integer set3GamesWon;
    private final Integer set4GamesWon;
    private final Integer set5GamesWon;
    private final int aces;
    private final int doubleFaults;


    public TennisEventStat(long evId, UUID uId, Integer set1GamesWon, Integer set2GamesWon, Integer set3GamesWon, Integer set4GamesWon, Integer set5GamesWon, int aces, int doubleFaults, int team) {

        super(evId, uId, team);
        this.set1GamesWon = set1GamesWon;
        this.set2GamesWon = set2GamesWon;
        this.set3GamesWon = set3GamesWon;
        this.set4GamesWon = set4GamesWon;
        this.set5GamesWon = set5GamesWon;
        this.aces = aces;
        this.doubleFaults = doubleFaults;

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

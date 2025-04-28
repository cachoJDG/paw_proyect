package ar.edu.itba.paw.models;

import java.util.UUID;

public class TennisEventStat extends EventStat {

    private Integer set_1_games_won;
    private Integer set_2_games_won;
    private Integer set_3_games_won;
    private Integer set_4_games_won;
    private Integer set_5_games_won;
    private int aces;
    private int double_faults;


    public TennisEventStat(long ev_id, UUID u_id, Integer set_1_games_won, Integer set_2_games_won, Integer set_3_games_won, Integer set_4_games_won, Integer set_5_games_won, int aces, int double_faults, int team, boolean already_uploaded) {

        super(ev_id, u_id, team, already_uploaded);
        this.set_1_games_won = set_1_games_won;
        this.set_2_games_won = set_2_games_won;
        this.set_3_games_won = set_3_games_won;
        this.set_4_games_won = set_4_games_won;
        this.set_5_games_won = set_5_games_won;
        this.aces = aces;
        this.double_faults = double_faults;

    }


    public Integer getSet_1_games_won() {
        return set_1_games_won;
    }

    public void setSet_1_games_won(int set_1_games_won) {
        this.set_1_games_won = set_1_games_won;
    }

    public Integer getSet_2_games_won() {
        return set_2_games_won;
    }

    public void setSet_2_games_won(int set_2_games_won) {
        this.set_2_games_won = set_2_games_won;
    }

    public Integer getSet_3_games_won() {
        return set_3_games_won;
    }

    public void setSet_3_games_won(int set_3_games_won) {
        this.set_3_games_won = set_3_games_won;
    }

    public Integer getSet_4_games_won() {
        return set_4_games_won;
    }

    public void setSet_4_games_won(int set_4_games_won) {
        this.set_4_games_won = set_4_games_won;
    }

    public Integer getSet_5_games_won() {
        return set_5_games_won;
    }

    public void setSet_5_games_won(int set_5_games_won) {
        this.set_5_games_won = set_5_games_won;
    }

    public int getAces() {
        return aces;
    }

    public void setAces(int aces) {
        this.aces = aces;
    }

    public int getDouble_faults() {
        return double_faults;
    }

    public void setDouble_faults(int double_faults) {
        this.double_faults = double_faults;
    }

    @Override
    public String toString() {
        return "TennisEventStat{" +
                "set_1_games_won=" + set_1_games_won +
                ", set_2_games_won=" + set_2_games_won +
                ", set_3_games_won=" + set_3_games_won +
                ", set_4_games_won=" + set_4_games_won +
                ", set_5_games_won=" + set_5_games_won +
                ", aces=" + aces +
                ", double_faults=" + double_faults +
                '}';
    }
}

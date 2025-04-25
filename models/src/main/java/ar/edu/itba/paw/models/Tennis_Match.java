package ar.edu.itba.paw.models;

import java.util.UUID;

public class Tennis_Match {
    private long ev_id;
    private UUID u_id;
    private Integer set_1_games_won;
    private Integer set_2_games_won;
    private Integer set_3_games_won;
    private Integer set_4_games_won;
    private Integer set_5_games_won;
    private int aces;
    private int double_faults;
    private int team;
    private boolean already_uploaded;

    public Tennis_Match(long ev_id, UUID u_id, Integer set_1_games_won, Integer set_2_games_won, Integer set_3_games_won, Integer set_4_games_won, Integer set_5_games_won, int aces, int double_faults, int team, boolean already_uploaded) {
        this.ev_id = ev_id;
        this.u_id = u_id;
        this.set_1_games_won = set_1_games_won;
        this.set_2_games_won = set_2_games_won;
        this.set_3_games_won = set_3_games_won;
        this.set_4_games_won = set_4_games_won;
        this.set_5_games_won = set_5_games_won;
        this.aces = aces;
        this.double_faults = double_faults;
        this.team = team;
        this.already_uploaded = already_uploaded;
    }
    public long getEv_id() {
        return ev_id;
    }

    public void setEv_id(long ev_id) {
        this.ev_id = ev_id;
    }

    public UUID getU_id() {
        return u_id;
    }

    public void setU_id(UUID u_id) {
        this.u_id = u_id;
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

    public int getTeam() {
        return team;
    }

    public void setTeam(int team) {
        this.team = team;
    }

    public boolean isAlready_uploaded() {return already_uploaded;}

    public void setAlready_uploaded(boolean already_uploaded) {this.already_uploaded = already_uploaded;}
}

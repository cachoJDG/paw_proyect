package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.util.UUID;

public class TStatsForm {
    private UUID userId;
    @Min(value=0)
    @Max(value=7)
    private int set_1_games_won;
    @Min(value=0)
    @Max(value=7)
    private int set_2_games_won;
    @Min(value=0)
    @Max(value=7)
    private int set_3_games_won;
    @Min(value=0)
    @Max(value=7)
    private int set_4_games_won;
    @Min(value=0)
    @Max(value=7)
    private int set_5_games_won;
    @Max(value=35)
    private int aces;
    @Max(value=35)
    private int double_faults;
    @Min(value=0)
    private int tiebrake_points_won;
    private int team;



    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public int getSet_1_games_won() {
        return set_1_games_won;
    }

    public void setSet_1_games_won(int set_1_games_won) {
        this.set_1_games_won = set_1_games_won;
    }

    public int getSet_2_games_won() {
        return set_2_games_won;
    }

    public void setSet_2_games_won(int set_2_games_won) {
        this.set_2_games_won = set_2_games_won;
    }

    public int getSet_3_games_won() {
        return set_3_games_won;
    }

    public void setSet_3_games_won(int set_3_games_won) {
        this.set_3_games_won = set_3_games_won;
    }

    public int getSet_4_games_won() {
        return set_4_games_won;
    }

    public void setSet_4_games_won(int set_4_games_won) {
        this.set_4_games_won = set_4_games_won;
    }

    public int getSet_5_games_won() {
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

    public int getTiebrake_points_won() {
        return tiebrake_points_won;
    }

    public void setTiebrake_points_won(int tiebrake_points_won) {
        this.tiebrake_points_won = tiebrake_points_won;
    }

    public int getTeam() {
        return team;
    }

    public void setTeam(int team) {
        this.team = team;
    }

}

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
    private int team;
    private UUID userId2;
    @Min(value=0)
    @Max(value=7)
    private int set_1_games_won2;
    @Min(value=0)
    @Max(value=7)
    private int set_2_games_won2;
    @Min(value=0)
    @Max(value=7)
    private int set_3_games_won2;
    @Min(value=0)
    @Max(value=7)
    private int set_4_games_won2;
    @Min(value=0)
    @Max(value=7)
    private int set_5_games_won2;
    @Max(value=35)
    private int aces2;
    @Max(value=35)
    private int double_faults2;
    @Min(value=0)
    private int team2;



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

    public int getTeam() {
        return team;
    }

    public void setTeam(int team) {
        this.team = team;
    }
    public UUID getUserId2() {
        return userId2;
    }

    public void setUserId2(UUID userId) {
        this.userId2 = userId;
    }

    public int getSet_1_games_won2() {
        return set_1_games_won2;
    }

    public void setSet_1_games_won2(int set_1_games_won) {
        this.set_1_games_won2 = set_1_games_won;
    }

    public int getSet_2_games_won2() {
        return set_2_games_won2;
    }

    public void setSet_2_games_won2(int set_2_games_won) {
        this.set_2_games_won2 = set_2_games_won;
    }

    public int getSet_3_games_won2() {
        return set_3_games_won2;
    }

    public void setSet_3_games_won2(int set_3_games_won) {
        this.set_3_games_won2 = set_3_games_won;
    }

    public int getSet_4_games_won2() {
        return set_4_games_won2;
    }

    public void setSet_4_games_won2(int set_4_games_won) {
        this.set_4_games_won2 = set_4_games_won;
    }

    public int getSet_5_games_won2() {
        return set_5_games_won2;
    }

    public void setSet_5_games_won2(int set_5_games_won) {
        this.set_5_games_won2 = set_5_games_won;
    }

    public int getAces2() {
        return aces2;
    }

    public void setAces2(int aces) {
        this.aces2 = aces;
    }

    public int getDouble_faults2() {
        return double_faults2;
    }

    public void setDouble_faults2(int double_faults) {
        this.double_faults2 = double_faults;
    }
    public int getTeam2() {
        return team2;
    }

    public void setTeam2(int team) {
        this.team2 = team;
    }

}

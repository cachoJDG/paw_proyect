package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.util.UUID;
import java.util.List;
import java.util.ArrayList;

public class TStatsForm {
    private List<UUID> userId;

    @Min(value=0)
    @Max(value=7)
    private List<Integer> set1GamesWon=new ArrayList<>();

    @Min(value=0)
    @Max(value=7)
    private List<Integer> set2GamesWon=new ArrayList<>();

    @Min(value=0)
    @Max(value=7)
    private List<Integer> set3GamesWon=new ArrayList<>();

    @Min(value=0)
    @Max(value=7)
    private List<Integer> set4GamesWon=new ArrayList<>();

    @Min(value=0)
    @Max(value=7)
    private List<Integer> set5GamesWon=new ArrayList<>();

    @Max(value=35)
    private List<Integer> aces=new ArrayList<>();

    @Max(value=35)
    private List<Integer> double_faults=new ArrayList<>();

    @Min(value=0)
    private List<Integer> team=new ArrayList<>();

    public TStatsForm() {

        this.set1GamesWon.add(null);
        this.set2GamesWon.add(null);
        this.set3GamesWon.add(null);
        this.set4GamesWon.add(null);
        this.set5GamesWon.add(null);
        this.aces.add(null);
        this.double_faults.add(null);
        this.team.add(null);

    }

    public List<UUID> getUserId() {
        return userId;
    }

    public void setUserId(List<UUID> userId) {
        this.userId = userId;
    }

    public List<Integer> getset1GamesWon() {
        return set1GamesWon;
    }

    public void setSet1GamesWon(List<Integer> set_1_games_won) {
        this.set1GamesWon = set_1_games_won;
    }

    public List<Integer> getset2GamesWon() {
        return set2GamesWon;
    }

    public void setSet2GamesWon(List<Integer> set_2_games_won) {
        this.set2GamesWon = set_2_games_won;
    }

    public List<Integer> getset3GamesWon() {
        return set3GamesWon;
    }

    public void setSet3GamesWon(List<Integer> set_3_games_won) {
        this.set3GamesWon = set_3_games_won;
    }

    public List<Integer> getset4GamesWon() {
        return set4GamesWon;
    }

    public void setSet4GamesWon(List<Integer> set_4_games_won) {
        this.set4GamesWon = set_4_games_won;
    }

    public List<Integer> getset5GamesWon() {
        return set5GamesWon;
    }

    public void setSet5GamesWon(List<Integer> set_5_games_won) {
        this.set5GamesWon = set_5_games_won;
    }

    public List<Integer> getAces() {
        return aces;
    }

    public void setAces(List<Integer> aces) {
        this.aces = aces;
    }

    public List<Integer> getDouble_faults() {
        return double_faults;
    }

    public void setDouble_faults(List<Integer> double_faults) {
        this.double_faults = double_faults;
    }

    public List<Integer> getTeam() {
        return team;
    }

    public void setTeam(List<Integer> team) {
        this.team = team;
    }

}
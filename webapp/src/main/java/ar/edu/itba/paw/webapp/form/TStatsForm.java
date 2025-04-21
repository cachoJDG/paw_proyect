package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.util.UUID;
import java.util.List;
import java.util.ArrayList;

public class TStatsForm {

    private List<UUID> userId = new ArrayList<>();

    @Min(0) @Max(7)
    private List<Integer> set1GamesWon = new ArrayList<>();

    @Min(0) @Max(7)
    private List<Integer> set2GamesWon = new ArrayList<>();

    @Min(0) @Max(7)
    private List<Integer> set3GamesWon = new ArrayList<>();

    @Min(0) @Max(7)
    private List<Integer> set4GamesWon = new ArrayList<>();

    @Min(0) @Max(7)
    private List<Integer> set5GamesWon = new ArrayList<>();

    @Max(35)
    private List<Integer> aces = new ArrayList<>();

    @Max(35)
    private List<Integer> doubleFaults = new ArrayList<>();

    @Min(0)
    private List<Integer> team = new ArrayList<>();

    public TStatsForm() {
        for (int i = 0; i < 2; i++) { // 2 por defecto, podés cambiar
            set1GamesWon.add(null);
            set2GamesWon.add(null);
            set3GamesWon.add(null);
            set4GamesWon.add(null);
            set5GamesWon.add(null);
            aces.add(null);
            doubleFaults.add(null);
            team.add(null);
        }
    }

    public List<UUID> getUserId() {
        return userId;
    }

    public void setUserId(List<UUID> userId) {
        this.userId = userId;
    }

    public List<Integer> getSet1GamesWon() {
        return set1GamesWon;
    }

    public void setSet1GamesWon(List<Integer> set1GamesWon) {
        this.set1GamesWon = set1GamesWon;
    }

    public List<Integer> getSet2GamesWon() {
        return set2GamesWon;
    }

    public void setSet2GamesWon(List<Integer> set2GamesWon) {
        this.set2GamesWon = set2GamesWon;
    }

    public List<Integer> getSet3GamesWon() {
        return set3GamesWon;
    }

    public void setSet3GamesWon(List<Integer> set3GamesWon) {
        this.set3GamesWon = set3GamesWon;
    }

    public List<Integer> getSet4GamesWon() {
        return set4GamesWon;
    }

    public void setSet4GamesWon(List<Integer> set4GamesWon) {
        this.set4GamesWon = set4GamesWon;
    }

    public List<Integer> getSet5GamesWon() {
        return set5GamesWon;
    }

    public void setSet5GamesWon(List<Integer> set5GamesWon) {
        this.set5GamesWon = set5GamesWon;
    }

    public List<Integer> getAces() {
        return aces;
    }

    public void setAces(List<Integer> aces) {
        this.aces = aces;
    }

    public List<Integer> getDoubleFaults() {
        return doubleFaults;
    }

    public void setDoubleFaults(List<Integer> doubleFaults) {
        this.doubleFaults = doubleFaults;
    }

    public List<Integer> getTeam() {
        return team;
    }

    public void setTeam(List<Integer> team) {
        this.team = team;
    }
}

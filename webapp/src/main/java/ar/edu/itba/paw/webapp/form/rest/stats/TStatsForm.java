package ar.edu.itba.paw.webapp.form.rest.stats;

import ar.edu.itba.paw.models.event.TennisEventStat;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

public class TStatsForm extends SportStatForm{



    @Min(value = 0,message = "{tStatForm.setGamesWon.min}")
    @Max(value = 7, message = "{tStatForm.setGamesWon.max}")
    private  int set1GamesWon;

    @Min(value = 0,message = "{tStatForm.setGamesWon.min}")
    @Max(value = 7, message = "{tStatForm.setGamesWon.max}")
    @NotNull
    private  int set2GamesWon;

    @Min(value = 0,message = "{tStatForm.setGamesWon.min}")
    @Max(value = 7, message = "{tStatForm.setGamesWon.max}")
    private  int set3GamesWon;

    @Min(value = 0,message = "{tStatForm.setGamesWon.min}")
    @Max(value = 7, message = "{tStatForm.setGamesWon.max}")
    private  int set4GamesWon;

    @Min(value = 0,message = "{tStatForm.setGamesWon.min}")
    @Max(value = 7, message = "{tStatForm.setGamesWon.max}")
    private int set5GamesWon;

    @Min(value = 0, message = "{tStatForm.aces.min}")
    private int aces;

    @Min(value = 0, message = "{tStatForm.doubleFaults.min}")
    private  int doubleFaults;

    public int getSet1GamesWon() {
        return set1GamesWon;
    }

    public void setSet1GamesWon(int set1GamesWon) {
        this.set1GamesWon = set1GamesWon;
    }

    public int getSet2GamesWon() {
        return set2GamesWon;
    }

    public void setSet2GamesWon(int set2GamesWon) {
        this.set2GamesWon = set2GamesWon;
    }

    public int getSet3GamesWon() {
        return set3GamesWon;
    }

    public void setSet3GamesWon(int set3GamesWon) {
        this.set3GamesWon = set3GamesWon;
    }

    public int getSet4GamesWon() {
        return set4GamesWon;
    }

    public void setSet4GamesWon(int set4GamesWon) {
        this.set4GamesWon = set4GamesWon;
    }

    public int getSet5GamesWon() {
        return set5GamesWon;
    }

    public void setSet5GamesWon(int set5GamesWon) {
        this.set5GamesWon = set5GamesWon;
    }

    public int getAces() {
        return aces;
    }

    public void setAces(int aces) {
        this.aces = aces;
    }

    public int getDoubleFaults() {
        return doubleFaults;
    }

    public void setDoubleFaults(int doubleFaults) {
        this.doubleFaults = doubleFaults;
    }

    public TStatsForm(){
        super();
        this.set1GamesWon = 0;
        this.set2GamesWon = 0;
        this.set3GamesWon = 0;
        this.set4GamesWon = 0;
        this.set5GamesWon = 0;
        this.aces = 0;
        this.doubleFaults = 0;
    }

    public TennisEventStat asTennisEventStat(long eventId) {
        return new TennisEventStat(
                eventId,
                getUserId(),
                getSet1GamesWon(),
                getSet2GamesWon(),
                getSet3GamesWon(),
                getSet4GamesWon(),
                getSet5GamesWon(),
                getAces(),
                getDoubleFaults(),
                getTeam()
        );
    }



}

package ar.edu.itba.paw.webapp.form.stats;

import ar.edu.itba.paw.models.event.TennisEventStat;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

public class TStatsForm extends SportStatForm{



    @Min(value = 0,message = "{tStatForm.setGamesWon.min}")
    @Max(value = 7, message = "{tStatForm.setGamesWon.max}")
    private  Integer set1GamesWon;

    @Min(value = 0,message = "{tStatForm.setGamesWon.min}")
    @Max(value = 7, message = "{tStatForm.setGamesWon.max}")
    private  Integer set2GamesWon;

    @Min(value = 0,message = "{tStatForm.setGamesWon.min}")
    @Max(value = 7, message = "{tStatForm.setGamesWon.max}")
    private  Integer set3GamesWon;

    @Min(value = 0,message = "{tStatForm.setGamesWon.min}")
    @Max(value = 7, message = "{tStatForm.setGamesWon.max}")
    private  Integer set4GamesWon;

    @Min(value = 0,message = "{tStatForm.setGamesWon.min}")
    @Max(value = 7, message = "{tStatForm.setGamesWon.max}")
    private Integer set5GamesWon;

    @Min(value = 0, message = "{tStatForm.aces.min}")
    private Integer aces;

    @Min(value = 0, message = "{tStatForm.doubleFaults.min}")
    private  Integer doubleFaults;

    public Integer getSet1GamesWon() {
        return set1GamesWon;
    }

    public void setSet1GamesWon(Integer set1GamesWon) {
        this.set1GamesWon = set1GamesWon;
    }

    public Integer getSet2GamesWon() {
        return set2GamesWon;
    }

    public void setSet2GamesWon(Integer set2GamesWon) {
        this.set2GamesWon = set2GamesWon;
    }

    public Integer getSet3GamesWon() {
        return set3GamesWon;
    }

    public void setSet3GamesWon(Integer set3GamesWon) {
        this.set3GamesWon = set3GamesWon;
    }

    public Integer getSet4GamesWon() {
        return set4GamesWon;
    }

    public void setSet4GamesWon(Integer set4GamesWon) {
        this.set4GamesWon = set4GamesWon;
    }

    public Integer getSet5GamesWon() {
        return set5GamesWon;
    }

    public void setSet5GamesWon(Integer set5GamesWon) {
        this.set5GamesWon = set5GamesWon;
    }

    public Integer getAces() {
        return aces;
    }

    public void setAces(Integer aces) {
        this.aces = aces;
    }

    public Integer getDoubleFaults() {
        return doubleFaults;
    }

    public void setDoubleFaults(Integer doubleFaults) {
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

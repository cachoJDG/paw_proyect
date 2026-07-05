package ar.edu.itba.paw.webapp.dto.events;

import ar.edu.itba.paw.models.event.EventStat;
import ar.edu.itba.paw.models.event.TennisEventStat;

import java.util.Objects;

public class TennisStatDetailDto extends EventStatDetailDto{
    private int set1GamesWon;
    private int set2GamesWon;
    private int set3GamesWon;
    private int set4GamesWon;
    private int set5GamesWon;

    private int aces;
    private int doubleFaults;

    public TennisStatDetailDto() {}

    public static TennisStatDetailDto fromTennisEventStat(final TennisEventStat eventStat) {
        TennisStatDetailDto dto = new TennisStatDetailDto();
        dto.set1GamesWon = eventStat.getSet1GamesWon();
        dto.set2GamesWon = eventStat.getSet2GamesWon();
        dto.set3GamesWon = eventStat.getSet3GamesWon();
        dto.set4GamesWon = eventStat.getSet4GamesWon();
        dto.set5GamesWon = eventStat.getSet5GamesWon();
        dto.aces = eventStat.getAces();
        dto.doubleFaults = eventStat.getDoubleFaults();
        return dto;
    }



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


    @Override
    public boolean equals(Object o) {
        if (!(o instanceof TennisStatDetailDto that)) return false;
        return getSet1GamesWon() == that.getSet1GamesWon() && getSet2GamesWon() == that.getSet2GamesWon() && getSet3GamesWon() == that.getSet3GamesWon() && getSet4GamesWon() == that.getSet4GamesWon() && getSet5GamesWon() == that.getSet5GamesWon() && getAces() == that.getAces() && getDoubleFaults() == that.getDoubleFaults();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getSet1GamesWon(), getSet2GamesWon(), getSet3GamesWon(), getSet4GamesWon(), getSet5GamesWon(), getAces(), getDoubleFaults());
    }
}

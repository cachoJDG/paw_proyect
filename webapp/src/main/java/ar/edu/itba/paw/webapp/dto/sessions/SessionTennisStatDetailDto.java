package ar.edu.itba.paw.webapp.dto.sessions;

import javax.persistence.Column;
import java.util.Objects;

public class SessionTennisStatDetailDto extends SessionStatDetailDto {
    private  int gamesWon;
    private  int setsWon;
    private  int gamesLost;
    private  int setsLost;
    private  int aces;
    private int doubleFaults;


    public SessionTennisStatDetailDto() {

    }

    public static SessionStatDetailDto fromTennisSessionStat(final ar.edu.itba.paw.models.session.SessionTennisStats stats) {
        SessionTennisStatDetailDto dto = new SessionTennisStatDetailDto();
        dto.gamesWon = stats.getGamesWon();
        dto.setsWon = stats.getSetsWon();
        dto.gamesLost = stats.getGamesLost();
        dto.setsLost = stats.getSetsLost();
        dto.aces = stats.getAces();
        dto.doubleFaults = stats.getDoubleFaults();
        return dto;
    }


    public int getGamesWon() {
        return gamesWon;
    }

    public void setGamesWon(int gamesWon) {
        this.gamesWon = gamesWon;
    }

    public int getSetsWon() {
        return setsWon;
    }

    public void setSetsWon(int setsWon) {
        this.setsWon = setsWon;
    }

    public int getGamesLost() {
        return gamesLost;
    }

    public void setGamesLost(int gamesLost) {
        this.gamesLost = gamesLost;
    }

    public int getSetsLost() {
        return setsLost;
    }

    public void setSetsLost(int setsLost) {
        this.setsLost = setsLost;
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
        if (!(o instanceof SessionTennisStatDetailDto that)) return false;
        return getGamesWon() == that.getGamesWon() && getSetsWon() == that.getSetsWon() && getGamesLost() == that.getGamesLost() && getSetsLost() == that.getSetsLost() && getAces() == that.getAces() && getDoubleFaults() == that.getDoubleFaults();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getGamesWon(), getSetsWon(), getGamesLost(), getSetsLost(), getAces(), getDoubleFaults());
    }
}

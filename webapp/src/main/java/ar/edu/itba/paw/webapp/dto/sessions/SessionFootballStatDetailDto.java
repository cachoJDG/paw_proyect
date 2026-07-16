package ar.edu.itba.paw.webapp.dto.sessions;

import ar.edu.itba.paw.models.session.SessionFootballStats;

import javax.persistence.Column;
import java.util.Objects;

public class SessionFootballStatDetailDto extends SessionStatDetailDto{
    private  long goals;
    private  long assists;
    private  long minutesPlayed;
    private  int yellowCards;
    private int redCards;

    public SessionFootballStatDetailDto() {
    }

    public static SessionStatDetailDto fromFootballSessionStat(SessionFootballStats stats){
        SessionFootballStatDetailDto dto = new SessionFootballStatDetailDto();
        dto.goals = stats.getGoals();
        dto.assists = stats.getAssists();
        dto.minutesPlayed = stats.getMinutesPlayed();
        dto.yellowCards = stats.getYellowCards();
        dto.redCards = stats.getRedCards();
        return dto;
    }


    public long getGoals() {
        return goals;
    }

    public void setGoals(long goals) {
        this.goals = goals;
    }

    public long getAssists() {
        return assists;
    }

    public void setAssists(long assists) {
        this.assists = assists;
    }

    public long getMinutesPlayed() {
        return minutesPlayed;
    }

    public void setMinutesPlayed(long minutesPlayed) {
        this.minutesPlayed = minutesPlayed;
    }

    public int getYellowCards() {
        return yellowCards;
    }

    public void setYellowCards(int yellowCards) {
        this.yellowCards = yellowCards;
    }

    public int getRedCards() {
        return redCards;
    }

    public void setRedCards(int redCards) {
        this.redCards = redCards;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof SessionFootballStatDetailDto that)) return false;
        return getGoals() == that.getGoals() && getAssists() == that.getAssists() && getMinutesPlayed() == that.getMinutesPlayed() && getYellowCards() == that.getYellowCards() && getRedCards() == that.getRedCards();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getGoals(), getAssists(), getMinutesPlayed(), getYellowCards(), getRedCards());
    }
}

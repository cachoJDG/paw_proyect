package ar.edu.itba.paw.webapp.dto.events;

import ar.edu.itba.paw.models.event.FootballEventStat;

public class FootballStatDetailDto extends EventStatDetailDto{

    private int goals;
    private int assists;
    private String cardStatus;
    private int minutesPlayed;


    public FootballStatDetailDto() {

    }

    public static EventStatDetailDto fromFootballEventStat(FootballEventStat eventStat) {
        FootballStatDetailDto dto = new FootballStatDetailDto();
        dto.goals = eventStat.getGoals();
        dto.assists = eventStat.getAssists();
        dto.cardStatus = eventStat.getCardStatus();
        dto.minutesPlayed = eventStat.getMinutesPlayed();
        return dto;
    }

    //TODO check if getters and seters should be here

    public int getGoals() {
        return goals;
    }

    public void setGoals(int goals) {
        this.goals = goals;
    }

    public int getAssists() {
        return assists;
    }

    public void setAssists(int assists) {
        this.assists = assists;
    }

    public String getCardStatus() {
        return cardStatus;
    }

    public void setCardStatus(String cardStatus) {
        this.cardStatus = cardStatus;
    }

    public int getMinutesPlayed() {
        return minutesPlayed;
    }

    public void setMinutesPlayed(int minutesPlayed) {
        this.minutesPlayed = minutesPlayed;
    }
}

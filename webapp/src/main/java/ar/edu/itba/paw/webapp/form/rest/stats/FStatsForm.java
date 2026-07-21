package ar.edu.itba.paw.webapp.form.rest.stats;

import ar.edu.itba.paw.models.event.FootballEventStat;

import javax.validation.constraints.Min;

public class FStatsForm extends SportStatForm{

    @Min(value=0, message = "{fStatForm.goals.min}")
    private int goals;
    @Min(value=0, message = "{fStatForm.assists.min}")
    private int assists;





    private String cardStatus; // 'none', 'yellow', 'red'

    @Min(value = 0, message = "{fStatForm.minutesPlayed.min}")
    private int minutesPlayed; // minutos en cancha



    public FStatsForm() {
        super();
        this.goals = 0;
        this.assists = 0;
        this.cardStatus = "none";
        this.minutesPlayed = 0;
    }

    public int getGoals() {
        return goals;
    }
    public void setGoals(int goals) {
        this.goals = goals;
    }
    public int getAssists() {
        return assists;
    }
    public void setAssists(int assits) {
        this.assists = assits;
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
    public void setMinutesPlayed(int minutes_played) {
        this.minutesPlayed = minutes_played;
    }

    public FootballEventStat asFootballEventStat(long eventId) {
        return new FootballEventStat(
                eventId,
                getUserId(),
                getGoals(),
                getAssists(),
                getTeam(),
                getCardStatus(),
                getMinutesPlayed()
        );
    }

}

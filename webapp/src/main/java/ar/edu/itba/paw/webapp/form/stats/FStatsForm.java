package ar.edu.itba.paw.webapp.form.stats;

import ar.edu.itba.paw.models.event.FootballEventStat;

import javax.validation.constraints.Min;

public class FStatsForm extends SportStatForm{

    @Min(value=0, message = "Los goles no pueden ser negativos")
    private Integer goals;
    @Min(value=0, message = "Las asistencias no pueden ser negativas")
    private Integer assists;



    private String cardStatus; // 'none', 'yellow', 'red'
    @Min(value = 0, message = "Los minutos jugados no pueden ser negativos")
    private Integer minutesPlayed; // minutos en cancha


    /// TODO reusar bien los constructores
    public FStatsForm() {
        super();
        this.goals = 0;
        this.assists = 0;
        this.cardStatus = "none";
        this.minutesPlayed = 0;
    }

    public Integer getGoals() {
        return goals;
    }
    public void setGoals(Integer goals) {
        this.goals = goals;
    }
    public Integer getAssists() {
        return assists;
    }
    public void setAssists(Integer assits) {
        this.assists = assits;
    }
    public String getCardStatus() {
        return cardStatus;
    }
    public void setCardStatus(String cardStatus) {
        this.cardStatus = cardStatus;
    }
    public Integer getMinutesPlayed() {
        return minutesPlayed;
    }
    public void setMinutesPlayed(Integer minutes_played) {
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

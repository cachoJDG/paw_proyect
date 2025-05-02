package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.Min;
import java.util.UUID;

public class FStatsForm {
    private UUID userId;
    @Min(value=0, message = "Los goles no pueden ser negativos")
    private Integer goals;
    @Min(value=0, message = "Las asistencias no pueden ser negativas")
    private Integer assists;

    private Integer team;

    private String cardStatus; // 'none', 'yellow', 'red'
    @Min(value = 0, message = "Los minutos jugados no pueden ser negativos")
    private Integer minutesPlayed; // minutos en cancha


    /// TODO reusar bien los constructores
    public FStatsForm() {
        this.userId = null;
        this.goals = 0;
        this.assists = 0;
        this.team = 0;
        this.cardStatus = "none";
        this.minutesPlayed = 0;
    }
//    public FStatsForm(final UUID userId, final Integer goals, final Integer assists, final Integer team,
//                      final String cardStatus, final Integer minutesPlayed){
//        this.userId = userId;
//        this.goals = goals;
//        this.assists = assists;
//        this.team = team;
//        this.cardStatus = cardStatus;
//        this.minutesPlayed = minutesPlayed;
//    }
//    public FStatsForm(final UUID userId){
//        this.userId = userId;
//        this.goals = 0;
//        this.assists = 0;
//        this.team = 0;
//        this.cardStatus = "none";
//        this.minutesPlayed = 0;
//    }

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
    public Integer getTeam() {
        return team;
    }
    public void setTeam(int team) {
        this.team = team;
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
    public UUID getUserId() {
        return userId;
    }
    public void setUserId(UUID user_id) {
        this.userId = user_id;
    }
}

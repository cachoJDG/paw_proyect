package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.Min;
import java.util.UUID;

public class FStatsForm {
    private UUID userId;
    @Min(value=0, message = "Los goles no pueden ser negativos")
    private int goals;
    @Min(value=0, message = "Las asistencias no pueden ser negativas")
    private int assists;

    private int team;

    private String card_status; // 'none', 'yellow', 'red'
    @Min(value = 0, message = "Los minutos jugados no pueden ser negativos")
    private int minutes_played; // minutos en cancha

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
    public int getTeam() {
        return team;
    }
    public void setTeam(int team) {
        this.team = team;
    }
    public String getCard_status() {
        return card_status;
    }
    public void setCard_status(String card_status) {
        this.card_status = card_status;
    }
    public int getMinutes_played() {
        return minutes_played;
    }
    public void setMinutes_played(int minutes_played) {
        this.minutes_played = minutes_played;
    }
    public UUID getUserId() {
        return userId;
    }
    public void setuserId(UUID user_id) {
        this.userId = user_id;
    }
}

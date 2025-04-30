package ar.edu.itba.paw.models;

import java.util.UUID;

public class FootballEventStat extends EventStat {

    private int goals;
    private int assists;

    private String card_status;
    private int minutes_played;


    public FootballEventStat(long ev_id, UUID u_id, int goals, int assists, int team, String card_status, int minutes_played, boolean already_uploaded) {

        super(ev_id, u_id, team, already_uploaded);
        this.goals = goals;
        this.assists = assists;
        this.card_status = card_status;
        this.minutes_played = minutes_played;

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
    public void setAssists(int assists) {
        this.assists = assists;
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


    @Override
    public String toString() {
        return "FootballEventStat{" +
                "ev_id=" + super.getEv_id() +
                ", u_id=" + super.getU_id() +
                ", goals=" + goals +
                ", assists=" + assists +
                ", team=" + super.getTeam() +
                ", card_status='" + card_status + '\'' +
                ", minutes_played=" + minutes_played +
                ", already_uploaded=" + super.isAlready_uploaded() +
                '}';
    }
}

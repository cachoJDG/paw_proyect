package ar.edu.itba.paw.models;

import java.util.UUID;

public class Football_Event {
    private long ev_id;
    private UUID u_id;
    private int goals;
    private int assists;
    private int team;
    private String card_status;
    private int minutes_played;
    private boolean already_uploaded;

    public Football_Event(long ev_id, UUID u_id, int goals, int assists, int team, String card_status, int minutes_played, boolean already_uploaded) {
        this.ev_id = ev_id;
        this.u_id = u_id;
        this.goals = goals;
        this.assists = assists;
        this.team = team;
        this.card_status = card_status;
        this.minutes_played = minutes_played;
        this.already_uploaded = already_uploaded;
    }

    public long getEv_id() {
        return ev_id;
    }
    public void setEv_id(long ev_id) {
        this.ev_id = ev_id;
    }
    public UUID getU_id() {
        return u_id;
    }
    public void setU_id(UUID u_id) {
        this.u_id = u_id;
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
    public boolean getAlready_uploaded() {return already_uploaded;}
    public void setAlready_uploaded(boolean already_uploaded) {this.already_uploaded = already_uploaded;}

    @Override
    public String toString() {
        return "Football_Event{" +
                "ev_id=" + ev_id +
                ", u_id=" + u_id +
                ", goals=" + goals +
                ", assists=" + assists +
                ", team=" + team +
                ", card_status='" + card_status + '\'' +
                ", minutes_played=" + minutes_played +
                ", already_uploaded=" + already_uploaded +
                '}';
    }
}

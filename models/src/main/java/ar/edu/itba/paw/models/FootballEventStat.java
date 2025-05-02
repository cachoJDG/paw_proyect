package ar.edu.itba.paw.models;

import java.util.UUID;

public class FootballEventStat extends EventStat {

    private int goals;
    private int assists;

    private String cardStatus;
    private int minutesPlayed;


    public FootballEventStat(long ev_id, UUID u_id, int goals, int assists, int team, String cardStatus, int minutesPlayed) {

        super(ev_id, u_id, team);
        this.goals = goals;
        this.assists = assists;
        this.cardStatus = cardStatus;
        this.minutesPlayed = minutesPlayed;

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


    @Override
    public String toString() {
        return "FootballEventStat{" +
                "ev_id=" + super.getEv_id() +
                ", u_id=" + super.getU_id() +
                ", goals=" + goals +
                ", assists=" + assists +
                ", team=" + super.getTeam() +
                ", card_status='" + cardStatus + '\'' +
                ", minutes_played=" + minutesPlayed +
                '}';
    }
}

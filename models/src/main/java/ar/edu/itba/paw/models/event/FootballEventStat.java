package ar.edu.itba.paw.models.event;

import java.util.UUID;

public class FootballEventStat extends EventStat {

    private int goals;
    private int assists;

    private String cardStatus;
    private int minutesPlayed;


    public FootballEventStat(long evId, UUID uId, int goals, int assists, int team, String cardStatus, int minutesPlayed) {

        super(evId, uId, team);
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
                "ev_id=" + super.getEvId() +
                ", u_id=" + super.getuId() +
                ", goals=" + goals +
                ", assists=" + assists +
                ", team=" + super.getTeam() +
                ", card_status='" + cardStatus + '\'' +
                ", minutes_played=" + minutesPlayed +
                '}';
    }
}

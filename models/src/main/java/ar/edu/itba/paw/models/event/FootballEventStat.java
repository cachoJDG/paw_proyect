package ar.edu.itba.paw.models.event;

import java.util.UUID;

public class FootballEventStat extends EventStat {

    private final int goals;
    private final int assists;

    private final String cardStatus;
    private final int minutesPlayed;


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
    public int getAssists() {
        return assists;
    }
    public String getCardStatus() {
        return cardStatus;
    }
    public int getMinutesPlayed() {
        return minutesPlayed;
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

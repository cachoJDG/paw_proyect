package ar.edu.itba.paw.models.session;

import java.util.UUID;

public class SessionFootballStats extends SessionStats{
    private final long goals;
    private final long assists;
    private final long minutesPlayed;
    private final int yellowCards;
    private final int redCards;

    public SessionFootballStats(long goals, long assists, long minutesPlayed, int yellowCards, int redCards,
                                long sId, UUID uId, int wins, int defeats, double winrate, int participations) {
        super(sId, uId, wins, defeats, winrate, participations);
        this.goals = goals;
        this.assists = assists;
        this.minutesPlayed = minutesPlayed;
        this.yellowCards = yellowCards;
        this.redCards = redCards;
    }

    @Override
    public String toString() {
        return super.toString() +"SessionFootballStats{" +
                "goals=" + goals +
                ", assists=" + assists +
                ", minutes_played=" + minutesPlayed +
                ", yellow_cards=" + yellowCards +
                ", red_cards=" + redCards +
                '}';
    }

    public double getSkillScore() {
        return getWinrate() * 0.8 +
                goals * 0.1 +
                assists * 0.05 -
                yellowCards * 0.5 -
                redCards * 1.5;
    }


    public long getGoals() {
        return goals;
    }

    public long getAssists() {
        return assists;
    }

    public long getMinutesPlayed() {
        return minutesPlayed;
    }

    public int getYellowCards() {
        return yellowCards;
    }

    public int getRedCards() {
        return redCards;
    }

}

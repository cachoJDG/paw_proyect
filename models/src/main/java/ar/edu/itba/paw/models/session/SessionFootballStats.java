package ar.edu.itba.paw.models.session;

import java.util.UUID;

public class SessionFootballStats extends SessionStats{
    private long goals;
    private long assists;
    private long minutes_played;
    private int yellow_cards;
    private int red_cards;

    public SessionFootballStats(long goals, long assists, long minutes_played, int yellow_cards, int red_cards,
                                long s_id, UUID u_id, int wins, int defeats, double winrate, int participations) {
        super(s_id, u_id, wins, defeats, winrate, participations);
        this.goals = goals;
        this.assists = assists;
        this.minutes_played = minutes_played;
        this.yellow_cards = yellow_cards;
        this.red_cards = red_cards;
    }

    @Override
    public String toString() {
        return super.toString() +"SessionFootballStats{" +
                "goals=" + goals +
                ", assists=" + assists +
                ", minutes_played=" + minutes_played +
                ", yellow_cards=" + yellow_cards +
                ", red_cards=" + red_cards +
                '}';
    }

    public double getSkillScore() {
        return getWinrate() * 0.8 +
                goals * 0.1 +
                assists * 0.05 -
                yellow_cards * 0.5 -
                red_cards * 1.5;
    }


    public long getGoals() {
        return goals;
    }

    public void setGoals(long goals) {
        this.goals = goals;
    }

    public long getAssists() {
        return assists;
    }

    public void setAssists(long assists) {
        this.assists = assists;
    }

    public long getMinutes_played() {
        return minutes_played;
    }

    public void setMinutes_played(long minutes_played) {
        this.minutes_played = minutes_played;
    }

    public int getYellow_cards() {
        return yellow_cards;
    }

    public void setYellow_cards(int yellow_cards) {
        this.yellow_cards = yellow_cards;
    }

    public int getRed_cards() {
        return red_cards;
    }

    public void setRed_cards(int red_cards) {
        this.red_cards = red_cards;
    }
}

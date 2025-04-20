package ar.edu.itba.paw.models;

import java.util.Objects;
import java.util.UUID;

public class SessionStats {
    private long s_id;
    private UUID u_id;
    private long goals;
    private long assists;
    private long minutes_played;
    private int yellow_cards;
    private int red_cards;
    private int wins;
    private int defeats;
    private double winrate;
    private int participations;


    public long getS_id() {
        return s_id;
    }

    public void setS_id(long s_id) {
        this.s_id = s_id;
    }

    public UUID getU_id() {
        return u_id;
    }

    public void setU_id(UUID u_id) {
        this.u_id = u_id;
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

    public int getWins() {
        return wins;
    }

    public void setWins(int wins) {
        this.wins = wins;
    }

    public int getDefeats() {
        return defeats;
    }

    public void setDefeats(int defeats) {
        this.defeats = defeats;
    }

    public double getWinrate() {
        return winrate;
    }

    public void setWinrate(double winrate) {
        this.winrate = winrate;
    }

    public int getParticipations() {
        return participations;
    }

    public void setParticipations(int participations) {
        this.participations = participations;
    }

    @Override
    public String toString() {
        return "SessionStats{" +
                "s_id=" + s_id +
                ", u_id=" + u_id +
                ", goals=" + goals +
                ", assists=" + assists +
                ", minutes_played=" + minutes_played +
                ", yellow_cards=" + yellow_cards +
                ", red_cards=" + red_cards +
                ", wins=" + wins +
                ", defeats=" + defeats +
                ", winrate=" + winrate +
                ", participations=" + participations +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SessionStats that)) return false;

        if(this.s_id != that.s_id) return false;
        return this.u_id.equals(that.u_id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(u_id,s_id);
    }
}

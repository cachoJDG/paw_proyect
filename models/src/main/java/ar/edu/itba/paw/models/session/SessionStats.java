package ar.edu.itba.paw.models.session;

import java.util.Objects;
import java.util.UUID;

public class SessionStats {
    private long s_id;
    private UUID u_id;
    private int wins;
    private int defeats;
    private double winrate;
    private int participations;

    public SessionStats(long s_id, UUID u_id, int wins, int defeats, double winrate, int participations) {
        this.s_id = s_id;
        this.u_id = u_id;
        this.wins = wins;
        this.defeats = defeats;
        this.winrate = winrate;
        this.participations = participations;
    }

    public SessionStats() {

    }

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

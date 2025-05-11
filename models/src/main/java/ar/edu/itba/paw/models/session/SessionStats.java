package ar.edu.itba.paw.models.session;

import java.util.Objects;
import java.util.UUID;

public class SessionStats {
    private long sId;
    private UUID uId;
    private int wins;
    private int defeats;
    private double winrate;
    private int participations;

    public SessionStats(long sId, UUID uId, int wins, int defeats, double winrate, int participations) {
        this.sId = sId;
        this.uId = uId;
        this.wins = wins;
        this.defeats = defeats;
        this.winrate = winrate;
        this.participations = participations;
    }

    public SessionStats() {

    }

    public long getsId() {
        return sId;
    }

    public void setsId(long sId) {
        this.sId = sId;
    }

    public UUID getuId() {
        return uId;
    }

    public void setuId(UUID uId) {
        this.uId = uId;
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
                "s_id=" + sId +
                ", u_id=" + uId +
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

        if(this.sId != that.sId) return false;
        return this.uId.equals(that.uId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uId, sId);
    }
}

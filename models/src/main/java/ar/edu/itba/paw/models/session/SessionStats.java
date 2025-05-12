package ar.edu.itba.paw.models.session;

import java.util.Objects;
import java.util.UUID;

public class SessionStats {
    private final long sId;
    private final UUID uId;
    private final int wins;
    private final int defeats;
    private final double winrate;
    private final int participations;

    public SessionStats(long sId, UUID uId, int wins, int defeats, double winrate, int participations) {
        this.sId = sId;
        this.uId = uId;
        this.wins = wins;
        this.defeats = defeats;
        this.winrate = winrate;
        this.participations = participations;
    }



    public long getsId() {
        return sId;
    }


    public UUID getuId() {
        return uId;
    }

    public int getWins() {
        return wins;
    }

    public int getDefeats() {
        return defeats;
    }

    public double getWinrate() {
        return winrate;
    }

    public int getParticipations() {
        return participations;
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

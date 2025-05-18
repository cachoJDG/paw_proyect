package ar.edu.itba.paw.models.profile;

import ar.edu.itba.paw.models.User;

import javax.persistence.*;
import java.util.Objects;
import java.util.UUID;

@MappedSuperclass
public class ProfileStats {


    @JoinColumn(name = "u_id",insertable = false, updatable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User user;

    @Id
    private UUID userId;

    @Column(name = "total_matches")
    private  int totalMatches;

    @Column(name = "win_rate")
    private  float winRate;

    @Column(name = "wins")
    private  int wins;
    @Column(name = "defeats")
    private  int losses;

    public ProfileStats(int totalMatches, float winRate, int wins, int losses) {
        this.totalMatches = totalMatches;
        this.winRate = winRate;
        this.wins = wins;
        this.losses = losses;
    }
    ProfileStats() {}

    public int getWins() {
        return wins;
    }

    public int getLosses() {
        return losses;
    }

    public int getTotalMatches() {
        return totalMatches;
    }


    public float getWinRate() {
        return winRate;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public void setTotalMatches(int totalMatches) {
        this.totalMatches = totalMatches;
    }

    public void setWinRate(float winRate) {
        this.winRate = winRate;
    }

    public void setWins(int wins) {
        this.wins = wins;
    }

    public void setLosses(int losses) {
        this.losses = losses;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ProfileStats that)) return false;
        return Objects.equals(getUserId(), that.getUserId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getUserId());
    }
}

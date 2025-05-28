package ar.edu.itba.paw.models.profile;

import ar.edu.itba.paw.models.User;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Objects;

/// TODO PODEMOS USAR ENTYTY E INHERITANCE COMO EVNET STAT
@MappedSuperclass //Se
/// DESDE CUANDO ES SERIALIZABLE???
public abstract class ProfileStats  implements Serializable {


    @JoinColumn(name = "u_id",insertable = false, updatable = false, foreignKey = @ForeignKey(name = "none"))
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @Id
    private User user;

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

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ProfileStats that)) return false;
        return Objects.equals(getUser(), that.getUser());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getUser());
    }
}
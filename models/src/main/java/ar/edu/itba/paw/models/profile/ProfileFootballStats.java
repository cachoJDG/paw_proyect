package ar.edu.itba.paw.models.profile;

import javax.persistence.Column;
import javax.persistence.Entity;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Subselect;
import org.hibernate.annotations.Synchronize;

@Immutable
@Entity
@Subselect("SELECT * FROM user_futbol_stats")
@Synchronize({"event_futbol_stats", "event_sport"})
public class ProfileFootballStats extends ProfileStats {

    @Column(name = "goals", updatable = false)
    private int goals;

    @Column(name = "assists", updatable = false)
    private int assists;

    @Column(name = "yellow_cards", updatable = false)
    private int yellowCards;

    @Column(name = "red_cards", updatable = false)
    private int redCards;

    @Column(name = "minutes_played", updatable = false)
    private int minutesPlayed;

    protected ProfileFootballStats() {
    }

    public ProfileFootballStats(int totalMatches,
                                float winRate,
                                int wins,
                                int losses,
                                int goals,
                                int assists,
                                int yellowCards,
                                int redCards,
                                int minutesPlayed) {
        super(totalMatches, winRate, wins, losses);
        this.goals = goals;
        this.assists = assists;
        this.yellowCards = yellowCards;
        this.redCards = redCards;
        this.minutesPlayed = minutesPlayed;
    }

    public int getGoals() {
        return goals;
    }

    public int getAssists() {
        return assists;
    }

    public int getYellowCards() {
        return yellowCards;
    }

    public int getRedCards() {
        return redCards;
    }

    public int getMinutesPlayed() {
        return minutesPlayed;
    }
}

package ar.edu.itba.paw.models.session;

import javax.persistence.Column;
import javax.persistence.Entity;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Subselect;
import org.hibernate.annotations.Synchronize;

import ar.edu.itba.paw.models.User;

@Entity
@Immutable
@Subselect(
        "SELECT es.s_id AS s_id, eft.u_id AS u_id, " +
                "SUM(eft.goals) AS goals, SUM(eft.assists) AS assists, " +
                "SUM(eft.minutes_played) AS minutes_played, " +
                "SUM(CASE WHEN eft.card_status = 'yellow' THEN 1 ELSE 0 END) AS yellow_cards, " +
                "SUM(CASE WHEN eft.card_status = 'red' THEN 1 ELSE 0 END) AS red_cards, " +
                "COUNT(CASE WHEN eft.team != 0 THEN 1 ELSE 0 END) AS participations, " +
                "SUM(CASE WHEN eft.team = es.win_team AND es.win_team != 0 THEN 1 ELSE 0 END) AS wins, " +
                "SUM(CASE WHEN eft.team <> es.win_team AND es.win_team != 0 THEN 1 ELSE 0 END) AS defeats, " +
                "ROUND(CASE WHEN COUNT(*) = 0 THEN 0 ELSE 100.0 * SUM(CASE WHEN eft.team = es.win_team AND es.win_team != 0 THEN 1 ELSE 0 END) / COUNT(*) END, 2) AS winrate " +
                "FROM event_futbol_stats eft JOIN event_sport es ON eft.ev_id = es.ev_id " +
                "WHERE es.finished = true AND eft.team != 0 " +
                "GROUP BY es.s_id, eft.u_id"
)
@Synchronize({"event_futbol_stats", "event_sport"})
public class SessionFootballStats extends SessionStats {

    @Column(name = "goals", updatable = false)
    private long goals;

    @Column(name = "assists", updatable = false)
    private long assists;

    @Column(name = "minutes_played", updatable = false)
    private long minutesPlayed;

    @Column(name = "yellow_cards", updatable = false)
    private int yellowCards;

    @Column(name = "red_cards", updatable = false)
    private int redCards;

    protected SessionFootballStats() { }

    public SessionFootballStats(Session sId,
                                User uId,
                                int wins,
                                int defeats,
                                double winrate,
                                int participations,
                                long goals,
                                long assists,
                                long minutesPlayed,
                                int yellowCards,
                                int redCards) {
        super(sId, uId, wins, defeats, winrate, participations);
        this.goals = goals;
        this.assists = assists;
        this.minutesPlayed = minutesPlayed;
        this.yellowCards = yellowCards;
        this.redCards = redCards;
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

    public double getSkillScore() {
        return getWinrate() * 0.8 +
                goals * 0.1 +
                assists * 0.05 -
                yellowCards * 0.5 -
                redCards * 1.5;
    }
}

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
        "SELECT es.s_id AS s_id, ets.u_id AS u_id, " +
                "SUM(COALESCE(ets.set_1_games_won,0) + COALESCE(ets.set_2_games_won,0) + " +
                "COALESCE(ets.set_3_games_won,0) + COALESCE(ets.set_4_games_won,0) + " +
                "COALESCE(ets.set_5_games_won,0)) AS games_won, " +
                "SUM(COALESCE(opp.set_1_games_won,0) + COALESCE(opp.set_2_games_won,0) + " +
                "COALESCE(opp.set_3_games_won,0) + COALESCE(opp.set_4_games_won,0) + " +
                "COALESCE(opp.set_5_games_won,0)) AS games_lost, " +
                "SUM((COALESCE(ets.set_1_games_won,-1) > COALESCE(opp.set_1_games_won,-1))::int + " +
                "(COALESCE(ets.set_2_games_won,-1) > COALESCE(opp.set_2_games_won,-1))::int + " +
                "(COALESCE(ets.set_3_games_won,-1) > COALESCE(opp.set_3_games_won,-1))::int + " +
                "(COALESCE(ets.set_4_games_won,-1) > COALESCE(opp.set_4_games_won,-1))::int + " +
                "(COALESCE(ets.set_5_games_won,-1) > COALESCE(opp.set_5_games_won,-1))::int) AS sets_won, " +
                "SUM((COALESCE(opp.set_1_games_won,-1) > COALESCE(ets.set_1_games_won,-1))::int + " +
                "(COALESCE(opp.set_2_games_won,-1) > COALESCE(ets.set_2_games_won,-1))::int + " +
                "(COALESCE(opp.set_3_games_won,-1) > COALESCE(ets.set_3_games_won,-1))::int + " +
                "(COALESCE(opp.set_4_games_won,-1) > COALESCE(ets.set_4_games_won,-1))::int + " +
                "(COALESCE(opp.set_5_games_won,-1) > COALESCE(ets.set_5_games_won,-1))::int) AS sets_lost, " +
                "SUM(ets.aces) AS aces, " +
                "SUM(ets.double_faults) AS double_faults, " +
                "COUNT(CASE WHEN ets.team != 0 THEN 1 ELSE 0 END) AS participations, " +
                "SUM(CASE WHEN ets.team = es.win_team AND es.win_team != 0 THEN 1 ELSE 0 END) AS wins, " +
                "SUM(CASE WHEN ets.team <> es.win_team AND es.win_team != 0 THEN 1 ELSE 0 END) AS defeats, " +
                "ROUND(CASE WHEN COUNT(*) = 0 THEN 0 ELSE 100.0 * SUM(CASE WHEN ets.team = es.win_team AND es.win_team != 0 THEN 1 ELSE 0 END) / COUNT(*) END,2) AS winrate " +
                "FROM event_tennis_stats ets " +
                "JOIN event_sport es ON ets.ev_id = es.ev_id " +
                "JOIN event_tennis_stats opp ON ets.ev_id = opp.ev_id AND ets.u_id <> opp.u_id " +
                "WHERE es.finished = true AND ets.team != 0 " +
                "GROUP BY es.s_id, ets.u_id"
)
@Synchronize({"event_tennis_stats", "event_sport"})
public class SessionTennisStats extends SessionStats {

    @Column(name = "games_won", updatable = false)
    private int gamesWon;

    @Column(name = "games_lost", updatable = false)
    private int gamesLost;

    @Column(name = "sets_won", updatable = false)
    private int setsWon;

    @Column(name = "sets_lost", updatable = false)
    private int setsLost;

    @Column(name = "aces", updatable = false)
    private int aces;

    @Column(name = "double_faults", updatable = false)
    private int doubleFaults;

    protected SessionTennisStats() { }

    public SessionTennisStats(Session sId,
                              User uId,
                              int wins,
                              int defeats,
                              double winrate,
                              int participations,
                              int gamesWon,
                              int gamesLost,
                              int setsWon,
                              int setsLost,
                              int aces,
                              int doubleFaults) {
        super(sId, uId, wins, defeats, winrate, participations);
        this.gamesWon = gamesWon;
        this.gamesLost = gamesLost;
        this.setsWon = setsWon;
        this.setsLost = setsLost;
        this.aces = aces;
        this.doubleFaults = doubleFaults;
    }

    public int getGamesWon() {
        return gamesWon;
    }

    public int getGamesLost() {
        return gamesLost;
    }

    public int getSetsWon() {
        return setsWon;
    }

    public int getSetsLost() {
        return setsLost;
    }

    public int getAces() {
        return aces;
    }

    public int getDoubleFaults() {
        return doubleFaults;
    }

    public double getSkillScore() {
        return getWinrate() * 0.8 +
                gamesWon * 0.1 -
                gamesLost * 0.05 +
                setsWon * 0.05 -
                setsLost * 0.1 +
                aces * 0.02 -
                doubleFaults * 0.1;
    }
}

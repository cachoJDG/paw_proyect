package ar.edu.itba.paw.webapp.dto.sessions;

import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.session.SessionFootballStats;
import ar.edu.itba.paw.models.session.SessionStats;
import ar.edu.itba.paw.models.session.SessionTennisStats;

public abstract class SessionStatDetailDto {
    private int totalMatches;
    private int wins;
    private int losses;
    private double winRate;

    public static SessionStatDetailDto fromSessionStat(final SessionStats sessionStats, Sports sport) {
        if (sessionStats == null) return null;

        final SessionStatDetailDto dto;

        if (sport == Sports.FOOTBALL) {
            dto = SessionFootballStatDetailDto.fromFootballSessionStat((SessionFootballStats) sessionStats);
        }
        else{
            dto = SessionTennisStatDetailDto.fromTennisSessionStat((SessionTennisStats) sessionStats);
        }

        dto.totalMatches = sessionStats.getParticipations();
        dto.wins = sessionStats.getWins();
        dto.losses = sessionStats.getDefeats();
        dto.winRate = sessionStats.getWinrate();

        return dto;
    }

    public int getTotalMatches() {
        return totalMatches;
    }

    public void setTotalMatches(int totalMatches) {
        this.totalMatches = totalMatches;
    }

    public int getWins() {
        return wins;
    }

    public void setWins(int wins) {
        this.wins = wins;
    }

    public int getLosses() {
        return losses;
    }

    public void setLosses(int losses) {
        this.losses = losses;
    }

    public double getWinRate() {
        return winRate;
    }

    public void setWinRate(double winRate) {
        this.winRate = winRate;
    }
}

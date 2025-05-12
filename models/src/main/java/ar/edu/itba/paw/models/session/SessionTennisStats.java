package ar.edu.itba.paw.models.session;

import java.util.UUID;

public class SessionTennisStats extends SessionStats {

    private final int gamesWon;
    private final int setsWon;
    private final int gamesLost;
    private final int setsLost;
    private final int aces;
    private final int doubleFaults;

    public SessionTennisStats(int gamesWon,int gamesLost,int setsWon, int setsLost, int aces, int doubleFaults,
            long sId, UUID uId, int wins, int defeats, double winrate, int participations) {
        super(sId, uId, wins, defeats, winrate, participations);
        this.gamesWon = gamesWon;
        this.gamesLost = gamesLost;
        this.setsWon = setsWon;
        this.setsLost = setsLost;
        this.aces = aces;
        this.doubleFaults = doubleFaults;
    }

    @Override
    public String toString() {
        return super.toString() + "SessionTennisStats{" +
                "gamesWon=" + gamesWon +
                ", setsWon=" + setsWon +
                ", gamesLost=" + gamesLost +
                ", setsLost=" + setsLost +
                ", aces=" + aces +
                ", doubleFaults=" + doubleFaults +
                '}';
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


}

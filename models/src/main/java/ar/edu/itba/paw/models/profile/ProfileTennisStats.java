package ar.edu.itba.paw.models.profile;

public class ProfileTennisStats extends ProfileStats {
    private final int aces;
    private final int doubleFaults;
    private final int gamesWon;
    private final int gamesLost;
    private final int setsWon;
    private final int setsLost;


    public ProfileTennisStats(int totalMatches, float winRate, int wins, int losses, int aces, int doubleFaults, int gamesWon, int gamesLost, int setsWon, int setsLost) {
        super(totalMatches, winRate, wins, losses);
        this.aces = aces;
        this.doubleFaults = doubleFaults;
        this.gamesWon = gamesWon;
        this.gamesLost = gamesLost;
        this.setsWon = setsWon;
        this.setsLost = setsLost;
    }

    public int getAces() {
        return aces;
    }
    public int getDoubleFaults() {
        return doubleFaults;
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

}

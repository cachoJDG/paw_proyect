package ar.edu.itba.paw.models.profile;

public class ProfileStats {

    private final int totalMatches;
    private final float winRate;
    private final int wins;
    private final int losses;

    public ProfileStats(int totalMatches, float winRate, int wins, int losses) {
        this.totalMatches = totalMatches;
        this.winRate = winRate;
        this.wins = wins;
        this.losses = losses;
    }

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






}

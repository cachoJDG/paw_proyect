package ar.edu.itba.paw.models.profile;

public class ProfileStats {

    private final int totalMatches;
    private final float winRate;

    public ProfileStats(int totalMatches, float winRate) {
        this.totalMatches = totalMatches;
        this.winRate = winRate;
    }

    public int getTotalMatches() {
        return totalMatches;
    }


    public float getWinRate() {
        return winRate;
    }






}

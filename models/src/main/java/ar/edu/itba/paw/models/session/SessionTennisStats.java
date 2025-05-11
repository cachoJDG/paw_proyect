package ar.edu.itba.paw.models.session;

import java.util.UUID;

public class SessionTennisStats extends SessionStats {

//    private int set1GamesWon;
//    private int set2GamesWon;
//    private int set3GamesWon;
//    private int set4GamesWon;
//    private int set5GamesWon;
    private int gamesWon;
    private int setsWon;
    private int gamesLost;
    private int setsLost;
    private int aces;
    private int doubleFaults;

    public SessionTennisStats(int gamesWon,int gamesLost,int setsWon, int setsLost, int aces, int doubleFaults,
            long s_id, UUID u_id, int wins, int defeats, double winrate, int participations) {
        super(s_id, u_id, wins, defeats, winrate, participations);
//        this.set1GamesWon = set1GamesWon;
//        this.set2GamesWon = set2GamesWon;
//        this.set3GamesWon = set3GamesWon;
//        this.set4GamesWon = set4GamesWon;
//        this.set5GamesWon = set5GamesWon;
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

    //    public int getSet1GamesWon() {
//        return set1GamesWon;
//    }
//
//    public void setSet1GamesWon(int set1GamesWon) {
//        this.set1GamesWon = set1GamesWon;
//    }
//
//    public int getSet2GamesWon() {
//        return set2GamesWon;
//    }
//
//    public void setSet2GamesWon(int set2GamesWon) {
//        this.set2GamesWon = set2GamesWon;
//    }
//
//    public int getSet3GamesWon() {
//        return set3GamesWon;
//    }
//
//    public void setSet3GamesWon(int set3GamesWon) {
//        this.set3GamesWon = set3GamesWon;
//    }
//
//    public int getSet4GamesWon() {
//        return set4GamesWon;
//    }
//
//    public void setSet4GamesWon(int set4GamesWon) {
//        this.set4GamesWon = set4GamesWon;
//    }
//
//    public int getSet5GamesWon() {
//        return set5GamesWon;
//    }
//
//    public void setSet5GamesWon(int set5GamesWon) {
//        this.set5GamesWon = set5GamesWon;
//    }
    public int getGamesWon() {
        return gamesWon;
    }
    public void setGamesWon(int gamesWon) {
        this.gamesWon = gamesWon;
    }
    public int getGamesLost() {
        return gamesLost;
    }
    public void setGamesLost(int gamesLost) {
        this.gamesLost = gamesLost;
    }
    public int getSetsWon() {
        return setsWon;
    }
    public void setSetsWon(int setsWon) {
        this.setsWon = setsWon;
    }
    public int getSetsLost() {
        return setsLost;
    }
    public void setSetsLost(int setsLost) {
        this.setsLost = setsLost;
    }

    public int getAces() {
        return aces;
    }

    public void setAces(int aces) {
        this.aces = aces;
    }

    public int getDoubleFaults() {
        return doubleFaults;
    }

    public void setDoubleFaults(int doubleFaults) {
        this.doubleFaults = doubleFaults;
    }


}

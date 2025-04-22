package ar.edu.itba.paw.models;

import java.util.UUID;

public class SessionTennisStats extends SessionStats {

    private int set1GamesWon;
    private int set2GamesWon;
    private int set3GamesWon;
    private int set4GamesWon;
    private int set5GamesWon;
    private int aces;
    private int doubleFaults;

    public SessionTennisStats(int set1GamesWon, int set2GamesWon,int set3GamesWon,int set4GamesWon,int set5GamesWon, int aces, int doubleFaults,
            long s_id, UUID u_id, int wins, int defeats, double winrate, int participations) {
        super(s_id, u_id, wins, defeats, winrate, participations);
        this.set1GamesWon = set1GamesWon;
        this.set2GamesWon = set2GamesWon;
        this.set3GamesWon = set3GamesWon;
        this.set4GamesWon = set4GamesWon;
        this.set5GamesWon = set5GamesWon;
        this.aces = aces;
        this.doubleFaults = doubleFaults;
    }


    public int getSet1GamesWon() {
        return set1GamesWon;
    }

    public void setSet1GamesWon(int set1GamesWon) {
        this.set1GamesWon = set1GamesWon;
    }

    public int getSet2GamesWon() {
        return set2GamesWon;
    }

    public void setSet2GamesWon(int set2GamesWon) {
        this.set2GamesWon = set2GamesWon;
    }

    public int getSet3GamesWon() {
        return set3GamesWon;
    }

    public void setSet3GamesWon(int set3GamesWon) {
        this.set3GamesWon = set3GamesWon;
    }

    public int getSet4GamesWon() {
        return set4GamesWon;
    }

    public void setSet4GamesWon(int set4GamesWon) {
        this.set4GamesWon = set4GamesWon;
    }

    public int getSet5GamesWon() {
        return set5GamesWon;
    }

    public void setSet5GamesWon(int set5GamesWon) {
        this.set5GamesWon = set5GamesWon;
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

package ar.edu.itba.paw.models;

public class UserTennisStats extends UserStats {
    private int aces;
    private int doubleFaults;

    public UserTennisStats(){
        super();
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

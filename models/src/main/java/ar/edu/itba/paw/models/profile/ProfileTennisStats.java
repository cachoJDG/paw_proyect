package ar.edu.itba.paw.models.profile;

public class ProfileTennisStats extends ProfileStats {
    private int aces;
    private int doubleFaults;

    public ProfileTennisStats(){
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

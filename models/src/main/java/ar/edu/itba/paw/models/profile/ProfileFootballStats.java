package ar.edu.itba.paw.models.profile;

public class ProfileFootballStats extends ProfileStats {


    private int goals;
    private int assists;
    private int yellowCards;
    private int redCards;

    public int getGoals() {
        return goals;
    }

    public void setGoals(int goals) {
        this.goals = goals;
    }

    public int getAssists() {
        return assists;
    }

    public void setAssists(int assists) {
        this.assists = assists;
    }

}

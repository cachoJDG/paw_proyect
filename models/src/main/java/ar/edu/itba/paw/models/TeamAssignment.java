package ar.edu.itba.paw.models;

import java.util.List;

//TODO deprecated
public class TeamAssignment {

    private final List<User> team1;
    private final List<User> team2;
    private final List<User> unassigned;

    public TeamAssignment(List<User> team1,
                          List<User> team2,
                          List<User> unassigned) {
        this.team1      = team1;
        this.team2      = team2;
        this.unassigned = unassigned;
    }

    public List<User> getTeam1()      { return team1; }
    public List<User> getTeam2()      { return team2; }
    public List<User> getUnassigned() { return unassigned; }

    @Override
    public String toString() {
        return "TeamAssignment{team1=" + team1.size() +
                ", team2=" + team2.size() +
                ", unassigned=" + unassigned.size() + "}";
    }
}
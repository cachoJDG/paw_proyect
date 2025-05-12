package ar.edu.itba.paw.models;

import java.util.List;
import java.util.Map;

public class Teams {
    private final Map<Integer, List<User>> teams;

    public Teams(Map<Integer, List<User>> teams) {
        this.teams = teams;
    }

    public Map<Integer, List<User>> getTeams() {
        return teams;
    }
    public List<User> getTeam(int teamNumber) {
        return teams.get(teamNumber);
    }


}

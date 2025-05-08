package ar.edu.itba.paw.models;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TeamsByUUID {
    private final Map<Integer, List<UUID>> teams;

    public TeamsByUUID(Map<Integer, List<UUID>> teams) {
        this.teams = teams;
    }

    public Map<Integer, List<UUID>> getTeams() {
        return teams;
    }
    public List<UUID> getTeam(int teamNumber) {
        return teams.get(teamNumber);
    }
}

package ar.edu.itba.paw.models;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TeamsWithStats {
    private Map<Integer, List<UserWithStats<? extends EventStat>>> teamsWithStats;

    public TeamsWithStats(Map<Integer, List<UserWithStats<? extends EventStat>>> teamsWithStats) {
        this.teamsWithStats = teamsWithStats;
    }

    public Map<Integer, List<UserWithStats<? extends EventStat>>> getTeamsWithStats() {
        return teamsWithStats;
    }
    public List<UserWithStats<? extends EventStat>> getTeam(int teamNumber) {
        return teamsWithStats.get(teamNumber);
    }


}

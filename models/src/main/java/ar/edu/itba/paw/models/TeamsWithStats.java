package ar.edu.itba.paw.models;

import ar.edu.itba.paw.models.event.EventStat;
import ar.edu.itba.paw.models.event.UserWithEventStats;

import java.util.List;
import java.util.Map;

public class TeamsWithStats {
    private final Map<Integer, List<UserWithEventStats<? extends EventStat>>> teamsWithStats;

    public TeamsWithStats(Map<Integer, List<UserWithEventStats<? extends EventStat>>> teamsWithStats) {
        this.teamsWithStats = teamsWithStats;
    }

    public Map<Integer, List<UserWithEventStats<? extends EventStat>>> getTeamsWithStats() {
        return teamsWithStats;
    }
    public List<UserWithEventStats<? extends EventStat>> getTeam(int teamNumber) {
        return teamsWithStats.get(teamNumber);
    }


}

package ar.edu.itba.paw.models.event;

import ar.edu.itba.paw.models.TeamAssignment;

import java.util.UUID;

public class TeamAssignmentNew {

    private UUID userId;
    private int teamNumber;

    public TeamAssignmentNew() {}
    public TeamAssignmentNew(final UUID userId, final int teamNumber) {
        this.userId = userId;
        this.teamNumber = teamNumber;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public int getTeamNumber() {
        return teamNumber;
    }

    public void setTeamNumber(int teamNumber) {
        this.teamNumber = teamNumber;
    }


}

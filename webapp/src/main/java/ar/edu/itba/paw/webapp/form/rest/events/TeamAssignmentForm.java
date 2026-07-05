package ar.edu.itba.paw.webapp.form.rest.events;

import ar.edu.itba.paw.models.event.TeamAssignmentNew;

import javax.validation.constraints.NotNull;
import java.util.UUID;

public class TeamAssignmentForm {

    @NotNull(message = "{teamAssignmentForm.userId.notNull}")
    private UUID userId;

    @NotNull(message = "{teamAssignmentForm.team.notNull}")
    private Integer team;


    public TeamAssignmentForm() {
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public Integer getTeam() {
        return team;
    }

    public void setTeam(Integer team) {
        this.team = team;
    }


    public TeamAssignmentNew toTeamAssignmentNew() {
        return new TeamAssignmentNew(this.userId, this.team);
    }
}
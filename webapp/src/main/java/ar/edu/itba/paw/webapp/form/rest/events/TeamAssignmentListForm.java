package ar.edu.itba.paw.webapp.form.rest.events;



import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

public class TeamAssignmentListForm {

    @NotEmpty(message = "{teamAssignmentListForm.teamAssignments.notEmpty}")
    private List<@NotNull(message = "{teamAssignmentListForm.teamAssignments.notNull}") @Valid TeamAssignmentForm> teamAssignments;

    public TeamAssignmentListForm() {
    }

    public List<TeamAssignmentForm> getTeamAssignments() {
        return teamAssignments;
    }

}

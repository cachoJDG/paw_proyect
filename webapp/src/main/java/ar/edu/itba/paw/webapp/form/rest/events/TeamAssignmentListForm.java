package ar.edu.itba.paw.webapp.form.rest.events;



import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

public class TeamAssignmentListForm {

    @NotEmpty
    private List<@NotNull @Valid TeamAssignmentForm> teamAssignments;

    public TeamAssignmentListForm() {
    }

    public List<TeamAssignmentForm> getTeamAssignments() {
        return teamAssignments;
    }

}

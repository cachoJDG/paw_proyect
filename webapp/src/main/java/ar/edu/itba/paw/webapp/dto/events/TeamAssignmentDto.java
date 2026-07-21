package ar.edu.itba.paw.webapp.dto.events;

import ar.edu.itba.paw.models.event.TeamAssignmentNew;
import ar.edu.itba.paw.webapp.utils.UriUtils.UserUriUtils;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;

public class TeamAssignmentDto {
    private UUID userId;
    private int team;

    private final Map<String, URI> links = new HashMap<>();

    public TeamAssignmentDto() {
    }

    public static Function<TeamAssignmentNew, TeamAssignmentDto> mapper(final UriInfo uriInfo){
        return teamAssignmentNew -> fromTeamAssignmentNew(teamAssignmentNew, uriInfo);
    }

    public static TeamAssignmentDto fromTeamAssignmentNew(final TeamAssignmentNew teamAssignment, final UriInfo uriInfo) {
        final TeamAssignmentDto teamAssignmentDto = new TeamAssignmentDto();
        if (teamAssignment == null) return teamAssignmentDto;
        teamAssignmentDto.userId = teamAssignment.getUserId();
        teamAssignmentDto.team = teamAssignment.getTeamNumber();


        if(teamAssignment.getUserId() != null){
            teamAssignmentDto.links.put("user", UserUriUtils.getUserUri(uriInfo, teamAssignment.getUserId()));
        }

        return teamAssignmentDto;
    }

     public UUID getUserId() {
        return userId;
    }
    public int getTeam() {
        return team;
    }

     public Map<String, URI> getLinks() {
        return links;
    }


    @Override
    public boolean equals(Object o) {
        if (!(o instanceof TeamAssignmentDto that)) return false;
        return getTeam() == that.getTeam() && Objects.equals(getUserId(), that.getUserId()) && Objects.equals(getLinks(), that.getLinks());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getUserId(), getTeam(), getLinks());
    }
}

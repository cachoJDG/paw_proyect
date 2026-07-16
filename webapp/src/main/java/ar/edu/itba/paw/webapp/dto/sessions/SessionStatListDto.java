package ar.edu.itba.paw.webapp.dto.sessions;

import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.session.SessionStats;
import ar.edu.itba.paw.models.session.UserWithSessionStats;


import javax.ws.rs.core.UriInfo;
import java.util.List;
import java.util.Objects;

public class SessionStatListDto {
    private Sports sports;
    private List<SessionStatBaseDto> stats;

    public SessionStatListDto() {}

    public static SessionStatListDto fromUserWithStats(final List<UserWithSessionStats<SessionStats>> usersWithStats,  final UriInfo uriInfo){
        SessionStatListDto sessionStatListDto = new SessionStatListDto();
        if (usersWithStats == null || usersWithStats.isEmpty()) {
            sessionStatListDto.stats = List.of();
            return sessionStatListDto;
        }

        sessionStatListDto.setSports(usersWithStats.getFirst().getSessionStats().getSports());
        sessionStatListDto.stats = usersWithStats.stream()
                .map(SessionStatBaseDto.mapper(uriInfo)).toList();

        return sessionStatListDto;
    }


    public Sports getSports() {
        return sports;
    }

    public void setSports(Sports sports) {
        this.sports = sports;
    }

    public List<SessionStatBaseDto> getStats() {
        return stats;
    }

    public void setStats(List<SessionStatBaseDto> stats) {
        this.stats = stats;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof SessionStatListDto that)) return false;
        return getSports() == that.getSports() && Objects.equals(getStats(), that.getStats());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getSports(), getStats());
    }
}

package ar.edu.itba.paw.webapp.dto.events;

import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.event.EventStat;
import ar.edu.itba.paw.models.event.UserWithEventStats;

import javax.ws.rs.core.UriInfo;
import java.util.List;
import java.util.Objects;

public class EventStatsListDto {

    private Sports sports;
    private List<EventStatBaseDto> team1;
    private List<EventStatBaseDto> team2;
    private List<EventStatBaseDto> unassigned;

    public EventStatsListDto() {

    }

    public static EventStatsListDto fromUserWithEventStat(final List<UserWithEventStats<? extends EventStat>> usersWithStats, final UriInfo uriInfo) {
        final EventStatsListDto eventStatsListDto = new EventStatsListDto();

        if (usersWithStats == null || usersWithStats.isEmpty()) {
            eventStatsListDto.team1 = List.of();
            eventStatsListDto.team2 = List.of();
            eventStatsListDto.unassigned = List.of();
            return eventStatsListDto;
        }

        eventStatsListDto.sports = usersWithStats.getFirst().getEventStat().getSports();

        //In the page, Event stat would refer to the statistics of a certain player
        //in a match. It also stores which team it belongs to.
        // .filter takes a predicate and only saves objects that "fulfill" the predicate.
        eventStatsListDto.team1 = usersWithStats.stream()
                .filter(stat -> stat.getEventStat().getTeam() == 1)
                .map(EventStatBaseDto.mapper(uriInfo)).toList();

        eventStatsListDto.team2 = usersWithStats.stream()
                .filter(stat -> stat.getEventStat().getTeam() == 2)
                .map(EventStatBaseDto.mapper(uriInfo)).toList();

        eventStatsListDto.unassigned = usersWithStats.stream()
                .filter(stat -> stat.getEventStat().getTeam() != 1 && stat.getEventStat().getTeam() != 2)
                .map(EventStatBaseDto.mapper(uriInfo)).toList();

        return eventStatsListDto;

    }

    public Sports getSports() {
        return sports;
    }

    public void setSports(Sports sports) {
        this.sports = sports;
    }

    public List<EventStatBaseDto> getTeam1() {
        return team1;
    }

    public List<EventStatBaseDto> getTeam2() {
        return team2;
    }

    public List<EventStatBaseDto> getUnassigned() {
        return unassigned;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof EventStatsListDto that)) return false;
        return getSports() == that.getSports() && Objects.equals(getTeam1(), that.getTeam1()) && Objects.equals(getTeam2(), that.getTeam2()) && Objects.equals(getUnassigned(), that.getUnassigned());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getSports(), getTeam1(), getTeam2(), getUnassigned());
    }
}

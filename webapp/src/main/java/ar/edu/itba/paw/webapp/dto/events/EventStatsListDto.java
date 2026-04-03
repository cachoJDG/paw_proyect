package ar.edu.itba.paw.webapp.dto.events;

import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.event.EventStat;
import ar.edu.itba.paw.models.event.UserWithEventStats;

import javax.ws.rs.core.UriInfo;
import java.util.List;
import java.util.function.Function;

public class EventStatsListDto {



    private Sports sports;
    private List<EventStatBaseDto> team1Stats;
    private List<EventStatBaseDto> team2Stats;





    public EventStatsListDto() {

    }

    public static Function<List<UserWithEventStats<? extends EventStat>>, EventStatsListDto> mapper(final UriInfo uriInfo) {
        return event -> fromUserWithEventStat(event, uriInfo);
    }

    public static EventStatsListDto fromUserWithEventStat(final List<UserWithEventStats<? extends EventStat>> usersWithStats, final UriInfo uriInfo) {
        final EventStatsListDto eventStatsListDto = new EventStatsListDto();

    }


}

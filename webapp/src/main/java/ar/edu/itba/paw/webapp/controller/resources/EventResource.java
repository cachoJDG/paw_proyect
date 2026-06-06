package ar.edu.itba.paw.webapp.controller.resources;

import ar.edu.itba.paw.interfaces.EventsService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.models.PaginatedResult;
import ar.edu.itba.paw.models.event.EventStat;
import ar.edu.itba.paw.models.event.EventsWithScore;
import ar.edu.itba.paw.models.event.TeamAssignmentNew;
import ar.edu.itba.paw.models.event.UserWithEventStats;
import ar.edu.itba.paw.webapp.auth.AccessHelper;
import ar.edu.itba.paw.webapp.auth.PawAuthUser;
import ar.edu.itba.paw.webapp.dto.events.EventDto;
import ar.edu.itba.paw.webapp.dto.events.EventStatsListDto;
import ar.edu.itba.paw.webapp.dto.events.TeamAssignmentDto;
import ar.edu.itba.paw.webapp.form.rest.common.UserIdForm;
import ar.edu.itba.paw.webapp.form.rest.events.EventFilterForm;
import ar.edu.itba.paw.webapp.form.rest.events.TeamAssignmentForm;
import ar.edu.itba.paw.webapp.form.rest.events.TeamAssignmentListForm;
import ar.edu.itba.paw.webapp.utils.CacheUtils;
import ar.edu.itba.paw.webapp.utils.MIMETypes;
import ar.edu.itba.paw.webapp.utils.PaginationUtils;
import ar.edu.itba.paw.webapp.utils.UriUtils.EventsUriUtils;
import ar.edu.itba.paw.webapp.utils.UriUtils.UserUriUtils;
import ar.edu.itba.paw.webapp.utils.Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Path(EventsUriUtils.EVENTS)
@Component
public class EventResource {

    private final EventsService eventsService;
    private final SessionService sessionService;
    private final AccessHelper accessHelper;

    @Autowired
    public EventResource(final EventsService eventsService,final SessionService sessionService, final AccessHelper accessHelper) {
        this.eventsService = eventsService;
        this.accessHelper = accessHelper;
        this.sessionService = sessionService;
    }

    @Context
    private UriInfo uriInfo;

    @Context
    SecurityContext securityContext;


    @GET
    @Produces(MIMETypes.EVENT_TYPE)
    public Response getEvents(@Valid @BeanParam EventFilterForm eventFilterForm,
                              @Context Request request) {
        //TODO add "finished", "already uploaded" and "validEvent" filters
        final PaginatedResult<EventsWithScore> result = eventsService.getFilteredEventsWithPage(
                eventFilterForm.getEventId(),
                eventFilterForm.getSessionId(),
                eventFilterForm.getJoinedBy(),
                eventFilterForm.getStartDate(),
                eventFilterForm.getEndDate(),
                eventFilterForm.getPage(),
                eventFilterForm.getPageSize()
        );

        if(result.results().isEmpty()){
            return Response.noContent().build();
        }


        final List<EventDto> dtos = result.results().stream()
                .map(EventDto.mapper(uriInfo))
                .toList();
        GenericEntity<List<EventDto>> entity = new GenericEntity<>(dtos) {
        };
        Response.ResponseBuilder builder = Response.ok(entity);
        PaginationUtils.addPagingLinks(builder, result.currentPage(), result.totalPages(), uriInfo);
        builder.header("X-Total-Count", result.totalCount());
        return builder.build();

    }

    @POST
    @Consumes(MIMETypes.EVENT_ADD_PARTICIPANT_TYPE)
    @Path("{id:\\d+}/teams")
    @PreAuthorize("@accessHelper.canJoinEvent(#eventId)")
    public Response joinEvent(
            @PathParam("id") long eventId,
            @Valid UserIdForm form
    ){
        final PawAuthUser loggedUser = Utils.getLoggedUser();
        //TODO check error message
        if(!eventsService.addUserListToEvent(eventId,form.getUIdList(),loggedUser.getU_id()))
        {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        //TODO check if uri is correct. maybe i need to return a BODY with the teams list
        return Response.created(UserUriUtils.getEventParticipants(uriInfo, eventId)).build();
    }

    @PUT
    @Consumes(MIMETypes.EVENT_SET_TEAMS_TYPE)
    @Path("{id:\\d+}/teams")
    @PreAuthorize("@accessHelper.isEventCreator(#eventId)")
    public Response setTeams(
            @PathParam("id") long eventId,
            @Valid TeamAssignmentListForm form
            ) {
        final PawAuthUser loggedUser = Utils.getLoggedUser();

        List<TeamAssignmentNew> teamsModel = new ArrayList<>();
        for (TeamAssignmentForm t : form.getTeamAssignments()) {
           teamsModel.add(new TeamAssignmentNew(t.getUserId(), t.getTeam()));
        }

        eventsService.saveTeams(eventId,teamsModel);
        return Response.noContent().build();
    }

    //TODO check if filters are required
    @GET
    @Produces(MIMETypes.EVENT_TEAMS_TYPE)
    @Path("{id:\\d+}/teams")
    @PreAuthorize("@accessHelper.canAccessEvent(#eventId)")
    public Response getTeams( @PathParam("id") long eventId,
                              @Context Request request){
        List<TeamAssignmentNew> result = eventsService.getTeams(eventId);


        final List<TeamAssignmentDto> dtos = result.stream()
                .map(TeamAssignmentDto.mapper(uriInfo))
                .toList();
        GenericEntity<List<TeamAssignmentDto>> entity = new GenericEntity<>(dtos) {
        };

        //TODO if content is not paginated, how do i return?
        Response.ResponseBuilder builder = Response.ok(entity);
        PaginationUtils.addPagingLinks(builder, 1, 1, uriInfo);
        builder.header("X-Total-Count", result.size());
        return builder.build();
    }



    @GET
    @Produces(MIMETypes.EVENT_STATS_TYPE)
    @Path("{id:\\d+}")
    @PreAuthorize("@accessHelper.canAccessEvent(#eventId)")
    //TODO: use pre authorize for this and the previous endpoint if possible
    public Response getEventStats(@PathParam("id") long eventId,
                                  @Context Request request){
        final PawAuthUser loggedUser = Utils.getLoggedUser();

        List<UserWithEventStats<? extends EventStat>> stats = eventsService.getEventStatsWithUser(eventId);

        //TODO no stats should return no content???
        if (stats.isEmpty()) {
            return Response.noContent().build();
        }

        EventStatsListDto dto = EventStatsListDto.fromUserWithEventStat(stats, uriInfo);
        EntityTag eTag = new EntityTag(Integer.toHexString(Objects.hash(dto)));

        return CacheUtils.buildResponseWithEtag(request, eTag, () -> Response.ok(dto));
    }



}

package ar.edu.itba.paw.webapp.controller.resources;

import ar.edu.itba.paw.interfaces.EventsService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.exceptions.conflict.ConflictException;
import ar.edu.itba.paw.models.PaginatedResult;
import ar.edu.itba.paw.models.event.*;
import ar.edu.itba.paw.webapp.auth.AccessHelper;
import ar.edu.itba.paw.webapp.auth.PawAuthUser;
import ar.edu.itba.paw.webapp.dto.events.EventDto;
import ar.edu.itba.paw.webapp.dto.events.EventStatsListDto;
import ar.edu.itba.paw.webapp.dto.events.TeamAssignmentDto;
import ar.edu.itba.paw.webapp.form.EventUpdateForm;
import ar.edu.itba.paw.webapp.form.EventsCreateForm;
import ar.edu.itba.paw.webapp.form.rest.common.UserIdForm;
import ar.edu.itba.paw.webapp.form.rest.events.EventFilterForm;
import ar.edu.itba.paw.webapp.form.rest.events.TeamAssignmentForm;
import ar.edu.itba.paw.webapp.form.rest.events.TeamAssignmentListForm;
import ar.edu.itba.paw.webapp.form.stats.FStatsFormList;
import ar.edu.itba.paw.webapp.form.stats.TStatsFormList;
import ar.edu.itba.paw.webapp.utils.MIMETypes;
import ar.edu.itba.paw.webapp.utils.PaginationUtils;
import ar.edu.itba.paw.webapp.utils.UriUtils.EventStatsUriUtils;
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
import java.util.stream.Collectors;


@Path(EventsUriUtils.EVENTS)
@Component
public class EventResource {

    private final EventsService eventsService;
    private final SessionService sessionService;
    private final AccessHelper accessHelper;

    private static final Integer NO_WINNERS = 0;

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
                eventFilterForm.getFinished(),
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

        eventsService.addUserListToEvent(eventId,form.getUserId(),loggedUser.getU_id());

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




    //Are we returning
    @GET
    @Produces(MIMETypes.EVENT_STATS_TYPE)
    @Path("{id:\\d+}/stats")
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
        GenericEntity<EventStatsListDto> entity = new GenericEntity<>(dto) {
        };


        Response.ResponseBuilder builder = Response.ok(entity);
//        PaginationUtils.addPagingLinks(builder, 1, 1, uriInfo);
//        builder.header("X-Total-Count", result.size());
        return builder.build();


       // return CacheUtils.buildResponseUsingEtag(request, Integer.toHexString(stats.hashCode()), () -> dto);
    }

    @POST
    @Consumes(MIMETypes.UPLOAD_FOOTBALL_STATS_TYPE)
    @Produces(MIMETypes.EVENT_STATS_TYPE)
    @Path("{id:\\d+}/stats")
    @PreAuthorize("@accessHelper.isEventCreator(#eventId)")
    public Response uploadFootballStats(@PathParam("id") long eventId,
                                      @Valid FStatsFormList stats) {
        Events e = eventsService.getEventDetails(eventId);
        final long sessionId = e.getSession().getsId();


        List<UserWithEventStats<? extends EventStat>> userWithStats = eventsService.saveFootballPlayerStats(eventId, sessionId,
                stats.getStats().stream().map(fsf -> fsf.asFootballEventStat(eventId)).collect(Collectors.toList()),
                stats.getWinTeam());


        EventStatsListDto dto = EventStatsListDto.fromUserWithEventStat(userWithStats, uriInfo);

        return Response.created(EventStatsUriUtils.getStatsUri(uriInfo,eventId))
                .entity(dto)
                .build();

    }

    @POST
    @Consumes(MIMETypes.UPLOAD_TENNIS_STATS_TYPE)
    @Produces(MIMETypes.EVENT_STATS_TYPE)
    @Path("{id:\\d+}/stats")
    @PreAuthorize("@accessHelper.isEventCreator(#eventId)")
    public Response uploadTennisStats(@PathParam("id") long eventId,
                                      @Valid TStatsFormList stats) {
        Events e = eventsService.getEventDetails(eventId);
        final long sessionId = e.getSession().getsId();



        List<UserWithEventStats<? extends EventStat>> userWithStats = eventsService.saveTennisPlayerStats(eventId, sessionId,
                stats.getStats().stream().map(tsf -> tsf.asTennisEventStat(eventId)).collect(Collectors.toList()),
                stats.getWinTeam());


        EventStatsListDto dto = EventStatsListDto.fromUserWithEventStat(userWithStats, uriInfo);

        return Response.created(EventStatsUriUtils.getStatsUri(uriInfo,eventId))
                .entity(dto)
                .build();

    }


    @GET
    @Produces(MIMETypes.EVENT_DETAILS_TYPE)
    @Path("{id:\\d+}")
    @PreAuthorize("@accessHelper.canAccessEvent(#eventId)")
    public Response getEventById(@PathParam("id") long eventId) {
        Events e = eventsService.getEventDetails(eventId);
        final EventScore score = eventsService.getEventScore(eventId, e.getSession().getsId());
        final EventDto dto = EventDto.fromEventWithScore(new EventsWithScore(e, score, e.getSession().getSport()), uriInfo);
        return Response.ok(dto).build();
    }


    @PATCH
    @Consumes(MIMETypes.EVENT_UPDATE_TYPE)
    @Produces(MIMETypes.EVENT_DETAILS_TYPE)
    @Path("{id:\\d+}")
    @PreAuthorize("@accessHelper.isEventCreator(#eventId)")
    public Response updateEvent(@PathParam("id") long eventId,
                                @Valid EventUpdateForm form) {




        Events e = eventsService.editEvent(
                eventId,
                form.getScheduledAt(),
                form.getLocation(),
                form.getMaxParticipants(),
                form.isHasFinished());

        final EventDto dto = EventDto.fromEvent(e, uriInfo);
        return Response.ok(dto).build();
    }

    @PUT
    @Produces(MIMETypes.EVENT_DETAILS_TYPE)
    @Path("{id:\\d+}/completion")
    @PreAuthorize("@accessHelper.isEventCreator(#eventId)")
    public Response finishEvent(@PathParam("id") long eventId) {
        Events event = eventsService.getEventDetails(eventId);
        boolean finished = eventsService.finishEvent(event.getSession().getsId(), eventId);

        if (!finished) {
            throw new ConflictException("event.invalid");
        }

        Events updatedEvent = eventsService.getEventDetails(eventId);
        final EventScore score = eventsService.getEventScore(eventId, updatedEvent.getSession().getsId());
        final EventDto dto = EventDto.fromEventWithScore(new EventsWithScore(updatedEvent, score, updatedEvent.getSession().getSport()), uriInfo);
        return Response.ok(dto).build();
    }

    @POST
    @Consumes(MIMETypes.EVENT_CREATE_TYPE)
    @Produces(MIMETypes.EVENT_TYPE)
    public Response createEvent(
                                @Valid EventsCreateForm form) {
        final PawAuthUser loggedUser = Utils.getLoggedUser();

        Events e = eventsService.createEvents(form.getSessionId(), loggedUser.getU_id(), form.getScheduledAt(), form.getLocation(), form.getMaxParticipants(),
                NO_WINNERS);

        final EventDto eventDto = EventDto.fromEvent(e, uriInfo);
        return Response.created(EventsUriUtils.getEventUri(uriInfo,e.getEvId()))
                .entity(eventDto)
                .build();
    }

    @DELETE
    @Path("{id:\\d+}")
    @PreAuthorize("@accessHelper.isEventCreator(#eventId)")
    public Response deleteEvent(@PathParam("id") long eventId) {
        eventsService.cancelEvent(eventId);
        return Response.noContent().build();
    }



}

package ar.edu.itba.paw.webapp.controller.resources;

import ar.edu.itba.paw.interfaces.EventsService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.models.PaginatedResult;
import ar.edu.itba.paw.models.event.EventStat;
import ar.edu.itba.paw.models.event.EventsWithScore;
import ar.edu.itba.paw.models.event.UserWithEventStats;
import ar.edu.itba.paw.webapp.auth.AccessHelper;
import ar.edu.itba.paw.webapp.auth.PawAuthUser;
import ar.edu.itba.paw.webapp.dto.events.EventDto;
import ar.edu.itba.paw.webapp.dto.events.EventStatsListDto;
import ar.edu.itba.paw.webapp.form.rest.common.UserIdForm;
import ar.edu.itba.paw.webapp.form.rest.events.EventFilterForm;
import ar.edu.itba.paw.webapp.utils.CacheUtils;
import ar.edu.itba.paw.webapp.utils.MIMETypes;
import ar.edu.itba.paw.webapp.utils.PaginationUtils;
import ar.edu.itba.paw.webapp.utils.UriUtils.EventsUriUtils;
import ar.edu.itba.paw.webapp.utils.UriUtils.UserUriUtils;
import ar.edu.itba.paw.webapp.utils.Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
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
    @Path("{id:\\d+}/participants")
    public Response joinEvent(
            @PathParam("id") long eventId,
            @Valid UserIdForm form
    ){
        final PawAuthUser loggedUser = Utils.getLoggedUser();
        //TODO check error message
        if(!form.getUserId().equals(loggedUser.getU_id())){
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        if(!accessHelper.canAccessEvent(eventId)){
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        eventsService.addUserToEvent(eventId, loggedUser.getU_id());
        return Response.created(UserUriUtils.getEventParticipants(uriInfo, eventId)).build();
    }

    @GET
    @Produces(MIMETypes.EVENT_STATS_TYPE)
    @Path("{id:\\d+}")
    //TODO: use pre authorize for this and the previous endpoint if possible
    public Response getEventStats(@PathParam("id") long eventId,
                                  @Context Request request){
        final PawAuthUser loggedUser = Utils.getLoggedUser();
        if(!accessHelper.canAccessEvent(eventId)){
            return Response.status(Response.Status.FORBIDDEN).build();
        }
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

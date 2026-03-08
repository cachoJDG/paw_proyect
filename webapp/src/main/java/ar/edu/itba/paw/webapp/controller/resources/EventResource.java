package ar.edu.itba.paw.webapp.controller.resources;

import ar.edu.itba.paw.interfaces.EventsService;
import ar.edu.itba.paw.models.PaginatedResult;
import ar.edu.itba.paw.models.event.Events;
import ar.edu.itba.paw.models.event.EventsWithScore;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.webapp.auth.AccessHelper;
import ar.edu.itba.paw.webapp.dto.events.EventDto;
import ar.edu.itba.paw.webapp.dto.users.UserDto;
import ar.edu.itba.paw.webapp.form.rest.events.EventFilterForm;
import ar.edu.itba.paw.webapp.utils.MIMETypes;
import ar.edu.itba.paw.webapp.utils.PaginationUtils;
import ar.edu.itba.paw.webapp.utils.UriUtils.EventsUriUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.ws.rs.BeanParam;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.*;
import java.util.List;

@Path(EventsUriUtils.EVENTS)
@Component
public class EventResource {

    private final EventsService eventsService;
    private final AccessHelper accessHelper;

    @Autowired
    public EventResource(final EventsService eventsService, final AccessHelper accessHelper) {
        this.eventsService = eventsService;
        this.accessHelper = accessHelper;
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

    //TODO para unirte, hacer POST a /event/id/participants
    //TODO para irte, hacer DELETE a /event/id/participants/userId

}

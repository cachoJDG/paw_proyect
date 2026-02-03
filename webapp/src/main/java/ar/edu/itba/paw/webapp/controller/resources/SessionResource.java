package ar.edu.itba.paw.webapp.controller.resources;

import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.webapp.dto.SessionDto;
import ar.edu.itba.paw.webapp.utils.PaginationUtils;
import ar.edu.itba.paw.webapp.utils.UriUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.util.List;
import java.util.stream.Collectors;

@Path(UriUtils.SESSIONS)
@Component
public class SessionResource {

    private final SessionService sessionService;

    @Autowired
    public SessionResource(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @Context
    private UriInfo uriInfo;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getSessions(
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("pageSize") @DefaultValue("10") int pageSize
    ) {
        final List<Session> sessions = sessionService.getFilteredSessions(
                null,  // location
                null,  // groupName
                null,  // startDate
                null,  // endDate
                null,  // loggedUserId (Anonimo por ahora)
                false, // joinedGroup
                false, // myGroup
                false, // isPrivate
                false, // withFriends
                null,  // sport
                page,
                pageSize
        );

        //TODO: Hacer una clase que ya tenga el page info y la lista de dtos para no separar la lógica

        long totalCount = sessionService.countFilteredSessions(
                null,  // location
                null,  // groupName
                null,  // startDate
                null,  // endDate
                null,  // loggedUserId (Anonimo por ahora)
                false, // joinedGroup
                false, // myGroup
                false, // isPrivate
                null,   // sport
                false  // withFriends
        );

        int totalPages = (int) Math.ceil((double) totalCount / pageSize);

        if (sessions.isEmpty()) {
            return Response.noContent().build();
        }

        // Mapeamos de Entidad -> DTO con HATEOAS
        final List<SessionDto> dtos = sessions.stream()
                .map(SessionDto.mapper(uriInfo))
                .collect(Collectors.toList());

        GenericEntity<List<SessionDto>> entity = new GenericEntity<>(dtos) {
        };
        Response.ResponseBuilder builder = Response.ok(entity);

        PaginationUtils.addPagingLinks(builder, page, totalPages, uriInfo);

        return builder.build();

    }
}
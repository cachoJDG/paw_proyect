package ar.edu.itba.paw.webapp.controller.resources;

import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.webapp.dto.SessionDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.util.List;
import java.util.stream.Collectors;

@Path("/api/sessions")
@Component
public class SessionResource {

    @Autowired
    private SessionService sessionService;

    @Context
    private UriInfo uriInfo;

    // 1. OBTENER LISTADO (Paginado)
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

        // Si la lista está vacía, 204 No Content es una respuesta válida y performante
        if (sessions.isEmpty()) {
            return Response.noContent().build();
        }

        // Mapeamos de Entidad -> DTO con HATEOAS
        final List<SessionDto> dtos = sessions.stream()
                .map(s -> SessionDto.fromSession(s, uriInfo))
                .collect(Collectors.toList());

        // Header total-pages? (Opcional, pero útil para paginación real)
        // Podrías llamar a sessionService.countFilteredSessions(...) acá y agregarlo al header.

        return Response.ok(dtos).build();
    }

    // 2. OBTENER UNA SOLA (Por ID)
    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getById(@PathParam("id") final long id) {
        // Todo usar Optional para no lidiar con nulls
        final Session session = sessionService.findSessionById(id);

        if (session == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(SessionDto.fromSession(session, uriInfo)).build();
    }
}
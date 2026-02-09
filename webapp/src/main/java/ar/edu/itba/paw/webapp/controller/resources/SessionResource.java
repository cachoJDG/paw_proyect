package ar.edu.itba.paw.webapp.controller.resources;

import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.models.PaginatedResult;
import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.webapp.auth.PawAuthUser;
import ar.edu.itba.paw.webapp.dto.sessions.SessionDto;
import ar.edu.itba.paw.webapp.dto.sessions.SessionSummaryDto;
import ar.edu.itba.paw.webapp.form.SessionCreateForm;
import ar.edu.itba.paw.webapp.form.rest.CreateSessionForm;
import ar.edu.itba.paw.webapp.form.rest.FilterForm;
import ar.edu.itba.paw.webapp.utils.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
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

    @Context
    SecurityContext securityContext;

    @GET
    @Produces(MIMETypes.SESSION_TYPE)
    public Response getSessions(@Valid @BeanParam FilterForm filterForm,
                                @Context Request request) {

        Optional<PawAuthUser> maybeUser = Utils.getOptionalLoggedUser();
        UUID loggedUserId = maybeUser.map(PawAuthUser::getU_id).orElse(null);

        Sports sport = filterForm.getSport() != null && !filterForm.getSport().isEmpty()
                ? Sports.valueOf(filterForm.getSport()) : null;

        final PaginatedResult<Session> result = sessionService.getFilteredSessionsWithPage(
                filterForm.getLocation(),
                filterForm.getGroupName(),
                filterForm.getStartDate(),
                filterForm.getEndDate(),
                loggedUserId,
                filterForm.getJoinedGroups(),
                filterForm.getMyGroups(),
                filterForm.getIsPrivate(),
                filterForm.getWithFriends(),
                sport,
                filterForm.getPage(),
                filterForm.getPageSize()
        );

        if (result.results().isEmpty()) {
            // No sessions found, return 204 No Content (instead of 200 with an empty list)
            return Response.noContent().build();
        }

        final List<SessionSummaryDto> dtos = result.results().stream()
                .map(SessionSummaryDto.mapper(uriInfo))
                .collect(Collectors.toList());

        int deepHash = Objects.hash(dtos, result.totalCount(), result.totalPages());
        EntityTag eTag = new EntityTag(Integer.toHexString(deepHash));

        return CacheUtils.buildResponseWithEtag(request, eTag, () -> {
            Response.ResponseBuilder builder = Response.ok(new GenericEntity<List<SessionSummaryDto>>(dtos) {
            });
            PaginationUtils.addPagingLinks(builder, result.currentPage(), result.totalPages(), uriInfo);
            //TODO: no sé si esto es muy estándar o si es mejor mandar el total count en el body o no hace falta ni mandarlo.
            builder.header("X-Total-Count", result.totalCount()); // Agregamos el total count en un header personalizado. Puede servir...
            return builder;
        });
    }

    @GET
    @Path("/{id:[\\d]+}")
    @Produces(MIMETypes.SESSION_DETAILS_TYPE)
    public Response getSessionById(@PathParam("id") long id,
                                   @Context Request request) {
        Optional<Session> maybeSession = sessionService.findByIdOptional(id);

        if (maybeSession.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        Session session = maybeSession.get();
        SessionDto dto = SessionDto.fromSession(session, uriInfo);

        EntityTag eTag = new EntityTag(Integer.toHexString(Objects.hash(dto)));

        return CacheUtils.buildResponseWithEtag(request, eTag, () -> Response.ok(dto));
    }

    @POST
    @Consumes(MIMETypes.SESSION_CREATE_TYPE)
    @Produces(MIMETypes.SESSION_DETAILS_TYPE)
    public Response createSession(@Valid @NotNull(message = "{null.body}") SessionCreateForm form) {
        final PawAuthUser loggedUser = Utils.getOptionalLoggedUser()
                .orElseThrow(() -> new WebApplicationException(Response.Status.UNAUTHORIZED));

        final Session session = sessionService.createSession(
                loggedUser.getU_id(),
                form.getDescription(),
                form.getLocation(),
                Sports.valueOf(form.getSport()),
                form.getMaxPlayers(),
                form.getGroupName(),
                form.getIsPrivate()
        );
        final SessionDto sessionDto = SessionDto.fromSession(session, uriInfo);
        return Response.created(UriUtils.getSessionUri(uriInfo,session.getsId()))
                .entity(sessionDto)
                .build();

    }

}
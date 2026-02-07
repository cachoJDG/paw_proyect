package ar.edu.itba.paw.webapp.controller.resources;

import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.models.PaginatedResult;
import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.webapp.auth.PawAuthUser;
import ar.edu.itba.paw.webapp.dto.SessionDto;
import ar.edu.itba.paw.webapp.form.FilterForm;
import ar.edu.itba.paw.webapp.utils.MIMETypes;
import ar.edu.itba.paw.webapp.utils.PaginationUtils;
import ar.edu.itba.paw.webapp.utils.UriUtils;
import ar.edu.itba.paw.webapp.utils.Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.util.List;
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
    public Response getSessions(@Valid @BeanParam FilterForm filterForm) {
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
            return Response.noContent().build();
        }

        final List<SessionDto> dtos = result.results().stream()
                .map(SessionDto.mapper(uriInfo))
                .collect(Collectors.toList());

        Response.ResponseBuilder builder = Response.ok(new GenericEntity<List<SessionDto>>(dtos) {
        });
        PaginationUtils.addPagingLinks(builder, result.currentPage(), result.totalPages(), uriInfo);

        return builder.build();
    }
}
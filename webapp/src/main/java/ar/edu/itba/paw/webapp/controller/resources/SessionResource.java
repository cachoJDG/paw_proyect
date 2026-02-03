package ar.edu.itba.paw.webapp.controller.resources;

import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.webapp.auth.PawAuthUser;
import ar.edu.itba.paw.webapp.dto.SessionDto;
import ar.edu.itba.paw.webapp.form.FilterForm;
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




    //TODO: ver que onda con las validaciones de los filtros. Tira 500 si le paso mal una location




    @Context
    private UriInfo uriInfo;

    @Context
    SecurityContext securityContext;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getSessions(@Valid @BeanParam FilterForm filterForm) {
        Optional<PawAuthUser> maybeUser = Utils.getOptionalLoggedUser();
        UUID loggedUserId = maybeUser.map(PawAuthUser::getU_id).orElse(null);

        Sports sport = filterForm.getSport() != null && !filterForm.getSport().isEmpty() ? Sports.valueOf(filterForm.getSport()) : null;

        int pageSize = filterForm.getPageSize();
        int page = filterForm.getPage();


        final List<Session> sessions = sessionService.getFilteredSessions(
                filterForm.getLocation(),
                filterForm.getGroupName(),
                filterForm.getStartDate(),
                filterForm.getEndDate(),
                null,  // loggedUserId (Anónimo por ahora)
                filterForm.getJoinedGroups(),
                filterForm.getMyGroups(),
                filterForm.getIsPrivate(),
                filterForm.getWithFriends(),
                sport,
                page,
                pageSize
        );

        //TODO: Hacer una clase que ya tenga el page info y la lista de dtos para no separar la lógica

        // 4. Contar para paginación (Header Link)
        long totalCount = sessionService.countFilteredSessions(
                filterForm.getLocation(), filterForm.getGroupName(), filterForm.getStartDate(), filterForm.getEndDate(),
                loggedUserId, filterForm.getJoinedGroups(), filterForm.getMyGroups(), filterForm.getIsPrivate(),
                sport, filterForm.getWithFriends()
        );

        int totalPages = (int) Math.ceil((double) totalCount / pageSize);

        if (sessions.isEmpty()) {
            return Response.noContent().build();
        }

        // Mapeamos de Entidad -> DTO con HATEOAS
        final List<SessionDto> dtos = sessions.stream()
                .map(SessionDto.mapper(uriInfo))
                .collect(Collectors.toList());

        Response.ResponseBuilder builder = Response.ok(new GenericEntity<List<SessionDto>>(dtos){});;

        PaginationUtils.addPagingLinks(builder, page, totalPages, uriInfo);
        return builder.build();

    }
}
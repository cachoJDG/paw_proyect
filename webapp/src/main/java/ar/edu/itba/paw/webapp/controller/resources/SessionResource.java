package ar.edu.itba.paw.webapp.controller.resources;

import ar.edu.itba.paw.interfaces.ImageService;
import ar.edu.itba.paw.interfaces.RequestsService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.models.PaginatedResult;
import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.session.*;
import ar.edu.itba.paw.webapp.auth.AccessHelper;
import ar.edu.itba.paw.webapp.auth.PawAuthUser;
import ar.edu.itba.paw.webapp.dto.events.EventStatsListDto;
import ar.edu.itba.paw.webapp.dto.sessions.ParticipantDto;
import ar.edu.itba.paw.webapp.dto.sessions.SessionDto;
import ar.edu.itba.paw.webapp.dto.sessions.SessionStatListDto;
import ar.edu.itba.paw.webapp.dto.sessions.SessionSummaryDto;
import ar.edu.itba.paw.webapp.form.rest.*;
import ar.edu.itba.paw.webapp.utils.*;
import ar.edu.itba.paw.webapp.utils.UriUtils.SessionUriUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Path(SessionUriUtils.SESSIONS)
@Component
public class SessionResource {

    private final SessionService sessionService;
    private final AccessHelper accessHelper;
    private final RequestsService requestsService;
    private final ImageService imageService;

    @Autowired
    public SessionResource(SessionService sessionService, AccessHelper accessHelper, RequestsService requestsService, ImageService imageService) {
        this.sessionService = sessionService;
        this.accessHelper = accessHelper;
        this.requestsService = requestsService;
        this.imageService = imageService;
    }

    @Context
    private UriInfo uriInfo;

    @Context
    SecurityContext securityContext;

    @GET
    @Produces(MIMETypes.SESSION_TYPE)
    public Response getSessions(@Valid @BeanParam SessionFilterForm sessionFilterForm,
                                @Context Request request) {

        Optional<PawAuthUser> maybeUser = Utils.getOptionalLoggedUser();
        UUID loggedUserId = maybeUser.map(PawAuthUser::getU_id).orElse(null);

        final PaginatedResult<Session> result = sessionService.getFilteredSessionsWithPage(
                sessionFilterForm.getLocationEnum(),
                sessionFilterForm.getGroupName(),
                sessionFilterForm.getStartDate(),
                sessionFilterForm.getEndDate(),
                loggedUserId,
                sessionFilterForm.getJoinedBy(),
                sessionFilterForm.getOwnedBy(),
                sessionFilterForm.getWithRequestsFrom(),
                sessionFilterForm.getWithInvitationsTo(),
                sessionFilterForm.getIsPrivate(),
                sessionFilterForm.getFriendsOf(),
                sessionFilterForm.getSportsEnum(),
                sessionFilterForm.getPage(),
                sessionFilterForm.getPageSize()
        );

        if (result.results().isEmpty()) {
            // No sessions found, return 204 No Content (instead of 200 with an empty list)
            return Response.noContent().build();
        }

        final List<SessionSummaryDto> dtos = result.results().stream()
                .map(SessionSummaryDto.mapper(uriInfo))
                .collect(Collectors.toList());

        Response.ResponseBuilder builder = Response.ok(new GenericEntity<List<SessionSummaryDto>>(dtos) {});

        // Controles HATEOAS y metadatos
        PaginationUtils.addPagingLinks(builder, result.currentPage(), result.totalPages(), uriInfo);
        builder.header("X-Total-Count", result.totalCount());

        return builder.build();
    }

    @GET
    @Path("/{id:\\d+}")
    @PreAuthorize("@accessHelper.canAccessSession(#id)")
    @Produces(MIMETypes.SESSION_DETAILS_TYPE)
    public Response getSessionById(@PathParam("id") long id,
                                   @Context Request request) {
        Session session = sessionService.findSessionById(id);
        return CacheUtils.buildResponseUsingEtag(request, session.eTagHashCode(), () -> SessionDto.fromSession(session, uriInfo));
    }

    @GET
    @Path("/{id:\\d+}/stats")
    @PreAuthorize("@accessHelper.canAccessSession(#id)")
    @Produces(MIMETypes.SESSION_STATS_TYPE)
    public Response getSessionStats(@PathParam("id") long id,
                                    @Context Request request) {
        List<UserWithSessionStats<SessionStats>> stats = sessionService.getSessionStatsWithUser(id);
        if (stats.isEmpty()) {
            return Response.noContent().build();
        }
        SessionStatListDto dto = SessionStatListDto.fromUserWithStats(stats, uriInfo);
        GenericEntity<SessionStatListDto> entity = new GenericEntity<>(dto) {
        };
        Response.ResponseBuilder builder = Response.ok(entity);
        return builder.build();


    }

    @POST
    @Consumes(MIMETypes.SESSION_CREATE_TYPE)
    @Produces(MIMETypes.SESSION_DETAILS_TYPE)
    public Response createSession(@Valid @NotNull(message = "{null.body}") CreateSessionForm form) {
        final PawAuthUser loggedUser = Utils.getLoggedUser();

        final Session session = sessionService.createSession(
                loggedUser.getU_id(),
                form.getDescription(),
                form.getLocationEnum(),
                Sports.valueOf(form.getSport()),
                form.getMaxPlayers(),
                form.getGroupName(),
                form.getIsPrivate()
        );
        final SessionDto sessionDto = SessionDto.fromSession(session, uriInfo);
        return Response.created(SessionUriUtils.getSessionUri(uriInfo,session.getsId()))
                .entity(sessionDto)
                .build();

    }

    @PATCH
    @Path("/{id:\\d+}")
    @PreAuthorize("@accessHelper.isSessionCreator(#id)")
    @Consumes(MIMETypes.SESSION_UPDATE_TYPE)
    @Produces(MIMETypes.SESSION_DETAILS_TYPE)
    public Response updateSession(@PathParam("id") long id,
                                  @Valid EditGroupForm form) {

        final Session updatedSession = sessionService.updateSession(
                id,
                form.getDescription(),
                form.getLocationEnum(),
                form.getMaxPlayers(),
                form.getGroupName(),
                form.getImageId()
        );

        final SessionDto dto = SessionDto.fromSession(updatedSession, uriInfo);
        return Response.ok(dto).build();
    }

    @DELETE
    @Path("/{id:\\d+}")
    @PreAuthorize("@accessHelper.isSessionCreator(#id)")
    public Response deleteSession(@PathParam("id") long id) {
        sessionService.deleteSession(id);
        return Response.noContent().build();
    }

    @POST
    @Path("{id:\\d+}/participants")
    @Produces(MIMETypes.SESSION_PARTICIPANT_TYPE)
    @Consumes(MIMETypes.SESSION_JOIN_TYPE)
    public Response joinSession(@PathParam("id") long id) {
        final PawAuthUser loggedUser = Utils.getLoggedUser();
        final Participation participation = requestsService.joinSession(id, loggedUser.getU_id());
        final ParticipantDto dto = ParticipantDto.fromParticipation(participation, uriInfo);
        //Esto es unirse o enviar petición de unirse nueva
        return Response.created(SessionUriUtils.getParticipantUri(uriInfo, id, loggedUser.getU_id()))
                .entity(dto)
                .build();
    }

    @POST
    @Path("{id:\\d+}/participants")
    @Consumes(MIMETypes.SESSION_INVITE_TYPE)
    @Produces(MIMETypes.SESSION_PARTICIPANT_TYPE)
    public Response inviteToSession(@PathParam("id") long id,
                                    @Valid InviteToSessionForm form) {
        final PawAuthUser loggedUser = Utils.getLoggedUser();
        final Participation participation = requestsService.inviteToSession(id, form.getEmail());
        final ParticipantDto dto = ParticipantDto.fromParticipation(participation, uriInfo);
        //Esto es invitar a alguien a unirse a la sesión
        return Response.created(SessionUriUtils.getParticipantUri(uriInfo, id, participation.getUser().getuId()))
                .entity(dto)
                .build();
    }

    @GET
    @Path("{id:\\d+}/participants")
    @Produces(MIMETypes.SESSION_PARTICIPANT_STATUS_TYPE)
    @PreAuthorize("(#status != null and #status.equalsIgnoreCase('accepted')) or @accessHelper.isSessionCreator(#id)")    //Todo por ahi usar el enum en vez de string para el status
    public Response getParticipants(@PathParam("id") long id, @QueryParam("status")String status) {
        List<Participation> participations = sessionService.getSessionParticipations(id, status);
        if (participations.isEmpty()) {
            return Response
                    .noContent()
                    .build();
        }
        final List<ParticipantDto> participantDtos = participations
                .stream()
                .map(ParticipantDto.mapper(uriInfo))
                .toList();

        //Esto es obtener participación por estado, (ACCEPTED = unidos, PENDING = requests, INVITED = invitaciones)
        return Response
                .ok(new GenericEntity<List<ParticipantDto>>(participantDtos) {})
                .build();
    }

    @GET
    @Path("{id:\\d+}/participants/{userId}")
    @Produces(MIMETypes.SESSION_SINGLE_PARTICIPANT_STATUS_TYPE)
    @PreAuthorize("@accessHelper.isSessionCreator(#id) or @accessHelper.isYourId(#userId)")
    public Response getParticipantStatus(@PathParam("id") long id, @PathParam("userId") UUID userId) {
        Participation participation = sessionService.getSessionParticipation(id, userId);

        final ParticipantDto dto = ParticipantDto.fromParticipation(participation, uriInfo);
        //Esto es obtener la participación de un usuario específico, para ver si está unido, pendiente.
        return Response
                .ok(dto)
                .build();
    }

    @PATCH
    @Path("{id:\\d+}/participants/{userId}")
    @PreAuthorize("@accessHelper.isSessionCreator(#sessionId) or @accessHelper.isYourId(#userId)")
    @Consumes(MIMETypes.SESSION_HANDLE_PARTICIPATION)
    @Produces (MIMETypes.SESSION_PARTICIPANT_TYPE)
    public Response handleParticipation(
            @PathParam("id") long sessionId,
            @PathParam("userId") UUID userId,
            @Valid @NotNull(message = "{null.body}") SessionManagementForm form) {

        final PawAuthUser loggedUser = Utils.getLoggedUser();

        Participation participation = requestsService.handleParticipation(sessionId, userId, ParticipationStatus.valueOf(form.getStatus().toUpperCase()), loggedUser.getU_id());
        final ParticipantDto dto = ParticipantDto.fromParticipation(participation, uriInfo);
        //Esto es que te acepten o rechacen la invitación
        return Response
                .ok(dto)
                .build();
    }

    @DELETE
    @Path("{id:\\d+}/participants/{userId}")
    @PreAuthorize("@accessHelper.isSessionCreator(#sessionId) or @accessHelper.isYourId(#userId)")
    @Produces(MediaType.APPLICATION_JSON)
    public Response removeParticipant(
            @PathParam("id") long sessionId,
            @PathParam("userId") UUID userId) {

        final PawAuthUser loggedUser = Utils.getLoggedUser();
        sessionService.removeParticipant(loggedUser.getU_id(), userId, sessionId);
        //Esto es abandonar o que te expulsen
        return Response.noContent().build();
    }
}
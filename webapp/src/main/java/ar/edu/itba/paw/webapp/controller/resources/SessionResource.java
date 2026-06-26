package ar.edu.itba.paw.webapp.controller.resources;

import ar.edu.itba.paw.interfaces.ImageService;
import ar.edu.itba.paw.interfaces.RequestsService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.PaginatedResult;
import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.session.Participation;
import ar.edu.itba.paw.models.session.ParticipationStatus;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.webapp.auth.AccessHelper;
import ar.edu.itba.paw.webapp.auth.PawAuthUser;
import ar.edu.itba.paw.webapp.dto.sessions.ParticipantDto;
import ar.edu.itba.paw.webapp.dto.sessions.SessionDto;
import ar.edu.itba.paw.webapp.dto.sessions.SessionSummaryDto;
import ar.edu.itba.paw.webapp.form.rest.*;
import ar.edu.itba.paw.webapp.utils.*;
import ar.edu.itba.paw.webapp.utils.UriUtils.ImageUriUtils;
import ar.edu.itba.paw.webapp.utils.UriUtils.SessionUriUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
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

        Sports sport = sessionFilterForm.getSport() != null && !sessionFilterForm.getSport().isEmpty()
                ? Sports.valueOf(sessionFilterForm.getSport()) : null;

        final PaginatedResult<Session> result = sessionService.getFilteredSessionsWithPage(
                sessionFilterForm.getLocation(),
                sessionFilterForm.getGroupName(),
                sessionFilterForm.getStartDate(),
                sessionFilterForm.getEndDate(),
                loggedUserId,
                sessionFilterForm.getJoinedBy(),
                sessionFilterForm.getOwnedBy(),
                sessionFilterForm.getWithRequestsFrom(),
                sessionFilterForm.getIsPrivate(),
                sessionFilterForm.getFriendsOf(),
                sport,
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

        SessionDto dto = SessionDto.fromSession(session, uriInfo);

        EntityTag eTag = new EntityTag(Integer.toHexString(Objects.hash(dto)));

        return CacheUtils.buildResponseWithEtag(request, eTag, () -> Response.ok(dto));
    }

    @POST
    @Consumes(MIMETypes.SESSION_CREATE_TYPE)
    @Produces(MIMETypes.SESSION_DETAILS_TYPE)
    public Response createSession(@Valid @NotNull(message = "{null.body}") CreateSessionForm form) {
        final PawAuthUser loggedUser = Utils.getLoggedUser();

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
        return Response.created(SessionUriUtils.getSessionUri(uriInfo,session.getsId()))
                .entity(sessionDto)
                .build();

    }

    //TODO: Arreglar acces helper que si paso de id letras tira 500

    //TODO: Ver de optimizar si no se modifica nada, por ahí usar el mismo eTag que el GET para evitar recalcularlo,
    // o directamente devolver vacío si no se modificó nada, o algo así. No es tan grave pero capaz suma un poco de performance.
    @PATCH
    @Path("/{id:\\d+}")
    @PreAuthorize("@accessHelper.isSessionCreator(#id)")
    @Consumes(MediaType.APPLICATION_JSON) //TODO: Ver si le ponemos un MIMETYPE custom
    @Produces(MIMETypes.SESSION_DETAILS_TYPE)
    public Response updateSession(@PathParam("id") long id,
                                  @Valid EditGroupForm form) {

        //Todo: Ver como handlear cuando tira la excepción
        final Session session = sessionService.findSessionById(id);

        final Session updatedSession = sessionService.updateSession(
                id,
                form.getDescription(),
                form.getLocation(),
                form.getMaxPlayers(),
                form.getGroupName()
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

    //TODO: habría que paginar si son muchos participantes o asi?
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

        //Esto es obtener participación por estado, (ACCEPTED = unidos, PENDING = requests)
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
            @Valid @NotNull(message = "{null.body}") SessionPatchRequestForm form) {

        final PawAuthUser loggedUser = Utils.getLoggedUser();

        //Todo: Al usar el enum como type, el mensaje de error de la validación no es claro si pasa algo que no sea del enum pero de todas formas lo bloquea
        Participation participation = requestsService.handleParticipation(sessionId, userId, ParticipationStatus.valueOf(form.getStatus().toUpperCase()), loggedUser.getU_id());
        final ParticipantDto dto = ParticipantDto.fromParticipation(participation, uriInfo);
        //Esto es que te acepten o rechacen la invitación
        return Response
                .ok(dto)
                .build();
    }

    //TODO: IMPORTANTE VER QUE HACER EN CASO DEL QUE SE QUIERA IR SEA EL CREADOR. ACTUALMENTE SE PERMITÍA PERO EL FRONT LO TAPABA.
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

    //Todo: Check cache! (in users too)
    @GET
    @Path("{id:\\d+}/image")
    public Response getSessionImage(@PathParam("id") long sessionId) {

        Image image = imageService.getSessionImage(sessionId);

        String extension = "image/png".equals(image.getImageType()) ? ".png" : ".jpg";
        String filename = "sessionpicture" + extension;

        return Response.ok(image.getContent())
                .type(image.getImageType())
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .build();
    }

    @PUT
    @Path("{id:\\d+}/image")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @PreAuthorize("@accessHelper.isSessionCreator(#id)")
    //Todo: solo para errores, ¿está bien?
    @Produces(MediaType.APPLICATION_JSON)
    public Response uploadSessionImage(@PathParam("id") long id,
            @Valid @BeanParam UploadImageForm uploadImageForm){

        boolean isUpdate = imageService.uploadSessionImage(
                id,
                uploadImageForm.getBytes(),
                uploadImageForm.getFormDataBodyPart().getMediaType().toString());

        if(isUpdate){
            return Response.ok().build();
        }
        else{
            return Response.created(ImageUriUtils.getSessionImageUri(uriInfo, id))
                    .build();
        }
    }


}
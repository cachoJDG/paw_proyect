package ar.edu.itba.paw.webapp.controller.resources;


import ar.edu.itba.paw.interfaces.ImageService;
import ar.edu.itba.paw.interfaces.RequestsService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.PaginatedResult;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.friends.Friendship;
import ar.edu.itba.paw.models.profile.ProfileStats;
import ar.edu.itba.paw.webapp.auth.PawAuthUser;
import ar.edu.itba.paw.webapp.dto.users.*;
import ar.edu.itba.paw.webapp.form.rest.user.*;
import ar.edu.itba.paw.webapp.utils.CacheUtils;
import ar.edu.itba.paw.webapp.utils.MIMETypes;
import ar.edu.itba.paw.webapp.utils.PaginationUtils;
import ar.edu.itba.paw.webapp.utils.UriUtils.UserUriUtils;
import ar.edu.itba.paw.webapp.utils.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

@Path(UserUriUtils.USERS)
@Component
public class UserResource {

    private static final Logger log = LoggerFactory.getLogger(UserResource.class);
    private final UserService userService;
    private final RequestsService requestsService;
    private final ImageService imageService;

    @Autowired
    public UserResource(UserService userService, RequestsService requestsService, ImageService imageService) {
        this.userService = userService;
        this.requestsService = requestsService;
        this.imageService = imageService;
    }

    @Context
    private UriInfo uriInfo;

    @GET
    @Produces(value = {MIMETypes.USER_TYPE})
    public Response getUsers(@Valid @BeanParam UserFilterForm filterForm){
        final PaginatedResult<User> users = userService.findUsers(
                filterForm.getFirstName(),
                filterForm.getLastName(),
                filterForm.getMail(),
                filterForm.getUserId(),
                filterForm.getJoinedInSessionId(),
                filterForm.getFriendsWithUserId(),
                filterForm.getFriendRequestSentByUserId(),
                filterForm.getFriendRequestReceivedByUserId(),
                filterForm.getJoinedInEventId(),
                filterForm.getPage(),
                filterForm.getPageSize()

        );
        if(users.results().isEmpty()){
            return Response.noContent().build();
        }
        final List<UserDto> dtos = users.results().stream()
                .map(UserDto.mapper(uriInfo))
                .toList();
        GenericEntity<List<UserDto>> entity = new GenericEntity<>(dtos) {
        };
        Response.ResponseBuilder builder = Response.ok(entity);
        PaginationUtils.addPagingLinks(builder, users.currentPage(), users.totalPages(), uriInfo);
        builder.header("X-Total-Count", users.totalCount());
        return builder.build();
    }



    @GET
    @Path("/{id:[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}}")
    @Produces(value = {MIMETypes.USER_DETAILS_TYPE})
    public Response getUserById(@PathParam("id")UUID id, @Context Request request){
        User u = userService.findUserById(id);
        return CacheUtils.buildResponseUsingEtag(request, u.eTagHashCode(), () -> UserDetailsDto.fromUser(u, uriInfo));
    }


    @PATCH
    @Path("/{id:[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}}")
    @PreAuthorize("@accessHelper.isProfileOwner(#id)")
    @Consumes(MIMETypes.USER_PATCH_TYPE)
    @Produces(MIMETypes.USER_DETAILS_TYPE)
    public Response patchUser(@PathParam("id") UUID id,
                                  @Valid EditUserForm form) {

        //Todo: Ver como handlear cuando tira la excepción
        final User u = userService.findUserById(id);

        userService.updateUserDetailsWithoutPassword(
                id,
                form.getFirstName(),
                form.getLastName(),
                form.getLanguage(),
                form.getImageId()
        );
        u.setFirstName(form.getFirstName());
        u.setLastName(form.getLastName());
        u.setuLanguage(form.getLanguage());
        if (form.getImageId() != null) {
            u.setProfileImg(imageService.getImageById(form.getImageId()));
        }

        final UserDetailsDto dto = UserDetailsDto.fromUser(u,uriInfo);
        return Response.ok(dto).build();
    }

    @POST
    @Consumes(MIMETypes.USER_REGISTER_TYPE)
    @Produces(MIMETypes.USER_TYPE)
    public Response registerUser(@Valid @NotNull(message = "{null.body}") RegisterUserForm form) {
        final User user = userService.createUser(
                form.getEmail(),
                form.getPassword(),
                form.getFirstName(),
                form.getLastName()
        );
        return Response.created(UserUriUtils.getUserUri(uriInfo, user.getuId())).build();
    }

    @POST
    @Consumes(MIMETypes.USER_GUEST_TYPE)
    @Produces(MIMETypes.USER_TYPE)
    public Response createGuest(@Valid @NotNull(message = "{null.body}") CreateGuestForm form) {
        final User user = userService.createInvitedUser(form.getEmail());
        return Response.created(UserUriUtils.getUserUri(uriInfo, user.getuId())).build();
    }

    @PATCH
    @Path("/{id:[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}}")
    @Consumes(MIMETypes.USER_GUEST_REGISTER_TYPE)
    @Produces(MIMETypes.USER_TYPE)
    public Response registerGuest(@PathParam("id") UUID id,
                                  @Valid @NotNull(message = "{null.body}") RegisterGuestForm form) {
        userService.registerGuest(id, form.getPassword(), form.getSessionId());
        return Response.noContent().build();
    }

    //TODO JUAMBA chequear este flujo con los del front como lo quieren manejar
    @POST
    @Consumes(MIMETypes.USER_FORGOT_PASSWORD_TYPE)
    public Response forgotPassword(@Valid ForgotPasswordForm form) {
        userService.createTokenPasswordChange(form.getEmail());
        return Response.noContent().build();
    }

    @GET
    @Path("/verification-requests/{requestId:[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}}")
    @Produces(MIMETypes.USER_TYPE)
    public Response getUserByVerificationId(@PathParam("requestId") UUID requestId) {
        User user = userService.findUserByRequestId(requestId);
        return Response.ok(UserDto.fromUser(user, uriInfo)).build();
    }

    @POST
    @Path("/verification-requests")
    @Consumes(MIMETypes.USER_RESEND_VERIFICATION_TYPE)
    public Response resendVerification(@Valid ForgotPasswordForm form) {
        userService.resendVerificationMail(form.getEmail());
        return Response.noContent().build();
    }

    @PUT
    @Path("/{id:[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}}/password")
    @Consumes(MIMETypes.USER_PASSWORD_CHANGE_TOKEN_TYPE)
    public Response changePasswordWithToken(@PathParam("id") UUID id, @Valid PasswordChangeWithTokenForm form){
        userService.changePasswordWithRequestToken(form.getPassword(),form.getRequestToken());
        return Response.noContent().build();
    }

    @PUT
    @Consumes(MIMETypes.USER_PASSWORD_CHANGE_TYPE)
    @PreAuthorize("@accessHelper.isProfileOwner(#id)")
    @Path("/{id:[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}}/password")
    public Response changePassword(@PathParam("id") UUID id, @Valid PasswordChangeForm form)
    {
        boolean updated = userService.updatePasswordWithCheck(
                id,
                form.getNewPassword(),
                form.getOldPassword()
        );
        if (!updated) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }
        return Response.noContent().build();
    }

    @POST
    @Path("/friend-requests")
    @Consumes(MIMETypes.FRIENDS_SEND_REQUEST_TYPE)
    @Produces(MIMETypes.FRIENDS_REQUEST_TYPE)
    public Response sendFriendRequest(@Valid @NotNull FriendRequestForm form){
        final PawAuthUser loggedUser = Utils.getLoggedUser();
        if(!loggedUser.getU_id().equals(form.getSenderId())){
            //TODO bad request sender must be logued user o forbiden no se
        }
        //TODO ojo que esto esta hecho para que reciba el email del receptor
        //habria que ver que es mas comodo si el mail o el uuid


        Friendship f = requestsService.sendFriendRequest(loggedUser.getU_id(),form.getRecipientEmail());
        FriendshipDto dto = FriendshipDto.fromFriendship(f,uriInfo);




        //TODO if by business logic, a friendShip request got accepted instead of creating a new request
        // what should the response be? in that case an existing resource got updated
        return Response.created(UserUriUtils.getFriendRequestsUri(uriInfo,dto.getId()))
                .entity(dto)
                .build();
    }

    @PATCH
    @Path("/friend-requests/{friendRequestId:\\d+}")
    @Consumes(MIMETypes.FRIENDS_ACCEPT_REQUEST_TYPE)
    public Response acceptFriendRequest(@PathParam("friendRequestId") long friendRequestId){
        PawAuthUser loggedUser = Utils.getLoggedUser();

        if(!requestsService.acceptFriendRequest(loggedUser.getU_id(),friendRequestId)){
            //TODO check error
            return Response.status(Response.Status.FORBIDDEN).build();
        }
        return Response.noContent().build();
    }


    //this deletes friend request or existing friendship
    @DELETE
    @Path("/friend-requests/{friendRequestId:\\d+}")
    public Response rejectFriendRequest(@PathParam("friendRequestId") long friendRequestId){
        PawAuthUser loggedUser = Utils.getLoggedUser();
        requestsService.cancelFriendship(loggedUser.getU_id(),friendRequestId);
        return Response.noContent().build();
    }

    @GET
    @Path("/friend-requests")
    @PreAuthorize("@accessHelper.canAccessFriendship(#filterForm.sentBy,#filterForm.sentTo,#filterForm.sentByMail,#filterForm.sentToMail)")
    @Produces(MIMETypes.FRIENDS_REQUEST_TYPE)
    public Response getFriendships(@Valid @BeanParam FriendRequestFilterForm filterForm){

        PaginatedResult<Friendship> friends = requestsService.getFriendships(
                filterForm.getStatus(),
                filterForm.getId(),
                filterForm.getSentBy(),
                filterForm.getSentTo(),
                filterForm.getSentByMail(),
                filterForm.getSentToMail(),
                filterForm.getPage(),
                filterForm.getPageSize()
        );

        if(friends.results().isEmpty()){
            return Response.noContent().build();
        }
        final List<FriendshipDto> dtos = friends.results().stream()
                .map(FriendshipDto.mapper(uriInfo))
                .toList();
        GenericEntity<List<FriendshipDto>> entity = new GenericEntity<>(dtos) {
        };
        Response.ResponseBuilder builder = Response.ok(entity);
        PaginationUtils.addPagingLinks(builder, friends.currentPage(), friends.totalPages(), uriInfo);
        builder.header("X-Total-Count", friends.totalCount());
        return builder.build();
    }

    @GET
    @Path("/{id:[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}}/footballStats")
    @PreAuthorize("@accessHelper.isProfileOwnerOrFriend(#id)")
    @Produces(MIMETypes.USER_FOOTBALL_STATS_TYPE)
    public Response getFootballStats(@PathParam("id")UUID id, @Context Request request){
        Optional<ProfileStats> stats = userService.getFootballStatsByUserId(id);
        if(stats.isEmpty()){
            return Response.noContent().build();
        }
        return CacheUtils.buildResponseUsingEtag(request, stats.get().eTagHashCode(), () -> UserFootballStatsDto.fromProfileStats(stats.get(), uriInfo));
    }
    @GET
    @Path("/{id:[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}}/tennisStats")
    @PreAuthorize("@accessHelper.isProfileOwnerOrFriend(#id)")
    @Produces(MIMETypes.USER_TENNIS_STATS_TYPE)
    public Response getTennisStats(@PathParam("id")UUID id, @Context Request request){
        Optional<ProfileStats> stats = userService.getTennisStatsByUserId(id);
        if(stats.isEmpty()){
            return Response.noContent().build();
        }
        return CacheUtils.buildResponseUsingEtag(request, stats.get().eTagHashCode(), () -> UserTennisStatsDto.fromProfileStats(stats.get(), uriInfo));
    }

//    @PUT
//    @Path("/{id:\\d+}/password")
//    @Consumes(MediaType.APPLICATION_JSON)
//    public Response changePasswordWithToken(@PathParam("id") UUID id, @Valid EditPasswordForm form) {
//        Optional<UUID> optLoggedId = Utils.getOptionalLoggedUser().map(PawAuthUser::getU_id);
//
//        userService.updatePassword(
//                optLoggedId,
//                id,
//                form.getOldPassword(),
//                form.getPassword()
//        );
//        return Response.noContent().build();
//    }

}

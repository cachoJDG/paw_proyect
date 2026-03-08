package ar.edu.itba.paw.webapp.controller.resources;


import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.PaginatedResult;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.dto.users.UserDetailsDto;
import ar.edu.itba.paw.webapp.dto.users.UserDto;
import ar.edu.itba.paw.webapp.form.rest.user.EditUserForm;
import ar.edu.itba.paw.webapp.form.rest.user.ForgotPasswordForm;
import ar.edu.itba.paw.webapp.form.rest.user.PasswordForm;
import ar.edu.itba.paw.webapp.form.rest.user.UserFilterForm;
import ar.edu.itba.paw.webapp.utils.CacheUtils;
import ar.edu.itba.paw.webapp.utils.MIMETypes;
import ar.edu.itba.paw.webapp.utils.PaginationUtils;
import ar.edu.itba.paw.webapp.utils.UriUtils.UserUriUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Path(UserUriUtils.USERS)
@Component
public class UserResource {

    private final UserService userService;

    @Autowired
    public UserResource(UserService userService) {
        this.userService = userService;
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
        UserDetailsDto dto = UserDetailsDto.fromUser(u,uriInfo);
        EntityTag eTag = new EntityTag(Integer.toHexString(Objects.hash(dto)));

        return CacheUtils.buildResponseWithEtag(request, eTag, () -> Response.ok(dto));
    }


    @PATCH
    @Path("/{id:[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}}")
    @PreAuthorize("@accessHelper.isProfileOwner(#id)")
    @Consumes(MIMETypes.USER_DETAILS_TYPE) //TODO: Ver si le ponemos un MIMETYPE custom
    @Produces(MIMETypes.USER_DETAILS_TYPE)
    public Response patchUser(@PathParam("id") UUID id,
                                  @Valid EditUserForm form) {

        //Todo: Ver como handlear cuando tira la excepción
        final User u = userService.findUserById(id);

        userService.updateUserDetailsWithoutPassword(
                id,
                form.getFirstName(),
                form.getLastName(),
                form.getLanguage()
        );
        u.setFirstName(form.getFirstName());
        u.setLastName(form.getLastName());
        u.setuLanguage(form.getLanguage());

        final UserDetailsDto dto = UserDetailsDto.fromUser(u,uriInfo);
        return Response.ok(dto).build();
    }

    @POST
    @Consumes(MIMETypes.USER_FORGOT_PASSWORD_TYPE)
    public Response forgotPassword(@Valid ForgotPasswordForm form) {
        userService.createTokenPasswordChange(form.getEmail());
        return Response.noContent().build();
    }

    @PATCH
    @Path("/{id:[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}}")
    @Consumes(MIMETypes.USER_PASSWORD_CHANGE_TYPE)
    public Response changePassword(@PathParam("id") UUID id, @Valid PasswordForm form){
        userService.changePasswordWithRequestToken(form.getPassword(),form.getRequestToken());
        return Response.noContent().build();
    }

//    @PUT
//    @Path("/{id:\\d+}/password")
//    @Consumes(MediaType.APPLICATION_JSON)
//    public Response changePassword(@PathParam("id") UUID id, @Valid EditPasswordForm form) {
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

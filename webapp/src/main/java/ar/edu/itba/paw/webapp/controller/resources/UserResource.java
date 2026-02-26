package ar.edu.itba.paw.webapp.controller.resources;


import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.PaginatedResult;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.dto.users.UserDetailsDto;
import ar.edu.itba.paw.webapp.dto.users.UserDto;
import ar.edu.itba.paw.webapp.form.rest.UserFilterForm;
import ar.edu.itba.paw.webapp.utils.CacheUtils;
import ar.edu.itba.paw.webapp.utils.MIMETypes;
import ar.edu.itba.paw.webapp.utils.PaginationUtils;
import ar.edu.itba.paw.webapp.utils.UriUtils.UserUriUtils;
import org.springframework.beans.factory.annotation.Autowired;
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
        return builder.build();

    }

    @GET
    @Path("/{id:\\d+}")
    @Produces(value = {MIMETypes.USER_DETAILS_TYPE})
    public Response getUserById(@PathParam("id")UUID id, @Context Request request){
        User u = userService.findUserById(id);
        UserDetailsDto dto = UserDetailsDto.fromUser(u,uriInfo);
        EntityTag eTag = new EntityTag(Integer.toHexString(Objects.hash(dto)));

        return CacheUtils.buildResponseWithEtag(request, eTag, () -> Response.ok(dto));
    }





}

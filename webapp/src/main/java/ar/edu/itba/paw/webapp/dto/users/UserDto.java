package ar.edu.itba.paw.webapp.dto.users;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.utils.UriUtils.EventsUriUtils;
import ar.edu.itba.paw.webapp.utils.UriUtils.ImageUriUtils;
import ar.edu.itba.paw.webapp.utils.UriUtils.SessionUriUtils;
import ar.edu.itba.paw.webapp.utils.UriUtils.UserUriUtils;


import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

public class UserDto {


    private String mail;
    private String firstName;
    private String lastName;

    private final Map<String, URI> links = new HashMap<>();

    public UserDto() {

    }

    public static Function<User, UserDto> mapper(final UriInfo uriInfo) {
        return user -> fromUser(user, uriInfo);
    }
    public static UserDto fromUser(final User user, final UriInfo uriInfo) {
        final UserDto userDto = new UserDto();

        if (user == null) return userDto;
        userDto.mail = user.getMail();
        userDto.firstName = user.getFirstName();
        userDto.lastName = user.getLastName();


        // Primary self link
        if (user.getuId() != null) {
            userDto.links.put("self", UserUriUtils.getUserUri(uriInfo, user.getuId()));
        }
        return userDto;
    }

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }



    public Map<String, URI> getLinks() {
        return links;
    }


    @Override
    public boolean equals(Object o) {
        if (!(o instanceof UserDto userDto)) return false;
        return Objects.equals(getMail(), userDto.getMail()) && Objects.equals(getFirstName(), userDto.getFirstName()) && Objects.equals(getLastName(), userDto.getLastName()) && Objects.equals(getLinks(), userDto.getLinks());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getMail(), getFirstName(), getLastName(), getLinks());
    }
}

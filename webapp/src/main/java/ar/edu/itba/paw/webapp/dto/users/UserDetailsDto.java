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
import java.util.UUID;
import java.util.function.Function;

public class UserDetailsDto {

    //TODO check if id and password handling is
    //correct
    //maybe try patch password in PATCH /user/id ??
    private UUID id;
    private String mail;
    private String firstName;
    private String lastName;
    private String language;
    private boolean isGuest;
    private boolean isVerified;
    private String password;

    private Map<String, URI> links = new HashMap<>();

    public static Function<User, UserDetailsDto> mapper(final UriInfo uriInfo) {
        return user -> fromUser(user, uriInfo);
    }


    public UserDetailsDto() {

    }

    public static UserDetailsDto fromUser(final User user, final UriInfo uriInfo) {
        final UserDetailsDto userDetailsDto = new UserDetailsDto();

        if (user == null) return userDetailsDto;
        userDetailsDto.mail = user.getMail();
        userDetailsDto.firstName = user.getFirstName();
        userDetailsDto.lastName = user.getLastName();
        userDetailsDto.language = user.getuLanguage();
        userDetailsDto.isGuest = user.isGuest();
        userDetailsDto.isVerified = user.isVerified();

        // Primary self link
        if (user.getuId() != null) {
            userDetailsDto.links.put("self", UserUriUtils.getUserUri(uriInfo, user.getuId()));
        }
        userDetailsDto.links.put("Events", EventsUriUtils.getEventsJoinedByUserUri(uriInfo, user.getuId()));
        userDetailsDto.links.put("CreatedGroups", SessionUriUtils.getSessionsByCreatorUri(uriInfo, user.getuId()));
        userDetailsDto.links.put("JoinedGroups", SessionUriUtils.getSessionsJoinedByUserUri(uriInfo, user.getuId()));
        if(user.getProfileImg() != null) {
            userDetailsDto.links.put("Image", ImageUriUtils.getImageUri(uriInfo, user.getProfileImg().getImageId()));
        }
        userDetailsDto.links.put("friends", UserUriUtils.getUserFriendsUri(uriInfo, user.getuId()));
        userDetailsDto.links.put("changePassword", UserUriUtils.getChangePasswordUri(uriInfo, user.getuId()));
        //TODO stats
        //TODO add links section for friend requests handling

        return userDetailsDto;
    }



    public void setId(UUID id) {
        this.id = id;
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

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public boolean isGuest() {
        return isGuest;
    }

    public void setGuest(boolean guest) {
        isGuest = guest;
    }

    public boolean isVerified() {
        return isVerified;
    }

    public void setVerified(boolean verified) {
        isVerified = verified;
    }

    public Map<String, URI> getLinks() {
        return links;
    }

    public void setLinks(Map<String, URI> links) {
        this.links = links;
    }


    public void setPassword(String password) {
        this.password = password;
    }

//    public static SessionDto fromSession(Session session, UriInfo uriInfo) {
//        final SessionDto dto = new SessionDto();
//
//        dto.id = session.getsId();
//        dto.description = session.getDescription();
//        dto.location = session.getLocation();
//        dto.sport = (session.getSport() != null) ? session.getSport().name() : null;
//        dto.maxPlayers = session.getMaxPlayers();
//        dto.isPrivate = session.getIsPrivate();
//
//        dto.currentPlayers = session.getParticipants().size(); //TODO revisar si esto no manda muchas queries por atrás
//
//        if (session.getDateCreated() != null) {
//            dto.dateCreated = session.getDateCreated();
//        }
//
//        dto.links.put("self", UriUtils.getSessionUri(uriInfo, session.getsId()));
//        dto.links.put("events", UriUtils.getSessionEventsUri(uriInfo, session.getsId()));
//
//        //todo: ¿Hace falta validar esto?
//        if (session.getCreator() != null) {
//            dto.links.put("creator", UriUtils.getUserUri(uriInfo, session.getCreator().getuId()));
//        }
//        dto.links.put("participants", UriUtils.getSessionParticipantsUri(uriInfo, session.getsId()));
//        if (session.getSport() != null) {
//            dto.links.put("stats", UriUtils.getSportStatsUri(uriInfo, session.getsId(), session.getSport().name()));
//        }
//        return dto;
//    }


    @Override
    public boolean equals(Object o) {
        if (!(o instanceof UserDetailsDto that)) return false;
        return isGuest() == that.isGuest() && isVerified() == that.isVerified() && Objects.equals(id, that.id) && Objects.equals(getMail(), that.getMail()) && Objects.equals(getFirstName(), that.getFirstName()) && Objects.equals(getLastName(), that.getLastName()) && Objects.equals(getLanguage(), that.getLanguage()) && Objects.equals(password, that.password) && Objects.equals(getLinks(), that.getLinks());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, getMail(), getFirstName(), getLastName(), getLanguage(), isGuest(), isVerified(), password, getLinks());
    }
}

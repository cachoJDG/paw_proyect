package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.webapp.utils.UriUtils.SessionUriUtils;
import ar.edu.itba.paw.webapp.utils.UriUtils.UserUriUtils;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

public class UserDto {

    private UUID id;
    private String mail;
    private String firstName;
    private String lastName;
    private String language;
    private boolean isGuest;
    private boolean isVerified;



    private String password;

    private Map<String, URI> links = new HashMap<>();

    public static Function<User, UserDto> mapper(final UriInfo uriInfo) {
        return user -> fromUser(user, uriInfo);
    }


    public UserDto() {

    }

    public static UserDto fromUser(final User user, final UriInfo uriInfo) {
        final UserDto userDto = new UserDto();

        if (user == null) return userDto;
        userDto.mail = user.getMail();
        userDto.firstName = user.getFirstName();
        userDto.lastName = user.getLastName();
        userDto.language = user.getuLanguage();
        userDto.isGuest = user.isGuest();
        userDto.isVerified = user.isVerified();

        // Primary self link
        if (user.getuId() != null) {
            userDto.links.put("self", UserUriUtils.getUserUri(uriInfo, user.getuId()));
        }

        // Add a link per created session (keys: "session-{id}")
        final Set<Session> sessions = user.getSessionsCreated();
        if (sessions != null) {
            for (Session s : sessions) {
                if (s != null && s.getsId() != null) {
                    userDto.links.put("created-group-" + s.getsId(), SessionUriUtils.getSessionUri(uriInfo, s.getsId()));
                }
            }
        }
        //TODO add more links for relations

        return userDto;
    }

    public UUID getId() {
        return id;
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
    public String getPassword() {
        return password;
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
}

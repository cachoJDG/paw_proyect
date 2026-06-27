package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.*;

import ar.edu.itba.paw.interfaces.exceptions.badrequest.InvalidStatusException;
import ar.edu.itba.paw.interfaces.exceptions.conflict.UserAlreadyInSessionException;
import ar.edu.itba.paw.interfaces.exceptions.notfound.ImageNotFoundException;
import ar.edu.itba.paw.interfaces.exceptions.notfound.SessionNotFoundException;
import ar.edu.itba.paw.interfaces.exceptions.notfound.UserNotFoundException;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.session.*;
import ar.edu.itba.paw.persistenceinterface.SessionDao;
import ar.edu.itba.paw.persistenceinterface.UserDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class SessionServiceImpl implements SessionService {

    private final SessionDao sessionDao;
    private final UserDao userDao;
    private final UserService userService;
    private final MailService mailService;
    private final ImageService imageService;

    private static final Logger LOGGER = LoggerFactory.getLogger(SessionServiceImpl.class);

    @Autowired
    public SessionServiceImpl(final SessionDao sessionDao, @Lazy final UserService userService, final UserDao userDao,
                              final MailService mailService, ImageService imageService) {
        this.sessionDao = sessionDao;
        this.userDao = userDao;
        this.userService = userService;
        this.mailService = mailService;
        this.imageService = imageService;
    }

    @Override
    @Transactional
    public boolean joinSessionByEmail(String email, long sessionId) {
        // 1) Busco el usuario por email
        User u = userService.findUserByUsername(email);

        // 2) Delego al joinSession existente
        return joinSession(u.getuId(), sessionId) != null;
    }

    @Override
    @Transactional
    public Session createSession(UUID creatorId, String description, String location, Sports sport, Integer maxPlayers,
                                 String groupName, boolean isPrivate) {

        Session createdSession = sessionDao
                .create(creatorId, description, location, sport, maxPlayers, groupName, isPrivate)
                .orElseThrow();

        joinSession(creatorId, createdSession.getsId());

        return createdSession;
    }

    @Override
    @Transactional(readOnly = true)
    public Session findSessionById(long id) {
        return findByIdOptional(id).orElseThrow(SessionNotFoundException::new);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Session> findByIdOptional(long id) {
        return sessionDao.findSessionById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public SessionDetails findSessionDetailsById(long id) {
        return sessionDao.findSessionDetailsById(id)
                .orElseThrow(SessionNotFoundException::new);
    }

    private void sendMailToCreator(long sessionId, User creator, User newMember, Session session) {
        Locale locale = Locale.forLanguageTag(creator.getuLanguage());
        String sessionCreatorMail = creator.getMail();
        String groupName = session.getGroupName();
        String location = session.getLocation();
        String newMemberMail = newMember.getMail();
        try {
            mailService.sendNewMemberEmail(sessionCreatorMail, newMemberMail, groupName, location, sessionId, locale);
        } catch (Exception e) {
            LOGGER.error("Error sending email to session creator: {}", e.getMessage());
        }
    }

    @Override
    @Transactional
    public Participation joinSession(UUID userId, long sessionId) {

        LOGGER.info("Joining session {} with user {}", sessionId, userId);
        if (isUserJoinedInSession(userId, sessionId)) {
            throw new UserAlreadyInSessionException("User is already in the session");
        }

        Session session = sessionDao.findSessionById(sessionId)
                .orElseThrow(SessionNotFoundException::new);

        User sessionCreator = sessionDao.getSessionCreator(sessionId)
                .orElseThrow(() -> new UserNotFoundException("Creator not found"));

        User newMember = userDao.findById(userId).orElseThrow(() -> new UserNotFoundException("User not found"));

        Participation participation = sessionDao.joinSession(userId, sessionId);

        if(participation != null) {
            LOGGER.info("User {} successfully joined session {}", userId, sessionId);
            if (!Objects.equals(sessionCreator.getMail(), newMember.getMail())) {
                sendMailToCreator(sessionId, sessionCreator, newMember, session);
            }
            return participation;
        } else {
            LOGGER.error("Failed to join session {} with user {}", sessionId, userId);
            //TODO: Hacer una excepción personalizada para este caso, porque no sé en qué casos puede fallar el joinSession y sería bueno tener un mensaje más específico que "Failed to join session"
            throw new SessionNotFoundException();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isUserJoinedInSession(UUID userId, long sessionId) {
        return sessionDao.isUserJoinedInSession(userId, sessionId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> getUserSessionsIDs(UUID userId) {
        return sessionDao.getUserSessionsIDs(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getSesionParticipants(long sessionId) {
        return sessionDao.getSesionParticipants(sessionId);
    }

    @Override
    @Transactional
    public List<Participation> getSessionParticipations(long sessionId, String status) {
        //Todo: Any better way to say session does not exist without looking for it?
        Session session = findSessionById(sessionId);
        List<String> possibleStatuses = Arrays.stream(ParticipationStatus.values()).map(Enum::name).toList();
        if(status == null){
            return sessionDao.getSessionParticipations(sessionId, ParticipationStatus.ACCEPTED.toString());
        }
        if (!possibleStatuses.contains(status)) {
            throw new InvalidStatusException("Invalid status");
        }
        return sessionDao.getSessionParticipations(sessionId, status);
    }

    @Override
    @Transactional
    public Participation getSessionParticipation(long sessionId, UUID userId){
        //Todo: Any better way to say session does not exist without looking for it?
        Session session = findSessionById(sessionId);
        Optional<Participation> participation = sessionDao.getSessionParticipation(sessionId, userId);
        if (participation.isEmpty()) {
            throw new UserNotFoundException("User is not a participant of the session or does not have pending invites");
        }
        return participation.get();
    }

    @Override
    @Transactional(readOnly = true)
    public int countParticipants(long sessionId) {
        return sessionDao.countParticipants(sessionId);
    }

    //Todo: Antes tiraba userNotFoundException pero con mensaje Session not found. Ver si queda mejor así
    @Override
    @Transactional(readOnly = true)
    public User getSessionCreator(long sessionId) {
        return sessionDao.getSessionCreator(sessionId)
                .orElseThrow(SessionNotFoundException::new);
    }

    @Override
    @Transactional(readOnly = true)
    public Sports getSessionSport(long sessionId) {
        Sports sport = sessionDao.getSessionSport(sessionId);
        if (sport == null) {
            throw new SessionNotFoundException();
        }
        return sport;
    }

    @Override
    @Transactional(readOnly = true)
    public int getSessionMaxPlayers(long sessionId) {
        Integer i = sessionDao.getSessionMaxPlayers(sessionId);
        if (i == null) {
            throw new SessionNotFoundException();
        }
        return i;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SessionStats> getSessionStats(long sessionId) {
        Sports s = sessionDao.findSessionById(sessionId)
                .orElseThrow(() -> new SessionNotFoundException("SESSION NOT FOUND" + sessionId))
                .getSport();
        return sessionDao.getSessionStats(sessionId, s);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserWithSessionStats<SessionStats>> getSessionStatsWithUser(long sessionId) {
        Sports sport = sessionDao.findSessionById(sessionId)
                .orElseThrow(() -> new SessionNotFoundException("SESSION NOT FOUND" + sessionId))
                .getSport();
        return sessionDao.getSessionStatsWithUser(sessionId, sport);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Session> getFilteredSessions(String location, String groupName, String startDate, String endDate,
                                             UUID loggedUserId, boolean joinedGroup, boolean myGroup, boolean isPrivate, boolean withFriends, Sports sport, int page,
                                             int pageSize) {

        if (loggedUserId == null) {
            joinedGroup = false;
            myGroup = false;
        }
        return sessionDao.getFilteredSessions(location, groupName, startDate, endDate, loggedUserId, joinedGroup,
                myGroup, isPrivate, withFriends, sport, page, pageSize);
    }

    public PaginatedResult<Session> getFilteredSessionsWithPage(String location, String groupName, String startDate, String endDate,
                                                                UUID loggedUserId, UUID joinedBy, UUID ownedBy, UUID withRequestsFrom,UUID withInvitationsTo ,boolean isPrivate, UUID friendsOf, Sports sport, int page,
                                                                int pageSize) {

        //TODO: esto estaba pensado antes para que un usuario no logueado no pueda ver a las que está unido justamente
        //porque no existían pero ahora medio que podría preguntar por las de cualquiera... ¿Cambiamos?¿Tiramos forbidden? ¿Es un atractivo para que creen cuenta?

        if (loggedUserId == null) {
            joinedBy = null;
            ownedBy = null;
            friendsOf = null;
        }
        if(!(loggedUserId == null)) {
            if (withRequestsFrom != null && !loggedUserId.equals(withRequestsFrom)) {
                //TODO: custom
                throw new IllegalArgumentException("withRequestsFrom must be the same as loggedUserId (TODO custom exception)");
            }
        }
        if(!(loggedUserId == null)) {
            if (withInvitationsTo != null && !loggedUserId.equals(withInvitationsTo)) {
                throw new IllegalArgumentException("withInvitationsTo must be the same as loggedUserId (TODO custom exception)");
            }
        }

        return sessionDao.getFilteredSessionsWithPage(location, groupName, startDate, endDate, loggedUserId, joinedBy,
                ownedBy, withRequestsFrom, withInvitationsTo ,isPrivate, friendsOf, sport, page, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Session, List<User>> getFilteredSessionsWithFriends(String location, String groupName, String startDate, String endDate,
                                                                   UUID loggedUserId, boolean joinedGroup, boolean myGroup, boolean isPrivate, boolean withFriends, Sports sport, int page,
                                                                   int pageSize) {
        List<Session> filteredSessions = getFilteredSessions(location, groupName, startDate, endDate, loggedUserId,
                joinedGroup, myGroup, isPrivate, withFriends, sport, page, pageSize);

        Map<Session, List<User>> sessionsWithFriends = new HashMap<>();
        for (Session session : filteredSessions) {
            List<User> friendsInSession = getFriendsInSession(loggedUserId, session.getsId());
            sessionsWithFriends.put(session, friendsInSession);
        }
        return sessionsWithFriends;
    }

    @Transactional(readOnly = true)
    @Override
    public Map<Session, List<User>> getJoinedSessionsByAUserWithCurrentUserFriends(String location, String groupName, String startDate, String endDate, UUID aUserId,
                                                                                   UUID loggedUserId, boolean joinedGroup, boolean myGroup, boolean isPrivate, boolean withFriends, Sports sport, int page,
                                                                                   int pageSize) {
        List<Session> filteredSessions = getFilteredSessions(location, groupName, startDate, endDate, aUserId,
                joinedGroup, myGroup, isPrivate, withFriends, sport, page, pageSize);
        Map<Session, List<User>> sessionsWithFriends = new HashMap<>();
        for (Session session : filteredSessions) {
            List<User> friendsInSession = getFriendsInSession(loggedUserId, session.getsId());
            sessionsWithFriends.put(session, friendsInSession);
        }
        return sessionsWithFriends;
    }

    @Override
    @Transactional(readOnly = true)
    public long countFilteredSessions(String location, String groupName, String startDate, String endDate,
                                      UUID loggedUserId, boolean joinedGroup, boolean myGroup, boolean isPrivate, Sports sport, boolean withFriends) {
        return sessionDao.countFilteredSessions(location, groupName, startDate, endDate, loggedUserId, joinedGroup,
                sport, myGroup, isPrivate, withFriends);
    }

    @Override
    @Transactional
    public void deleteSession(long sessionId) {

        //TODO: No sé si esta búsqueda hace falta o mejor chequear esto en el DAO antes de eliminar, para evitar hacer una query extra
        //Pero sino está tirando un 500 si no encuentra la sesión, y me parece que es mejor tirar un 404
        Session session = findSessionById(sessionId);

        LOGGER.info("SESSION BEING DELETED WITH ID {}", sessionId);
        sessionDao.deleteSession(sessionId);
    }

    private void sendMailToKickedMember(UUID userId, long sessionId) {
        String kickedMember = userDao.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("USER NOT FOUND")).getMail();
        Session session = sessionDao.findSessionById(sessionId)
                .orElseThrow(SessionNotFoundException::new);
        String groupName = session.getGroupName();
        String groupCreator = sessionDao.getSessionCreator(sessionId)
                .orElseThrow(() -> new UserNotFoundException("CREATOR NOT FOUND")).getMail();
        String location = session.getLocation();

        String userLanguage = userDao.getLanguage(userId);
        Locale locale = Locale.forLanguageTag(userLanguage);
        try {
            mailService.sendKickedOutEmail(kickedMember, groupCreator, groupName, location, locale);
        } catch (Exception e) {
            LOGGER.error("Error sending email to kicked member: {}", e.getMessage());
        }
    }

    @Override
    @Transactional
    public void deleteUserFromSession(UUID userId, long sessionId) {
        LOGGER.info("USER {} BEING DELETED FROM SESSION WITH ID {}", userId, sessionId);
        sendMailToKickedMember(userId, sessionId);
        sessionDao.deleteUserFromSession(userId, sessionId);
    }

    @Override
    @Transactional
    public void removeParticipant(UUID actorId, UUID targetUserId, long sessionId) {
        LOGGER.info("Attempting to remove user {} from session {} by actor {}", targetUserId, sessionId, actorId);

        if (!isUserJoinedInSession(targetUserId, sessionId)) {
            throw new UserNotFoundException("User is not a participant of the session");
        }

        if (targetUserId.equals(getSessionCreator(sessionId).getuId())){
            //TODO: Hacer custom o ver este caso. MEjor manera que hacer todos los ifs? ATAJARLA
            throw new IllegalArgumentException("Cannot remove the session creator from the session");
        }

        boolean success = sessionDao.deleteUserFromSession(targetUserId, sessionId);

        if (!success) {
            LOGGER.error("Failed to remove user {} from session {}", targetUserId, sessionId);
            throw new SessionNotFoundException();
        }

        if (!actorId.equals(targetUserId)) {
            LOGGER.info("User {} was kicked from session {} by {}", targetUserId, sessionId, actorId);
            sendMailToKickedMember(targetUserId, sessionId);
        } else {
            LOGGER.info("User {} voluntarily exited session {}", targetUserId, sessionId);
        }
    }

    @Override
    @Transactional
    public Session updateSession(long sessionId, String description, String location, Integer maxPlayers, String groupName, Long imageId) {
        Session sessionOptional = findSessionById(sessionId);

        if(imageId != null){
            if(!imageService.exists(imageId)){
                throw new ImageNotFoundException("Image with id " + imageId + " does not exist");
            }
        }

        if (maxPlayers != null) {
            if (maxPlayers < sessionOptional.getCurrentPlayers()) {
                //TODO: Hacer custom exception
                throw new IllegalArgumentException("Max players cannot be less than current players");
            }
        }
        return sessionDao.updateSession(sessionId, description, location, maxPlayers, groupName, imageId);
    }

    @Override
    @Transactional
    public void exitSession(UUID uuid, long sessionId) {
        sessionDao.deleteUserFromSession(uuid, sessionId);
        LOGGER.info("USER {} EXITED SESSION WITH ID {}", uuid, sessionId);
    }

    @Override
    @Transactional(readOnly = true)
    public Integer getNumberOfMatchesPlayedLastMonth(long sessionId) {
        Session s = sessionDao.findSessionById(sessionId)
                .orElseThrow(SessionNotFoundException::new);
        return (int) s.getEvents().stream()
                .filter(event -> event.getScheduledAt().isAfter(LocalDateTime.now().minusMonths(1)))
                .count();
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getUserFriendsNotInSessionNorInvited(UUID userId, long sessionId, int page, int pageSize) {
        return sessionDao.getUserFriendsNotInSessionNorInvited(userId, sessionId, page, 3);
    }


    @Override
    @Transactional(readOnly = true)
    public List<User> getFriendsInSession(UUID userId, long sessionId) {
        return userDao.getFriendsInSession(userId, sessionId, 1, 5);
    }
}
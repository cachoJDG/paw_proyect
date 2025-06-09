package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.InvitationService;
import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.interfaces.exceptions.*;
import ar.edu.itba.paw.models.session.Session;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.persistenceinterface.RequestsDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
public class InvitationServiceImpl implements InvitationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(InvitationServiceImpl.class);

    private final UserService userService;
    private final SessionService sessionService;
    private final MailService mailService;
    private final RequestsDao requestsDao;

    @Autowired
    public InvitationServiceImpl(UserService userService,
                                 SessionService sessionService,
                                 MailService mailService, RequestsDao requestsDao) {
        this.userService = userService;
        this.sessionService = sessionService;
        this.mailService = mailService;
        this.requestsDao = requestsDao;
    }


    @Transactional
    @Override
    public boolean inviteFriendsToSession(long sessionId, List<UUID> userIds) {
        Session session = sessionService.findSessionById(sessionId);
        if (session == null) {
            throw new SessionNotFoundException("Session not found with id: " + sessionId);
        }
        /// TODO no se como estamos manejando el hecho de que
        /// si la session tiene 1 spot libre, yo puedo invitar a 2 personas xq tecnicamente
        /// no esta llena, pero no se puede aceptar a 2 personas o no se que pasaria
        int maxPlayers = session.getMaxPlayers();
        int currentPlayers = session.getCurrentPlayers();
        if (currentPlayers >= maxPlayers) {
            throw new SessionFullException("The Session is already full");
        }
        String sessionCreatorEmail = sessionService.getSessionCreator(sessionId).getMail();
        String groupName = session.getGroupName();
        String sport = session.getSport().toString();
        String location = session.getLocation();
        for (UUID userId : userIds) {
            User user = userService.findUserById(userId);
            if (user == null || user.isGuest()) {
                throw new UserNotFoundException("User not found with id: " + userId);
            }
            if (!sessionService.isUserJoinedInSession(user.getuId(), sessionId)) {
                createInvitation(sessionId,user.getuId());

                // 4) Usuario existe y es esta registrado → lo unimos, enviamos mail de
                // "existentUser"
                String userLanguage = userService.getLanguage(user.getuId());
                String email = user.getMail();
                sendInvitationEmailToExistingUser(email, sessionCreatorEmail, groupName, sport, location, maxPlayers, sessionId, userId, userLanguage);
            }
        }
        return true;
    }

    @Override
    @Transactional
    public void inviteNewUser(long sessionId, String email) {

        Session s = sessionService.findSessionById(sessionId);

        int maxPlayers = s.getMaxPlayers();
        int currentPlayers = s.getCurrentPlayers();
        if (currentPlayers >= maxPlayers) {
            throw new SessionFullException("The Session is already full");
        }

        // Datos comunes
        User sessionCreator = sessionService.getSessionCreator(sessionId);
        String sessionCreatorEmail = sessionCreator.getMail();
        String groupName = s.getGroupName();
        String sport = s.getSport().toString();
        String location = s.getLocation();
        // 1) Intentamos cargar el usuario si existe
        Optional<User> maybeUser = userService.findByUsernameOptional(email);
        // 2) Usuario NO existe → lo creamos como guest
        if (maybeUser.isEmpty()) {
            User newUser = userService.createInvitedUser(email);
            boolean added = sessionService.joinSessionByEmail(email, sessionId);
            if (added) {
                LOGGER.info("User {} added to session: {}", newUser.getuId(), sessionId);
                UUID userId = newUser.getuId();
                String userLanguage = userService.getLanguage(userId);
                sendInvitationEmailToNewUser(email, sessionCreatorEmail, groupName, userId, sessionId, userLanguage);
                return;
            } else {
                LOGGER.warn("Could not add user: {} to the session: {}", newUser.getuId(), sessionId);
            }
        }

        User user = maybeUser.orElseThrow(() -> new UserNotFoundException("USER NOT FOUND" + email));

        // 3) Usuario existe y es guest → lo unimos, enviamos mismo mail de "nuevo"
        if (user.isGuest()) {
            boolean added = sessionService.joinSessionByEmail(email, sessionId);
            if (added) {
                LOGGER.info("Guest {} added to session: {}", user.getuId(), sessionId);
                UUID userId = user.getuId();
                String userLanguage = userService.getLanguage(userId);
                sendInvitationEmailToNewUser(email, sessionCreatorEmail, groupName, userId, sessionId, userLanguage);
            } else {
                LOGGER.warn("Couldn't add guest: {} to session: {}", user.getuId(), sessionId);
            }
            return;
        }

        if (sessionService.isUserJoinedInSession(user.getuId(), sessionId)) {
            throw new UserAlreadyInSessionException("This user is already in your group");
        }
        createInvitation(sessionId,user.getuId());

        // 4) Usuario existe y es esta registrado → lo unimos, enviamos mail de
        // "existentUser"
        String userLanguage = userService.getLanguage(user.getuId());
        UUID userId = user.getuId();
        sendInvitationEmailToExistingUser(email, sessionCreatorEmail, groupName, sport, location, maxPlayers, sessionId, userId, userLanguage);
    }

    private void sendInvitationEmailToNewUser(String email, String creatorEmail, String groupName, UUID userId,
                                              long sessionId, String userLanguage) {
        Locale locale = Locale.forLanguageTag(userLanguage);
        try {
        mailService.sendNewUserInvitationEmail(email, creatorEmail, groupName, userId, sessionId, locale);
        } catch (Exception e) {
            LOGGER.error("Failed to send invitation email to new user {}: {}. Retrying one more time.", email, e.getMessage());
            mailService.sendNewUserInvitationEmail(email, creatorEmail, groupName, userId, sessionId, locale);
        }
    }

    private void sendInvitationEmailToExistingUser(String email, String creatorEmail, String groupName, String sport,
                                                   String location, int maxPlayers, long sessionId, UUID userId, String userLanguage) {
        Locale locale = Locale.forLanguageTag(userLanguage);
        try {
            mailService.sendExistingUserInvitationEmail(email, creatorEmail, groupName, sport, location, maxPlayers, sessionId, userId, locale);
        } catch (Exception e) {
            LOGGER.error("Failed to send invitation email to existing user {}: {}. Retrying one more time.", email, e.getMessage());
            mailService.sendExistingUserInvitationEmail(email, creatorEmail, groupName, sport, location, maxPlayers, sessionId, userId, locale);
        }
    }

    @Override
    @Transactional
    public void createInvitation(long sessionId, UUID uuid) {
        if(requestsDao.createInvitation(sessionId, uuid)) {
            LOGGER.info("Invitation created for user {} in session {}", uuid, sessionId);
        } else {
            LOGGER.warn("Failed to create invitation for user {} in session {}", uuid, sessionId);
            throw new SessionNotFoundException("SESSION NOT FOUND");
        }
    }

    @Override
    @Transactional
    public void acceptInvitation(long sessionId, UUID uuid) {
        if(!requestsDao.acceptInvitation(sessionId, uuid)){
            LOGGER.warn("Failed to accept invitation for user {} in session {}", uuid, sessionId);
            throw new SessionRequestNotExistsException("INVITATION NOT FOUND");
        }
        sessionService.joinSession(uuid,sessionId);
    }

    @Override
    public List<User> getInvitataionsBySessionId(long sessionId) {
        if(sessionService.findSessionById(sessionId) == null) {
            throw new SessionNotFoundException("Session not found with id: " + sessionId);
        }
        return requestsDao.getSessionInvitations(sessionId);
    }

}

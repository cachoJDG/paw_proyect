package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.InvitationService;
import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.Session;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.interfaces.exceptions.SessionFullException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
public class InvitationServiceImpl implements InvitationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(InvitationServiceImpl.class);

    private final UserService userService;
    private final SessionService sessionService;
    private final MailService mailService;

    @Autowired
    public InvitationServiceImpl(UserService userService,
            SessionService sessionService,
            MailService mailService) {
        this.userService = userService;
        this.sessionService = sessionService;
        this.mailService = mailService;
    }

    @Override
    public boolean inviteNewUser(long sessionId, String email) {

        int maxPlayers = sessionService.getSessionMaxPlayers(sessionId);
        int currentPlayers = sessionService.countParticipants(sessionId);
        if (currentPlayers >= maxPlayers) {
            throw new SessionFullException("The Session Is Full");
        }

        // Datos comunes
        User sessionCreator = sessionService.getSessionCreator(sessionId);
        String sessionCreatorEmail = sessionCreator.getMail();
        String groupName = sessionService.findSessionById(sessionId)
                .map(Session::getGroupName)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));
        String sport = sessionService.getSessionSport(sessionId);
        String location = sessionService.findSessionById(sessionId)
                .map(Session::getLocation)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        // 1) Intentamos cargar el usuario si existe
        Optional<User> maybeUser = userService.findUserByUsername(email);

        // 2) Usuario NO existe → lo creamos como guest
        // 2) Usuario NO existe → lo creamos como guest
        if (maybeUser.isEmpty()) {
            Optional<User> newUserOpt = userService.createInvitedUser(email);
            if (newUserOpt.isPresent()) {
                User u = newUserOpt.get();
                boolean added = sessionService.joinSessionByEmail(email, sessionId);
                if (added) {
                    LOGGER.info("Usuario {} agregado a la sesión: {}", u.getU_id(), sessionId);
                    // Mail de invitación para completar registro
                    Locale locale = Locale.forLanguageTag("en"); // o tu lógica de idioma
                    UUID userId = u.getU_id();
                    mailService.sendNewUserInvitationEmail(email, sessionCreatorEmail, groupName, userId, sessionId, locale);
                    return true;
                } else {
                    LOGGER.warn("No se pudo agregar al usuario {} a la sesión: {}", u.getU_id(), sessionId);
                    return false;
                }
            }
        }

        // User user = maybeUser.get();
        User user = maybeUser.orElseThrow(() -> new IllegalStateException("User not found"));

        // 3) Usuario existe y es guest → lo unimos, enviamos mismo mail de “nuevo”
        if (userService.findGuestByMail(email).isPresent()) {
            boolean added = sessionService.joinSessionByEmail(email, sessionId);
            if (added) {
                LOGGER.info("Guest {} agregado a la sesión {}", user.getU_id(), sessionId);
                Locale locale = Locale.forLanguageTag("en");
                UUID userId = user.getU_id();
                mailService.sendNewUserInvitationEmail(email, sessionCreatorEmail, groupName, userId, sessionId, locale);
                return true;
            } else {
                LOGGER.warn("No se pudo agregar al guest {} a la sesión {}", user.getU_id(), sessionId);
                return false;
            }
        }

        if (sessionService.isUserJoinedInSession(user.getU_id(), sessionId)) {
            return false;
        }

        String userLanguage = userService.getLanguage(user.getU_id());
        Locale locale = Locale.forLanguageTag(userLanguage);
        mailService.sendExistingUserInvitationEmail(
                email, sessionCreatorEmail, groupName, sport, location, maxPlayers, sessionId, locale);
        return true;
    }

}

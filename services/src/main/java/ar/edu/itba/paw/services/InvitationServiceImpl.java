package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.InvitationService;
import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.Session;
import ar.edu.itba.paw.models.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;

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
    public boolean inviteNewUser(long sessionId, String fullName, String email, String message) {

        // TODO borrar message

        User sessionCreator = sessionService.getSessionCreator(sessionId);
        String sessionCreatorEmail = sessionCreator.getMail();
        String groupName = sessionService.findSessionById(sessionId)
                .map(Session::getGroupName)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));
        String sport = sessionService.getSessionSport(sessionId);
        String location = sessionService.findSessionById(sessionId)
                .map(Session::getLocation)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));
        int maxPlayers = sessionService.getSessionMaxPlayers(sessionId);

        // Si existe el usuario, no se crea y se envia el mail de invitacion
        if (userService.findUserByUsername(email).isPresent()) {
            User existingUser = userService.findUserByUsername(email).get();

            if (sessionService.isUserJoinedInSession(existingUser.getU_id(), sessionId)) {
                LOGGER.debug("User {} already joined in session {}", email, sessionId);
                // TODO que el front (nose si es jsp o form) avise que ya esta en la sesion
                return false;
            }

            LOGGER.debug("User {} already exists: sending existing user invitation mail", email);

            String userLanguage = userService.getLanguage(existingUser.getU_id());
            Locale locale = Locale.forLanguageTag(userLanguage);

            mailService.sendExistingUserInvitationEmail(email, sessionCreatorEmail, groupName, sport,
                    location, maxPlayers, sessionId, locale);
            return true;
        }

//        Optional<User> newUser = userService.createInvitedUser(fullName, email);
//
//        newUser.ifPresent(u -> {
//            LOGGER.debug("Usuario invitado creado con id={}", u.getU_id());
//
//            boolean added = sessionService.joinSessionByEmail(email, sessionId);
//            if (added) {
//                LOGGER.info("Usuario {} agregado a la sesión {}", u.getU_id(), sessionId);
//            } else {
//                LOGGER.warn("No se pudo agregar al usuario {} a la sesión {}", u.getU_id(), sessionId);
//            }
//            // mando el mail de invitacion a que se registre y se une a la sesion
//
//        });

        String defaultLanguage = "en";
        Locale locale = Locale.forLanguageTag(defaultLanguage);
        mailService.sendNewUserInvitationEmail(email, sessionCreatorEmail, groupName, locale);
        return true;
    }
}

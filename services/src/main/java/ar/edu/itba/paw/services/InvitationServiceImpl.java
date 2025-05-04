package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.InvitationService;
import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Transactional
    @Override
    public void inviteNewUser(long sessionId,
                              String fullName,
                              String email,
                              String message) {
        LOGGER.info("Invitación a '{}' para sesión {} iniciada por {}", email, sessionId);

        Optional<User> existing = userService.findUserByUsername(email);
        if (existing.isPresent()) {
            // Caso: usuario ya registrado → solo envío de email de invitación a unirse
            LOGGER.debug("Usuario {} ya existe; enviando solo email de invitación", email);
//            mailService.sendJoinInfoEmail(
//                    email,                 // a quién
//                    inviterId,             // quién invita
//                    sessionId,             // a qué sesión
//                    message                // mensaje opcional
//            );
        } else {
            // Caso: usuario nuevo → creación + alta en sesión + email
            final Optional<User> newUser = userService.createInvitedUser(fullName, email);

            if (newUser.isPresent()) {

                LOGGER.debug("Usuario nuevo creado: {} (id={})", email, newUser.get().getU_id());

//                sessionService.joinSession(newUser.get().getU_id(), sessionId);
                LOGGER.debug("Usuario {} agregado a la sesión {}", newUser.get().getU_id(), sessionId);

//            mailService.sendInvitationEmail(
//                    email,                 // a quién
//                    fullName,              // nombre para la plantilla
//                    message,               // mensaje opcional
//                    sessionId              // a qué sesión
//            );

            }


        }

        LOGGER.info("Flujo de invitación completado para {}", email);
    }
}

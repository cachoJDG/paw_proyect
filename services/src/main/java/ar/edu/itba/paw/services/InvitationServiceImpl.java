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
        this.userService    = userService;
        this.sessionService = sessionService;
        this.mailService    = mailService;
    }

    @Override
    public void inviteNewUser(long sessionId,
                              String fullName,
                              String email,
                              String message) {

        // 1) Si ya existe, sólo envías el mail
        if (userService.findUserByUsername(email).isPresent()) {
            LOGGER.debug("Usuario {} ya existe; enviando solo email de invitación", email);
            // mailService.sendJoinInfoEmail(...)
            return;
        }

        Optional<User> newUser = userService.createInvitedUser(fullName, email);

        newUser.ifPresent(u -> {
            LOGGER.debug("Usuario invitado creado con id={}", u.getU_id());

            boolean added = sessionService.joinSessionByEmail(email, sessionId);
            if (added) {
                LOGGER.info("Usuario {} agregado a la sesión {}", u.getU_id(), sessionId);
            } else {
                LOGGER.warn("No se pudo agregar al usuario {} a la sesión {}", u.getU_id(), sessionId);
            }

            // 5) Finalmente podrías enviar el mail de invitación
            // mailService.sendInvitationEmail(email, fullName, message, sessionId);
        });
    }
}


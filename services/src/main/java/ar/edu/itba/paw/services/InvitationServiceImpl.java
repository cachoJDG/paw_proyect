//package ar.edu.itba.paw.services;
//
//import ar.edu.itba.paw.interfaces.*;
//import ar.edu.itba.paw.interfaces.exceptions.conflict.AlreadySentSessionInvitationException;
//import ar.edu.itba.paw.interfaces.exceptions.conflict.SessionFullException;
//import ar.edu.itba.paw.interfaces.exceptions.conflict.UserAlreadyInSessionException;
//import ar.edu.itba.paw.interfaces.exceptions.notfound.SessionNotFoundException;
//import ar.edu.itba.paw.interfaces.exceptions.notfound.SessionRequestNotExistsException;
//import ar.edu.itba.paw.interfaces.exceptions.notfound.UserNotFoundException;
//import ar.edu.itba.paw.models.Sports;
//import ar.edu.itba.paw.models.session.ParticipationStatus;
//import ar.edu.itba.paw.models.session.Session;
//import ar.edu.itba.paw.models.User;
//import ar.edu.itba.paw.persistenceinterface.RequestsDao;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.List;
//import java.util.Locale;
//import java.util.Optional;
//import java.util.UUID;
//
//@Service
//public class InvitationServiceImpl implements InvitationService {
//
//    private static final Logger LOGGER = LoggerFactory.getLogger(InvitationServiceImpl.class);
//
//    private final UserService userService;
//    private final SessionService sessionService;
//    private final MailService mailService;
//    private final RequestsDao requestsDao;
//    private final RequestsService requestsService;
//
//    @Autowired
//    public InvitationServiceImpl(UserService userService,
//                                 SessionService sessionService,
//                                 MailService mailService, RequestsDao requestsDao, RequestsService requestsService) {
//        this.userService = userService;
//        this.sessionService = sessionService;
//        this.mailService = mailService;
//        this.requestsDao = requestsDao;
//        this.requestsService = requestsService;
//    }
//
//    @Override
//    @Transactional
//    public boolean inviteFriendsToSession(long sessionId, List<UUID> userIds) {
//        Session session = sessionService.findSessionById(sessionId);
//        if (session == null) {
//            throw new SessionNotFoundException();
//        }
//        if (isSessionFull(session)) {
//            throw new SessionFullException();
//        }
//        for (UUID userId : userIds) {
//            User user = userService.findUserById(userId);
//            if (user == null || user.isGuest()) {
//                throw new UserNotFoundException();
//            }
//            if (!sessionService.isUserJoinedInSession(user.getuId(), sessionId)) {
//                createInvitationAndSendMail(sessionId,user,session.getGroupName(),session.getCreator().getMail(),session.getSport(),
//                        session.getLocation(), session.getMaxPlayers());
//            }
//        }
//        return true;
//    }
//    private boolean isSessionFull(Session session) {
//        return session.getCurrentPlayers() >= session.getMaxPlayers();
//    }
//
//    private void createGuestUserAndAddToSession(String email, long sessionId, String groupName, String sessionCreatorEmail) {
//        User newUser = userService.createInvitedUser(email);
//        boolean added = sessionService.joinSessionByEmail(email, sessionId);
//        if (added) {
//            LOGGER.info("User {} added to session: {}", newUser.getuId(), sessionId);
//            UUID userId = newUser.getuId();
//            String userLanguage = userService.getLanguage(userId);
//            sendInvitationEmailToNewUser(email, sessionCreatorEmail, groupName, userId, sessionId, userLanguage);
//
//        } else {
//            LOGGER.warn("Could not add user: {} to the session: {}", newUser.getuId(), sessionId);
//        }
//    }
//
//    private void addGuestToSession(User u, long sessionId, String groupName, String sessionCreatorEmail) {
//
//        boolean added = sessionService.joinSessionByEmail(u.getMail(), sessionId);
//        if (added) {
//            LOGGER.info("Guest {} added to session: {}", u.getuId(), sessionId);
//            UUID userId = u.getuId();
//            String userLanguage = userService.getLanguage(userId);
//            sendInvitationEmailToNewUser(u.getMail(), sessionCreatorEmail, groupName, userId, sessionId, userLanguage);
//        } else {
//            LOGGER.warn("Couldn't add guest: {} to session: {}", u.getuId(), sessionId);
//        }
//    }
//
//    @Override
//    @Transactional
//    public void inviteNewUser(long sessionId, String email) {
//
//        Session s = sessionService.findSessionById(sessionId);
//
//        int maxPlayers = s.getMaxPlayers();
//        if(isSessionFull(s)) {
//            throw new SessionFullException();
//        }
//
//        // Datos comunes
//        User sessionCreator = sessionService.getSessionCreator(sessionId);
//        String sessionCreatorEmail = sessionCreator.getMail();
//        String groupName = s.getGroupName();
//        Sports sport = s.getSport();
//        String location = s.getLocation();
//        // 1) Intentamos cargar el usuario si existe
//        Optional<User> maybeUser = userService.findByUsernameOptional(email);
//        // 2) Usuario NO existe → lo creamos como guest
//        if (maybeUser.isEmpty()) {
//            createGuestUserAndAddToSession(email, sessionId, groupName, sessionCreatorEmail);
//            return;
//        }
//
//        User user = maybeUser.orElseThrow(UserNotFoundException::new);
//
//        if (sessionService.isUserJoinedInSession(user.getuId(), sessionId)) {
//            throw new UserAlreadyInSessionException();
//        }
//        // 3) Usuario existe y es guest → lo unimos, enviamos mismo mail de "nuevo"
//        if (user.isGuest()) {
//            addGuestToSession(user, sessionId, groupName, sessionCreatorEmail);
//            return;
//        }
//
//        if(getInvitationBySessionIdAndUserId(sessionId, user.getuId()).isPresent()) {
//            throw new AlreadySentSessionInvitationException("exception.invitation.AlreadyExists");
//        }
//
//        // 4) Usuario existe y es esta registrado → lo unimos, enviamos mail de
//        // "existentUser"
//        createInvitationAndSendMail(sessionId, user, groupName, sessionCreatorEmail, sport, location, maxPlayers);
//    }
//    private void createInvitationAndSendMail(long sessionId, User u, String groupName, String sessionCreatorEmail,
//                                             Sports sport, String location, int maxPlayers) {
//        createInvitation(sessionId, u.getuId());
//        String userLanguage = userService.getLanguage(u.getuId());
//        sendInvitationEmailToExistingUser(u.getMail(), sessionCreatorEmail, groupName, sport,location,maxPlayers,sessionId,u.getuId(),  userLanguage);
//    }
//
//    private void sendInvitationEmailToNewUser(String email, String creatorEmail, String groupName, UUID userId,
//                                              long sessionId, String userLanguage) {
//        Locale locale = Locale.forLanguageTag(userLanguage);
//        try {
//            mailService.sendNewUserInvitationEmail(email, creatorEmail, groupName, userId, sessionId, locale);
//        } catch (Exception e) {
//            LOGGER.error("Failed to send invitation email to new user {}: {}. Retrying one more time.", email, e.getMessage());
//            mailService.sendNewUserInvitationEmail(email, creatorEmail, groupName, userId, sessionId, locale);
//        }
//    }
//
//    public void sendInvitationEmailToExistingUser(String email, String creatorEmail, String groupName, Sports sport,
//                                                   String location, int maxPlayers, long sessionId, UUID userId, String userLanguage) {
//        Locale locale = Locale.forLanguageTag(userLanguage);
//        try {
//            mailService.sendExistingUserInvitationEmail(email, creatorEmail, groupName, sport, location, maxPlayers, sessionId, userId, locale);
//        } catch (Exception e) {
//            LOGGER.error("Failed to send invitation email to existing user {}: {}. Retrying one more time.", email, e.getMessage());
//            mailService.sendExistingUserInvitationEmail(email, creatorEmail, groupName, sport, location, maxPlayers, sessionId, userId, locale);
//        }
//    }
//
//    @Override
//    @Transactional
//    public void createInvitation(long sessionId, UUID uuid) {
//        if(requestsDao.createInvitation(sessionId, uuid)) {
//            LOGGER.info("Invitation created for user {} in session {}", uuid, sessionId);
//        } else {
//            LOGGER.warn("Failed to create invitation for user {} in session {}", uuid, sessionId);
//            throw new SessionNotFoundException();
//        }
//    }
//
//    @Override
//    @Transactional
//    public void acceptInvitation(long sessionId, UUID uuid) {
////        if(!requestsDao.acceptInvitation(sessionId, uuid)){
////            LOGGER.warn("Failed to accept invitation for user {} in session {}", uuid, sessionId);
////            throw new SessionRequestNotExistsException("INVITATION NOT FOUND");
////        }
//        //TODO: chequear este, por ahora lo dejo así que debería andar pero revisar logica del mail
//        requestsService.handleParticipation(sessionId, uuid, ParticipationStatus.ACCEPTED, uuid);
//
//    }
//
//    @Override
//    public Optional<User> getInvitationBySessionIdAndUserId(long sessionId, UUID userId) {
//        return requestsDao.getInvitationBySessionIdAndUserId(sessionId, userId);
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public List<User> getInvitataionsBySessionId(long sessionId, int page, int pageSize) {
//        if(sessionService.findSessionById(sessionId) == null) {
//            throw new SessionNotFoundException();
//        }
//        return requestsDao.getSessionInvitations(sessionId, page, pageSize);
//    }
//
//}

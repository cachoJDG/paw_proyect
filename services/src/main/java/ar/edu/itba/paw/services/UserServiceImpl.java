package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.exceptions.badrequest.BadRequestException;
import ar.edu.itba.paw.interfaces.exceptions.badrequest.InvalidEmailException;
import ar.edu.itba.paw.interfaces.exceptions.badrequest.InvalidRequestId;
import ar.edu.itba.paw.interfaces.exceptions.conflict.UserExistsException;
import ar.edu.itba.paw.interfaces.exceptions.notfound.UserNotFoundException;
import ar.edu.itba.paw.interfaces.exceptions.conflict.UserIsNotGuestException;
import ar.edu.itba.paw.models.PaginatedResult;
import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.profile.ProfileStats;
import ar.edu.itba.paw.models.VerifyRequestModel;
import ar.edu.itba.paw.persistenceinterface.UserDao;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;
    private final SessionService sessionService;
    private final MailService mailService;

    @Autowired
    public UserServiceImpl(final UserDao userDao,
            final PasswordEncoder passwordEncoder, SessionService sessionService,
            final MailService mailService) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
        this.sessionService = sessionService;
        this.mailService = mailService;
    }

    //TODO MAIL crea verification request
    @Override
    @Transactional
    public User createUser(String username, String password, String firstName, String lastName) {
        // Paso a minuscula el username (mail en el register)
        username = Optional.ofNullable(username)
                .map(String::toLowerCase)
                .orElse(null);

        Locale requestLocale = LocaleContextHolder.getLocale();
        String language = requestLocale.getLanguage();
        if (!language.equals("en") && !language.equals("es")) {
            language = "en";
        }

        Locale locale = Locale.forLanguageTag(language);

        Optional<User> u = userDao.findByEmail(username);
        if (u.isPresent()) {
            throw new UserExistsException(username);
        }

        u = userDao.create(username, passwordEncoder.encode(password), language, firstName, lastName);
        if (u.isEmpty()) {
            throw new RuntimeException("Error creating user");
        }

        Optional<VerifyRequestModel> requestId = userDao.createVerificationRequest(u.get().getuId());
        UUID requestIdUUID = requestId.get().getRequestId();

        sendVerificationEmail(username, requestIdUUID, locale);

        return u.get();
    }

    //TODO proper params
    @Override
    public PaginatedResult<User> findUsers(String firstName,
                                           String lastName,
                                           String mail,
                                           UUID userId,
                                           Long joinedInSessionId,
                                           UUID friendsWithUserId,
                                           UUID friendRequestSentByUserId,
                                           UUID friendRequestReceivedByUserId,
                                           Long eventId,
                                           int page, int pageSize) {
        return userDao.findUsers(firstName, lastName, mail, userId, joinedInSessionId, friendsWithUserId,friendRequestSentByUserId,friendRequestReceivedByUserId,eventId, page, pageSize);
    }

    private void sendVerificationEmail(String email, UUID requestId, Locale locale) {
        try {
            mailService.sendVerifyUserEmail(email, requestId, locale);
            LOGGER.info("Created user {}. Verification email sent successfully", email);
        } catch (Exception e) {
            LOGGER.error("Failed to send verification email to {}, trying one more time", email, e);
            mailService.sendVerifyUserEmail(email, requestId, locale);
        }
    }

    //TODO chequear excepcion en casos de error
    @Override
    @Transactional
    public User verifyUser(final UUID requestId, UUID userId) {
        LOGGER.info("Verifying user with request: {}", requestId);

        VerifyRequestModel request = userDao.getVerificationRequest(requestId)
                .orElseThrow(() -> new InvalidRequestId("Invalid Request Id"));

        if(!request.getUser().getuId().equals(userId))
        {
            throw new BadRequestException("request user id does not match provided user id");
        }
        User u = userDao.findById(request.getUser().getuId())
                .orElseThrow(() -> new UserNotFoundException(request.getUser().getuId().toString()));
        if(u.isVerified())
        {
            //que excepcion usamos
            throw new BadRequestException("User is already verified");
        }

        if (request.isExpired()) {
            userDao.deleteVerificationRequest(requestId);
            throw new InvalidRequestId("Invalid Request Id");
        }
        userDao.verifyUser(requestId);
        userDao.deleteVerificationRequest(requestId);
        return u;
    }

    @Override
    @Transactional
    public Optional<VerifyRequestModel> getVerificationRequest(final UUID requestId){
        return userDao.getVerificationRequest(requestId);
    }

    //TODO MAIL sirve
    @Override
    @Transactional
    public void resendVerificationMail(String email) {
        Optional<User> user = userDao.findByEmail(email);

        if (user.isEmpty()) {
            return;
        }

        User existingUser = user.get();
        String userMail = existingUser.getMail();
        String userLanguage = existingUser.getuLanguage();
        Locale locale = Locale.forLanguageTag(userLanguage);

        Optional<VerifyRequestModel> existingRequest = userDao.getVerificationRequest(existingUser.getuId());
        UUID requestId;

        if (existingRequest.isEmpty() || existingRequest.get().isExpired()) {
            requestId = userDao.createVerificationRequest(existingUser.getuId()).get().getRequestId();
        } else {
            requestId = existingRequest.get().getRequestId();
        }
        try {
            mailService.sendVerifyUserEmail(userMail, requestId, locale);
        } catch (Exception e) {
            LOGGER.error("Failed to send verification email to {}, trying one more time", userMail, e);
            mailService.sendVerifyUserEmail(userMail, requestId, locale);
        }
        LOGGER.info("Resending mail with request ID: {}", requestId);
    }

    @Override
    @Transactional(readOnly = true)
    public User findUserById(UUID id) {
        return findByIdOptional(id).orElseThrow(() -> new UserNotFoundException(id.toString()));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByIdOptional(UUID id) {
        return userDao.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public User findUserByUsername(String username) {
        return findByUsernameOptional(username).orElseThrow(() -> new UserNotFoundException(username));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByUsernameOptional(String username) {
        return userDao.findByEmail(username);
    }

    @Override
    @Transactional(readOnly = true)
    public User findUserByEmail(String email) {
        return userDao.findByEmail(email).orElseThrow(() -> new UserNotFoundException(email));
    }

    @Override
    @Transactional(readOnly = true)
    public User findGuestByMail(String mail) {
        return userDao.findGuestByMail(mail).orElseThrow(() -> new UserNotFoundException(mail));
    }

    @Override
    @Transactional(readOnly = true)
    public User findUserByRequestId(UUID requestId) {
        if (userDao.getVerificationRequest(requestId).isEmpty()) {
            throw new InvalidRequestId("Invalid Request Id");
        }
        return userDao.getVerificationRequest(requestId)
                .map((verifyRequestModel -> verifyRequestModel.getUser().getuId()))
                .flatMap(userDao::findById).orElseThrow(() -> new UserNotFoundException(requestId.toString()));
    }

    @Override
    @Transactional
    public void deleteTokenPasswordChange(UUID requestId) {
        userDao.deleteVerificationRequest(requestId);
    }

    //TODO MAIL sirve
    @Override
    @Transactional(readOnly = true)
    public boolean isTokenValid(UUID requestId) {
        Optional<VerifyRequestModel> request = userDao.getVerificationRequest(requestId);
        return request.filter(verifyRequestModel -> !verifyRequestModel.isExpired()).isPresent();
    }

    @Override
    @Transactional
    public void changePasswordWithRequestToken(String password, UUID requestId) {
        boolean isValid = isTokenValid(requestId);
        if (!isValid) {
            deleteTokenPasswordChange(requestId);
            return;
        }
        updatePassword(password, requestId);
    }

    @Override
    @Transactional
    public void registerGuest(UUID userId, String rawPassword, long sessionId) {

        LOGGER.info("Register guest with ID {}", userId);

        Optional<User> u = userDao.findById(userId);

        if (u.isEmpty()) {
            throw new UserNotFoundException(userId.toString());
        }
        if (!u.get().isGuest()) {
            throw new UserIsNotGuestException(userId);
        }
        String hashed = passwordEncoder.encode(rawPassword);

        boolean updated = userDao.registerGuest(userId, hashed);
        if (!updated) {
            throw new IllegalStateException("Not possible to regist " + userId);
        }
        sessionService.joinSession(userId, sessionId);
        LOGGER.info("Guest with ID {} registered successfully and joined to session {}", userId, sessionId);

    }

    @Override
    @Transactional
    public void updateUserDetails(UUID id, String password, String firstName,
            String lastName, String language) {
        if (userDao.findById(id).isEmpty()) {
            throw new UserNotFoundException(id.toString());
        }

        LOGGER.info("User with ID {} updating", id);
        if (!userDao.updateUserDetails(
                id,
                passwordEncoder.encode(password),
                firstName,
                lastName,
                language)) {
            throw new RuntimeException("Error updating user");
        }

    }

    @Override
    @Transactional
    public void updateUserDetailsWithoutPassword(UUID id,
            String firstName,
            String lastName,
            String language,
            Long imageId) {
        if (userDao.findById(id).isEmpty()) {
            throw new UserNotFoundException(id.toString());
        }
        if (!userDao.updateUserDetailsWithoutPassword(
                id,
                firstName,
                lastName,
                language,
                imageId)) {
            throw new RuntimeException("Error updating user");
        }
    }

    @Transactional
    public void updatePassword(UUID id, String newPassword) {
        LOGGER.info("Changing password for user {}", id);
        User user = userDao.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id " + id.toString()));

        String hashed = passwordEncoder.encode(newPassword);
        if (userDao.updatePassword(id, hashed)) {
            String userMail = user.getMail();
            Locale locale = Locale.forLanguageTag(user.getuLanguage());
            try {
                mailService.sendPasswordChangeEmail(userMail, locale);

            } catch (Exception e) {
                LOGGER.error("Failed to send password change email to: {}", userMail, e);

            }
        }

    }

    @Transactional
    @Override
    public boolean updatePasswordWithCheck(UUID id, String password, String oldPassword) {

        User user = userDao.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id " + id.toString()));

        /// This checks if the old password, when encoded matches the provided encoded password.
        /// the encoded password is never decoded
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            LOGGER.warn("Old password does not match for user {}", id);
            return false;
        }
        updatePassword(id,password);
        return true;
    }

//    @Transactional
//    @Override
//    public boolean updatePassword(UUID optLoggedId, UUID id, String oldPassword, String password, String email) {
//        if(optLoggedId != null)
//        {
//            if(email != null){
//                //TODO send forgot password email
//                createTokenPasswordChange(email);
//            }
//
//        }
//    }

    @Transactional
    public boolean updatePassword(String password, UUID requestId) {
        User user = findUserByRequestId(requestId);
        updatePassword(user.getuId(), password);
        deleteTokenPasswordChange(requestId);
        return false;
    }

    @Override
    @Transactional(readOnly = true)
    public String getLanguage(UUID id) {
        return userDao.getLanguage(id);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public User createInvitedUser(String email) {
        // 1) si el mail ya existe, no creamos
        if (userDao.findByEmail(email).isPresent()) {
            throw new UserExistsException(email);
        }
        // 2) delegamos al DAO, que inserta con contraseña vacía e is_guest = true
        Optional<User> invited = userDao.createInvitedUser(email);
        return invited.orElseThrow(() -> new IllegalStateException("Error creating invited user"));
    }

    @Override
    @Transactional
    public Optional<ProfileStats> getFootballStatsByUserId(UUID id) {
        return userDao.getProfileStatsByUserId(id, Sports.FOOTBALL);
    }

    @Override
    @Transactional
    public Optional<ProfileStats> getTennisStatsByUserId(UUID id) {
        return userDao.getProfileStatsByUserId(id, Sports.TENNIS);
    }

    @Override
    @Transactional(readOnly = true)
    public int getNumberOfSessionsJoined(UUID id) {
        return userDao.getNumberOfSessionsJoined(id);
    }

    @Override
    @Transactional(readOnly = true)
    public int getNumberOfEventsJoined(UUID id) {
        return userDao.getNumberOfEventsJoined(id);
    }

    @Override
    @Transactional
    public void createTokenPasswordChange(String email) {

        User users = userDao.findByEmail(email).orElseThrow(() -> new InvalidEmailException(email));

        UUID id;
        id = users.getuId();
        String userMail = users.getMail();

        String userLanguage = users.getuLanguage();
        Locale locale = Locale.forLanguageTag(userLanguage);

        Optional<VerifyRequestModel> requestId = userDao.createVerificationRequest(id);

        UUID requestIdUUID = requestId.get().getRequestId();

        sendResetPasswordEmail(userMail, id, requestIdUUID, locale);
    }

    private void sendResetPasswordEmail(String email,UUID userId, UUID requestId, Locale locale) {
        try {
            mailService.sendPasswordResetEmail(email,userId, requestId, locale);
            LOGGER.info("Password reset email sent successfully to {}", email);
        } catch (Exception e) {
            LOGGER.error("Failed to send password reset email to {}, trying one more time", email, e);
            mailService.sendPasswordResetEmail(email,userId, requestId, locale);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getFriends(UUID id, int page, int pageSize) {
        User user = userDao.findById(id).orElseThrow(() -> new UserNotFoundException(id.toString()));
        return userDao.getFriends(user.getuId(), page, pageSize);
    }

    @Override
    public boolean isProfileOwner(UUID profileId, UUID loggedUserId) {
        return profileId.equals(loggedUserId);
    }

}

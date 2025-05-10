package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.exceptions.UserExistsException;
import ar.edu.itba.paw.models.UserStats;
import ar.edu.itba.paw.models.UserTennisStats;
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
import org.springframework.web.servlet.i18n.SessionLocaleResolver;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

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

    @Override
    @Transactional
    public Optional<User> createUser(String username, String password, String firstName, String lastName) {
        LOGGER.info("Creating user {}", username);
        Locale requestLocale = LocaleContextHolder.getLocale();
        String language = requestLocale.getLanguage();
        if (!language.equals("en") && !language.equals("es")) {
            language = "en";
        }
        Locale locale = Locale.forLanguageTag(language);

        Optional<User> u = userDao.findByUsername(username);
        if (u.isPresent()){
            throw new UserExistsException(username);
        }

            u =userDao.create(username,
                passwordEncoder.encode(password),
                language, firstName,lastName);

        LOGGER.info("Created user {}. Creating verificationRequest", username);
        VerifyRequestModel requestId = userDao.createVerificationRequest(u.get().getU_id());
        UUID requestIdUUID = requestId.getRequestId();

        // TODO: borrar este LOGGER, es solo para debug en produccion
        LOGGER.info("RequestId al crear el usuario: " + requestIdUUID.toString());

        LOGGER.info("Sending verification email to {} with verifID {}", username, requestIdUUID);

        mailService.sendVerifyUserEmail(username, requestIdUUID, locale);
        return u;
    }

    @Override
    @Transactional
    public void verifyUser(final UUID requestId) {

        LOGGER.info("Verifying user with request: {}", requestId);

        /// TODO custom exception
        VerifyRequestModel request = userDao.findVerificationRequest(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid requestId"));

// With this:
        String expirationDateString = request.getExpirationDate();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS");
        LocalDateTime expirationDate = LocalDateTime.parse(expirationDateString, formatter);


        if(LocalDateTime.now().isAfter(expirationDate)){
            /// TODO custom exception
            userDao.deleteVerificationRequest(requestId);
            throw new IllegalArgumentException("Expired expiration date");
        }
        userDao.verifyUser(requestId);
        userDao.deleteVerificationRequest(requestId);
    }

    @Override
    public void resendVerificationMail(String email) {
        Optional<User> user = userDao.findByEmail(email);

        if (user.isEmpty()) {
            return;
        }

        User existingUser = user.get();
        String userMail = existingUser.getMail();
        String userLanguage = existingUser.getU_language();
        Locale locale = Locale.forLanguageTag(userLanguage);

        VerifyRequestModel existingRequest = userDao.getVerificationRequest(existingUser.getU_id());
        UUID requestId;

        if (existingRequest != null) {
            if(existingRequest.isExpired()){
                userDao.deleteVerificationRequest(existingRequest.getRequestId());
                VerifyRequestModel newRequest = userDao.createVerificationRequest(existingUser.getU_id());
                requestId = newRequest.getRequestId();
            }
            else{
                requestId = existingRequest.getRequestId();
            }
        } else {
            VerifyRequestModel newRequest = userDao.createVerificationRequest(existingUser.getU_id());
            requestId = newRequest.getRequestId();
        }

        mailService.sendVerifyUserEmail(userMail, requestId, locale);
        LOGGER.info("Resending mail with request ID: {}", requestId);
    }


    @Override
    public Optional<User> findUserById(UUID id) {
        return userDao.findById(id);
    }

    @Override
    public Optional<User> findUserByUsername(String username) {
        return userDao.findByUsername(username);
    }

    @Override
    public Optional<User> findUserByEmail(String email) {
        return userDao.findByEmail(email);
    }

    @Override
    public Optional<User> findGuestByMail(String mail) {
        return userDao.findGuestByMail(mail);
    }

    @Override
    public Optional<User> findUserByRequestId(UUID requestId) {
        return userDao.findVerificationRequest(requestId)
                .map(VerifyRequestModel::getUserId)
                .flatMap(userDao::findById);
    }


    @Override
    public void deleteTokenPasswordChange(UUID requestId) {
        userDao.deleteVerificationRequest(requestId);
    }

    @Override
    public boolean isTokenValid(UUID requestId){
        Optional<VerifyRequestModel> request = userDao.findVerificationRequest(requestId);
        if(request.isEmpty()){
            return false;
        }
        String expirationDateString = request.get().getExpirationDate();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS");
        LocalDateTime expirationDate = LocalDateTime.parse(expirationDateString, formatter);

        return !LocalDateTime.now().isAfter(expirationDate);
    }

    @Override
    @Transactional
    public boolean registerGuest(UUID userId, String rawPassword,long sessionId) {

        LOGGER.info("Register guest with ID {}", userId);

        Optional<User> u = userDao.findById(userId);

        if(u.isPresent() && !u.get().isGuest()) {
            throw new IllegalStateException("User is not guest");
        }
        String hashed = passwordEncoder.encode(rawPassword);

        boolean updated = userDao.registerGuest(userId, hashed);
        if (!updated) {
            throw new IllegalStateException("Not possible to regist " + userId);
        }
        sessionService.joinSession(userId,sessionId);
        LOGGER.info("Guest with ID {} registered successfully and joined to session {}", userId, sessionId);

        return true;

    }

    //TODO meterle algunos loggers a alguna cosa más?
    @Override
    public boolean updateUserDetails(UUID id,
                                     String password,
                                     String firstName,
                                     String lastName) {
        return userDao.updateUserDetails(
                id,
                passwordEncoder.encode(password),
                firstName,
                lastName
        );
    }

    @Override
    public boolean updateUserDetailsWithoutPassword(UUID id,
                                                    String firstName,
                                                    String lastName,
                                                    String language) {
        return userDao.updateUserDetailsWithoutPassword(
                id,
                firstName,
                lastName,
                language
        );
    }

    @Override
    public boolean updatePassword(UUID id, String newPassword) {
        String hashed = passwordEncoder.encode(newPassword);
        if (userDao.updatePassword(id, hashed)) {
            User user = userDao.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));
            String userMail = user.getMail();

            Locale locale = Locale.forLanguageTag(user.getU_language());
            mailService.sendPasswordChangeEmail(userMail, locale);
            return true;
        }
        return false;
    }

    @Override
    public boolean updatePassword(String password, String repeatPassword, UUID requestId) {
        Optional<User> user = findUserByRequestId(requestId);
        if (password.equals(repeatPassword)) {
            updatePassword(user.get().getU_id(), password);
            deleteTokenPasswordChange(requestId);
            return true;
        }
        return false;
    }

    @Override
    public String getLanguage(UUID id) {
        return userDao.getLanguage(id);
    }

    @Override
    public void changeUserLocale(String language, HttpServletRequest request) {
        if (language != null) {
            Locale newLocale = Locale.forLanguageTag(language);
            LocaleContextHolder.setLocale(newLocale);
            request.getSession().setAttribute(SessionLocaleResolver.LOCALE_SESSION_ATTRIBUTE_NAME, newLocale);
        }
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Optional<User> createInvitedUser( String email) {
        // 1) si el mail ya existe, no creamos
        if (userDao.findByUsername(email).isPresent()) {
            return Optional.empty();
        }
        // 2) delegamos al DAO, que inserta con contraseña vacía e is_guest = true
        Optional<User> invited = userDao.createInvitedUser( email);
        return invited;
    }

    @Override
    public UserStats getFootballStatsByUserId(UUID id){
        return userDao.getFootballStatsByUserId(id);
    }

    @Override
    public UserTennisStats getTennisStatsByUserId(UUID id){
        return userDao.getTennisStatsByUserId(id);
    }

    @Override
    public int getMyTotalSessions(UUID id){
        return userDao.getMyTotalSessions(id);
    }

    @Override
    public int getMyTotalEvents(UUID id){
        return userDao.getMyTotalEvents(id);
    }

    @Override
    public void createTokenPasswordChange(String email){

        Optional<User> users = userDao.findByEmail(email);
        UUID id;
        if(users.isPresent()){
            id=users.get().getU_id();
        }else {
            return;
        }
        User user = userDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        String userMail = user.getMail();

        String userLanguage = user.getU_language();
        Locale locale = Locale.forLanguageTag(userLanguage);

        VerifyRequestModel requestId = userDao.createVerificationRequest(id);

        UUID requestIdUUID = requestId.getRequestId();

        mailService.sendPasswordResetEmail(userMail, requestIdUUID, locale);
    }

}

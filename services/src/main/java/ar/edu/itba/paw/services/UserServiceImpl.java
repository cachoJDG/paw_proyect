package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.exceptions.InvalidRequestId;
import ar.edu.itba.paw.interfaces.exceptions.UserExistsException;
import ar.edu.itba.paw.interfaces.exceptions.UserNotFoundException;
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

//    @Override
//    @Transactional
//    public void createUser(String username, String password, String firstName, String lastName) {
//
//        Locale requestLocale = LocaleContextHolder.getLocale();
//        String language = requestLocale.getLanguage();
//        if (!language.equals("en") && !language.equals("es")) {
//            language = "en";
//        }
//
//        Locale locale = Locale.forLanguageTag(language);
//
//        Optional<User> u = userDao.findByUsername(username);
//        if (u.isPresent()){
//            throw new UserExistsException(username);
//        }
//
//            u =userDao.create(username,
//                passwordEncoder.encode(password),
//                language, firstName,lastName);
//        if (u.isEmpty()) {
//            throw new RuntimeException("Error creating user");
//        }
//
//        VerifyRequestModel requestId = userDao.createVerificationRequest(u.get().getU_id());
//
//        UUID requestIdUUID = requestId.getRequestId();
//
//        mailService.sendVerifyUserEmail(username, requestIdUUID, locale);
//        LOGGER.info("Created user {}. Creating verificationRequest", username);
//    }

    @Override
    @Transactional
    public void createUser(String username, String password, String firstName, String lastName) {
        // Paso a minuscula el username (mail en el register)
        username = username != null ? username.toLowerCase() : null;

        Locale requestLocale = LocaleContextHolder.getLocale();
        String language = requestLocale.getLanguage();
        if (!language.equals("en") && !language.equals("es")) {
            language = "en";
        }

        Locale locale = Locale.forLanguageTag(language);

        Optional<User> u = userDao.findByUsername(username);
        if (u.isPresent()) {
            throw new UserExistsException(username);
        }

        u = userDao.create(username, passwordEncoder.encode(password), language, firstName, lastName);
        if (u.isEmpty()) {
            throw new RuntimeException("Error creating user");
        }

        VerifyRequestModel requestId = userDao.createVerificationRequest(u.get().getU_id());
        UUID requestIdUUID = requestId.getRequestId();

        mailService.sendVerifyUserEmail(username, requestIdUUID, locale);
        LOGGER.info("Created user {}. Creating verificationRequest", username);
    }

    @Override
    @Transactional
    public void verifyUser(final UUID requestId) {

        LOGGER.info("Verifying user with request: {}", requestId);


        VerifyRequestModel request = userDao.getVerificationRequest(requestId)
                .orElseThrow(() -> new InvalidRequestId("Invalid Request Id"));


        if(request.isExpired()){
            userDao.deleteVerificationRequest(requestId);
            throw new InvalidRequestId("Invalid Request Id");
        }
        userDao.verifyUser(requestId);
        userDao.deleteVerificationRequest(requestId);
    }

    @Override
    @Transactional
    public void resendVerificationMail(String email) {
        Optional<User> user = userDao.findByEmail(email);

        if (user.isEmpty()) {
            return;
        }

        User existingUser = user.get();
        String userMail = existingUser.getMail();
        String userLanguage = existingUser.getU_language();
        Locale locale = Locale.forLanguageTag(userLanguage);

        Optional<VerifyRequestModel> existingRequest = userDao.getVerificationRequest(existingUser.getU_id());
        UUID requestId;

        /// TODO considerando que createVerificationRequest borra la que ya habia si es que existe
        /// capaz esta cadena de ifs puede ser mas eficiente pero no me da para hacerlo ahora
        if (existingRequest.isPresent()) {
            if(existingRequest.get().isExpired()){
                userDao.deleteVerificationRequest(existingRequest.get().getRequestId());
                VerifyRequestModel newRequest = userDao.createVerificationRequest(existingUser.getU_id());
                requestId = newRequest.getRequestId();
            }
            else{
                requestId = existingRequest.get().getRequestId();
            }
        } else {
            VerifyRequestModel newRequest = userDao.createVerificationRequest(existingUser.getU_id());
            requestId = newRequest.getRequestId();
        }

        mailService.sendVerifyUserEmail(userMail, requestId, locale);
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
        return userDao.findByUsername(username);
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
        if(userDao.getVerificationRequest(requestId).isEmpty()){
            throw new InvalidRequestId("Invalid Request Id");
        }
        return userDao.getVerificationRequest(requestId)
                .map(VerifyRequestModel::getUserId)
                .flatMap(userDao::findById).orElseThrow(() -> new UserNotFoundException(requestId.toString()));
    }


    @Override
    @Transactional
    public void deleteTokenPasswordChange(UUID requestId) {
        userDao.deleteVerificationRequest(requestId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isTokenValid(UUID requestId){
        Optional<VerifyRequestModel> request = userDao.getVerificationRequest(requestId);
        return request.filter(verifyRequestModel -> !verifyRequestModel.isExpired()).isPresent();


    }

    @Override
    @Transactional
    public void registerGuest(UUID userId, String rawPassword, long sessionId) {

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

    }


    @Override
    @Transactional
    public void updateUserDetails(UUID id,
                                  String password,
                                  String firstName,
                                  String lastName) {
        if(userDao.findById(id).isEmpty()){
            throw new UserNotFoundException(id.toString());
        }

        LOGGER.info("User with ID {} updating", id);
        if(!userDao.updateUserDetails(
                id,
                passwordEncoder.encode(password),
                firstName,
                lastName
        )){
         throw new RuntimeException("Error updating user");
        }

    }

    @Override
    @Transactional
    public void updateUserDetailsWithoutPassword(UUID id,
                                                 String firstName,
                                                 String lastName,
                                                 String language) {
        if(userDao.findById(id).isEmpty()){
            throw new UserNotFoundException(id.toString());
        }
        if(!userDao.updateUserDetailsWithoutPassword(
                id,
                firstName,
                lastName,
                language
        )){
            throw new RuntimeException("Error updating user");
        }
    }

    /// TODO xq hay 2 update passwords?
    @Override
    @Transactional
    public void updatePassword(UUID id, String newPassword) {
        LOGGER.info("Changing password for user {}", id);
        User user = userDao.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id "+ id.toString()));

        String hashed = passwordEncoder.encode(newPassword);
        if (userDao.updatePassword(id, hashed)) {

            String userMail = user.getMail();

            Locale locale = Locale.forLanguageTag(user.getU_language());
            mailService.sendPasswordChangeEmail(userMail, locale);
        }
    }

    @Override
    @Transactional
    public boolean updatePassword(String password, String repeatPassword, UUID requestId) {
        User user = findUserByRequestId(requestId);
        if (password.equals(repeatPassword)) {
            updatePassword(user.getU_id(), password);
            deleteTokenPasswordChange(requestId);
            return true;
        }
        return false;
    }

    @Override
    @Transactional(readOnly = true)
    public String getLanguage(UUID id) {
        return userDao.getLanguage(id);
    }

    @Override
    @Transactional
    public void changeUserLocale(String language, HttpServletRequest request) {
        if (language != null) {
            Locale newLocale = Locale.forLanguageTag(language);
            LocaleContextHolder.setLocale(newLocale);
            request.getSession().setAttribute(SessionLocaleResolver.LOCALE_SESSION_ATTRIBUTE_NAME, newLocale);
        }
    }


    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public User createInvitedUser(String email) {
        // 1) si el mail ya existe, no creamos
        if (userDao.findByUsername(email).isPresent()) {
            throw new UserExistsException("USER ALREADY EXISTS" + email);
        }
        // 2) delegamos al DAO, que inserta con contraseña vacía e is_guest = true
        Optional<User> invited = userDao.createInvitedUser( email);
        return invited.orElseThrow(() -> new IllegalStateException("Error creating invited user"));
    }

    @Override
    @Transactional
    public UserStats getFootballStatsByUserId(UUID id){
        return userDao.getFootballStatsByUserId(id);
    }

    @Override
    @Transactional
    public UserTennisStats getTennisStatsByUserId(UUID id){
        return userDao.getTennisStatsByUserId(id);
    }

    @Override
    @Transactional(readOnly = true)
    public int getMyTotalSessions(UUID id){
        return userDao.getMyTotalSessions(id);
    }

    @Override
    @Transactional(readOnly = true)
    public int getMyTotalEvents(UUID id){
        return userDao.getMyTotalEvents(id);
    }

    @Override
    @Transactional
    public void createTokenPasswordChange(String email){

        User users = userDao.findByEmail(email).orElseThrow(() -> new UserNotFoundException(email));

        UUID id;
        id = users.getU_id();

        String userMail = users.getMail();

        String userLanguage = users.getU_language();
        Locale locale = Locale.forLanguageTag(userLanguage);

        VerifyRequestModel requestId = userDao.createVerificationRequest(id);

        UUID requestIdUUID = requestId.getRequestId();

        mailService.sendPasswordResetEmail(userMail, requestIdUUID, locale);
    }

}

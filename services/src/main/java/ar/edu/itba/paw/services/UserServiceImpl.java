package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.MailService;
import ar.edu.itba.paw.persistenceinterface.UserDao;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;


@Service
public class UserServiceImpl implements UserService {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;
    private final MailService mailService;

    @Autowired
    public UserServiceImpl(final UserDao userDao, final PasswordEncoder passwordEncoder, final MailService mailService) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
        this.mailService = mailService;
    }

    @Override
    public Optional<User> createUser(String username, String password) {
        Locale requestLocale = LocaleContextHolder.getLocale();
        String language = requestLocale.getLanguage(); // "en", "es"
        // en caso de que no sea ni ingles ni español
        if (!language.equals("en") && !language.equals("es")) {
            language = "en";
        }

        Locale locale = Locale.forLanguageTag(language);
        mailService.sendWelcomeEmail(username, locale);

        Optional<User> user = userDao.create(username, passwordEncoder.encode(password), language);
        return user;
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
    public boolean updateUserDetails(UUID id, String password, String firstName, String lastName, String gender, LocalDate birthDate) {
        return userDao.updateUserDetails(id,passwordEncoder.encode(password),firstName,lastName,gender,birthDate);
    }

    @Override
    public boolean updateUserDetailsWithoutPassword(UUID id, String firstName, String lastName, String gender, String language) {
        return userDao.updateUserDetailsWithoutPassword(id,firstName,lastName,gender,language);
    }

    @Override
    public boolean updatePassword(UUID id, String newPassword) {
        if (userDao.updatePassword(id, passwordEncoder.encode(newPassword))) {
            User user = userDao.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
            String userLanguage = user.getU_language();
            Locale locale = Locale.forLanguageTag(userLanguage);

            mailService.sendPasswordChangeEmail(user.getMail(), locale);
            return true;
        }
        return false;
    }

    @Override
    public String getLanguage(UUID id) {
        return userDao.getLanguage(id);
    }

}

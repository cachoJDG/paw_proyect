package ar.edu.itba.paw.services;

import ar.edu.itba.paw.persistenceinterface.UserDao;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;


@Service
public class UserServiceImpl implements UserService {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserServiceImpl(final UserDao userDao, final PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Optional<User> createUser(String username, String password) {
        Optional<User> user = userDao.create(username, passwordEncoder.encode(password));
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
        return userDao.updatePassword(id, passwordEncoder.encode(newPassword));

    }

    @Override
    public Optional<User> createAnonymousUser(String firstName, String lastName) {
        return userDao.createAnonymous(firstName, lastName);
    }


}

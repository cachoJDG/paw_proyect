package ar.edu.itba.paw.services;

import ar.edu.itba.paw.persistenceinterface.UserDao;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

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
       Optional<User> u = userDao.findByUsername(username);
       System.out.println(u.get());
       return u;
    }


}

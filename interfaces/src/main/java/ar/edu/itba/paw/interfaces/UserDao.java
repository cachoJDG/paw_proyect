package ar.edu.itba.paw.interfaces;

import ar.itba.edu.paw.models.User;

public interface UserDao {
    User create(String email, String password);
}

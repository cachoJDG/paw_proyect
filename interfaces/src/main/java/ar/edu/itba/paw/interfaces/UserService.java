package ar.edu.itba.paw.interfaces;

import ar.itba.edu.paw.models.User;

public interface UserService {

    User createUser(String email, String password);
}

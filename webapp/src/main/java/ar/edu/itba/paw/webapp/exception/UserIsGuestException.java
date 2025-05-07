package ar.edu.itba.paw.webapp.exception;

import org.springframework.security.core.AuthenticationException;

public class UserIsGuestException extends AuthenticationException {
    public UserIsGuestException(String message) {
        super(message);
    }
}

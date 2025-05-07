package ar.edu.itba.paw.webapp.exception;


import org.springframework.security.core.AuthenticationException;

public class UserIsNotVerifiedException extends AuthenticationException {
    public UserIsNotVerifiedException(String message) {
        super(message);
    }


}

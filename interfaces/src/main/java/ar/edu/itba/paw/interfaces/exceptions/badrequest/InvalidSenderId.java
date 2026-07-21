package ar.edu.itba.paw.interfaces.exceptions.badrequest;

import java.util.UUID;

public class InvalidSenderId extends BadRequestException {
    private static final String DEFAULT_MESSAGE = "exception.friend.AlreadyExists";


    public InvalidSenderId() {
        super(DEFAULT_MESSAGE);
    }
}

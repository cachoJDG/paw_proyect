package ar.edu.itba.paw.interfaces.exceptions;

public class ParticipantLimitExceededException extends RuntimeException {
    public ParticipantLimitExceededException(String msg) {
        super(msg);
    }
}
package ar.edu.itba.paw.webapp.exception;

public class ParticipantLimitExceededException extends RuntimeException {
    public ParticipantLimitExceededException(String msg) {
        super(msg);
    }
}
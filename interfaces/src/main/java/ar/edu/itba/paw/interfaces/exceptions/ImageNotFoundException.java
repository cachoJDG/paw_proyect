package ar.edu.itba.paw.interfaces.exceptions;

public class ImageNotFoundException extends RuntimeException {
    private static final String DEFAULT_MESSAGE = "Image not found";

    public ImageNotFoundException(){
        super(DEFAULT_MESSAGE);
    }

    public ImageNotFoundException(String message) {
        super(message);
    }
}

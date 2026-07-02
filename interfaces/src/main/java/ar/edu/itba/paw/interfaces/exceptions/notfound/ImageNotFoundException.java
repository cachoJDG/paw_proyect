package ar.edu.itba.paw.interfaces.exceptions.notfound;

public class ImageNotFoundException extends NotFoundException {
    private static final String DEFAULT_MESSAGE = "exception.image.NotFound";

    public ImageNotFoundException(){
        super(DEFAULT_MESSAGE);
    }

    public ImageNotFoundException(String message) {
        super(message);
    }
}

package ar.edu.itba.paw.webapp.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidPageException extends RuntimeException {
    private final int page;

    public InvalidPageException(int page) {
        super();
        this.page = page;
    }

    public int getPage() {
        return page;
    }
}
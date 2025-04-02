package ar.edu.itba.paw.webapp.exception;

import java.io.Serial;

public class PageNotFoundException extends RuntimeException {

  @Serial
  private static final long serialVersionUID = 1L;

  public PageNotFoundException() {
    super();
  }

  public PageNotFoundException(String message) {
    super(message);
  }

  public PageNotFoundException(String message, Throwable cause) {
    super(message, cause);
  }

  public PageNotFoundException(Throwable cause) {
    super(cause);
  }

  public PageNotFoundException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
    super(message, cause, enableSuppression, writableStackTrace);
  }
}

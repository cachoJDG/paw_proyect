package ar.edu.itba.paw.webapp.form.rest.user;

import javax.validation.constraints.Size;
import java.util.UUID;

public class PasswordChangeWithTokenForm {
    @Size(min = 6, max = 20, message = "password must be between 6 and 20 characters long")
    private String password;

    private UUID requestToken;

    public PasswordChangeWithTokenForm() {
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public UUID getRequestToken() {
        return requestToken;
    }

    public void setRequestToken(UUID requestToken) {
        this.requestToken = requestToken;
    }
}

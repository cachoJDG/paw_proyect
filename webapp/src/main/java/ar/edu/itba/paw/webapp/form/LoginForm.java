package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.Email;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class LoginForm {

    @Size(min = 1)
    @Email
    private String username;

    @Size(min = 1)
    private String password;

    private boolean rememberMe;

    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    public boolean getRememberme() {
        return rememberMe;
    }
    public void setRememberme(boolean rememberMe) {
        this.rememberMe = rememberMe;
    }
}

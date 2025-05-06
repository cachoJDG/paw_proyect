package ar.edu.itba.paw.webapp.form.user;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import ar.edu.itba.paw.webapp.form.annotations.PasswordMatches;


@PasswordMatches
public class PasswordForm {

    @Size(min = 6, max = 25)
    private String password;
    @NotBlank
    private String repeatPassword;

    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }
    public String getRepeatPassword() {
        return repeatPassword;
    }
    public void setRepeatPassword(String repeatPassword) {
        this.repeatPassword = repeatPassword;
    }


}

package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

//aca habria que poner una FieldMatch annotation
//para validar el password y confirm password
//pero hay que crearla a mano.

//no me esta agarrando las anotaciones bien con los mensajes
//de i18n
public class UserForm {
    @Size(min = 10, max = 100)
    @Pattern(regexp = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")
    private String username;
    @Size(min = 6, max = 100)
    private String password;
    @Size(min = 6, max = 100)

    private String repeatPassword;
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
    public String getRepeatPassword() {
        return repeatPassword;
    }
    public void setRepeatPassword(String repeatPassword) {
        this.repeatPassword = repeatPassword;
    }
}
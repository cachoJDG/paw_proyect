package ar.edu.itba.paw.webapp.form.user;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class UserInvitationForm {

    // Para invitar usuario existente
    @NotBlank
    @Email
    private String email;

    // Para invitar nuevo usuario
    @Size(min = 1, max = 50)
    private String name;

    @Size(max = 500)
    private String message;



    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}

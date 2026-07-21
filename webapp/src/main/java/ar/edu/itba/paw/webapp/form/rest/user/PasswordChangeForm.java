package ar.edu.itba.paw.webapp.form.rest.user;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;

public class PasswordChangeForm {
    @NotEmpty(message = "{passwordChangeForm.oldPassword.empty}")
    private String oldPassword;

    @Size(min = 6, max = 20, message = "{passwordChangeForm.newPassword.size}")
    private String newPassword;

    public PasswordChangeForm() {
    }

    public String getOldPassword() {
        return oldPassword;
    }

    public void setOldPassword(String oldPassword) {
        this.oldPassword = oldPassword;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}

package ar.edu.itba.paw.webapp.form.rest.user;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotNull;
import java.util.UUID;

public class FriendRequestForm {
    @NotNull(message = "{friendRequestForm.senderId.null}")
    UUID senderId;

    @NotNull
    @Email(message = "{friendRequestForm.email.invalid}")
    String recipientEmail;

    public UUID getSenderId() {
        return senderId;
    }

    public void setSenderId(UUID senderId) {
        this.senderId = senderId;
    }

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public void setRecipientEmail(String recipientEmail) {
        this.recipientEmail = recipientEmail;
    }
}

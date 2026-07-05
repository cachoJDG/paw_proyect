package ar.edu.itba.paw.webapp.form.rest.common;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

public class UserIdForm {


    @NotEmpty(message = "{userId.form.empty}")
    private List<@NotNull(message = "{userId.form.null.field}") UUID> userId;

    public UserIdForm() {

    }

    public List<UUID> getUserId() {
        return userId;
    }

    public void setUserId(List<UUID> userId) {
        this.userId = userId;
    }
}

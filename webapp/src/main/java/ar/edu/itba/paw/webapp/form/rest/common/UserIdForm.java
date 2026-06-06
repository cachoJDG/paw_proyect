package ar.edu.itba.paw.webapp.form.rest.common;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

public class UserIdForm {


    @NotEmpty
    private List<@NotNull UUID> userId;

    public UserIdForm() {

    }

    public List<UUID> getUIdList() {
        return userId;
    }

    public void setUserId(List<UUID> userId) {
        this.userId = userId;
    }
}

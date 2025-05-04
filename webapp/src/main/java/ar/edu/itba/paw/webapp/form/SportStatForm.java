package ar.edu.itba.paw.webapp.form;

import java.util.UUID;

public abstract class SportStatForm {

    private UUID userId;
    private Integer team;

    public SportStatForm() {
        this.userId = null;
        this.team = 0;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public Integer getTeam() {
        return team;
    }

    public void setTeam(Integer team) {
        this.team = team;
    }
}

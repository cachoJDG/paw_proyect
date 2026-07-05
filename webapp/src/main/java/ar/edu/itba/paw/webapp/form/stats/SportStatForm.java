package ar.edu.itba.paw.webapp.form.stats;


import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.UUID;

public class SportStatForm{

    @NotNull(message = "{sportStatForm.userId.null}")
    private UUID userId;

    @NotNull(message = "{sportStatForm.team.null}")
    @Min(value = 0, message = "{sportStatForm.team.min}")
    @Max(value = 2, message = "{sportStatForm.team.max}")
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

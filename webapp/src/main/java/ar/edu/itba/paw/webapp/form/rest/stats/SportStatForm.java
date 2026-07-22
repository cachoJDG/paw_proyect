package ar.edu.itba.paw.webapp.form.rest.stats;


import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.UUID;

public class SportStatForm{

    @NotNull(message = "{sportStatForm.userId.null}")
    private UUID userId;

    @Min(0)
    @Max(2)
    private int team;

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

    public int getTeam() {
        return team;
    }

    public void setTeam(int team) {
        this.team = team;
    }



}

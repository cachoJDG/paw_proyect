package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.models.Location;
import ar.edu.itba.paw.webapp.form.annotations.LocationConstraint;
import ar.edu.itba.paw.webapp.form.annotations.MaxParticipantsCheck;

import javax.validation.constraints.*;

@MaxParticipantsCheck
public class EditGroupForm {

    @Size(min = 4, max = 100)
    private String description;

    @LocationConstraint
    private String location;

    @NotNull
    @Max(value = 50)
    private Integer maxPlayers;

    @NotBlank
    @Size (max = 50)
    private String groupName;

    private Long sessionID;

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Integer getMaxPlayers() {
        return maxPlayers;
    }
    public void setMaxPlayers(Integer maxPlayers) {
        this.maxPlayers = maxPlayers;
    }
    public String getGroupName() {
        return groupName;
    }
    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }
    public Long getSessionID() {
        return sessionID;
    }
    public void setSessionID(Long sessionID) {
        this.sessionID = sessionID;
    }
}

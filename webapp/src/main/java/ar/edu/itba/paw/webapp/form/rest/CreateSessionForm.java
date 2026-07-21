package ar.edu.itba.paw.webapp.form.rest;

import ar.edu.itba.paw.models.Location;
import ar.edu.itba.paw.webapp.form.annotations.LocationConstraint;
import ar.edu.itba.paw.webapp.form.annotations.SportCheck;

import javax.validation.constraints.*;

public class CreateSessionForm {

    @SportCheck(message = "{SportCheck.CreateSessionForm.sport}")
    private String sport;

    @Size(min = 4, max = 100, message = "{Size.CreateSessionForm.description}")
    private String description;

    @NotEmpty(message = "{NotNull.CreateSessionForm.location}")
    @LocationConstraint
    private String location;

    @NotNull(message = "{NotNull.CreateSessionForm.maxPlayers}")
    @Min(value = 2, message = "{Min.CreateSessionForm.maxPlayers}")
    @Max(value = 50, message = "{Max.CreateSessionForm.maxPlayers}")
    private Integer maxPlayers;

    @NotBlank(message = "{NotBlank.CreateSessionForm.groupName}")
    @Size(max = 50, message = "{Size.CreateSessionForm.groupName}")
    private String groupName;

    private boolean isPrivate;

    public boolean getIsPrivate() {
        return isPrivate;
    }

    public void setIsPrivate(boolean isPrivate) {
        this.isPrivate = isPrivate;
    }

    public String getGroupName() {
        return groupName;
    }

    public String getSport() {
        return sport;
    }

    public void setSport(String sport) {
        this.sport = sport;
    }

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

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public Location getLocationEnum() {
        if (location == null || location.trim().isEmpty()) {
            return null;
        }
        return Location.fromDisplayName(location);
    }
}

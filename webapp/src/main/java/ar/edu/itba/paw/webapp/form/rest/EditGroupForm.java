package ar.edu.itba.paw.webapp.form.rest;

import ar.edu.itba.paw.models.Location;
import ar.edu.itba.paw.webapp.form.annotations.LocationConstraint;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class EditGroupForm {

    @Size(max = 100, message = "{Size.CreateSessionForm.description}")
    private String description;

    @LocationConstraint
    private String location;

    @Pattern(regexp = ".*\\S.*", message = "El nombre no puede estar vacío ni tener solo espacios")
    @Size(max = 50)
    private String groupName;

    @Min(value = 2, message = "{Min.CreateSessionForm.maxPlayers}")
    @Max(value = 50, message = "{Max.CreateSessionForm.maxPlayers}")
    private Integer maxPlayers;

    private Long imageId;

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }

    public Integer getMaxPlayers() { return maxPlayers; }
    public void setMaxPlayers(Integer maxPlayers) { this.maxPlayers = maxPlayers; }

    public Long getImageId(){
        return imageId;
    }
    public void setImageId(Long imageId){
        this.imageId = imageId;
    }

    public Location getLocationEnum() {
        if (location == null || location.trim().isEmpty()) {
            return null;
        }
        return Location.fromDisplayName(location);
    }
}
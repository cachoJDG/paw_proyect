package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.webapp.form.annotations.LocationConstraint;
import ar.edu.itba.paw.webapp.form.annotations.SportCheck;

import javax.validation.constraints.*;

public class SessionCreateForm {

    //private Sports sport;
    @SportCheck
    private String sport;

    @Size(min = 4, max = 100)
    private String description;

    @LocationConstraint
    private String location;

    @Min(value = 2)
    @Max(value = 50)
    private int maxPlayers;
    
    @NotBlank
    @Size (max = 50)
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
    public int getMaxPlayers() {
        return maxPlayers;
    }
    public void setMaxPlayers(int maxPlayers) {
        this.maxPlayers = maxPlayers;
    }
    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }
    


}

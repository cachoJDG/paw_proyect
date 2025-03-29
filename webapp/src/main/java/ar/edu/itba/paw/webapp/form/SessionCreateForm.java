package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.models.Sports;

import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class SessionCreateForm {


    //private Sports sport;
    private String sport;

    @Size(min = 1, max = 100)
    private String description;

    @Size(min = 1, max = 50)
    private String location;

    @Size(min = 2, max = 15)
    @Pattern(regexp = "[0-9]+")
    private String maxPlayers;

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
    public String getMaxPlayers() {
        return maxPlayers;
    }
    public void setMaxPlayers(String maxPlayers) {
        this.maxPlayers = maxPlayers;
    }


}

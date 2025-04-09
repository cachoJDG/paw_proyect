package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.models.Sports;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class SessionCreateForm {


    //private Sports sport;
    private String sport;

    @Size(min = 1, max = 100)
    private String description;

    @Size(min = 1, max = 50)
    private String location;

    @Min(value = 1, message = "El número mínimo de participantes es 1")
    @Max(value = 20, message = "El número máximo de participantes es 20")
    private int maxPlayers;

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


}

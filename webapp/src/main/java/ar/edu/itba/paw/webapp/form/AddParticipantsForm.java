package ar.edu.itba.paw.webapp.form;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AddParticipantsForm {
    private List<UUID> newParticipants = new ArrayList<>();

    // getters & setters
    public List<UUID> getNewParticipants() { return newParticipants; }
    public void setNewParticipants(List<UUID> newParticipants) { this.newParticipants = newParticipants; }
}
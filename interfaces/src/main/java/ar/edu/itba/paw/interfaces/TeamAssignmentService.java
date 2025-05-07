package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.TeamAssignment;
import ar.edu.itba.paw.models.User;
import java.util.*;


public interface TeamAssignmentService {

    TeamAssignment buildBase(long eventId, long sessionId);

    TeamAssignment buildFull(long eventId, long sessionId);

    List<User> getSessionParticipantsNotInMatch(long sessionId, long eventId);

}

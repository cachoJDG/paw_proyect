package ar.edu.itba.paw.interfaces;

public interface InvitationService {

    public boolean inviteNewUser(long sessionId, String name, String email, String message);
}

package ar.edu.itba.paw.interfaces;

public interface InvitationService {

    boolean inviteNewUser(long sessionId, String name, String email);
}

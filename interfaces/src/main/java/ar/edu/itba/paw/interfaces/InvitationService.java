package ar.edu.itba.paw.interfaces;

import java.util.UUID;

public interface InvitationService {

    void inviteNewUser(long sessionId, String email);

    void createInvitation(long sessionId, UUID uuid);

    void acceptInvitation(long sessionId, UUID uuid);
}

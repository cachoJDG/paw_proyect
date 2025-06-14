package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvitationService {


    boolean inviteFriendsToSession(long sessionId, List<UUID> userIds);

    void inviteNewUser(long sessionId, String email);

    void createInvitation(long sessionId, UUID uuid);

    void acceptInvitation(long sessionId, UUID uuid);

    Optional<User> getInvitationBySessionIdAndUserId(long sessionId, UUID userId);

    List<User> getInvitataionsBySessionId(long sessionId, int page, int pageSize);
}

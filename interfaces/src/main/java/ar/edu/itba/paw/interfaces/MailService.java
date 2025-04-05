package ar.edu.itba.paw.interfaces;

import java.time.LocalDateTime;

public interface MailService {
    void sendWelcomeEmail(String to, String username);

    void sendNewMemberEmail(String to, String newMember);

    void sendNewEventEmail(String toString, String eventLocation, LocalDateTime eventDate, int maxPlayers,
            Long sessionId);
}

package ar.edu.itba.paw.interfaces;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Locale;

public interface MailService {
        void sendWelcomeEmail(String to, Locale locale);

        void sendNewMemberEmail(String to, String newMember, String groupName, String location, Long sessionId, Locale locale);

        void sendNewEventEmail(String to, String groupName, String eventLocation, Timestamp eventDate, int maxPlayers,
                               Long sessionId, Locale locale);

        void sendEventStatsEmail(String to, String eventLocation, int totalParticipants, Long sessionId, Locale locale);

        void sendPasswordChangeEmail(String to, Locale locale);
}

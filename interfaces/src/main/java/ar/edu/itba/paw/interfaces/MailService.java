package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Sports;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

public interface MailService {

        void sendVerifyUserEmail(String to, UUID requestIdUUID, Locale locale);

        void sendNewMemberEmail(String to, String newMember, String groupName, String location, Long sessionId,
                        Locale locale);

        void sendNewEventEmail(String to, String groupName, String eventLocation, LocalDateTime eventDate, int maxPlayers,
                               Long sessionId, Locale locale);

        void sendEventStatsEmail(String to, String eventLocation, LocalDateTime eventDate, int totalParticipants, Long sessionId, Long eventId, Locale locale);

        void sendPasswordChangeEmail(String to, Locale locale);

        void sendPasswordResetEmail(String to,UUID userId, UUID requestId, Locale locale);

        void sendExistingUserInvitationEmail(String to, String creatorName, String groupName,
                                             Sports sport, String location, int maxPlayers, Long sessionId, UUID userId, Locale locale);

        void sendNewUserInvitationEmail(String to, String creatorName, String groupName, UUID userId, Long sessionId, Locale locale);

        void sendCanceledEventEmail(String to, String groupName, String eventLocation, LocalDateTime eventDate, Long sessionId,
                                    Locale locale);

        void sendKickedOutEmail(String to, String creatorMail, String groupName, String location,
                        Locale locale);

        void sendEditedEventEmail(String to, String groupName, String location, LocalDateTime eventDate,
                                  int maxPlayers, String creator, Long sessionId, Locale locale);

        void sendSessionRequestEmail(String to, String groupName, String user, Long sessionId, Locale locale);

        void sendAcceptedRequestEmail(String to, String groupName, String creator, Sports sport, String location,
                                      int maxPlayers, Long sessionId, Locale locale);

        void sendRejectedRequestEmail(String to, String groupName, String creator, Locale locale);

        void sendFriendRequestEmail(String to, String from, UUID receiverId, Locale locale);

        void sendFriendRequestAcceptedEmail(String to, String from, String userName, UUID userId, Locale locale);

        void sendFriendRequestRejectedEmail(String to, String from, UUID userId, Locale locale);
}

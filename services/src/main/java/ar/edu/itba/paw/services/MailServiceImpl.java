package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.MailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.FileCopyUtils;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

@Service
public class MailServiceImpl implements MailService {

        private final JavaMailSender mailSender;
        private final TemplateEngine templateEngine;
        private final MessageSource messageSource;
        private final String senderEmail;
        private final String baseUrl;
        private String emailCss;

        private static final Logger LOGGER = LoggerFactory.getLogger(MailServiceImpl.class);

        public MailServiceImpl(JavaMailSender mailSender, TemplateEngine templateEngine, MessageSource messageSource,
                               @Value("${spring.mail.username}") String senderEmail,
                               @Value("${app.base-url:http://localhost:8080}") String baseUrl) {
                this.mailSender = mailSender;
                this.templateEngine = templateEngine;
                this.messageSource = messageSource;
                this.senderEmail = senderEmail;
                this.baseUrl = baseUrl;
                loadEmailCss();
        }

        private void loadEmailCss() {
                try {
                        ClassPathResource resource = new ClassPathResource("css/email.css");
                        Reader reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8);
                        emailCss = FileCopyUtils.copyToString(reader);
                } catch (IOException e) {
                        LOGGER.error("Error loading email CSS: {}", e.getMessage());
                        emailCss = "";
                }
        }


        @Override
        @Async
        public void sendVerifyUserEmail(String to, UUID requestIdUUID, Locale locale) {
                try {
                        final Context context = new Context(locale);
                        context.setVariable("email", to);
                        context.setVariable("requestId", requestIdUUID);
                        context.setVariable("emailCss", emailCss);
                        context.setVariable("baseUrl", baseUrl);

                        context.setVariable("welcomeTitle",
                                messageSource.getMessage("welcome.email.title", null, locale));
                        context.setVariable("welcomeGreeting",
                                messageSource.getMessage("welcome.email.greeting", new Object[] { to },
                                        locale));
                        context.setVariable("welcomeThankyou",
                                messageSource.getMessage("welcome.email.thankyou", null, locale));
                        context.setVariable("welcomeEntered",
                                messageSource.getMessage("welcome.email.entered", new Object[] { to },
                                        locale));
                        context.setVariable("welcomeYouCan",
                                messageSource.getMessage("welcome.email.you.can", null, locale));
                        context.setVariable("welcomeCreateSessions",
                                messageSource.getMessage("welcome.email.create.sessions", null, locale));
                        context.setVariable("welcomeTrackStats",
                                messageSource.getMessage("welcome.email.track.stats", null, locale));
                        context.setVariable("welcomeConnect",
                                messageSource.getMessage("welcome.email.connect", null, locale));
                        context.setVariable("welcomeStep",
                                messageSource.getMessage("welcome.email.step", null, locale));
                        context.setVariable("welcomeTakeLook",
                                messageSource.getMessage("welcome.email.take.look", null, locale));
                        context.setVariable("welcomeViewSessions",
                                messageSource.getMessage("welcome.email.view.sessions", null, locale));

                        context.setVariable("mailTeam",
                                messageSource.getMessage("mail.team", null, locale));
                        context.setVariable("mailFooter",
                                messageSource.getMessage("mail.footer", null, locale));

                        final String htmlContent = templateEngine.process("register-email", context);

                        final MimeMessage mimeMessage = mailSender.createMimeMessage();
                        final MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

                        message.setFrom(senderEmail);
                        message.setTo(to);
                        message.setSubject(messageSource.getMessage("welcome.email.title", null, locale));
                        message.setText(htmlContent, true);

                        mailSender.send(mimeMessage);

                } catch (MessagingException e) {
                        LOGGER.error("Error sending registration mail: {}", e.getMessage());
                } catch (Exception e) {
                        LOGGER.error("Unexpected error (registration mail): {}", e.getMessage());
                }
        }

        @Override
        @Async
        public void sendNewMemberEmail(String to, String newMember, String groupName, String location, Long sessionId,
                        Locale locale) {
                try {
                        final Context context = new Context(locale);
                        context.setVariable("creatorMail", to);
                        context.setVariable("competitorMail", newMember);
                        context.setVariable("groupName", groupName);
                        context.setVariable("location", location);
                        context.setVariable("sessionId", sessionId);
                        context.setVariable("emailCss", emailCss);
                        context.setVariable("baseUrl", baseUrl);

                        context.setVariable("newMemberTitle",
                                        messageSource.getMessage("member.email.title", null, locale));
                        context.setVariable("newMemberGreeting",
                                        messageSource.getMessage("member.email.greeting", new Object[] { to }, locale));
                        context.setVariable("newMemberGoodnews",
                                        messageSource.getMessage("member.email.goodnews", null, locale));
                        context.setVariable("newMemberNewmember",
                                        messageSource.getMessage("member.email.newmember", new Object[] { newMember },
                                                        locale));
                        context.setVariable("newMemberGroupName", messageSource.getMessage("member.email.group.details",
                                        new Object[] { groupName, location }, locale));
                        context.setVariable("newMemberViewSessions",
                                        messageSource.getMessage("member.email.view.sessions", null, locale));
                        context.setVariable("newMemberViewSessionsButton",
                                        messageSource.getMessage("member.email.view.sessions.button", null, locale));
                        context.setVariable("newMemberTeam",
                                        messageSource.getMessage("member.email.team", null, locale));
                        context.setVariable("newMemberFooter",
                                        messageSource.getMessage("member.email.footer", null, locale));

                        final String htmlContent = templateEngine.process("joined-session-email", context);
                        final MimeMessage mimeMessage = mailSender.createMimeMessage();
                        final MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

                        message.setFrom(senderEmail);
                        message.setTo(to);
                        message.setSubject(messageSource.getMessage("member.email.title", null, locale));
                        message.setText(htmlContent, true);

                        mailSender.send(mimeMessage);

                } catch (MessagingException e) {
                        LOGGER.error("Error sending new member mail: {}", e.getMessage());
                } catch (Exception e) {
                        LOGGER.error("Unexpected error (new member mail): {}", e.getMessage());
                }
        }

        @Override
        @Async
        public void sendNewEventEmail(String to, String groupName, String eventLocation, LocalDateTime eventDate,
                                      int maxPlayers,
                                      Long sessionId, Locale locale) {
                try {
                        final Context context = new Context(locale);
                        context.setVariable("competitor", to);
                        context.setVariable("groupName", groupName);
                        context.setVariable("eventLocation", eventLocation);
                        context.setVariable("eventDate", eventDate);
                        context.setVariable("maxPlayers", maxPlayers);
                        context.setVariable("sessionId", sessionId);
                        context.setVariable("emailCss", emailCss);
                        context.setVariable("baseUrl", baseUrl);

                        context.setVariable("newEventTitle",
                                        messageSource.getMessage("newevent.email.title", null, locale));
                        context.setVariable("newEventGreeting",
                                        messageSource.getMessage("newevent.email.greeting", new Object[] { to },
                                                        locale));
                        context.setVariable("newEventNewEvent",
                                        messageSource.getMessage("newevent.email.new.event", new Object[] { groupName },
                                                        locale));
                        context.setVariable("newEventEventDetails",
                                        messageSource.getMessage("newevent.email.event.details", null, locale));
                        context.setVariable("newEventLocation",
                                        messageSource.getMessage("newevent.email.location",
                                                        new Object[] { eventLocation }, locale));
                        context.setVariable("newEventDate",
                                        messageSource.getMessage("newevent.email.date", new Object[] { eventDate },
                                                        locale));
                        context.setVariable("newEventMaxParticipants",
                                        messageSource.getMessage("newevent.email.max.participants",
                                                        new Object[] { maxPlayers }, locale));
                        context.setVariable("newEventViewEvents",
                                        messageSource.getMessage("newevent.email.view.events", null, locale));
                        context.setVariable("newEventViewEventsButton",
                                        messageSource.getMessage("newevent.email.view.events.button", null, locale));
                        context.setVariable("newEventTeam",
                                        messageSource.getMessage("newevent.email.team", null, locale));
                        context.setVariable("newEventFooter",
                                        messageSource.getMessage("newevent.email.footer", null, locale));

                        final String htmlContent = templateEngine.process("new-event-email", context);
                        final MimeMessage mimeMessage = mailSender.createMimeMessage();
                        final MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

                        message.setFrom(senderEmail);
                        message.setTo(to);
                        message.setSubject(messageSource.getMessage("newevent.email.title", null, locale));
                        message.setText(htmlContent, true);

                        mailSender.send(mimeMessage);

                } catch (MessagingException e) {
                        LOGGER.error("Error sending new event mail: {}", e.getMessage());
                } catch (Exception e) {
                        LOGGER.error("Unexpected error (new event mail): {}", e.getMessage());
                }
        }

        @Override
        @Async
        public void sendEventStatsEmail(String to, String eventLocation, Timestamp eventDate, int totalParticipants, Long sessionId,
                                        Long eventId, Locale locale) {
                try {
                        final Context context = new Context(locale);
                        context.setVariable("competitor", to);
                        context.setVariable("eventName", eventLocation);
                        context.setVariable("eventDate", eventDate);
                        context.setVariable("totalParticipants", totalParticipants);
                        context.setVariable("sessionId", sessionId);
                        context.setVariable("eventId", eventId);
                        context.setVariable("emailCss", emailCss);
                        context.setVariable("baseUrl", baseUrl);

                        context.setVariable("statsTitle", messageSource.getMessage("stats.email.title", null, locale));
                        context.setVariable("statsGreeting",
                                        messageSource.getMessage("stats.email.greeting", new Object[] { to }, locale));
                        context.setVariable("statsIntro",
                                        messageSource.getMessage("stats.email.stats.intro", null, locale));
                        context.setVariable("statsEventLocation",
                                        messageSource.getMessage("stats.email.eventLocation",
                                                        new Object[] { eventLocation }, locale));
                        context.setVariable("statsEventDate",
                                        messageSource.getMessage("stats.email.eventDate",
                                                        new Object[] { eventDate }, locale));
                        context.setVariable("statsTotalParticipants",
                                        messageSource.getMessage("stats.email.totalParticipants",
                                                        new Object[] { totalParticipants },
                                                        locale));
                        context.setVariable("statsViewDashboard",
                                        messageSource.getMessage("stats.email.dashboardText", null, locale));
                        context.setVariable("newStatsButton",
                                        messageSource.getMessage("stats.email.viewDashboard", null, locale));
                        context.setVariable("mailTeam", messageSource.getMessage("mail.team", null, locale));
                        context.setVariable("mailFooter",
                                        messageSource.getMessage("mail.footer", null, locale));

                        final String htmlContent = templateEngine.process("event-statistics-email", context);
                        final MimeMessage mimeMessage = mailSender.createMimeMessage();
                        final MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

                        message.setFrom(senderEmail);
                        message.setTo(to);
                        message.setSubject(messageSource.getMessage("stats.email.title", null, locale));
                        message.setText(htmlContent, true);

                        mailSender.send(mimeMessage);

                } catch (MessagingException e) {
                        LOGGER.error("Error sending event statistics mail: {}", e.getMessage());
                } catch (Exception e) {
                        LOGGER.error("Unexpected error (event statistics mail): {}", e.getMessage());
                }
        }

        @Override
        @Async
        public void sendPasswordChangeEmail(String to, Locale locale) {
                try {
                        final Context context = new Context(locale);
                        context.setVariable("user", to);
                        context.setVariable("emailCss", emailCss);

                        context.setVariable("passwordChangeTitle",
                                        messageSource.getMessage("password.change.email.title", null, locale));
                        context.setVariable("mailGreeting",
                                        messageSource.getMessage("mail.greeting", new Object[] { to }, locale));
                        context.setVariable("passwordChangeIntro",
                                        messageSource.getMessage("password.change.email.intro", null, locale));
                        context.setVariable("passwordChangeLogin",
                                        messageSource.getMessage("password.change.email.login", null, locale));
                        context.setVariable("passwordResetDoubts",
                                messageSource.getMessage("password.reset.email.doubt", null, locale));
                        context.setVariable("passwordChangeButton",
                                        messageSource.getMessage("password.change.email.button", null, locale));

                        context.setVariable("mailTeam", messageSource.getMessage("mail.team", null, locale));
                        context.setVariable("mailFooter", messageSource.getMessage("mail.footer", null, locale));

                        final String htmlContent = templateEngine.process("password-change-email", context);
                        final MimeMessage mimeMessage = mailSender.createMimeMessage();
                        final MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

                        message.setFrom(senderEmail);
                        message.setTo(to);
                        message.setSubject(messageSource.getMessage("password.change.email.title", null, locale));
                        message.setText(htmlContent, true);

                        mailSender.send(mimeMessage);

                } catch (MessagingException e) {
                        LOGGER.error("Error sending password change confirmation mail: {}", e.getMessage());
                } catch (Exception e) {
                        LOGGER.error("Unexpected error (password change confirmation mail): {}", e.getMessage());
                }
        }

        @Override
        @Async
        public void sendPasswordResetEmail(String to, UUID requestId, Locale locale) {
                try {
                        final Context context = new Context(locale);
                        context.setVariable("email", to);
                        context.setVariable("requestId", requestId);
                        context.setVariable("emailCss", emailCss);
                        context.setVariable("baseUrl", baseUrl);

                        context.setVariable("passwordResetTitle",
                                messageSource.getMessage("password.reset.email.title", null, locale));
                        context.setVariable("mailGreeting",
                                messageSource.getMessage("mail.greeting", new Object[] { to }, locale));
                        context.setVariable("passwordResetIntro",
                                messageSource.getMessage("password.reset.email.intro", null, locale));
                        context.setVariable("passwordResetInstructions",
                                messageSource.getMessage("password.reset.email.instructions", null, locale));
                        context.setVariable("passwordResetButton",
                                messageSource.getMessage("password.reset.email.button", null, locale));
                        context.setVariable("passwordResetDoubts",
                                messageSource.getMessage("password.reset.email.doubt", null, locale));
                        context.setVariable("passwordResetThankyou",
                                messageSource.getMessage("password.reset.email.thankyou", null, locale));


                        context.setVariable("mailTeam", messageSource.getMessage("mail.team", null, locale));
                        context.setVariable("mailFooter", messageSource.getMessage("mail.footer", null, locale));

                        final String htmlContent = templateEngine.process("password-reset-email", context);
                        final MimeMessage mimeMessage = mailSender.createMimeMessage();
                        final MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

                        message.setFrom(senderEmail);
                        message.setTo(to);
                        message.setSubject(messageSource.getMessage("password.reset.email.title", null, locale));
                        message.setText(htmlContent, true);

                        mailSender.send(mimeMessage);

                } catch (MessagingException e) {
                        LOGGER.error("Error sending password reset mail: {}", e.getMessage());
                } catch (Exception e) {
                        LOGGER.error("Unexpected error (password reset mail): {}", e.getMessage());
                }
        }

        @Override
        @Async
        public void sendExistingUserInvitationEmail(String to, String creatorName, String groupName, String sport,
                        String location, int maxPlayers, Long sessionId, UUID userId,
                        Locale locale) {
                try {
                        final Context context = new Context(locale);
                        context.setVariable("competitor", to);
                        context.setVariable("creatorName", creatorName);
                        context.setVariable("groupName", groupName);
                        context.setVariable("sport", sport);
                        context.setVariable("location", location);
                        context.setVariable("maxPlayers", maxPlayers);
                        context.setVariable("sessionId", sessionId);
                        context.setVariable("userId", userId);
                        context.setVariable("emailCss", emailCss);
                        context.setVariable("baseUrl", baseUrl);

                        context.setVariable("existingUserTitle",
                                        messageSource.getMessage("existinguser.email.title", null, locale));
                        context.setVariable("existingUserGreeting",
                                        messageSource.getMessage("existinguser.email.greeting", new Object[] { to },
                                                        locale));
                        context.setVariable("existingUserInvitation",
                                        messageSource.getMessage("existinguser.email.invitation",
                                                        new Object[] { creatorName }, locale));
                        context.setVariable("existingUserDetails",
                                        messageSource.getMessage("existinguser.email.group.details", null, locale));
                        context.setVariable("existingUserGroupName",
                                        messageSource.getMessage("existinguser.email.group.name",
                                                        new Object[] { groupName }, locale));
                        context.setVariable("existingUserSport",
                                        messageSource.getMessage("existinguser.email.group.sport",
                                                        new Object[] { sport }, locale));
                        context.setVariable("existingUserLocation",
                                        messageSource.getMessage("existinguser.email.group.location",
                                                        new Object[] { location }, locale));
                        context.setVariable("existingUserMaxPlayers",
                                        messageSource.getMessage("existinguser.email.group.maxplayers",
                                                        new Object[] { maxPlayers }, locale));
                        context.setVariable("existingUserConfirm",
                                        messageSource.getMessage("existinguser.email.confirm", null, locale));
                        context.setVariable("existingUserConfirmButton",
                                        messageSource.getMessage("existinguser.email.join.group.button", null, locale));

                        context.setVariable("mailTeam", messageSource.getMessage("mail.team", null, locale));
                        context.setVariable("mailFooter", messageSource.getMessage("mail.footer", null, locale));

                        final String htmlContent = templateEngine.process("existing-user-invitation-email", context);
                        final MimeMessage mimeMessage = mailSender.createMimeMessage();
                        final MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

                        message.setFrom(senderEmail);
                        message.setTo(to);
                        message.setSubject(messageSource.getMessage("existinguser.email.title", null, locale));
                        message.setText(htmlContent, true);

                        mailSender.send(mimeMessage);

                } catch (MessagingException e) {
                        LOGGER.error("Error sending existing user invitation mail: {}", e.getMessage());
                } catch (Exception e) {
                        LOGGER.error("Unexpected error (existing user invitation mail): {}", e.getMessage());
                }
        }

        @Override
        @Async
        public void sendNewUserInvitationEmail(String to, String creatorName, String groupName, UUID userId, Long sessionId,
                        Locale locale) {
                try {
                        final Context context = new Context(locale);
                        context.setVariable("competitor", to);
                        context.setVariable("creatorName", creatorName);
                        context.setVariable("groupName", groupName);
                        context.setVariable("userId", userId);
                        context.setVariable("sessionId", sessionId);
                        context.setVariable("emailCss", emailCss);
                        context.setVariable("baseUrl", baseUrl);

                        context.setVariable("welcomeTitle",
                                        messageSource.getMessage("welcome.email.title", null, locale));
                        context.setVariable("welcomeGreeting",
                                        messageSource.getMessage("welcome.email.greeting", new Object[] { to },
                                                        locale));
                        context.setVariable("newUserInvitation", messageSource.getMessage("newuser.email.invitation",
                                        new Object[] { creatorName }, locale));
                        context.setVariable("newUserRegister",
                                        messageSource.getMessage("newuser.email.register", null, locale));
                        context.setVariable("newUserIndication",
                                        messageSource.getMessage("newuser.email.indication", null, locale));
                        context.setVariable("newUserGroupname", messageSource.getMessage("newuser.email.groupname",
                                        new Object[] { groupName }, locale));
                        context.setVariable("welcomeTakeLook",
                                        messageSource.getMessage("welcome.email.take.look", null, locale));
                        context.setVariable("newUserRegisterButton",
                                        messageSource.getMessage("newuser.email.register.button", null, locale));

                        context.setVariable("mailTeam", messageSource.getMessage("mail.team", null, locale));
                        context.setVariable("mailFooter", messageSource.getMessage("mail.footer", null, locale));

                        final String htmlContent = templateEngine.process("new-user-invitation-email", context);
                        final MimeMessage mimeMessage = mailSender.createMimeMessage();
                        final MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

                        message.setFrom(senderEmail);
                        message.setTo(to);
                        message.setSubject(messageSource.getMessage("existinguser.email.title", null, locale));
                        message.setText(htmlContent, true);

                        mailSender.send(mimeMessage);

                } catch (MessagingException e) {
                        LOGGER.error("Error sending new user invitation mail: {}", e.getMessage());
                } catch (Exception e) {
                        LOGGER.error("Unexpected error (new user invitation mail): {}", e.getMessage());
                }
        }

        @Override
        @Async
        public void sendCanceledEventEmail(String to, String groupName, String eventLocation, Timestamp eventDate, Long sessionId,
                                           Locale locale) {
                try {
                        final Context context = new Context(locale);
                        context.setVariable("competitor", to);
                        context.setVariable("groupName", groupName);
                        context.setVariable("eventName", eventLocation);
                        context.setVariable("eventDate", eventDate);
                        context.setVariable("sessionId", sessionId);
                        context.setVariable("emailCss", emailCss);
                        context.setVariable("baseUrl", baseUrl);

                        context.setVariable("canceledEventTitle",
                                        messageSource.getMessage("canceled.event.email.title", null, locale));
                        context.setVariable("mailGreeting",
                                messageSource.getMessage("mail.greeting", new Object[] { to }, locale));
                        context.setVariable("canceledEventInfo",
                                        messageSource.getMessage("canceled.event.email.canceled", new Object[] { groupName }, locale));
                        context.setVariable("canceledEventDetails",
                                        messageSource.getMessage("canceled.event.email.event.details", null, locale));
                        context.setVariable("canceledEventLocation",
                                        messageSource.getMessage("canceled.event.email.location",
                                                        new Object[] { eventLocation }, locale));
                        context.setVariable("canceledEventDate",
                                        messageSource.getMessage("canceled.event.email.date", new Object[] { eventDate },
                                                        locale));
                        context.setVariable("canceledEventHope",
                                        messageSource.getMessage("canceled.event.email.hope", null, locale));
                        context.setVariable("canceledEventButton",
                                        messageSource.getMessage("newevent.email.view.events.button", null, locale));

                        context.setVariable("mailTeam", messageSource.getMessage("mail.team", null, locale));
                        context.setVariable("mailFooter", messageSource.getMessage("mail.footer", null, locale));


                        final String htmlContent = templateEngine.process("canceled-event-email", context);
                        final MimeMessage mimeMessage = mailSender.createMimeMessage();
                        final MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

                        message.setFrom(senderEmail);
                        message.setTo(to);
                        message.setSubject(messageSource.getMessage("canceled.event.email.title", null, locale));
                        message.setText(htmlContent, true);

                        mailSender.send(mimeMessage);

                } catch (MessagingException e) {
                        LOGGER.error("Error sending canceled event mail: {}", e.getMessage());
                } catch (Exception e) {
                        LOGGER.error("Unexpected error (canceled event mail): {}", e.getMessage());
                }
        }

        @Override
        @Async
        public void sendEditedEventEmail(String to, String groupName, String location, LocalDateTime eventDate,
                                         int maxPlayers, String creator, Long sessionId, Locale locale) {
                try {
                        final Context context = new Context(locale);
                        context.setVariable("competitor", to);
                        context.setVariable("groupName", groupName);
                        context.setVariable("location", location);
                        context.setVariable("eventDate", eventDate);
                        context.setVariable("maxPlayers", maxPlayers);
                        context.setVariable("creator", creator);
                        context.setVariable("sessionId", sessionId);
                        context.setVariable("emailCss", emailCss);
                        context.setVariable("baseUrl", baseUrl);

                        context.setVariable("editedEventTitle",
                                messageSource.getMessage("edited.event.email.title", null, locale));
                        context.setVariable("mailGreeting",
                                messageSource.getMessage("mail.greeting", new Object[] { to }, locale));
                        context.setVariable("editedEvent",
                                messageSource.getMessage("edited.event.email.edited", new Object[] { groupName }, locale));
                        context.setVariable("editedEventDetails",
                                messageSource.getMessage("edited.event.email.details", null, locale));
                        context.setVariable("editedEventLocation",
                                messageSource.getMessage("edited.event.email.location", new Object[] { location }, locale));
                        context.setVariable("editedEventDate",
                                messageSource.getMessage("edited.event.email.date", new Object[] { eventDate }, locale));
                        context.setVariable("editedEventMaxPlayers",
                                messageSource.getMessage("edited.event.email.max.participants", new Object[] { maxPlayers }, locale));
                        context.setVariable("editedEventCreator",
                                messageSource.getMessage("edited.event.email.creator", new Object[] { creator }, locale));
                        context.setVariable("editedEventHope",
                                messageSource.getMessage("edited.event.email.hope", null, locale));
                        context.setVariable("editedEventButton",
                                messageSource.getMessage("newevent.email.view.events.button", null, locale));


                        context.setVariable("mailTeam", messageSource.getMessage("mail.team", null, locale));
                        context.setVariable("mailFooter", messageSource.getMessage("mail.footer", null, locale));

                        final String htmlContent = templateEngine.process("edited-event-email", context);
                        final MimeMessage mimeMessage = mailSender.createMimeMessage();
                        final MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

                        message.setFrom(senderEmail);
                        message.setTo(to);
                        message.setSubject(messageSource.getMessage("edited.event.email.title", null, locale));
                        message.setText(htmlContent, true);

                        mailSender.send(mimeMessage);

                } catch (MessagingException e) {
                        LOGGER.error("Error sending edited event mail: {}", e.getMessage());
                } catch (Exception e) {
                        LOGGER.error("Unexpected error (edited event mail): {}", e.getMessage());
                }
        }

        @Override
        @Async
        public void sendKickedOutEmail(String to, String creatorMail, String groupName, String location, Locale locale) {
                try {
                        final Context context = new Context(locale);
                        context.setVariable("competitor", to);
                        context.setVariable("creatorMail", creatorMail);
                        context.setVariable("groupName", groupName);
                        context.setVariable("location", location);
                        context.setVariable("emailCss", emailCss);
                        context.setVariable("baseUrl", baseUrl);

                        context.setVariable("kickedOutTitle",
                                messageSource.getMessage("kicked.out.email.title", null, locale));
                        context.setVariable("mailGreeting",
                                messageSource.getMessage("mail.greeting", new Object[] { to }, locale));
                        context.setVariable("kickedOutInfo",
                                messageSource.getMessage("kicked.out.email.info", null, locale));
                        context.setVariable("kickedOutGroup",
                                messageSource.getMessage("kicked.out.email.group", new Object[] { groupName }, locale));
                        context.setVariable("kickedOutCreator",
                                messageSource.getMessage("kicked.out.email.creator", new Object[] { creatorMail }, locale));
                        context.setVariable("kickedOutLocation",
                                messageSource.getMessage("kicked.out.email.location", new Object[] { location }, locale));
                        context.setVariable("kickedOutSpirit",
                                messageSource.getMessage("kicked.out.email.spirit", null, locale));
                        context.setVariable("kickedOutViewGroups",
                                messageSource.getMessage("kicked.out.email.view.groups", null, locale));
                        context.setVariable("kickedOutJoin",
                                messageSource.getMessage("kicked.out.email.join", null, locale));
                        context.setVariable("kickedOutButton",
                                messageSource.getMessage("kicked.out.email.button", null, locale));

                        context.setVariable("mailTeam", messageSource.getMessage("mail.team", null, locale));
                        context.setVariable("mailFooter", messageSource.getMessage("mail.footer", null, locale));

                        final String htmlContent = templateEngine.process("kicked-out-email", context);
                        final MimeMessage mimeMessage = mailSender.createMimeMessage();
                        final MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

                        message.setFrom(senderEmail);
                        message.setTo(to);
                        message.setSubject(messageSource.getMessage("kicked.out.email.title", null, locale));
                        message.setText(htmlContent, true);

                        mailSender.send(mimeMessage);

                } catch (MessagingException e) {
                        LOGGER.error("Error sending user kicked out mail: {}", e.getMessage());
                } catch (Exception e) {
                        LOGGER.error("Unexpected error (user kicked out mail): {}", e.getMessage());
                }
        }

        @Override
        @Async
        public void sendSessionRequestEmail(String to, String groupName, String user, Long sessionId, Locale locale) {
                try {
                        final Context context = new Context(locale);
                        context.setVariable("creator", to);
                        context.setVariable("groupName", groupName);
                        context.setVariable("user", user);
                        context.setVariable("sessionId", sessionId);
                        context.setVariable("emailCss", emailCss);
                        context.setVariable("baseUrl", baseUrl);

                        context.setVariable("sendRequestTitle",
                                messageSource.getMessage("send.request.email.title", null, locale));
                        context.setVariable("mailGreeting",
                                messageSource.getMessage("mail.greeting", new Object[]{to}, locale));
                        context.setVariable("sessionRequest",
                                messageSource.getMessage("send.request.email.request", new Object[]{groupName}, locale));
                        context.setVariable("sessionRequestUser",
                                messageSource.getMessage("send.request.email.user",
                                        new Object[]{user}, locale));
                        context.setVariable("sessionRequestIf",
                                messageSource.getMessage("send.request.email.if", null, locale));
                        context.setVariable("sessionRequestAction",
                                messageSource.getMessage("send.request.email.action", null, locale));
                        context.setVariable("sessionRequestButton",
                                messageSource.getMessage("send.request.email.button", null, locale));

                        context.setVariable("mailTeam", messageSource.getMessage("mail.team", null, locale));
                        context.setVariable("mailFooter", messageSource.getMessage("mail.footer", null, locale));

                        final String htmlContent = templateEngine.process("session-request-email", context);
                        final MimeMessage mimeMessage = mailSender.createMimeMessage();
                        final MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

                        message.setFrom(senderEmail);
                        message.setTo(to);
                        message.setSubject(messageSource.getMessage("send.request.email.title", null, locale));
                        message.setText(htmlContent, true);

                        mailSender.send(mimeMessage);

                } catch (MessagingException e) {
                        LOGGER.error("Error sending session request mail: {}", e.getMessage());
                } catch (Exception e) {
                        LOGGER.error("Unexpected error (session request mail): {}", e.getMessage());
                }
        }

        @Override
        @Async
        public void sendAcceptedRequestEmail(String to, String groupName, String creator, String sport, String location,
                                             int maxPlayers, Long sessionId, Locale locale) {
                try {
                        final Context context = new Context(locale);
                        context.setVariable("competitor", to);
                        context.setVariable("groupName", groupName);
                        context.setVariable("creator", creator);
                        context.setVariable("sport", sport);
                        context.setVariable("location", location);
                        context.setVariable("maxPlayers", maxPlayers);
                        context.setVariable("sessionId", sessionId);
                        context.setVariable("emailCss", emailCss);
                        context.setVariable("baseUrl", baseUrl);

                        context.setVariable("acceptedRequestTitle",
                                messageSource.getMessage("accepted.request.email.title", null, locale));
                        context.setVariable("mailGreeting",
                                messageSource.getMessage("mail.greeting", new Object[]{to}, locale));
                        context.setVariable("acceptedRequestGroup",
                                messageSource.getMessage("accepted.request.email.group", new Object[]{groupName}, locale));
                        context.setVariable("acceptedRequestUser",
                                messageSource.getMessage("accepted.request.email.user", null, locale));
                        context.setVariable("acceptedRequestDetails",
                                messageSource.getMessage("accepted.request.email.details", null, locale));

                        context.setVariable("acceptedRequestGroupName",
                                messageSource.getMessage("accepted.request.email.group.name",
                                        new Object[]{groupName}, locale));
                        context.setVariable("acceptedRequestCreator",
                                messageSource.getMessage("accepted.request.email.group.creator",
                                        new Object[]{creator}, locale));
                        context.setVariable("acceptedRequestSport",
                                messageSource.getMessage("accepted.request.email.group.sport",
                                        new Object[]{sport}, locale));
                        context.setVariable("acceptedRequestLocation",
                                messageSource.getMessage("accepted.request.email.group.location",
                                        new Object[]{location}, locale));
                        context.setVariable("acceptedRequestMaxPlayers",
                                messageSource.getMessage("accepted.request.email.group.maxplayers",
                                        new Object[]{maxPlayers}, locale));
                        context.setVariable("acceptedRequestMatches",
                                messageSource.getMessage("accepted.request.email.matches", null, locale));
                        context.setVariable("acceptedRequestButton",
                                messageSource.getMessage("accepted.request.email.button", null, locale));

                        context.setVariable("mailTeam", messageSource.getMessage("mail.team", null, locale));
                        context.setVariable("mailFooter", messageSource.getMessage("mail.footer", null, locale));

                        final String htmlContent = templateEngine.process(
                                "accepted-request-email", context);
                        final MimeMessage mimeMessage = mailSender.createMimeMessage();
                        final MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

                        message.setFrom(senderEmail);
                        message.setTo(to);
                        message.setSubject(messageSource.getMessage("accepted.request.email.title", null, locale));
                        message.setText(htmlContent, true);

                        mailSender.send(mimeMessage);

                } catch (MessagingException e) {
                        LOGGER.error("Error sending accepted session request mail: {}", e.getMessage());
                } catch (Exception e) {
                        LOGGER.error("Unexpected error (accepted session request mail): {}", e.getMessage());
                }

        }

        @Override
        @Async
        public void sendRejectedRequestEmail(String to, String groupName, String creator, Locale locale) {
                try {
                        final Context context = new Context(locale);
                        context.setVariable("competitor", to);
                        context.setVariable("groupName", groupName);
                        context.setVariable("creator", creator);
                        context.setVariable("emailCss", emailCss);
                        context.setVariable("baseUrl", baseUrl);

                        context.setVariable("rejectedRequestTitle",
                                messageSource.getMessage("rejected.request.email.title", null, locale));
                        context.setVariable("mailGreeting",
                                messageSource.getMessage("mail.greeting", new Object[] {to}, locale));
                        context.setVariable("rejectedRequestGroup",
                                messageSource.getMessage("rejected.request.email.group", new Object[] {groupName}, locale));
                        context.setVariable("rejectedRequestCreator",
                                messageSource.getMessage("rejected.request.email.creator", new Object[] {creator}, locale));
                        context.setVariable("rejectedRequestHope",
                                messageSource.getMessage("rejected.request.email.hope", null, locale));
                        context.setVariable("rejectedRequestViewGroups",
                                messageSource.getMessage("rejected.request.email.view.groups", null, locale));
                        context.setVariable("rejectedRequestJoin",
                                messageSource.getMessage("rejected.request.email.join", null, locale));
                        context.setVariable("rejectedRequestButton",
                                messageSource.getMessage("rejected.request.email.button", null, locale));

                        context.setVariable("mailTeam", messageSource.getMessage("mail.team", null, locale));
                        context.setVariable("mailFooter", messageSource.getMessage("mail.footer", null, locale));

                        final String htmlContent = templateEngine.process(
                                "rejected-request-email", context);
                        final MimeMessage mimeMessage = mailSender.createMimeMessage();
                        final MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

                        message.setFrom(senderEmail);
                        message.setTo(to);
                        message.setSubject(messageSource.getMessage("rejected.request.email.title", null, locale));
                        message.setText(htmlContent, true);

                        mailSender.send(mimeMessage);

                } catch (MessagingException e) {
                        LOGGER.error("Error sending rejected session request mail: {}", e.getMessage());
                } catch (Exception e) {
                        LOGGER.error("Unexpected error (rejected session request mail): {}", e.getMessage());
                }
        }

        @Override
        @Async
        public void sendFriendRequestEmail(String to, String from, UUID receiverId,  Locale locale) {
                try {
                        final Context context = new Context(locale);
                        context.setVariable("to", to);
                        context.setVariable("from", from);
                        context.setVariable("receiverId", receiverId);
                        context.setVariable("emailCss", emailCss);
                        context.setVariable("baseUrl", baseUrl);

                        context.setVariable("friendRequestTitle",
                                messageSource.getMessage("friend.request.email.title", null, locale));
                        context.setVariable("mailGreeting",
                                messageSource.getMessage("mail.greeting", new Object[] { to }, locale));
                        context.setVariable("friendRequestUser",
                                messageSource.getMessage("friend.request.email.user", new Object[] { from }, locale));
                        context.setVariable("friendRequestMessage",
                                messageSource.getMessage("friend.request.email.message", null, locale));
                        context.setVariable("friendRequestAction",
                                messageSource.getMessage("friend.request.email.action", null, locale));
                        context.setVariable("friendRequestButton",
                                messageSource.getMessage("friend.request.email.button", null, locale));

                        context.setVariable("mailTeam", messageSource.getMessage("mail.team", null, locale));
                        context.setVariable("mailFooter", messageSource.getMessage("mail.footer", null, locale));

                        final String htmlContent = templateEngine.process("friend-request-email", context);
                        final MimeMessage mimeMessage = mailSender.createMimeMessage();
                        final MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

                        message.setFrom(senderEmail);
                        message.setTo(to);
                        message.setSubject(messageSource.getMessage("friend.request.email.title", null, locale));
                        message.setText(htmlContent, true);

                        mailSender.send(mimeMessage);

                } catch (MessagingException e) {
                        LOGGER.error("Error sending friend request mail: {}", e.getMessage());
                } catch (Exception e) {
                        LOGGER.error("Unexpected error (friend request mail): {}", e.getMessage());
                }
        }

}

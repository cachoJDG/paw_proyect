package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.MailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cglib.core.Local;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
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
import java.time.LocalDateTime;
import java.util.Locale;

@Service
public class MailServiceImpl implements MailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private TemplateEngine templateEngine;

    @Autowired
    private MessageSource messageSource;

    @Value("${spring.mail.username}")
    private String senderEmail;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    private String emailCss;

    private static final Logger LOGGER = LoggerFactory.getLogger(MailServiceImpl.class);

    @Autowired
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
    public void sendWelcomeEmail(String to, String username, Locale locale) {
        try {

            final Context context = new Context(locale);
            context.setVariable("username", username);
            context.setVariable("email", to);
            context.setVariable("emailCss", emailCss);
            context.setVariable("baseUrl", baseUrl);

            context.setVariable("welcomeTitle", messageSource.getMessage("welcome.email.title", null, locale));
            context.setVariable("welcomeGreeting",
                    messageSource.getMessage("welcome.email.greeting", new Object[] { username }, locale));
            context.setVariable("welcomeThankyou", messageSource.getMessage("welcome.email.thankyou", null, locale));
            context.setVariable("welcomeAccountCreated",
                    messageSource.getMessage("welcome.email.account.created", new Object[] { to }, locale));
            context.setVariable("welcomeYouCan", messageSource.getMessage("welcome.email.you.can", null, locale));
            context.setVariable("welcomeCreateSessions",
                    messageSource.getMessage("welcome.email.create.sessions", null, locale));
            context.setVariable("welcomeTrackStats",
                    messageSource.getMessage("welcome.email.track.stats", null, locale));
            context.setVariable("welcomeConnect", messageSource.getMessage("welcome.email.connect", null, locale));
            context.setVariable("welcomeLogin", messageSource.getMessage("welcome.email.login", null, locale));
            context.setVariable("welcomeTakeLook", messageSource.getMessage("welcome.email.take.look", null, locale));
            context.setVariable("welcomeViewSessions",
                    messageSource.getMessage("welcome.email.view.sessions", null, locale));
            context.setVariable("welcomeTeam", messageSource.getMessage("welcome.email.team", null, locale));
            context.setVariable("welcomeFooter", messageSource.getMessage("welcome.email.footer", null, locale));

            final String htmlContent = templateEngine.process("welcome-email", context);

            final MimeMessage mimeMessage = mailSender.createMimeMessage();
            final MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            message.setFrom(senderEmail);
            message.setTo(to);
            message.setSubject(messageSource.getMessage("welcome.email.title", null, locale));
            message.setText(htmlContent, true);

            ClassPathResource logoResource = new ClassPathResource("images/logo.png");
            message.addInline("logo", logoResource);

            mailSender.send(mimeMessage);

        } catch (MessagingException e) {
            LOGGER.error("Error sending registration mail: {}", e.getMessage());
        } catch (Exception e) {
            LOGGER.error("Unexpected error (registration mail): {}", e.getMessage());
        }
    }

    @Override
    @Async
    public void sendNewMemberEmail(String to, String newMember, Locale locale) {
        try {
            final Context context = new Context(locale);
            context.setVariable("creatorMail", to);
            context.setVariable("competitorMail", newMember);
            context.setVariable("emailCss", emailCss);
            context.setVariable("baseUrl", baseUrl);

            context.setVariable("newMemberTitle", messageSource.getMessage("member.email.title", null, locale));
            context.setVariable("newMemberGreeting",
                    messageSource.getMessage("member.email.greeting", new Object[] { to }, locale));
            context.setVariable("newMemberGoodnews",
                    messageSource.getMessage("member.email.goodnews", null, locale));
            context.setVariable("newMemberNewmember",
                    messageSource.getMessage("member.email.newmember", new Object[] { newMember }, locale));
            context.setVariable("newMemberViewSessions",
                    messageSource.getMessage("member.email.view.sessions", null, locale));
            context.setVariable("newMemberViewSessionsButton",
                    messageSource.getMessage("member.email.view.sessions.button", null, locale));
            context.setVariable("newMemberTeam", messageSource.getMessage("member.email.team", null, locale));
            context.setVariable("newMemberFooter", messageSource.getMessage("member.email.footer", null, locale));

            final String htmlContent = templateEngine.process("joined-session-email", context);
            final MimeMessage mimeMessage = mailSender.createMimeMessage();
            final MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            message.setFrom(senderEmail);
            message.setTo(to);
            message.setSubject(messageSource.getMessage("member.email.title", null, locale));
            message.setText(htmlContent, true);

            ClassPathResource logoResource = new ClassPathResource("images/logo.png");
            message.addInline("logo", logoResource);

            mailSender.send(mimeMessage);

        } catch (MessagingException e) {
            LOGGER.error("Error sending new member mail: {}", e.getMessage());
        } catch (Exception e) {
            LOGGER.error("Unexpected error (new member mail): {}", e.getMessage());
        }
    }

    @Override
    @Async
    public void sendNewEventEmail(String to, String eventLocation, LocalDateTime eventDate, int maxPlayers,
            Long sessionId, Locale locale) {
        try {
            final Context context = new Context(locale);
            context.setVariable("competitor", to);
            context.setVariable("eventLocation", eventLocation);
            context.setVariable("eventDate", eventDate);
            context.setVariable("maxPlayers", maxPlayers);
            context.setVariable("sessionId", sessionId);
            context.setVariable("emailCss", emailCss);
            context.setVariable("baseUrl", baseUrl);

            context.setVariable("newEventTitle", messageSource.getMessage("newevent.email.title", null, locale));
            context.setVariable("newEventGreeting",
                    messageSource.getMessage("newevent.email.greeting", new Object[] { to }, locale));
            context.setVariable("newEventNewEvent", messageSource.getMessage("newevent.email.new.event", null, locale));
            context.setVariable("newEventEventDetails",
                    messageSource.getMessage("newevent.email.event.details", null, locale));
            context.setVariable("newEventLocation",
                    messageSource.getMessage("newevent.email.location", new Object[] { eventLocation }, locale));
            context.setVariable("newEventDate",
                    messageSource.getMessage("newevent.email.date", new Object[] { eventDate }, locale));
            context.setVariable("newEventMaxParticipants",
                    messageSource.getMessage("newevent.email.max.participants", new Object[] { maxPlayers }, locale));
            context.setVariable("newEventViewEvents",
                    messageSource.getMessage("newevent.email.view.events", null, locale));
            context.setVariable("newEventViewEventsButton",
                    messageSource.getMessage("newevent.email.view.events.button", null, locale));
            context.setVariable("newEventTeam", messageSource.getMessage("newevent.email.team", null, locale));
            context.setVariable("newEventFooter", messageSource.getMessage("newevent.email.footer", null, locale));

            final String htmlContent = templateEngine.process("new-event-email", context);
            final MimeMessage mimeMessage = mailSender.createMimeMessage();
            final MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            message.setFrom(senderEmail);
            message.setTo(to);
            message.setSubject(messageSource.getMessage("newevent.email.title", null, locale));
            message.setText(htmlContent, true);

            ClassPathResource logoResource = new ClassPathResource("images/logo.png");
            message.addInline("logo", logoResource);

            mailSender.send(mimeMessage);

        } catch (MessagingException e) {
            LOGGER.error("Error sending new event mail: {}", e.getMessage());
        } catch (Exception e) {
            LOGGER.error("Unexpected error (new event mail): {}", e.getMessage());
        }
    }

    @Override
    @Async
    public void sendEventStatsEmail(String to, String eventLocation, int totalParticipants, Long sessionId, Locale locale) {
        try {
            final Context context = new Context(locale);
            context.setVariable("competitor", to);
            context.setVariable("eventName", eventLocation);
            context.setVariable("totalParticipants", totalParticipants);
            context.setVariable("sessionId", sessionId);
            context.setVariable("emailCss", emailCss);
            context.setVariable("baseUrl", baseUrl);

            context.setVariable("statsTitle", messageSource.getMessage("stats.email.title", null, locale));
            context.setVariable("statsGreeting",
                    messageSource.getMessage("stats.email.greeting", new Object[] { to }, locale));
            context.setVariable("statsIntro", messageSource.getMessage("stats.email.stats.intro", null, locale));
            context.setVariable("statsEventLocation",
                    messageSource.getMessage("stats.email.eventLocation", new Object[] { eventLocation }, locale));
            context.setVariable("statsTotalParticipants",
                    messageSource.getMessage("stats.email.totalParticipants", new Object[] { totalParticipants },
                            locale));
            context.setVariable("statsViewDashboard",
                    messageSource.getMessage("stats.email.viewDashboard", null, locale));
            context.setVariable("newEventViewEventsButton",
                    messageSource.getMessage("newevent.email.view.events.button", null, locale));
            context.setVariable("statsTeam", messageSource.getMessage("stats.email.team", null, locale));
            context.setVariable("statsFooter", messageSource.getMessage("stats.email.footer", null, locale));

            final String htmlContent = templateEngine.process("event-statistics-email", context);
            final MimeMessage mimeMessage = mailSender.createMimeMessage();
            final MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            message.setFrom(senderEmail);
            message.setTo(to);
            message.setSubject(messageSource.getMessage("stats.email.title", null, locale));
            message.setText(htmlContent, true);

            ClassPathResource logoResource = new ClassPathResource("images/logo.png");
            message.addInline("logo", logoResource);

            mailSender.send(mimeMessage);

        } catch (MessagingException e) {
            LOGGER.error("Error sending event statistics mail: {}", e.getMessage());
        } catch (Exception e) {
            LOGGER.error("Unexpected error (event statistics mail): {}", e.getMessage());
        }
    }

    public void sendPasswordChangeEmail(String to, Locale locale) {
        try {
            final Context context = new Context(locale);
            context.setVariable("user", to);
            context.setVariable("emailCss", emailCss);

            context.setVariable("passwordChangeTitle", messageSource.getMessage("password.change.email.title", null, locale));
            context.setVariable("mailGreeting",
                    messageSource.getMessage("mail.greeting", new Object[] { to }, locale));
            context.setVariable("passwordChangeIntro", messageSource.getMessage("password.change.email.intro", null, locale));
            context.setVariable("passwordChangeLogin", messageSource.getMessage("password.change.email.login", null, locale));

            context.setVariable("mailTeam", messageSource.getMessage("mail.team", null, locale));
            context.setVariable("mailFooter", messageSource.getMessage("mail.footer", null, locale));


            final String htmlContent = templateEngine.process("password-change-email", context);
            final MimeMessage mimeMessage = mailSender.createMimeMessage();
            final MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            message.setFrom(senderEmail);
            message.setTo(to);
            message.setSubject(messageSource.getMessage("password.change.email.title", null, locale));
            message.setText(htmlContent, true);

            ClassPathResource logoResource = new ClassPathResource("images/logo.png");
            message.addInline("logo", logoResource);

            mailSender.send(mimeMessage);

        } catch (MessagingException e) {
            LOGGER.error("Error sending password change confirmation mail: {}", e.getMessage());
        } catch (Exception e) {
            LOGGER.error("Unexpected error (password change confirmation mail): {}", e.getMessage());
        }
    }
}

package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.MailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.SimpleMailMessage;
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

    @Value("${spring.mail.username}")
    private String senderEmail;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    private String emailCss;

    @Autowired
    public void loadEmailCss() {
        try {
            ClassPathResource resource = new ClassPathResource("css/email.css");
            Reader reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8);
            emailCss = FileCopyUtils.copyToString(reader);
        } catch (IOException e) {
            System.err.println("Error loading email CSS: " + e.getMessage());
            emailCss = "";
        }
    }

    // No need for a MailController because we can inject each method in the other
    // controllers
    @Override
    @Async
    public void sendWelcomeEmail(String to, String username) {
        try {
            final Context context = new Context(Locale.getDefault());
            context.setVariable("username", username);
            context.setVariable("email", to);
            context.setVariable("emailCss", emailCss);
            context.setVariable("baseUrl", baseUrl);

            System.out.println("Processing template...");
            final String htmlContent = templateEngine.process("welcome-email", context);
            System.out.println("Template processed successfully");

            final MimeMessage mimeMessage = mailSender.createMimeMessage();
            final MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            message.setFrom(senderEmail);
            message.setTo(to);
            message.setSubject("Welcome to ST&M!");
            message.setText(htmlContent, true);

            ClassPathResource logoResource = new ClassPathResource("images/logo.png");
            message.addInline("logo", logoResource);

            System.out.println("Sending email...");
            mailSender.send(mimeMessage);
            System.out.println("Email sent successfully!");
        } catch (MessagingException e) {
            System.err.println("Error sending registration email: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Unexpected error (registration mail): " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    @Async
    public void sendNewMemberEmail(String to, String newMember) {
        try {
            final Context context = new Context(Locale.getDefault());
            context.setVariable("creatorMail", to);
            context.setVariable("competitorMail", newMember);
            context.setVariable("emailCss", emailCss);
            context.setVariable("baseUrl", baseUrl);

            final String htmlContent = templateEngine.process("joined-session-email", context);
            final MimeMessage mimeMessage = mailSender.createMimeMessage();
            final MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            message.setFrom(senderEmail);
            message.setTo(to);
            message.setSubject("A new member has arrived!");
            message.setText(htmlContent, true);

            ClassPathResource logoResource = new ClassPathResource("images/logo.png");
            message.addInline("logo", logoResource);

            System.out.println("Sending new member email...");
            mailSender.send(mimeMessage);
            System.out.println("Email sent successfully!");
        } catch (MessagingException e) {
            System.err.println("Error sending new member email: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Unexpected error (new member mail): " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    @Async
    public void sendNewEventEmail(String to, String eventLocation, LocalDateTime eventDate, int maxPlayers,
            Long sessionId) {
        try {
            final Context context = new Context(Locale.getDefault());
            context.setVariable("competitor", to);
            context.setVariable("eventLocation", eventLocation);
            context.setVariable("eventDate", eventDate);
            context.setVariable("maxPlayers", maxPlayers);
            context.setVariable("sessionId", sessionId);
            context.setVariable("emailCss", emailCss);
            context.setVariable("baseUrl", baseUrl);

            final String htmlContent = templateEngine.process("new-event-email", context);
            final MimeMessage mimeMessage = mailSender.createMimeMessage();
            final MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            message.setFrom(senderEmail);
            message.setTo(to);
            message.setSubject("New event!");
            message.setText(htmlContent, true);

            ClassPathResource logoResource = new ClassPathResource("images/logo.png");
            message.addInline("logo", logoResource);

            System.out.println("Sending new event email...");
            mailSender.send(mimeMessage);
            System.out.println("New event email sent successfully!");
        } catch (MessagingException e) {
            System.err.println("Error sending new event email: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Unexpected error (new event email): " + e.getMessage());
            e.printStackTrace();
        }
    }
}

package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.MailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.util.Locale;

@Service
public class MailServiceImpl implements MailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private TemplateEngine templateEngine;

    @Value("${spring.mail.username}")
    private String senderEmail;

    @Override
    @Async
    public void sendWelcomeEmail(String to, String username) {
        try {
            System.out.println("Starting to send welcome email to: " + to);
            System.out.println("Using sender email: " + senderEmail);

            final Context context = new Context(Locale.getDefault());
            context.setVariable("username", username);
            context.setVariable("email", to);

            System.out.println("Processing template...");
            final String htmlContent = templateEngine.process("welcome-email", context);
            System.out.println("Template processed successfully");

            final MimeMessage mimeMessage = mailSender.createMimeMessage();
            final MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            message.setFrom(senderEmail);
            message.setTo(to);
            message.setSubject("Welcome to PAW!");
            message.setText(htmlContent, true);

            System.out.println("Sending email...");
            mailSender.send(mimeMessage);
            System.out.println("Email sent successfully!");
        } catch (MessagingException e) {
            System.err.println("Error sending email: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

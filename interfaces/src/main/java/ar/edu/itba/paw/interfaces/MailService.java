package ar.edu.itba.paw.interfaces;

public interface MailService {
    void sendWelcomeEmail(String to, String username);

    void sendNewMemberEmail(String to, String newMember);
}

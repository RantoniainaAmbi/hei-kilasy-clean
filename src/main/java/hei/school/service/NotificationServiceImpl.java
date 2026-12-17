package hei.school.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final JavaMailSender mailSender;

    public NotificationServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void sendGradeEmail(String to, String firstName, String title, double grade, String feedback) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("notes@kilasy.test");
        message.setTo(to);
        message.setSubject("Kilasy : nouvelle note pour " + title);
        String text = "Bonjour " + firstName + ",\n\n"
                + "Ta note pour \u00AB " + title + "\u00BB est disponible : " + grade + "/20.\n";
        if (feedback != null && !feedback.isBlank()) {
            text += "\nCommentaire de l\u2019enseignant : " + feedback + "\n";
        }
        text += "\nL\u2019\u00e9quipe Kilasy";
        message.setText(text);
        mailSender.send(message);
        System.out.println("Email de note envoye a " + to);
    }

    @Override
    public void sendGradeSms(String phone, String title, double grade) {
        System.out.println("[SMS] " + phone + " : Votre note pour \u00AB " + title + "\u00BB est disponible : "
                + String.valueOf(grade).replace('.', ',') + "/20.");
    }
}

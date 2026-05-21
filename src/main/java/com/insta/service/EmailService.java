package com.insta.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final String fromEmail;
    private final String mailPassword;
    private final boolean mailEnabled;

    public EmailService(
            JavaMailSender mailSender,
            @Value("${spring.mail.username:}") String fromEmail,
            @Value("${spring.mail.password:}") String mailPassword,
            @Value("${app.mail.enabled:true}") boolean mailEnabled) {
        this.mailSender = mailSender;
        this.fromEmail = fromEmail;
        this.mailPassword = mailPassword;
        this.mailEnabled = mailEnabled;
    }

    public void sendVerificationCode(String toEmail, String code) {
        if (!isMailConfigured()) {
            log.warn("Gmail не настроен. Создайте application-local.properties с паролем приложения.");
            System.out.println("[DEV] Verification code for " + toEmail + ": " + code);
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Insta — код подтверждения");
            message.setText(
                    "Здравствуйте!\n\n"
                    + "Ваш код подтверждения для регистрации в Insta:\n\n"
                    + code + "\n\n"
                    + "Код действителен 15 минут.\n"
                    + "Если вы не регистрировались — проигнорируйте это письмо.\n\n"
                    + "С уважением,\n"
                    + "Команда Insta"
            );

            mailSender.send(message);
            log.info("Код подтверждения отправлен на {}", toEmail);
            System.out.println("[MAIL] Код отправлен на " + toEmail);
        } catch (Exception e) {
            log.error("Не удалось отправить письмо на {}: {}", toEmail, e.getMessage());
            System.err.println("[MAIL ERROR] " + e.getMessage());
            System.out.println("[DEV] Verification code for " + toEmail + ": " + code);
        }
    }

    private boolean isMailConfigured() {
        if (!mailEnabled) {
            return false;
        }
        if (fromEmail == null || fromEmail.trim().isEmpty()) {
            return false;
        }
        if (mailPassword == null || mailPassword.trim().isEmpty()) {
            return false;
        }
        String p = mailPassword.trim();
        return !p.equals("your-app-password")
                && !p.startsWith("ВСТАВЬТЕ");
    }
}

package com.springboot.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import com.springboot.dto.NotificationResponseDTO;
import com.springboot.dto.UserBasicDTO;
import com.springboot.dto.UserOAuth2DTO;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service

public class NotificationService {
    @Autowired
    private JavaMailSender mailSender;

    private String url = System.getProperty("user.dir").concat("\\src\\main\\resources\\templates\\");
    private String MESSAGE_SENT_SUCCESSFULLY_MESSAGE = "Message sent successfully.";
    private String EMAIL_SENDER = "pixel.tornado.pt@gmail.com";

    private String readFile(Path path) throws IOException {
        return Files.readString(path, StandardCharsets.UTF_8);
    }

    @Async
    public Future<NotificationResponseDTO> sendWelcomeMessageOAuth2(UserOAuth2DTO user) 
        throws MessagingException, IOException {

        MimeMessage message = mailSender.createMimeMessage();
        Path path = Paths.get(url.concat("welcome-message-oauth2-login.html"));

        message.setFrom(EMAIL_SENDER);
        message.setRecipients(MimeMessage.RecipientType.TO, user.getEmail());
        message.setSubject("Welcome!!");

        String htmlTemplate = readFile(path)
            .replace("{{userName}}", user.getName() + " " + user.getSurname())
            .replace("{{userPassword}}", user.getPassword());

        message.setContent(htmlTemplate, "text/html; charset=utf-8");

        mailSender.send(message);

        return new CompletableFuture<NotificationResponseDTO>()
            .completeAsync(() -> new NotificationResponseDTO(MESSAGE_SENT_SUCCESSFULLY_MESSAGE));
    }

    @Async
    public Future<NotificationResponseDTO> sendWelcomeMessageBasicLoging(UserBasicDTO user) 
        throws MessagingException, IOException {
        MimeMessage message = mailSender.createMimeMessage();
        Path path = Paths.get(url.concat("welcome-message-basic-login.html"));

        message.setFrom(EMAIL_SENDER);
        message.setRecipients(MimeMessage.RecipientType.TO, user.getEmail());
        message.setSubject("Welcome!!");

        String htmlTemplate = readFile(path)
            .replace("{{userName}}", user.getName() + " " + user.getSurname());

        message.setContent(htmlTemplate, "text/html; charset=utf-8");

        mailSender.send(message);

        return new CompletableFuture<NotificationResponseDTO>()
            .completeAsync(() -> new NotificationResponseDTO(MESSAGE_SENT_SUCCESSFULLY_MESSAGE));
    }
}

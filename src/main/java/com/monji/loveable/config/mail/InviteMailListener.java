package com.monji.loveable.config.mail;

import com.monji.loveable.dto.event.InviteCreateEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class InviteMailListener {
    private final JavaMailSender mailSender;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @ApplicationModuleListener
    public void send(InviteCreateEvent e) {
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setTo(e.email());
        mailMessage.setSubject(e.inviterName() + " invited you to " + e.projectName());
        mailMessage.setText("Open this link within 7 days:\n" + frontendUrl + "/invite?token=" + e.token());
        mailSender.send(mailMessage);
    }
}

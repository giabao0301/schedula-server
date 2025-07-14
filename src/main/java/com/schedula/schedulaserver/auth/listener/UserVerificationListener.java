package com.schedula.schedulaserver.auth.listener;

import com.schedula.schedulaserver.auth.event.UserVerificationEvent;
import com.schedula.schedulaserver.email.dto.reponse.VerifyUserMailDTO;
import com.schedula.schedulaserver.email.service.MailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserVerificationListener {
    private final MailService mailService;

    @Async
    @EventListener
    public void handleUserVerification(UserVerificationEvent event) {
        log.info("Sending verification email to: {}", event.email());
        mailService.sendVerifyUserMail(VerifyUserMailDTO.builder()
                .email(event.email())
                .name(event.name())
                .verifyToken(event.token())
                .build());
    }
}

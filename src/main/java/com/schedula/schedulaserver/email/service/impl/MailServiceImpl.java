package com.schedula.schedulaserver.email.service.impl;

import com.schedula.schedulaserver.email.constant.EmailAttributeConstant;
import com.schedula.schedulaserver.email.dto.reponse.CompleteUserMailDTO;
import com.schedula.schedulaserver.email.dto.reponse.VerifyUserMailDTO;
import com.schedula.schedulaserver.email.service.MailService;
import com.schedula.schedulaserver.email.template.AbstractMailHandler;
import com.schedula.schedulaserver.email.template.CompleteUserMailHandler;
import com.schedula.schedulaserver.email.template.ResetPasswordMailHandler;
import com.schedula.schedulaserver.email.template.VerifyUserMailHandler;
import jakarta.mail.MessagingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.thymeleaf.spring5.SpringTemplateEngine;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
class MailServiceImpl implements MailService {

    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;
    private final String senderMail;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    MailServiceImpl(JavaMailSender mailSender, SpringTemplateEngine templateEngine,
                    @Value("${spring.mail.username}") String senderMail) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
        this.senderMail = senderMail;
    }

    @Override
    public void sendVerifyUserMail(VerifyUserMailDTO mailDTO) {
        Map<String, Object> variables = new HashMap<>();
        variables.put(EmailAttributeConstant.NAME_ATTRIBUTE, mailDTO.getName());
        variables.put(EmailAttributeConstant.EMAIL_ATTRIBUTE, mailDTO.getEmail());
        variables.put(EmailAttributeConstant.VERIFY_TOKEN_ATTRIBUTE, mailDTO.getVerifyToken());
        variables.put(EmailAttributeConstant.APP_FRONTEND_URL, frontendUrl);

        AbstractMailHandler mailHandler = new VerifyUserMailHandler(
                mailSender, templateEngine, variables, senderMail, mailDTO.getEmail()
        );
        sendMail(mailHandler);
    }

    @Override
    public void sendCompleteUserMail(CompleteUserMailDTO mailDTO) {
        Map<String, Object> variables = new HashMap<>();
        variables.put(EmailAttributeConstant.NAME_ATTRIBUTE, mailDTO.getName());
        variables.put(EmailAttributeConstant.EMAIL_ATTRIBUTE, mailDTO.getEmail());
        variables.put(EmailAttributeConstant.USERNAME_ATTRIBUTE, mailDTO.getUsername());
        variables.put(EmailAttributeConstant.CREATED_AT_ATTRIBUTE, mailDTO.getCreatedAt());

        AbstractMailHandler mailHandler = new CompleteUserMailHandler(
                mailSender, templateEngine, variables, senderMail, mailDTO.getEmail()
        );
        sendMail(mailHandler);
    }

    @Override
    public void sendResetPasswordMail(VerifyUserMailDTO mailDTO) {
        Map<String, Object> variables = new HashMap<>();
        variables.put(EmailAttributeConstant.NAME_ATTRIBUTE, mailDTO.getName());
        variables.put(EmailAttributeConstant.EMAIL_ATTRIBUTE, mailDTO.getEmail());
        variables.put(EmailAttributeConstant.VERIFY_TOKEN_ATTRIBUTE, mailDTO.getVerifyToken());

        AbstractMailHandler mailHandler = new ResetPasswordMailHandler(
                mailSender, templateEngine, variables, senderMail, mailDTO.getEmail()
        );
        sendMail(mailHandler);
    }

    private void sendMail(AbstractMailHandler mailHandler) {
        try {
            mailHandler.send();
        } catch (MessagingException e) {
            log.error(e.toString(), e);
        }
    }
}

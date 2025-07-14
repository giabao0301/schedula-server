package com.schedula.schedulaserver.email.template;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring5.SpringTemplateEngine;

import java.nio.charset.Charset;
import java.util.Map;

@Getter
@Setter
@Slf4j
@AllArgsConstructor
public abstract class AbstractMailHandler {
    private JavaMailSender mailSender;
    private SpringTemplateEngine templateEngine;
    private String senderMail;
    private String[] recipientMails;
    private Map<String, Object> variables;

    public abstract String getMailSubject();
    public abstract String getTemplate();
    public abstract Charset getCharset();

    public void send() throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
                getCharset().name());
        helper.setSubject(getMailSubject());
        helper.setFrom(senderMail);
        helper.setTo(recipientMails);
        Context context = new Context();
        context.setVariables(variables);
        String html = templateEngine.process(getTemplate(), context);
        helper.setText(html, true);

        log.info("Sending email with subject: {}", getMailSubject());
        mailSender.send(message);
    }
}

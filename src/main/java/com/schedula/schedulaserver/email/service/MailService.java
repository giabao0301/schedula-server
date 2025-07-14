package com.schedula.schedulaserver.email.service;

import com.schedula.schedulaserver.email.dto.reponse.CompleteUserMailDTO;
import com.schedula.schedulaserver.email.dto.reponse.VerifyUserMailDTO;

public interface MailService {
    void sendVerifyUserMail(VerifyUserMailDTO verifyUserMailDTO);
    void sendCompleteUserMail(CompleteUserMailDTO completeUserMailDTO);
    void sendResetPasswordMail(VerifyUserMailDTO verifyUserMailDTO);
}

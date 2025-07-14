package com.schedula.schedulaserver.email.dto.reponse;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class EmailValidationResponse {
    private String email;
    private String autocorrect;
    private String deliverability;
    private String qualityScore;
    private EmailValidationResult isValidFormat;
    private EmailValidationResult isFreeEmail;
    private EmailValidationResult isDisposableEmail;
    private EmailValidationResult isRoleEmail;
    private EmailValidationResult isCatchallEmail;
    private EmailValidationResult isMxFound;
    private EmailValidationResult isSmtpValid;
}

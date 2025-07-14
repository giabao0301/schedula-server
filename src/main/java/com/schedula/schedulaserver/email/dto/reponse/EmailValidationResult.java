package com.schedula.schedulaserver.email.dto.reponse;

import lombok.Data;

@Data
public class EmailValidationResult {
    private String text;
    private Boolean value;
}

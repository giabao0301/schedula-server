package com.schedula.schedulaserver.email.dto.reponse;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VerifyUserMailDTO {
    private String email;
    private String name;
    private String verifyToken;
}

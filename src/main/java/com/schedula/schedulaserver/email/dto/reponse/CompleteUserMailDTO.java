package com.schedula.schedulaserver.email.dto.reponse;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class CompleteUserMailDTO {
    private String email;
    private String name;
    private String username;
    private Instant createdAt;
}

package com.schedula.schedulaserver.email.service;

import com.schedula.schedulaserver.email.dto.reponse.EmailValidationResponse;
import com.schedula.schedulaserver.email.dto.reponse.EmailValidationResult;
import com.schedula.schedulaserver.email.properties.AbstractApiProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Optional;


@Service
@RequiredArgsConstructor
public class EmailValidationService {

    private final WebClient webClient;
    private final AbstractApiProperties apiProperties;

    public boolean validateEmail(String email) {
        EmailValidationResponse response = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .queryParam("email", email)
                        .queryParam("api_key", apiProperties.getApiKey())
                        .build())
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(EmailValidationResponse.class)
                .block();


        if (response == null) {
            return false;
        }

        Boolean isValidFormat = Optional.ofNullable(response.getIsValidFormat())
                .map(EmailValidationResult::getValue)
                .orElse(false);

        Boolean isSmtpValid = Optional.ofNullable(response.getIsSmtpValid())
                .map(EmailValidationResult::getValue)
                .orElse(false);

        Boolean isDisposableEmail = Optional.ofNullable(response.getIsDisposableEmail())
                .map(EmailValidationResult::getValue)
                .orElse(false);

        return isValidFormat
                && isSmtpValid
                && !isDisposableEmail;
    }
}

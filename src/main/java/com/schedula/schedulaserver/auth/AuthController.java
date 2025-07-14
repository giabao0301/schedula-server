package com.schedula.schedulaserver.auth;

import com.schedula.schedulaserver.auth.dto.request.LoginRequest;
import com.schedula.schedulaserver.auth.dto.request.RegistrationRequest;
import com.schedula.schedulaserver.auth.dto.request.ResendVerificationRequest;
import com.schedula.schedulaserver.auth.dto.response.LoginResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest loginRequest) {
        return authService.login(loginRequest);
    }

    @PostMapping(value = {"/register", "/signup"})
    public String register(@Valid @RequestBody RegistrationRequest registrationRequest) {
        return authService.register(registrationRequest);
    }

    @GetMapping("/verify-email")
    public String verifyEmail(@RequestParam("token") String token) {
        return authService.verifyEmail(token);
    }

    @PostMapping("/resend-verification")
    public String resendVerificationEmail(@RequestBody ResendVerificationRequest request) {
        return authService.resendVerificationEmail(request.email());
    }
}

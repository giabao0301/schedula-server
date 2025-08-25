package com.schedula.schedulaserver.auth;

import com.schedula.schedulaserver.auth.dto.request.LoginRequest;
import com.schedula.schedulaserver.auth.dto.request.RegistrationRequest;
import com.schedula.schedulaserver.auth.dto.request.ResendVerificationRequest;
import com.schedula.schedulaserver.auth.dto.response.LoginResponse;
import com.schedula.schedulaserver.auth.dto.response.TokenResponse;
import com.schedula.schedulaserver.auth.service.CookieService;
import com.schedula.schedulaserver.commons.exception.RefreshTokenException;
import com.schedula.schedulaserver.user.dto.response.UserProfileResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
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
    private final CookieService cookieService;

    @PostMapping("/login")
    public UserProfileResponse login(@Valid @RequestBody LoginRequest loginRequest,
                                                     HttpServletResponse response) {
        LoginResponse loginResponse = authService.login(loginRequest);
        cookieService.addTokensToHttpOnlyCookie(loginResponse.tokens(), response);
        return loginResponse.user();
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

    @PostMapping("/refresh-token")
    void refreshToken(HttpServletRequest request, HttpServletResponse response) {
        String refreshToken = cookieService.getCookieValue(request.getCookies(), "refreshToken")
                .orElseThrow(() -> new RefreshTokenException("Refresh token is missing"));

        TokenResponse tokens = authService.refreshToken(refreshToken);

        cookieService.addTokensToHttpOnlyCookie(tokens, response);
    }
}

package com.goldenowl.schedula.auth.handler;

import com.goldenowl.schedula.auth.dto.response.TokenResponseDTO;
import com.goldenowl.schedula.auth.properties.OAuth2Properties;
import com.goldenowl.schedula.auth.service.CookieService;
import com.goldenowl.schedula.commons.exception.LoginNotValidException;
import com.goldenowl.schedula.auth.service.AuthService;
import com.goldenowl.schedula.user.entity.UserEntity;
import com.goldenowl.schedula.user.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserRepository userRepository;

    private final AuthService authService;

    private final CookieService cookieService;

    private final OAuth2Properties oauth2Properties;

    public OAuth2LoginSuccessHandler(UserRepository userRepository,
                                     @Lazy AuthService authService,
                                     CookieService cookieService,
                                     OAuth2Properties oauth2Properties) {
        this.userRepository = userRepository;
        this.authService = authService;
        this.cookieService = cookieService;
        this.oauth2Properties = oauth2Properties;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        String username = authentication.getName();
        UserEntity user = userRepository.findByUsername(username).orElseThrow(
                () -> new LoginNotValidException("User with username [%s] not found".formatted(username)));

        TokenResponseDTO tokenResponse = authService.getAssignedTokens(user);

        cookieService.addAccessTokenAndRefreshTokenToHttpOnlyCookie(
                tokenResponse.getAccessToken(),
                tokenResponse.getRefreshToken(),
                response);

        response.sendRedirect(oauth2Properties.getSuccessRedirectUrl());
        super.onAuthenticationSuccess(request, response, authentication);
    }
}

package com.schedula.schedulaserver.auth.handler;

import com.schedula.schedulaserver.auth.AuthService;
import com.schedula.schedulaserver.auth.dto.response.TokenResponse;
import com.schedula.schedulaserver.auth.properties.OAuth2Properties;
import com.schedula.schedulaserver.auth.service.CookieService;
import com.schedula.schedulaserver.commons.exception.LoginException;
import com.schedula.schedulaserver.user.User;
import com.schedula.schedulaserver.user.UserRepository;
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
        User user = userRepository.findByUsername(username).orElseThrow(
                () -> new LoginException("User with username [%s] not found".formatted(username)));

        TokenResponse tokens = authService.assignTokens(user);

        cookieService.addTokensToHttpOnlyCookie(
                tokens,
                response);

        response.sendRedirect(oauth2Properties.getSuccessRedirectUrl());
        super.onAuthenticationSuccess(request, response, authentication);
    }
}

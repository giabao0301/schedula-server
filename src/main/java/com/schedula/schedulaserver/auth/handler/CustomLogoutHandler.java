package com.goldenowl.schedula.auth.handler;

import com.goldenowl.schedula.auth.service.AuthService;
import com.goldenowl.schedula.auth.service.CookieService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CustomLogoutHandler implements LogoutHandler {

    private final CookieService cookieService;
    private final AuthService authService;

    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        String accessToken = cookieService.getCookieValue(request.getCookies(), "accessToken")
                .orElse(null);
        String refreshToken = cookieService.getCookieValue(request.getCookies(), "refreshToken")
                .orElse(null);

        if (accessToken != null && refreshToken != null) {
            authService.logout(accessToken, refreshToken);
        }

        cookieService.removeAccessTokenAndRefreshTokenFromHttpOnlyCookie(response);
    }
}

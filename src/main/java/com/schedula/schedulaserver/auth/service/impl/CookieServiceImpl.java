package com.schedula.schedulaserver.auth.service.impl;

import com.schedula.schedulaserver.auth.dto.response.TokenResponse;
import com.schedula.schedulaserver.auth.properties.CookieProperties;
import com.schedula.schedulaserver.auth.properties.JwtProperties;
import com.schedula.schedulaserver.auth.service.CookieService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class CookieServiceImpl implements CookieService {

    private final JwtProperties jwtProperties;
    private final CookieProperties cookieProperties;

    @Override
    public Optional<String> getCookieValue(Cookie[] cookies, String name) {
        if (cookies == null || cookies.length == 0) {
            return Optional.empty();
        }

        return Arrays.stream(cookies)
                .filter(cookie -> cookie.getName().equals(name))
                .findFirst()
                .map(Cookie::getValue);
    }

    @Override
    public Cookie createCookie(String name,
                               String value,
                               int maxAge,
                               boolean httpOnly,
                               boolean secure,
                               String path) {
        Cookie cookie = new Cookie(name, value);
        cookie.setHttpOnly(httpOnly);
        cookie.setSecure(secure);
        cookie.setPath(path);
        cookie.setMaxAge(maxAge);
        return cookie;
    }

    @Override
    public Cookie createHttpOnlyCookie(String name,
                                       String value,
                                       int maxAge) {
        return createCookie(
                name,
                value,
                maxAge,
                true,
                cookieProperties.getSecure(),
                cookieProperties.getPath()
        );
    }

    @Override
    public void addTokensToHttpOnlyCookie(TokenResponse tokens,
                                          HttpServletResponse response) {
        Cookie accessTokenCookie = createHttpOnlyCookie(
                "accessToken",
                tokens.accessToken(),
                ((int) jwtProperties.getAccessTokenExp().toSeconds())
        );

        Cookie refreshTokenCookie = createHttpOnlyCookie(
                "refreshToken",
                tokens.refreshToken(),
                ((int) jwtProperties.getRefreshTokenExp().toSeconds())
        );

        response.addCookie(accessTokenCookie);
        response.addCookie(refreshTokenCookie);
    }

    @Override
    public void removeTokensFromHttpOnlyCookie(HttpServletResponse response) {
        Cookie jsessionidCookie = createHttpOnlyCookie(
                "JSESSIONID",
                null,
                ((int) cookieProperties.getRemoveTokenExp().toSeconds())
        );

        Cookie accessTokenCookie = createHttpOnlyCookie(
                "accessToken",
                null,
                ((int) cookieProperties.getRemoveTokenExp().toSeconds())
        );

        Cookie refreshTokenCookie = createHttpOnlyCookie(
                "refreshToken",
                null,
                ((int) cookieProperties.getRemoveTokenExp().toSeconds())
        );

        jsessionidCookie.setPath(cookieProperties.getPath());
        accessTokenCookie.setPath(cookieProperties.getPath());
        refreshTokenCookie.setPath(cookieProperties.getPath());

        response.addCookie(jsessionidCookie);
        response.addCookie(accessTokenCookie);
        response.addCookie(refreshTokenCookie);
    }
}
